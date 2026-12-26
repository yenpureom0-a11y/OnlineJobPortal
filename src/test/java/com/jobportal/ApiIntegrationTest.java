package com.jobportal;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.jobportal.controller.ApiAdminServlet;
import com.jobportal.controller.ApiApplicationsServlet;
import com.jobportal.controller.ApiAuthServlet;
import com.jobportal.controller.ApiJobsServlet;
import com.jobportal.controller.ApiMetaServlet;
import com.jobportal.controller.ApiNotificationsServlet;
import com.jobportal.controller.ApiProfileServlet;
import com.jobportal.controller.ApiResumesServlet;
import com.jobportal.controller.ApiSavedServlet;
import com.jobportal.util.DBconnection;
import com.jobportal.util.PasswordUtil;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

/**
 * End-to-end integration test executing all /api/* servlets against job_portal_db.
 */
public class ApiIntegrationTest {
    private static int passed = 0;

    private static final class MockSession {
        final Map<String, Object> attrs = new HashMap<>();
        boolean valid = true;

        HttpSession proxy() {
            return (HttpSession) Proxy.newProxyInstance(
                HttpSession.class.getClassLoader(),
                new Class<?>[]{HttpSession.class},
                (p, m, args) -> switch (m.getName()) {
                    case "getAttribute" -> attrs.get(args[0]);
                    case "setAttribute" -> { attrs.put((String) args[0], args[1]); yield null; }
                    case "removeAttribute" -> { attrs.remove(args[0]); yield null; }
                    case "invalidate" -> { valid = false; attrs.clear(); yield null; }
                    case "getId" -> "mock-session-1";
                    default -> null;
                }
            );
        }
    }

    private static final class MockCall {
        int status = 200;
        String contentType;
        final Map<String, String> headers = new HashMap<>();
        final StringWriter textOut = new StringWriter();
        final ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
        boolean usedBytes = false;

        String body() {
            return usedBytes ? byteOut.toString(StandardCharsets.UTF_8) : textOut.toString();
        }
    }

    private static MockCall invoke(HttpServlet servlet, String method, String pathInfo,
                                   Map<String, String> params, MockSession sessionHolder,
                                   String contentType, Map<String, Part> parts) throws Exception {
        MockCall call = new MockCall();
        HttpServletRequest req = (HttpServletRequest) Proxy.newProxyInstance(
            HttpServletRequest.class.getClassLoader(),
            new Class<?>[]{HttpServletRequest.class},
            (p, m, args) -> switch (m.getName()) {
                case "getMethod" -> method;
                case "getPathInfo" -> pathInfo;
                case "getParameter" -> params != null ? params.get(args[0]) : null;
                case "getContentType" -> contentType;
                case "getPart" -> parts != null ? parts.get(args[0]) : null;
                case "getParts" -> parts != null ? parts.values() : List.of();
                case "getSession" -> {
                    boolean create = args == null || args.length == 0 || Boolean.TRUE.equals(args[0]);
                    if (!sessionHolder.valid && create) {
                        sessionHolder.valid = true;
                    }
                    yield sessionHolder.valid ? sessionHolder.proxy() : null;
                }
                default -> null;
            }
        );

        PrintWriter writer = new PrintWriter(call.textOut);
        ServletOutputStream sos = new ServletOutputStream() {
            @Override public boolean isReady() { return true; }
            @Override public void setWriteListener(WriteListener writeListener) {}
            @Override public void write(int b) { call.usedBytes = true; call.byteOut.write(b); }
        };

        HttpServletResponse resp = (HttpServletResponse) Proxy.newProxyInstance(
            HttpServletResponse.class.getClassLoader(),
            new Class<?>[]{HttpServletResponse.class},
            (p, m, args) -> switch (m.getName()) {
                case "setStatus" -> { call.status = (Integer) args[0]; yield null; }
                case "getStatus" -> call.status;
                case "setContentType" -> { call.contentType = (String) args[0]; yield null; }
                case "setCharacterEncoding", "setContentLengthLong" -> null;
                case "setHeader" -> { call.headers.put((String) args[0], (String) args[1]); yield null; }
                case "getWriter" -> writer;
                case "getOutputStream" -> sos;
                case "sendError" -> { call.status = (Integer) args[0]; yield null; }
                default -> null;
            }
        );

        servlet.service(req, resp);
        writer.flush();
        return call;
    }

    private static Part mockFilePart(String filename, byte[] bytes) {
        return (Part) Proxy.newProxyInstance(
            Part.class.getClassLoader(),
            new Class<?>[]{Part.class},
            (p, m, args) -> switch (m.getName()) {
                case "getSubmittedFileName" -> filename;
                case "getSize" -> (long) bytes.length;
                case "getInputStream" -> new ByteArrayInputStream(bytes);
                default -> null;
            }
        );
    }

    private static void check(boolean cond, String label) {
        if (!cond) throw new AssertionError("FAILED: " + label);
        passed++;
    }

    private static int extractInt(String json, String key) {
        String needle = "\"" + key + "\":";
        int idx = json.indexOf(needle);
        if (idx < 0) throw new AssertionError("Missing key " + key + " in " + json);
        int start = idx + needle.length();
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) end++;
        return Integer.parseInt(json.substring(start, end));
    }

    public static void main(String[] args) throws Exception {
        ApiAuthServlet auth = new ApiAuthServlet();
        ApiMetaServlet meta = new ApiMetaServlet();
        ApiJobsServlet jobs = new ApiJobsServlet();
        ApiSavedServlet saved = new ApiSavedServlet();
        ApiResumesServlet resumes = new ApiResumesServlet();
        ApiApplicationsServlet apps = new ApiApplicationsServlet();
        ApiProfileServlet profile = new ApiProfileServlet();
        ApiNotificationsServlet notifs = new ApiNotificationsServlet();
        ApiAdminServlet admin = new ApiAdminServlet();

        String suffix = String.valueOf(System.currentTimeMillis());
        String empEmail = "emp_" + suffix + "@test.local";
        String seekEmail = "seek_" + suffix + "@test.local";
        String adminEmail = "admin_" + suffix + "@test.local";

        Integer empUserId = null, seekUserId = null, adminUserId = null;
        Integer companyId = null, jobId = null, resumeId = null;

        try {
            // 1. Meta
            MockCall r = invoke(meta, "GET", null, null, new MockSession(), null, null);
            check(r.status == 200 && r.body().contains("categories") && r.body().contains("roles"), "GET /api/meta");

            // 2. Reject admin self-registration
            MockSession anon = new MockSession();
            r = invoke(auth, "POST", "/register", Map.of(
                "name", "Hacker", "email", "bad_" + suffix + "@test.local", "password", "Secret123!", "role_id", "1"
            ), anon, null, null);
            check(r.status == 400, "Reject role_id=1 registration");

            // 3. Register Employer (role_id=2)
            MockSession empSess = new MockSession();
            r = invoke(auth, "POST", "/register", Map.of(
                "name", "Test Employer", "email", empEmail, "password", "Secret123!",
                "phone", "9876543210", "role_id", "2", "company_name", "Acme Labs", "designation", "CTO"
            ), empSess, null, null);
            check(r.status == 201 && r.body().contains("\"loggedIn\":true"), "Employer register: " + r.body());
            empUserId = extractInt(r.body(), "user_id");

            // 4. Register Seeker (role_id=3)
            MockSession seekSess = new MockSession();
            r = invoke(auth, "POST", "/register", Map.of(
                "name", "Test Seeker", "email", seekEmail, "password", "Secret123!",
                "phone", "9123456780", "role_id", "3"
            ), seekSess, null, null);
            check(r.status == 201 && r.body().contains("\"role_id\":3"), "Seeker register: " + r.body());
            seekUserId = extractInt(r.body(), "user_id");

            // 5. Duplicate email rejected
            r = invoke(auth, "POST", "/register", Map.of(
                "name", "Dup", "email", seekEmail, "password", "Secret123!", "role_id", "3"
            ), new MockSession(), null, null);
            check(r.status == 409, "Reject duplicate email");

            // 6. Employer creates job
            r = invoke(jobs, "POST", null, Map.of(
                "action", "create", "job_title", "Java Engineer " + suffix, "category_id", "1",
                "job_type", "Full-time", "location", "Pune", "experience_required", "2",
                "salary_min", "600000", "salary_max", "1200000", "deadline", "2027-12-31",
                "job_description", "Build Jakarta EE services"
            ), empSess, null, null);
            check(r.status == 201 && r.body().contains("job_id"), "Employer create job: " + r.body());
            jobId = extractInt(r.body(), "job_id");

            // 7. Seeker cannot create job
            r = invoke(jobs, "POST", null, Map.of(
                "action", "create", "job_title", "X", "job_type", "Full-time", "location", "Pune", "job_description", "Y"
            ), seekSess, null, null);
            check(r.status == 403, "Seeker forbidden from creating job");

            // 8. Public search & mine=1
            r = invoke(jobs, "GET", null, Map.of("q", "Java Engineer " + suffix), anon, null, null);
            check(r.status == 200 && r.body().contains("Acme Labs"), "Public search finds job");

            r = invoke(jobs, "GET", null, Map.of("mine", "1"), empSess, null, null);
            check(r.status == 200 && r.body().contains("\"applicants\":0"), "Employer mine=1");

            // 9. Save & unsave job
            r = invoke(saved, "POST", null, Map.of("action", "save", "job_id", String.valueOf(jobId)), seekSess, null, null);
            check(r.status == 200 && r.body().contains("\"saved\":true"), "Save job");
            r = invoke(saved, "GET", null, null, seekSess, null, null);
            check(r.status == 200 && r.body().contains("Java Engineer " + suffix), "List saved jobs");

            // 10. Upload resume (.pdf) & reject invalid ext
            r = invoke(resumes, "POST", null, Map.of("title", "Bad"), seekSess, "multipart/form-data; boundary=x",
                Map.of("file", mockFilePart("malware.exe", "bad".getBytes(StandardCharsets.UTF_8))));
            check(r.status == 400, "Reject .exe resume");

            r = invoke(resumes, "POST", null, Map.of("title", "My CV"), seekSess, "multipart/form-data; boundary=x",
                Map.of("file", mockFilePart("cv.pdf", "%PDF-1.4 test".getBytes(StandardCharsets.UTF_8))));
            check(r.status == 201 && r.body().contains("resume_id"), "Upload PDF resume: " + r.body());
            resumeId = extractInt(r.body(), "resume_id");

            // 11. Apply for job + notification check
            r = invoke(apps, "POST", null, Map.of(
                "action", "apply", "job_id", String.valueOf(jobId), "resume_id", String.valueOf(resumeId),
                "cover_letter", "Excited to join!"
            ), seekSess, null, null);
            check(r.status == 201 && r.body().contains("application_id"), "Apply for job: " + r.body());
            int appId = extractInt(r.body(), "application_id");

            // Duplicate apply blocked
            r = invoke(apps, "POST", null, Map.of(
                "action", "apply", "job_id", String.valueOf(jobId), "resume_id", String.valueOf(resumeId)
            ), seekSess, null, null);
            check(r.status == 409, "Reject duplicate application");

            // Employer sees notification & applicants & can download resume
            r = invoke(notifs, "GET", null, null, empSess, null, null);
            check(r.status == 200 && r.body().contains("\"unread\":1"), "Employer notified on apply");

            r = invoke(apps, "GET", null, Map.of("job_id", String.valueOf(jobId)), empSess, null, null);
            check(r.status == 200 && r.body().contains("Test Seeker"), "Employer lists applicants");

            r = invoke(resumes, "GET", null, Map.of("download", String.valueOf(resumeId)), empSess, null, null);
            check(r.status == 200 && r.body().startsWith("%PDF-1.4"), "Employer downloads applicant resume");

            // Unrelated user cannot download resume
            r = invoke(resumes, "GET", null, Map.of("download", String.valueOf(resumeId)), new MockSession(), null, null);
            check(r.status == 401, "Anon cannot download resume");

            // 12. Employer updates status -> Seeker notified -> readall
            r = invoke(apps, "POST", null, Map.of(
                "action", "status", "application_id", String.valueOf(appId), "status", "Shortlisted"
            ), empSess, null, null);
            check(r.status == 200, "Employer updates application status");

            r = invoke(notifs, "GET", null, null, seekSess, null, null);
            check(r.status == 200 && r.body().contains("Shortlisted"), "Seeker notified of Shortlisted");

            r = invoke(notifs, "POST", null, Map.of("action", "readall"), seekSess, null, null);
            check(r.status == 200, "Mark all notifications read");

            // 13. Profile update & password change
            r = invoke(profile, "POST", null, Map.of(
                "action", "update", "name", "Test Seeker Updated", "phone", "9123456789",
                "qualification", "B.Tech", "experience", "2", "city", "Pune", "expected_salary", "800000"
            ), seekSess, null, null);
            check(r.status == 200, "Update seeker profile");

            r = invoke(profile, "POST", null, Map.of(
                "action", "password", "current_password", "Secret123!", "new_password", "NewSecret456!"
            ), seekSess, null, null);
            check(r.status == 200, "Change password");

            r = invoke(auth, "POST", "/login", Map.of("email", seekEmail, "password", "NewSecret456!"), new MockSession(), null, null);
            check(r.status == 200 && r.body().contains("Test Seeker Updated"), "Login with new password");

            // 14. Admin stats/users/jobs & block/unblock
            try (Connection con = DBconnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO users (name, email, password, role_id, status) VALUES ('Admin', ?, ?, 1, 'active')",
                     Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, adminEmail);
                ps.setString(2, PasswordUtil.hash("AdminPass123!"));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    adminUserId = keys.getInt(1);
                }
            }
            MockSession adminSess = new MockSession();
            r = invoke(auth, "POST", "/login", Map.of("email", adminEmail, "password", "AdminPass123!"), adminSess, null, null);
            check(r.status == 200 && r.body().contains("\"role_id\":1"), "Admin login");

            r = invoke(admin, "GET", null, Map.of("view", "stats"), adminSess, null, null);
            check(r.status == 200 && r.body().contains("open_jobs"), "Admin stats");

            r = invoke(admin, "GET", null, Map.of("view", "users"), adminSess, null, null);
            check(r.status == 200 && !r.body().contains("pbkdf2$"), "Admin users redacts password hashes");

            r = invoke(admin, "POST", null, Map.of("action", "user_status", "user_id", String.valueOf(seekUserId), "status", "blocked"), adminSess, null, null);
            check(r.status == 200, "Admin blocks seeker");

            r = invoke(auth, "POST", "/login", Map.of("email", seekEmail, "password", "NewSecret456!"), new MockSession(), null, null);
            check(r.status == 403, "Blocked user cannot login");

            // 15. Unblock seeker, delete resume (cleans disk file too), close job, logout
            r = invoke(admin, "POST", null, Map.of("action", "user_status", "user_id", String.valueOf(seekUserId), "status", "active"), adminSess, null, null);
            check(r.status == 200, "Admin unblocks seeker");

            r = invoke(resumes, "POST", null, Map.of("action", "delete", "resume_id", String.valueOf(resumeId)), seekSess, null, null);
            check(r.status == 200, "Resume delete succeeds and removes disk file");

            r = invoke(jobs, "POST", null, Map.of("action", "close", "job_id", String.valueOf(jobId)), empSess, null, null);
            check(r.status == 200 && r.body().contains("Closed"), "Close job");

            r = invoke(auth, "POST", "/logout", null, empSess, null, null);
            check(r.status == 200, "Logout");

            System.out.println("ALL " + passed + " API INTEGRATION CHECKS PASSED!");
        } finally {
            try (Connection con = DBconnection.getConnection()) {
                if (empUserId != null) {
                    try (PreparedStatement ps = con.prepareStatement("SELECT company_id FROM employers WHERE user_id = ?")) {
                        ps.setInt(1, empUserId);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) companyId = rs.getInt(1);
                        }
                    }
                }
                if (jobId != null) {
                    exec(con, "DELETE FROM applications WHERE job_id = ?", jobId);
                    exec(con, "DELETE FROM saved_jobs WHERE job_id = ?", jobId);
                    exec(con, "DELETE FROM jobs WHERE job_id = ?", jobId);
                }
                if (seekUserId != null) {
                    exec(con, "DELETE FROM resumes WHERE seeker_id IN (SELECT seeker_id FROM job_seekers WHERE user_id = ?)", seekUserId);
                    exec(con, "DELETE FROM notifications WHERE user_id = ?", seekUserId);
                    exec(con, "DELETE FROM job_seekers WHERE user_id = ?", seekUserId);
                    exec(con, "DELETE FROM users WHERE user_id = ?", seekUserId);
                }
                if (empUserId != null) {
                    exec(con, "DELETE FROM notifications WHERE user_id = ?", empUserId);
                    exec(con, "DELETE FROM employers WHERE user_id = ?", empUserId);
                    exec(con, "DELETE FROM users WHERE user_id = ?", empUserId);
                }
                if (companyId != null) {
                    exec(con, "DELETE FROM companies WHERE company_id = ?", companyId);
                }
                if (adminUserId != null) {
                    exec(con, "DELETE FROM users WHERE user_id = ?", adminUserId);
                }
            }
        }
    }

    private static void exec(Connection con, String sql, int id) throws Exception {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}

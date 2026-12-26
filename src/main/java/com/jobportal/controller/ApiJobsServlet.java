package com.jobportal.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.jobportal.util.ApiSupport;
import com.jobportal.util.ApiSupport.SessionUser;
import com.jobportal.util.DBconnection;
import com.jobportal.util.JsonUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/jobs")
public class ApiJobsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            SessionUser user = ApiSupport.optionalUser(req);
            String idParam = ApiSupport.param(req, "id");
            if (!idParam.isEmpty()) {
                handleSingleJob(resp, user, idParam);
                return;
            }
            if ("1".equals(req.getParameter("mine"))) {
                handleEmployerJobs(req, resp);
                return;
            }
            handleSearchJobs(req, resp, user);
        } catch (NumberFormatException e) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid numeric parameter.");
        } catch (SQLException e) {
            throw new ServletException("Unable to load jobs", e);
        }
    }

    private void handleSingleJob(HttpServletResponse resp, SessionUser user, String idParam)
            throws IOException, SQLException {
        int jobId = Integer.parseInt(idParam);
        int seekerId = (user != null && user.seekerId != null) ? user.seekerId : -1;

        String sql = "SELECT j.job_id, j.employer_id, j.category_id, j.job_title, j.job_description, "
                + "j.location, j.salary_min, j.salary_max, j.job_type, j.experience_required, "
                + "j.deadline, j.status, j.created_at, "
                + "c.company_name, c.location AS company_location, cat.category_name, "
                + "(SELECT COUNT(*) FROM saved_jobs sj WHERE sj.job_id = j.job_id AND sj.seeker_id = ?) AS saved, "
                + "(SELECT COUNT(*) FROM applications a WHERE a.job_id = j.job_id AND a.seeker_id = ?) AS applied "
                + "FROM jobs j "
                + "LEFT JOIN employers e ON e.employer_id = j.employer_id "
                + "LEFT JOIN companies c ON c.company_id = e.company_id "
                + "LEFT JOIN job_categories cat ON cat.category_id = j.category_id "
                + "WHERE j.job_id = ?";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, seekerId);
            ps.setInt(2, seekerId);
            ps.setInt(3, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                Map<String, Object> job = JsonUtil.toRow(rs);
                if (job == null) {
                    ApiSupport.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Job not found.");
                    return;
                }
                ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, job);
            }
        }
    }

    private void handleEmployerJobs(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {
        SessionUser user = ApiSupport.requireRole(req, resp, ApiSupport.ROLE_EMPLOYER);
        if (user == null) return;

        try (Connection con = DBconnection.getConnection()) {
            ApiSupport.ensureProfileRow(con, user.userId, user.roleId);
            user = ApiSupport.loadSessionUser(con, user.userId);
            if (user.employerId == null) {
                ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, List.of());
                return;
            }
            String sql = "SELECT j.job_id, j.employer_id, j.category_id, j.job_title, j.job_description, "
                    + "j.location, j.salary_min, j.salary_max, j.job_type, j.experience_required, "
                    + "j.deadline, j.status, j.created_at, cat.category_name, "
                    + "COUNT(a.application_id) AS applicants "
                    + "FROM jobs j "
                    + "LEFT JOIN job_categories cat ON cat.category_id = j.category_id "
                    + "LEFT JOIN applications a ON a.job_id = j.job_id "
                    + "WHERE j.employer_id = ? "
                    + "GROUP BY j.job_id, cat.category_name "
                    + "ORDER BY j.created_at DESC, j.job_id DESC";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, user.employerId);
                try (ResultSet rs = ps.executeQuery()) {
                    ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, JsonUtil.toList(rs));
                }
            }
        }
    }

    private void handleSearchJobs(HttpServletRequest req, HttpServletResponse resp, SessionUser user)
            throws IOException, SQLException {
        int page = Math.max(1, parseOrDefault(req.getParameter("page"), 1));
        int size = Math.min(50, Math.max(1, parseOrDefault(req.getParameter("size"), 9)));
        int offset = (page - 1) * size;
        int seekerId = (user != null && user.seekerId != null) ? user.seekerId : -1;

        StringBuilder where = new StringBuilder(" WHERE LOWER(j.status) IN ('open', 'active')");
        List<Object> params = new ArrayList<>();

        String q = ApiSupport.param(req, "q");
        if (!q.isEmpty()) {
            String like = "%" + q.toLowerCase() + "%";
            where.append(" AND (LOWER(j.job_title) LIKE ? OR LOWER(COALESCE(j.job_description,'')) LIKE ? OR LOWER(COALESCE(c.company_name,'')) LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
        }

        String location = ApiSupport.param(req, "location");
        if (!location.isEmpty()) {
            where.append(" AND LOWER(COALESCE(j.location,'')) LIKE ?");
            params.add("%" + location.toLowerCase() + "%");
        }

        String jobType = ApiSupport.param(req, "job_type");
        if (!jobType.isEmpty()) {
            where.append(" AND LOWER(COALESCE(j.job_type,'')) = LOWER(?)");
            params.add(jobType);
        }

        String categoryId = ApiSupport.param(req, "category_id");
        if (!categoryId.isEmpty()) {
            where.append(" AND j.category_id = ?");
            params.add(Integer.parseInt(categoryId));
        }

        String maxExp = ApiSupport.param(req, "max_exp");
        if (!maxExp.isEmpty()) {
            where.append(" AND COALESCE(j.experience_required, 0) <= ?");
            params.add(Integer.parseInt(maxExp));
        }

        String minSalary = ApiSupport.param(req, "min_salary");
        if (!minSalary.isEmpty()) {
            where.append(" AND COALESCE(j.salary_max, j.salary_min, 0) >= ?");
            params.add(new BigDecimal(minSalary));
        }

        String sort = ApiSupport.param(req, "sort");
        String orderBy = "salary".equalsIgnoreCase(sort)
                ? " ORDER BY COALESCE(j.salary_max, j.salary_min, 0) DESC, j.job_id DESC"
                : " ORDER BY j.created_at DESC, j.job_id DESC";

        String fromJoin = " FROM jobs j "
                + "LEFT JOIN employers e ON e.employer_id = j.employer_id "
                + "LEFT JOIN companies c ON c.company_id = e.company_id "
                + "LEFT JOIN job_categories cat ON cat.category_id = j.category_id";

        try (Connection con = DBconnection.getConnection()) {
            int total;
            String countSql = "SELECT COUNT(*)" + fromJoin + where;
            try (PreparedStatement ps = con.prepareStatement(countSql)) {
                bindParams(ps, params, 1);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getInt(1);
                }
            }

            String dataSql = "SELECT j.job_id, j.employer_id, j.category_id, j.job_title, j.job_description, "
                    + "j.location, j.salary_min, j.salary_max, j.job_type, j.experience_required, "
                    + "j.deadline, j.status, j.created_at, "
                    + "c.company_name, cat.category_name, "
                    + "(SELECT COUNT(*) FROM saved_jobs sj WHERE sj.job_id = j.job_id AND sj.seeker_id = ?) AS saved, "
                    + "(SELECT COUNT(*) FROM applications a WHERE a.job_id = j.job_id AND a.seeker_id = ?) AS applied"
                    + fromJoin + where + orderBy + " LIMIT ? OFFSET ?";

            List<Map<String, Object>> jobs;
            try (PreparedStatement ps = con.prepareStatement(dataSql)) {
                ps.setInt(1, seekerId);
                ps.setInt(2, seekerId);
                int idx = bindParams(ps, params, 3);
                ps.setInt(idx++, size);
                ps.setInt(idx, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    jobs = JsonUtil.toList(rs);
                }
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("jobs", jobs);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, result);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            SessionUser user = ApiSupport.requireRole(req, resp, ApiSupport.ROLE_EMPLOYER);
            if (user == null) return;

            String action = ApiSupport.param(req, "action");
            try (Connection con = DBconnection.getConnection()) {
                ApiSupport.ensureProfileRow(con, user.userId, user.roleId);
                user = ApiSupport.loadSessionUser(con, user.userId);
                int employerId = user.employerId;

                switch (action) {
                    case "create" -> createJob(req, resp, con, employerId);
                    case "update" -> updateJob(req, resp, con, employerId);
                    case "close" -> setJobStatus(req, resp, con, employerId, "Closed");
                    case "reopen" -> setJobStatus(req, resp, con, employerId, "Open");
                    default -> ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Unsupported job action.");
                }
            }
        } catch (IllegalArgumentException e) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid input: " + e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Unable to update jobs", e);
        }
    }

    private void createJob(HttpServletRequest req, HttpServletResponse resp, Connection con, int employerId)
            throws IOException, SQLException {
        JobFields f = parseJobFields(req, resp);
        if (f == null) return;

        String sql = "INSERT INTO jobs (employer_id, category_id, job_title, job_description, location, "
                + "salary_min, salary_max, job_type, experience_required, deadline, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Open')";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, employerId);
            ps.setObject(2, f.categoryId);
            ps.setString(3, f.jobTitle);
            ps.setString(4, f.jobDescription);
            ps.setString(5, f.location);
            ps.setObject(6, f.salaryMin);
            ps.setObject(7, f.salaryMax);
            ps.setString(8, f.jobType);
            ps.setObject(9, f.experienceRequired);
            ps.setObject(10, f.deadline);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                ApiSupport.sendJson(resp, HttpServletResponse.SC_CREATED, Map.of("job_id", keys.getInt(1)));
            }
        }
    }

    private void updateJob(HttpServletRequest req, HttpServletResponse resp, Connection con, int employerId)
            throws IOException, SQLException {
        Integer jobId = ApiSupport.parseIntOrNull(req.getParameter("job_id"));
        if (jobId == null) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "job_id is required.");
            return;
        }
        JobFields f = parseJobFields(req, resp);
        if (f == null) return;

        String sql = "UPDATE jobs SET category_id=?, job_title=?, job_description=?, location=?, "
                + "salary_min=?, salary_max=?, job_type=?, experience_required=?, deadline=? "
                + "WHERE job_id=? AND employer_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, f.categoryId);
            ps.setString(2, f.jobTitle);
            ps.setString(3, f.jobDescription);
            ps.setString(4, f.location);
            ps.setObject(5, f.salaryMin);
            ps.setObject(6, f.salaryMax);
            ps.setString(7, f.jobType);
            ps.setObject(8, f.experienceRequired);
            ps.setObject(9, f.deadline);
            ps.setInt(10, jobId);
            ps.setInt(11, employerId);
            if (ps.executeUpdate() == 0) {
                ApiSupport.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Job not found.");
                return;
            }
            ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true));
        }
    }

    private void setJobStatus(HttpServletRequest req, HttpServletResponse resp, Connection con, int employerId, String status)
            throws IOException, SQLException {
        Integer jobId = ApiSupport.parseIntOrNull(req.getParameter("job_id"));
        if (jobId == null) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "job_id is required.");
            return;
        }
        try (PreparedStatement ps = con.prepareStatement("UPDATE jobs SET status=? WHERE job_id=? AND employer_id=?")) {
            ps.setString(1, status);
            ps.setInt(2, jobId);
            ps.setInt(3, employerId);
            if (ps.executeUpdate() == 0) {
                ApiSupport.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Job not found.");
                return;
            }
            ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true, "status", status));
        }
    }

    private static final class JobFields {
        Integer categoryId;
        String jobTitle;
        String jobDescription;
        String location;
        BigDecimal salaryMin;
        BigDecimal salaryMax;
        String jobType;
        Integer experienceRequired;
        Date deadline;
    }

    private JobFields parseJobFields(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        JobFields f = new JobFields();
        f.jobTitle = ApiSupport.param(req, "job_title");
        f.jobDescription = ApiSupport.param(req, "job_description");
        f.location = ApiSupport.param(req, "location");
        f.jobType = ApiSupport.param(req, "job_type");
        if (f.jobTitle.isEmpty() || f.jobDescription.isEmpty() || f.location.isEmpty() || f.jobType.isEmpty()) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Title, job type, location, and description are required.");
            return null;
        }
        f.categoryId = ApiSupport.parseIntOrNull(req.getParameter("category_id"));
        f.experienceRequired = ApiSupport.parseIntOrNull(req.getParameter("experience_required"));
        if (f.experienceRequired == null) f.experienceRequired = 0;
        f.salaryMin = ApiSupport.parseDecimalOrNull(req.getParameter("salary_min"));
        f.salaryMax = ApiSupport.parseDecimalOrNull(req.getParameter("salary_max"));
        if (f.salaryMin != null && f.salaryMax != null && f.salaryMax.compareTo(f.salaryMin) < 0) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Maximum salary must be at least minimum salary.");
            return null;
        }
        f.deadline = ApiSupport.parseDateOrNull(req.getParameter("deadline"));
        return f;
    }

    private static int parseOrDefault(String raw, int fallback) {
        if (raw == null || raw.isBlank()) return fallback;
        return Integer.parseInt(raw.trim());
    }

    private static int bindParams(PreparedStatement ps, List<Object> params, int startIdx) throws SQLException {
        int idx = startIdx;
        for (Object p : params) {
            ps.setObject(idx++, p);
        }
        return idx;
    }
}

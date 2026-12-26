package com.jobportal.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import java.util.regex.Pattern;

import com.jobportal.util.ApiSupport;
import com.jobportal.util.ApiSupport.SessionUser;
import com.jobportal.util.DBconnection;
import com.jobportal.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/api/auth/*")
public class ApiAuthServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        if (!"/me".equals(path)) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Unknown auth endpoint.");
            return;
        }
        try {
            SessionUser user = ApiSupport.optionalUser(req);
            if (user == null) {
                ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, Map.of("loggedIn", false));
            } else {
                ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, user.toMap());
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to load session user", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        if (path == null) path = "";
        try {
            switch (path) {
                case "/login" -> handleLogin(req, resp);
                case "/register" -> handleRegister(req, resp);
                case "/logout" -> handleLogout(req, resp);
                default -> ApiSupport.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Unknown auth endpoint.");
            }
        } catch (SQLException e) {
            throw new ServletException("Authentication request failed", e);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException, SQLException {
        String email = ApiSupport.param(req, "email");
        String password = req.getParameter("password");
        if (email.isEmpty() || password == null || password.isEmpty()) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Email and password are required.");
            return;
        }

        try (Connection con = DBconnection.getConnection()) {
            int userId;
            int roleId;
            String storedPassword;
            String status;

            String sql = "SELECT user_id, role_id, password, status FROM users WHERE LOWER(email) = LOWER(?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        ApiSupport.sendError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Invalid email or password.");
                        return;
                    }
                    userId = rs.getInt("user_id");
                    roleId = rs.getInt("role_id");
                    storedPassword = rs.getString("password");
                    status = rs.getString("status");
                }
            }

            if (!PasswordUtil.verify(password, storedPassword)) {
                ApiSupport.sendError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Invalid email or password.");
                return;
            }
            if ("blocked".equalsIgnoreCase(status)) {
                ApiSupport.sendError(resp, HttpServletResponse.SC_FORBIDDEN, "Your account has been blocked.");
                return;
            }

            if (PasswordUtil.needsRehash(storedPassword)) {
                try (PreparedStatement ps = con.prepareStatement("UPDATE users SET password = ? WHERE user_id = ?")) {
                    ps.setString(1, PasswordUtil.hash(password));
                    ps.setInt(2, userId);
                    ps.executeUpdate();
                }
            }

            ApiSupport.ensureProfileRow(con, userId, roleId);

            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) oldSession.invalidate();
            HttpSession session = req.getSession(true);
            session.setAttribute(ApiSupport.SESSION_USER_ID, userId);

            SessionUser user = ApiSupport.loadSessionUser(con, userId);
            ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, user.toMap());
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws IOException, SQLException {
        String name = ApiSupport.param(req, "name");
        String email = ApiSupport.param(req, "email").toLowerCase();
        String password = req.getParameter("password");
        String phone = ApiSupport.nullableString(req, "phone");
        String rawRole = ApiSupport.param(req, "role_id");
        String companyName = ApiSupport.param(req, "company_name");
        String designation = ApiSupport.nullableString(req, "designation");

        if (name.isEmpty() || !EMAIL_PATTERN.matcher(email).matches()) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Enter a valid name and email address.");
            return;
        }
        if (password == null || password.length() < 8) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Password must be at least 8 characters.");
            return;
        }
        if (phone != null && phone.length() > 15) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Phone number must be 15 characters or fewer.");
            return;
        }

        int roleId;
        try {
            roleId = Integer.parseInt(rawRole);
        } catch (NumberFormatException e) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Choose a valid account type.");
            return;
        }
        if (roleId != ApiSupport.ROLE_EMPLOYER && roleId != ApiSupport.ROLE_SEEKER) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "You can register only as a Job Seeker or Employer.");
            return;
        }
        if (roleId == ApiSupport.ROLE_EMPLOYER && companyName.isEmpty()) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Company name is required for employers.");
            return;
        }

        try (Connection con = DBconnection.getConnection()) {
            try (PreparedStatement check = con.prepareStatement("SELECT 1 FROM users WHERE LOWER(email) = LOWER(?)")) {
                check.setString(1, email);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        ApiSupport.sendError(resp, HttpServletResponse.SC_CONFLICT, "An account with this email already exists.");
                        return;
                    }
                }
            }

            con.setAutoCommit(false);
            int userId;
            try {
                String insertUser = "INSERT INTO users (name, email, password, role_id, phone, status) VALUES (?, ?, ?, ?, ?, 'active')";
                try (PreparedStatement ps = con.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, name);
                    ps.setString(2, email);
                    ps.setString(3, PasswordUtil.hash(password));
                    ps.setInt(4, roleId);
                    ps.setString(5, phone);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        userId = keys.getInt(1);
                    }
                }

                if (roleId == ApiSupport.ROLE_EMPLOYER) {
                    int companyId;
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO companies (company_name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
                        ps.setString(1, companyName);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            keys.next();
                            companyId = keys.getInt(1);
                        }
                    }
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO employers (user_id, company_id, designation, verification_status) VALUES (?, ?, ?, 'Pending')")) {
                        ps.setInt(1, userId);
                        ps.setInt(2, companyId);
                        ps.setString(3, designation);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO job_seekers (user_id, experience) VALUES (?, 0)")) {
                        ps.setInt(1, userId);
                        ps.executeUpdate();
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }

            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) oldSession.invalidate();
            HttpSession session = req.getSession(true);
            session.setAttribute(ApiSupport.SESSION_USER_ID, userId);

            SessionUser user = ApiSupport.loadSessionUser(con, userId);
            ApiSupport.sendJson(resp, HttpServletResponse.SC_CREATED, user.toMap());
        }
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) session.invalidate();
        ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true));
    }
}

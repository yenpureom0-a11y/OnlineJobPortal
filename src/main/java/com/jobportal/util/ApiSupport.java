package com.jobportal.util;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Shared authentication, parameter parsing, and JSON response helpers for /api/* servlets.
 */
public final class ApiSupport {
    public static final int ROLE_ADMIN = 1;
    public static final int ROLE_EMPLOYER = 2;
    public static final int ROLE_SEEKER = 3;
    public static final String SESSION_USER_ID = "user_id";

    private ApiSupport() {}

    public static final class SessionUser {
        public final int userId;
        public final String name;
        public final String email;
        public final int roleId;
        public final String roleName;
        public final String status;
        public final Integer seekerId;
        public final Integer employerId;

        public SessionUser(int userId, String name, String email, int roleId, String roleName,
                           String status, Integer seekerId, Integer employerId) {
            this.userId = userId;
            this.name = name;
            this.email = email;
            this.roleId = roleId;
            this.roleName = roleName;
            this.status = status;
            this.seekerId = seekerId;
            this.employerId = employerId;
        }

        public Map<String, Object> toMap() {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("loggedIn", true);
            m.put("user_id", userId);
            m.put("name", name);
            m.put("email", email);
            m.put("role_id", roleId);
            m.put("role_name", roleName);
            m.put("status", status);
            if (seekerId != null) m.put("seeker_id", seekerId);
            if (employerId != null) m.put("employer_id", employerId);
            return m;
        }
    }

    public static SessionUser optionalUser(HttpServletRequest req) throws SQLException {
        HttpSession session = req.getSession(false);
        if (session == null) return null;
        Object rawId = session.getAttribute(SESSION_USER_ID);
        if (!(rawId instanceof Integer userId)) return null;

        try (Connection con = DBconnection.getConnection()) {
            SessionUser user = loadSessionUser(con, userId);
            if (user == null || "blocked".equalsIgnoreCase(user.status)) {
                session.invalidate();
                return null;
            }
            return user;
        }
    }

    public static SessionUser requireUser(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {
        HttpSession session = req.getSession(false);
        if (session == null || !(session.getAttribute(SESSION_USER_ID) instanceof Integer userId)) {
            sendError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Please log in to continue.");
            return null;
        }
        try (Connection con = DBconnection.getConnection()) {
            SessionUser user = loadSessionUser(con, userId);
            if (user == null) {
                session.invalidate();
                sendError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Session expired. Please log in again.");
                return null;
            }
            if ("blocked".equalsIgnoreCase(user.status)) {
                session.invalidate();
                sendError(resp, HttpServletResponse.SC_FORBIDDEN, "Your account has been blocked.");
                return null;
            }
            return user;
        }
    }

    public static SessionUser requireRole(HttpServletRequest req, HttpServletResponse resp, int expectedRole)
            throws IOException, SQLException {
        SessionUser user = requireUser(req, resp);
        if (user == null) return null;
        if (user.roleId != expectedRole) {
            sendError(resp, HttpServletResponse.SC_FORBIDDEN, "You do not have permission to perform this action.");
            return null;
        }
        return user;
    }

    public static SessionUser loadSessionUser(Connection con, int userId) throws SQLException {
        String sql = "SELECT u.user_id, u.name, u.email, u.role_id, r.role_name, u.status, "
                + "js.seeker_id, e.employer_id "
                + "FROM users u "
                + "LEFT JOIN roles r ON r.role_id = u.role_id "
                + "LEFT JOIN job_seekers js ON js.user_id = u.user_id "
                + "LEFT JOIN employers e ON e.user_id = u.user_id "
                + "WHERE u.user_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Integer seekerId = rs.getObject("seeker_id") != null ? rs.getInt("seeker_id") : null;
                Integer employerId = rs.getObject("employer_id") != null ? rs.getInt("employer_id") : null;
                return new SessionUser(
                    rs.getInt("user_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getInt("role_id"),
                    rs.getString("role_name"),
                    rs.getString("status"),
                    seekerId,
                    employerId
                );
            }
        }
    }

    public static void ensureProfileRow(Connection con, int userId, int roleId) throws SQLException {
        if (roleId == ROLE_SEEKER) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT IGNORE INTO job_seekers (user_id, experience) VALUES (?, 0)")) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }
        } else if (roleId == ROLE_EMPLOYER) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT IGNORE INTO employers (user_id, verification_status) VALUES (?, 'Pending')")) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }
        }
    }

    public static void notify(Connection con, int userId, String title, String message) throws SQLException {
        String sql = "INSERT INTO notifications (user_id, title, message, is_read) VALUES (?, ?, ?, 0)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, title);
            ps.setString(3, message);
            ps.executeUpdate();
        }
    }

    public static void sendJson(HttpServletResponse resp, int status, Object data) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        resp.getWriter().write(JsonUtil.toJson(data));
    }

    public static void sendError(HttpServletResponse resp, int status, String message) throws IOException {
        Map<String, Object> err = new LinkedHashMap<>();
        err.put("error", message);
        sendJson(resp, status, err);
    }

    public static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    public static String nullableString(HttpServletRequest req, String name) {
        String v = param(req, name);
        return v.isEmpty() ? null : v;
    }

    public static Integer parseIntOrNull(String value) {
        if (value == null || value.isBlank()) return null;
        return Integer.valueOf(value.trim());
    }

    public static BigDecimal parseDecimalOrNull(String value) {
        if (value == null || value.isBlank()) return null;
        return new BigDecimal(value.trim());
    }

    public static Date parseDateOrNull(String value) {
        if (value == null || value.isBlank()) return null;
        return Date.valueOf(value.trim());
    }
}

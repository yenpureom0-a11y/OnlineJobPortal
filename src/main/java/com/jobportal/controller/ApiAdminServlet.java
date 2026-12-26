package com.jobportal.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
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

@WebServlet("/api/admin")
public class ApiAdminServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            SessionUser user = ApiSupport.requireRole(req, resp, ApiSupport.ROLE_ADMIN);
            if (user == null) return;

            String view = ApiSupport.param(req, "view");
            try (Connection con = DBconnection.getConnection()) {
                switch (view) {
                    case "stats" -> {
                        Map<String, Object> stats = new LinkedHashMap<>();
                        stats.put("users", count(con, "SELECT COUNT(*) FROM users"));
                        stats.put("seekers", count(con, "SELECT COUNT(*) FROM users WHERE role_id = " + ApiSupport.ROLE_SEEKER));
                        stats.put("employers", count(con, "SELECT COUNT(*) FROM users WHERE role_id = " + ApiSupport.ROLE_EMPLOYER));
                        stats.put("jobs", count(con, "SELECT COUNT(*) FROM jobs"));
                        stats.put("open_jobs", count(con, "SELECT COUNT(*) FROM jobs WHERE LOWER(status) IN ('open', 'active')"));
                        stats.put("applications", count(con, "SELECT COUNT(*) FROM applications"));
                        ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, stats);
                    }
                    case "users" -> {
                        try (PreparedStatement ps = con.prepareStatement(
                                "SELECT user_id, name, email, role_id, phone, status, created_at FROM users ORDER BY user_id DESC");
                             ResultSet rs = ps.executeQuery()) {
                            ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, JsonUtil.toList(rs));
                        }
                    }
                    case "jobs" -> {
                        String sql = "SELECT j.job_id, j.job_title, j.location, j.status, j.created_at, "
                                + "c.company_name, COUNT(a.application_id) AS applicants "
                                + "FROM jobs j "
                                + "LEFT JOIN employers e ON e.employer_id = j.employer_id "
                                + "LEFT JOIN companies c ON c.company_id = e.company_id "
                                + "LEFT JOIN applications a ON a.job_id = j.job_id "
                                + "GROUP BY j.job_id, c.company_name "
                                + "ORDER BY j.job_id DESC";
                        try (PreparedStatement ps = con.prepareStatement(sql);
                             ResultSet rs = ps.executeQuery()) {
                            ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, JsonUtil.toList(rs));
                        }
                    }
                    default -> ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Unknown admin view.");
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to load admin view", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            SessionUser admin = ApiSupport.requireRole(req, resp, ApiSupport.ROLE_ADMIN);
            if (admin == null) return;

            String action = ApiSupport.param(req, "action");
            try (Connection con = DBconnection.getConnection()) {
                if ("user_status".equals(action)) {
                    Integer targetId = ApiSupport.parseIntOrNull(req.getParameter("user_id"));
                    String status = ApiSupport.param(req, "status").toLowerCase();
                    if (targetId == null || (!"active".equals(status) && !"blocked".equals(status))) {
                        ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Provide a valid user_id and status.");
                        return;
                    }
                    if (targetId == admin.userId) {
                        ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "You cannot change your own status.");
                        return;
                    }
                    try (PreparedStatement ps = con.prepareStatement("UPDATE users SET status = ? WHERE user_id = ?")) {
                        ps.setString(1, status);
                        ps.setInt(2, targetId);
                        if (ps.executeUpdate() == 0) {
                            ApiSupport.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "User not found.");
                            return;
                        }
                    }
                    ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true));
                } else if ("job_status".equals(action)) {
                    Integer jobId = ApiSupport.parseIntOrNull(req.getParameter("job_id"));
                    String status = ApiSupport.param(req, "status");
                    if (jobId == null || (!"Open".equals(status) && !"Closed".equals(status))) {
                        ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Provide a valid job_id and status.");
                        return;
                    }
                    try (PreparedStatement ps = con.prepareStatement("UPDATE jobs SET status = ? WHERE job_id = ?")) {
                        ps.setString(1, status);
                        ps.setInt(2, jobId);
                        if (ps.executeUpdate() == 0) {
                            ApiSupport.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Job not found.");
                            return;
                        }
                    }
                    ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true));
                } else {
                    ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Unsupported admin action.");
                }
            }
        } catch (NumberFormatException e) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid numeric identifier.");
        } catch (SQLException e) {
            throw new ServletException("Unable to apply admin change", e);
        }
    }

    private static int count(Connection con, String sql) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}

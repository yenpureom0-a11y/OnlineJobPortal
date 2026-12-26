package com.jobportal.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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

@WebServlet("/api/saved")
public class ApiSavedServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            SessionUser user = ApiSupport.requireRole(req, resp, ApiSupport.ROLE_SEEKER);
            if (user == null) return;

            try (Connection con = DBconnection.getConnection()) {
                ApiSupport.ensureProfileRow(con, user.userId, user.roleId);
                user = ApiSupport.loadSessionUser(con, user.userId);
                String sql = "SELECT sj.saved_id, sj.job_id, sj.saved_at, "
                        + "j.job_title, j.location, j.job_type, j.status, c.company_name "
                        + "FROM saved_jobs sj "
                        + "JOIN jobs j ON j.job_id = sj.job_id "
                        + "LEFT JOIN employers e ON e.employer_id = j.employer_id "
                        + "LEFT JOIN companies c ON c.company_id = e.company_id "
                        + "WHERE sj.seeker_id = ? "
                        + "ORDER BY sj.saved_at DESC, sj.saved_id DESC";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, user.seekerId);
                    try (ResultSet rs = ps.executeQuery()) {
                        ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, JsonUtil.toList(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to load saved jobs", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            SessionUser user = ApiSupport.requireRole(req, resp, ApiSupport.ROLE_SEEKER);
            if (user == null) return;

            String action = ApiSupport.param(req, "action");
            Integer jobId = ApiSupport.parseIntOrNull(req.getParameter("job_id"));
            if (jobId == null) {
                ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "job_id is required.");
                return;
            }

            try (Connection con = DBconnection.getConnection()) {
                ApiSupport.ensureProfileRow(con, user.userId, user.roleId);
                user = ApiSupport.loadSessionUser(con, user.userId);

                if ("save".equals(action)) {
                    try (PreparedStatement checkJob = con.prepareStatement("SELECT 1 FROM jobs WHERE job_id = ?")) {
                        checkJob.setInt(1, jobId);
                        try (ResultSet rs = checkJob.executeQuery()) {
                            if (!rs.next()) {
                                ApiSupport.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Job not found.");
                                return;
                            }
                        }
                    }
                    try (PreparedStatement check = con.prepareStatement(
                            "SELECT 1 FROM saved_jobs WHERE seeker_id = ? AND job_id = ?")) {
                        check.setInt(1, user.seekerId);
                        check.setInt(2, jobId);
                        try (ResultSet rs = check.executeQuery()) {
                            if (!rs.next()) {
                                try (PreparedStatement ins = con.prepareStatement(
                                        "INSERT INTO saved_jobs (seeker_id, job_id) VALUES (?, ?)")) {
                                    ins.setInt(1, user.seekerId);
                                    ins.setInt(2, jobId);
                                    ins.executeUpdate();
                                }
                            }
                        }
                    }
                    ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, Map.of("saved", true));
                } else if ("unsave".equals(action)) {
                    try (PreparedStatement del = con.prepareStatement(
                            "DELETE FROM saved_jobs WHERE seeker_id = ? AND job_id = ?")) {
                        del.setInt(1, user.seekerId);
                        del.setInt(2, jobId);
                        del.executeUpdate();
                    }
                    ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, Map.of("saved", false));
                } else {
                    ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Unsupported action.");
                }
            }
        } catch (NumberFormatException e) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid job_id.");
        } catch (SQLException e) {
            throw new ServletException("Unable to update saved job", e);
        }
    }
}

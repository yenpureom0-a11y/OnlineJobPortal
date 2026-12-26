package com.jobportal.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

import com.jobportal.util.ApiSupport;
import com.jobportal.util.ApiSupport.SessionUser;
import com.jobportal.util.DBconnection;
import com.jobportal.util.JsonUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/applications")
public class ApiApplicationsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Set<String> VALID_STATUSES = Set.of(
            "Pending", "Reviewed", "Shortlisted", "Interview", "Rejected", "Hired");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            SessionUser user = ApiSupport.requireUser(req, resp);
            if (user == null) return;

            String jobIdParam = ApiSupport.param(req, "job_id");
            if (!jobIdParam.isEmpty()) {
                handleJobApplicants(resp, user, Integer.parseInt(jobIdParam));
                return;
            }

            if (user.roleId != ApiSupport.ROLE_SEEKER) {
                ApiSupport.sendError(resp, HttpServletResponse.SC_FORBIDDEN, "Only job seekers have personal applications.");
                return;
            }
            handleSeekerApplications(resp, user);
        } catch (NumberFormatException e) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid job_id.");
        } catch (SQLException e) {
            throw new ServletException("Unable to load applications", e);
        }
    }

    private void handleSeekerApplications(HttpServletResponse resp, SessionUser user) throws IOException, SQLException {
        try (Connection con = DBconnection.getConnection()) {
            ApiSupport.ensureProfileRow(con, user.userId, user.roleId);
            user = ApiSupport.loadSessionUser(con, user.userId);
            String sql = "SELECT a.application_id, a.job_id, a.resume_id, a.cover_letter, "
                    + "a.application_status, a.applied_at, "
                    + "j.job_title, j.location, j.job_type, c.company_name, r.resume_title "
                    + "FROM applications a "
                    + "JOIN jobs j ON j.job_id = a.job_id "
                    + "LEFT JOIN employers e ON e.employer_id = j.employer_id "
                    + "LEFT JOIN companies c ON c.company_id = e.company_id "
                    + "LEFT JOIN resumes r ON r.resume_id = a.resume_id "
                    + "WHERE a.seeker_id = ? "
                    + "ORDER BY a.applied_at DESC, a.application_id DESC";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, user.seekerId);
                try (ResultSet rs = ps.executeQuery()) {
                    ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, JsonUtil.toList(rs));
                }
            }
        }
    }

    private void handleJobApplicants(HttpServletResponse resp, SessionUser user, int jobId)
            throws IOException, SQLException {
        if (user.roleId != ApiSupport.ROLE_EMPLOYER && user.roleId != ApiSupport.ROLE_ADMIN) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_FORBIDDEN, "Only employers can view job applicants.");
            return;
        }
        try (Connection con = DBconnection.getConnection()) {
            if (user.roleId == ApiSupport.ROLE_EMPLOYER) {
                try (PreparedStatement chk = con.prepareStatement(
                        "SELECT 1 FROM jobs WHERE job_id = ? AND employer_id = ?")) {
                    chk.setInt(1, jobId);
                    chk.setInt(2, user.employerId != null ? user.employerId : -1);
                    try (ResultSet rs = chk.executeQuery()) {
                        if (!rs.next()) {
                            ApiSupport.sendError(resp, HttpServletResponse.SC_FORBIDDEN, "You do not own this job posting.");
                            return;
                        }
                    }
                }
            }

            String sql = "SELECT a.application_id, a.job_id, a.seeker_id, a.resume_id, a.cover_letter, "
                    + "a.application_status, a.applied_at, "
                    + "u.name, u.email, u.phone, "
                    + "js.qualification, js.experience, js.city, js.expected_salary, "
                    + "r.resume_title "
                    + "FROM applications a "
                    + "JOIN job_seekers js ON js.seeker_id = a.seeker_id "
                    + "JOIN users u ON u.user_id = js.user_id "
                    + "LEFT JOIN resumes r ON r.resume_id = a.resume_id "
                    + "WHERE a.job_id = ? "
                    + "ORDER BY a.applied_at DESC, a.application_id DESC";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, jobId);
                try (ResultSet rs = ps.executeQuery()) {
                    ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, JsonUtil.toList(rs));
                }
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String action = ApiSupport.param(req, "action");
            switch (action) {
                case "apply" -> handleApply(req, resp);
                case "withdraw" -> handleWithdraw(req, resp);
                case "status" -> handleStatusUpdate(req, resp);
                default -> ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Unsupported application action.");
            }
        } catch (NumberFormatException e) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid numeric identifier.");
        } catch (SQLException e) {
            throw new ServletException("Unable to update application", e);
        }
    }

    private void handleApply(HttpServletRequest req, HttpServletResponse resp) throws IOException, SQLException {
        SessionUser user = ApiSupport.requireRole(req, resp, ApiSupport.ROLE_SEEKER);
        if (user == null) return;

        Integer jobId = ApiSupport.parseIntOrNull(req.getParameter("job_id"));
        Integer resumeId = ApiSupport.parseIntOrNull(req.getParameter("resume_id"));
        String coverLetter = ApiSupport.nullableString(req, "cover_letter");
        if (jobId == null || resumeId == null) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Job and resume are required.");
            return;
        }

        try (Connection con = DBconnection.getConnection()) {
            ApiSupport.ensureProfileRow(con, user.userId, user.roleId);
            user = ApiSupport.loadSessionUser(con, user.userId);

            String jobTitle;
            int employerUserId;
            String jobSql = "SELECT j.job_title, j.status, j.deadline, e.user_id AS employer_user_id "
                    + "FROM jobs j JOIN employers e ON e.employer_id = j.employer_id WHERE j.job_id = ?";
            try (PreparedStatement ps = con.prepareStatement(jobSql)) {
                ps.setInt(1, jobId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        ApiSupport.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Job not found.");
                        return;
                    }
                    String status = rs.getString("status");
                    if (status != null && !status.equalsIgnoreCase("open") && !status.equalsIgnoreCase("active")) {
                        ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "This job is no longer accepting applications.");
                        return;
                    }
                    Date deadline = rs.getDate("deadline");
                    if (deadline != null && deadline.toLocalDate().isBefore(LocalDate.now())) {
                        ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "The application deadline for this job has passed.");
                        return;
                    }
                    jobTitle = rs.getString("job_title");
                    employerUserId = rs.getInt("employer_user_id");
                }
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT 1 FROM resumes WHERE resume_id = ? AND seeker_id = ?")) {
                ps.setInt(1, resumeId);
                ps.setInt(2, user.seekerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Selected resume was not found.");
                        return;
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT 1 FROM applications WHERE job_id = ? AND seeker_id = ?")) {
                ps.setInt(1, jobId);
                ps.setInt(2, user.seekerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        ApiSupport.sendError(resp, HttpServletResponse.SC_CONFLICT, "You have already applied for this job.");
                        return;
                    }
                }
            }

            int appId;
            String ins = "INSERT INTO applications (job_id, seeker_id, resume_id, cover_letter, application_status) "
                    + "VALUES (?, ?, ?, ?, 'Pending')";
            try (PreparedStatement ps = con.prepareStatement(ins, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, jobId);
                ps.setInt(2, user.seekerId);
                ps.setInt(3, resumeId);
                ps.setString(4, coverLetter);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    appId = keys.getInt(1);
                }
            }

            ApiSupport.notify(con, employerUserId, "New application",
                    user.name + " applied for " + jobTitle + ".");

            ApiSupport.sendJson(resp, HttpServletResponse.SC_CREATED, Map.of("application_id", appId));
        }
    }

    private void handleWithdraw(HttpServletRequest req, HttpServletResponse resp) throws IOException, SQLException {
        SessionUser user = ApiSupport.requireRole(req, resp, ApiSupport.ROLE_SEEKER);
        if (user == null) return;

        Integer appId = ApiSupport.parseIntOrNull(req.getParameter("application_id"));
        if (appId == null) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "application_id is required.");
            return;
        }

        try (Connection con = DBconnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT application_status FROM applications WHERE application_id = ? AND seeker_id = ?")) {
                ps.setInt(1, appId);
                ps.setInt(2, user.seekerId != null ? user.seekerId : -1);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        ApiSupport.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Application not found.");
                        return;
                    }
                    if (!"Pending".equalsIgnoreCase(rs.getString("application_status"))) {
                        ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Only pending applications can be withdrawn.");
                        return;
                    }
                }
            }

            con.setAutoCommit(false);
            try {
                try (PreparedStatement delInt = con.prepareStatement("DELETE FROM interviews WHERE application_id = ?")) {
                    delInt.setInt(1, appId);
                    delInt.executeUpdate();
                }
                try (PreparedStatement delApp = con.prepareStatement(
                        "DELETE FROM applications WHERE application_id = ? AND seeker_id = ?")) {
                    delApp.setInt(1, appId);
                    delApp.setInt(2, user.seekerId);
                    delApp.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
            ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true));
        }
    }

    private void handleStatusUpdate(HttpServletRequest req, HttpServletResponse resp) throws IOException, SQLException {
        SessionUser user = ApiSupport.requireRole(req, resp, ApiSupport.ROLE_EMPLOYER);
        if (user == null) return;

        Integer appId = ApiSupport.parseIntOrNull(req.getParameter("application_id"));
        String status = ApiSupport.param(req, "status");
        if (appId == null || !VALID_STATUSES.contains(status)) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Provide a valid application_id and status.");
            return;
        }

        try (Connection con = DBconnection.getConnection()) {
            int seekerUserId;
            String jobTitle;
            String sql = "SELECT js.user_id AS seeker_user_id, j.job_title "
                    + "FROM applications a "
                    + "JOIN jobs j ON j.job_id = a.job_id "
                    + "JOIN job_seekers js ON js.seeker_id = a.seeker_id "
                    + "WHERE a.application_id = ? AND j.employer_id = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, appId);
                ps.setInt(2, user.employerId != null ? user.employerId : -1);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        ApiSupport.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Application not found.");
                        return;
                    }
                    seekerUserId = rs.getInt("seeker_user_id");
                    jobTitle = rs.getString("job_title");
                }
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE applications SET application_status = ? WHERE application_id = ?")) {
                ps.setString(1, status);
                ps.setInt(2, appId);
                ps.executeUpdate();
            }

            ApiSupport.notify(con, seekerUserId, "Application update",
                    "Your application for " + jobTitle + " is now " + status + ".");

            ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true, "status", status));
        }
    }
}

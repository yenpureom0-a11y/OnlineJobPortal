package com.jobportal.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

import com.jobportal.util.ApiSupport;
import com.jobportal.util.ApiSupport.SessionUser;
import com.jobportal.util.DBconnection;
import com.jobportal.util.JsonUtil;
import com.jobportal.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/profile")
public class ApiProfileServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            SessionUser user = ApiSupport.requireUser(req, resp);
            if (user == null) return;

            try (Connection con = DBconnection.getConnection()) {
                ApiSupport.ensureProfileRow(con, user.userId, user.roleId);
                String sql;
                if (user.roleId == ApiSupport.ROLE_SEEKER) {
                    sql = "SELECT u.user_id, u.name, u.email, u.role_id, u.phone, u.status, u.created_at, "
                            + "js.seeker_id, js.qualification, js.experience, js.date_of_birth, js.gender, "
                            + "js.address, js.city, js.expected_salary "
                            + "FROM users u LEFT JOIN job_seekers js ON js.user_id = u.user_id "
                            + "WHERE u.user_id = ?";
                } else if (user.roleId == ApiSupport.ROLE_EMPLOYER) {
                    sql = "SELECT u.user_id, u.name, u.email, u.role_id, u.phone, u.status, u.created_at, "
                            + "e.employer_id, e.company_id, e.designation, e.verification_status, "
                            + "c.company_name, c.industry, c.website, c.location, c.description "
                            + "FROM users u "
                            + "LEFT JOIN employers e ON e.user_id = u.user_id "
                            + "LEFT JOIN companies c ON c.company_id = e.company_id "
                            + "WHERE u.user_id = ?";
                } else {
                    sql = "SELECT user_id, name, email, role_id, phone, status, created_at FROM users WHERE user_id = ?";
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, user.userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, JsonUtil.toRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to load profile", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            SessionUser user = ApiSupport.requireUser(req, resp);
            if (user == null) return;

            String action = ApiSupport.param(req, "action");
            if ("update".equals(action)) {
                handleUpdate(req, resp, user);
            } else if ("password".equals(action)) {
                handlePassword(req, resp, user);
            } else {
                ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Unsupported profile action.");
            }
        } catch (IllegalArgumentException e) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid input: " + e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Unable to update profile", e);
        }
    }

    private void handleUpdate(HttpServletRequest req, HttpServletResponse resp, SessionUser user)
            throws IOException, SQLException {
        String name = ApiSupport.param(req, "name");
        String phone = ApiSupport.nullableString(req, "phone");
        if (name.isEmpty()) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Name is required.");
            return;
        }
        if (phone != null && phone.length() > 15) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Phone number must be 15 characters or fewer.");
            return;
        }

        try (Connection con = DBconnection.getConnection()) {
            ApiSupport.ensureProfileRow(con, user.userId, user.roleId);
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement("UPDATE users SET name=?, phone=? WHERE user_id=?")) {
                    ps.setString(1, name);
                    ps.setString(2, phone);
                    ps.setInt(3, user.userId);
                    ps.executeUpdate();
                }

                if (user.roleId == ApiSupport.ROLE_SEEKER) {
                    String qualification = ApiSupport.nullableString(req, "qualification");
                    Integer experience = ApiSupport.parseIntOrNull(req.getParameter("experience"));
                    Date dob = ApiSupport.parseDateOrNull(req.getParameter("date_of_birth"));
                    String gender = ApiSupport.nullableString(req, "gender");
                    String address = ApiSupport.nullableString(req, "address");
                    String city = ApiSupport.nullableString(req, "city");
                    BigDecimal expectedSalary = ApiSupport.parseDecimalOrNull(req.getParameter("expected_salary"));

                    String sql = "UPDATE job_seekers SET qualification=?, experience=?, date_of_birth=?, "
                            + "gender=?, address=?, city=?, expected_salary=? WHERE user_id=?";
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setString(1, qualification);
                        ps.setInt(2, experience != null ? experience : 0);
                        ps.setObject(3, dob);
                        ps.setString(4, gender);
                        ps.setString(5, address);
                        ps.setString(6, city);
                        ps.setObject(7, expectedSalary);
                        ps.setInt(8, user.userId);
                        ps.executeUpdate();
                    }
                } else if (user.roleId == ApiSupport.ROLE_EMPLOYER) {
                    String designation = ApiSupport.nullableString(req, "designation");
                    String companyName = ApiSupport.param(req, "company_name");
                    if (companyName.isEmpty()) {
                        con.rollback();
                        ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Company name is required.");
                        return;
                    }
                    String industry = ApiSupport.nullableString(req, "industry");
                    String website = ApiSupport.nullableString(req, "website");
                    String location = ApiSupport.nullableString(req, "location");
                    String description = ApiSupport.nullableString(req, "description");

                    Integer companyId = null;
                    try (PreparedStatement ps = con.prepareStatement("SELECT company_id FROM employers WHERE user_id = ?")) {
                        ps.setInt(1, user.userId);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next() && rs.getObject("company_id") != null) {
                                companyId = rs.getInt("company_id");
                            }
                        }
                    }

                    if (companyId == null) {
                        try (PreparedStatement ps = con.prepareStatement(
                                "INSERT INTO companies (company_name, industry, website, location, description) VALUES (?, ?, ?, ?, ?)",
                                Statement.RETURN_GENERATED_KEYS)) {
                            ps.setString(1, companyName);
                            ps.setString(2, industry);
                            ps.setString(3, website);
                            ps.setString(4, location);
                            ps.setString(5, description);
                            ps.executeUpdate();
                            try (ResultSet keys = ps.getGeneratedKeys()) {
                                keys.next();
                                companyId = keys.getInt(1);
                            }
                        }
                        try (PreparedStatement ps = con.prepareStatement(
                                "UPDATE employers SET company_id=?, designation=? WHERE user_id=?")) {
                            ps.setInt(1, companyId);
                            ps.setString(2, designation);
                            ps.setInt(3, user.userId);
                            ps.executeUpdate();
                        }
                    } else {
                        try (PreparedStatement ps = con.prepareStatement(
                                "UPDATE companies SET company_name=?, industry=?, website=?, location=?, description=? WHERE company_id=?")) {
                            ps.setString(1, companyName);
                            ps.setString(2, industry);
                            ps.setString(3, website);
                            ps.setString(4, location);
                            ps.setString(5, description);
                            ps.setInt(6, companyId);
                            ps.executeUpdate();
                        }
                        try (PreparedStatement ps = con.prepareStatement(
                                "UPDATE employers SET designation=? WHERE user_id=?")) {
                            ps.setString(1, designation);
                            ps.setInt(2, user.userId);
                            ps.executeUpdate();
                        }
                    }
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

    private void handlePassword(HttpServletRequest req, HttpServletResponse resp, SessionUser user)
            throws IOException, SQLException {
        String current = req.getParameter("current_password");
        String next = req.getParameter("new_password");
        if (current == null || current.isEmpty() || next == null || next.length() < 8) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Enter your current password and a new password of at least 8 characters.");
            return;
        }

        try (Connection con = DBconnection.getConnection()) {
            String stored;
            try (PreparedStatement ps = con.prepareStatement("SELECT password FROM users WHERE user_id = ?")) {
                ps.setInt(1, user.userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        ApiSupport.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "User not found.");
                        return;
                    }
                    stored = rs.getString("password");
                }
            }
            if (!PasswordUtil.verify(current, stored)) {
                ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Current password is incorrect.");
                return;
            }
            try (PreparedStatement ps = con.prepareStatement("UPDATE users SET password = ? WHERE user_id = ?")) {
                ps.setString(1, PasswordUtil.hash(next));
                ps.setInt(2, user.userId);
                ps.executeUpdate();
            }
            ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true));
        }
    }
}

package com.jobportal.controller;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.jobportal.util.ApiSupport;
import com.jobportal.util.ApiSupport.SessionUser;
import com.jobportal.util.DBconnection;
import com.jobportal.util.JsonUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

@WebServlet("/api/resumes")
@MultipartConfig(fileSizeThreshold = 1024 * 256, maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class ApiResumesServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXT = Set.of(".pdf", ".doc", ".docx");
    private static final Path UPLOAD_DIR = Paths.get(System.getProperty("user.home"), "onlinejobportal_uploads", "resumes")
            .toAbsolutePath().normalize();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String downloadParam = ApiSupport.param(req, "download");
            if (!downloadParam.isEmpty()) {
                handleDownload(req, resp, Integer.parseInt(downloadParam));
                return;
            }

            SessionUser user = ApiSupport.requireRole(req, resp, ApiSupport.ROLE_SEEKER);
            if (user == null) return;

            try (Connection con = DBconnection.getConnection()) {
                ApiSupport.ensureProfileRow(con, user.userId, user.roleId);
                user = ApiSupport.loadSessionUser(con, user.userId);
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT resume_id, seeker_id, resume_title, file_path, uploaded_at "
                        + "FROM resumes WHERE seeker_id = ? ORDER BY uploaded_at DESC, resume_id DESC")) {
                    ps.setInt(1, user.seekerId);
                    try (ResultSet rs = ps.executeQuery()) {
                        ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, JsonUtil.toList(rs));
                    }
                }
            }
        } catch (NumberFormatException e) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid resume id.");
        } catch (SQLException e) {
            throw new ServletException("Unable to load resumes", e);
        }
    }

    private void handleDownload(HttpServletRequest req, HttpServletResponse resp, int resumeId)
            throws IOException, SQLException {
        SessionUser user = ApiSupport.requireUser(req, resp);
        if (user == null) return;

        try (Connection con = DBconnection.getConnection()) {
            int ownerSeekerId;
            String title;
            String storedPath;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT seeker_id, resume_title, file_path FROM resumes WHERE resume_id = ?")) {
                ps.setInt(1, resumeId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        ApiSupport.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Resume not found.");
                        return;
                    }
                    ownerSeekerId = rs.getInt("seeker_id");
                    title = rs.getString("resume_title");
                    storedPath = rs.getString("file_path");
                }
            }

            boolean allowed = user.roleId == ApiSupport.ROLE_ADMIN
                    || (user.seekerId != null && user.seekerId == ownerSeekerId);

            if (!allowed && user.employerId != null) {
                String sql = "SELECT 1 FROM applications a "
                        + "JOIN jobs j ON j.job_id = a.job_id "
                        + "WHERE a.resume_id = ? AND j.employer_id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, resumeId);
                    ps.setInt(2, user.employerId);
                    try (ResultSet rs = ps.executeQuery()) {
                        allowed = rs.next();
                    }
                }
            }

            if (!allowed) {
                ApiSupport.sendError(resp, HttpServletResponse.SC_FORBIDDEN, "You are not authorized to download this resume.");
                return;
            }

            String fileName = Paths.get(storedPath).getFileName().toString();
            Path target = UPLOAD_DIR.resolve(fileName).normalize();
            if (!target.startsWith(UPLOAD_DIR) || !Files.isRegularFile(target)) {
                ApiSupport.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Resume file is missing from storage.");
                return;
            }

            String ext = extensionOf(fileName);
            resp.setContentType(contentTypeFor(ext));
            String safeTitle = (title == null || title.isBlank() ? "resume" : title)
                    .replaceAll("[^A-Za-z0-9._ -]", "_").trim();
            if (safeTitle.isEmpty()) safeTitle = "resume";
            resp.setHeader("Content-Disposition", "attachment; filename=\"" + safeTitle + ext + "\"");
            resp.setHeader("X-Content-Type-Options", "nosniff");
            resp.setContentLengthLong(Files.size(target));

            try (InputStream in = Files.newInputStream(target); OutputStream out = resp.getOutputStream()) {
                in.transferTo(out);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            SessionUser user = ApiSupport.requireRole(req, resp, ApiSupport.ROLE_SEEKER);
            if (user == null) return;

            try (Connection con = DBconnection.getConnection()) {
                ApiSupport.ensureProfileRow(con, user.userId, user.roleId);
                user = ApiSupport.loadSessionUser(con, user.userId);

                String contentType = req.getContentType();
                if (contentType != null && contentType.toLowerCase(Locale.ROOT).startsWith("multipart/")) {
                    handleUpload(req, resp, con, user.seekerId);
                    return;
                }

                String action = ApiSupport.param(req, "action");
                if ("delete".equals(action)) {
                    handleDelete(req, resp, con, user.seekerId);
                    return;
                }
                ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Unsupported resume action.");
            }
        } catch (IllegalStateException e) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Uploaded file exceeds the 5 MB limit.");
        } catch (NumberFormatException e) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid resume_id.");
        } catch (SQLException e) {
            throw new ServletException("Unable to process resume request", e);
        }
    }

    private void handleUpload(HttpServletRequest req, HttpServletResponse resp, Connection con, int seekerId)
            throws IOException, ServletException, SQLException {
        String title = ApiSupport.param(req, "title");
        Part filePart = req.getPart("file");
        if (title.isEmpty()) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Resume title is required.");
            return;
        }
        if (filePart == null || filePart.getSize() == 0) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Please select a resume file.");
            return;
        }
        if (filePart.getSize() > MAX_BYTES) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Resume file must be 5 MB or smaller.");
            return;
        }

        String submitted = filePart.getSubmittedFileName();
        String ext = extensionOf(submitted == null ? "" : submitted);
        if (!ALLOWED_EXT.contains(ext)) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Only PDF, DOC, or DOCX files are allowed.");
            return;
        }

        Files.createDirectories(UPLOAD_DIR);
        String storedName = UUID.randomUUID() + ext;
        Path dest = UPLOAD_DIR.resolve(storedName).normalize();
        if (!dest.startsWith(UPLOAD_DIR)) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid file path.");
            return;
        }
        try (InputStream in = filePart.getInputStream()) {
            Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
        }

        String sql = "INSERT INTO resumes (seeker_id, resume_title, file_path) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, seekerId);
            ps.setString(2, title);
            ps.setString(3, storedName);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                int resumeId = keys.getInt(1);
                ApiSupport.sendJson(resp, HttpServletResponse.SC_CREATED, Map.of(
                    "resume_id", resumeId,
                    "resume_title", title
                ));
            }
        }
    }

    private void handleDelete(HttpServletRequest req, HttpServletResponse resp, Connection con, int seekerId)
            throws IOException, SQLException {
        Integer resumeId = ApiSupport.parseIntOrNull(req.getParameter("resume_id"));
        if (resumeId == null) {
            ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "resume_id is required.");
            return;
        }

        String storedPath;
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT file_path FROM resumes WHERE resume_id = ? AND seeker_id = ?")) {
            ps.setInt(1, resumeId);
            ps.setInt(2, seekerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    ApiSupport.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Resume not found.");
                    return;
                }
                storedPath = rs.getString("file_path");
            }
        }

        con.setAutoCommit(false);
        try {
            try (PreparedStatement upd = con.prepareStatement(
                    "UPDATE applications SET resume_id = NULL WHERE resume_id = ? AND seeker_id = ?")) {
                upd.setInt(1, resumeId);
                upd.setInt(2, seekerId);
                upd.executeUpdate();
            }
            try (PreparedStatement del = con.prepareStatement(
                    "DELETE FROM resumes WHERE resume_id = ? AND seeker_id = ?")) {
                del.setInt(1, resumeId);
                del.setInt(2, seekerId);
                del.executeUpdate();
            }
            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }

        if (storedPath != null && !storedPath.isBlank()) {
            Path target = UPLOAD_DIR.resolve(Paths.get(storedPath).getFileName().toString()).normalize();
            if (target.startsWith(UPLOAD_DIR)) {
                Files.deleteIfExists(target);
            }
        }
        ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true));
    }

    private static String extensionOf(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0) return "";
        return filename.substring(dot).toLowerCase(Locale.ROOT);
    }

    private static String contentTypeFor(String ext) {
        return switch (ext) {
            case ".pdf" -> "application/pdf";
            case ".doc" -> "application/msword";
            case ".docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            default -> "application/octet-stream";
        };
    }
}

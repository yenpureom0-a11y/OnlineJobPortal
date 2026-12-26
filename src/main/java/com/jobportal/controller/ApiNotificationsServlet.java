package com.jobportal.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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

@WebServlet("/api/notifications")
public class ApiNotificationsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            SessionUser user = ApiSupport.requireUser(req, resp);
            if (user == null) return;

            try (Connection con = DBconnection.getConnection()) {
                List<Map<String, Object>> items;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT notification_id, title, message, is_read, created_at "
                        + "FROM notifications WHERE user_id = ? ORDER BY created_at DESC, notification_id DESC")) {
                    ps.setInt(1, user.userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        items = JsonUtil.toList(rs);
                    }
                }
                int unread = 0;
                for (Map<String, Object> item : items) {
                    Object flag = item.get("is_read");
                    boolean read = Boolean.TRUE.equals(flag) || (flag instanceof Number n && n.intValue() != 0);
                    if (!read) unread++;
                }
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("unread", unread);
                out.put("items", items);
                ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, out);
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to load notifications", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            SessionUser user = ApiSupport.requireUser(req, resp);
            if (user == null) return;

            if (!"readall".equals(ApiSupport.param(req, "action"))) {
                ApiSupport.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Unsupported notification action.");
                return;
            }
            try (Connection con = DBconnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("UPDATE notifications SET is_read = 1 WHERE user_id = ?")) {
                ps.setInt(1, user.userId);
                ps.executeUpdate();
            }
            ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true));
        } catch (SQLException e) {
            throw new ServletException("Unable to update notifications", e);
        }
    }
}

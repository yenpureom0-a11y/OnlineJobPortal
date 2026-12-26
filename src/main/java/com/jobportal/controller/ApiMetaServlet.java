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
import com.jobportal.util.DBconnection;
import com.jobportal.util.JsonUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/meta")
public class ApiMetaServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try (Connection con = DBconnection.getConnection()) {
            List<Map<String, Object>> categories;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT category_id, category_name, description FROM job_categories ORDER BY category_name");
                 ResultSet rs = ps.executeQuery()) {
                categories = JsonUtil.toList(rs);
            }
            List<Map<String, Object>> roles;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT role_id, role_name, description FROM roles ORDER BY role_id");
                 ResultSet rs = ps.executeQuery()) {
                roles = JsonUtil.toList(rs);
            }
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("categories", categories);
            result.put("roles", roles);
            ApiSupport.sendJson(resp, HttpServletResponse.SC_OK, result);
        } catch (SQLException e) {
            throw new ServletException("Unable to load portal metadata", e);
        }
    }
}

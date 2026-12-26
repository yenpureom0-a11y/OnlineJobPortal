package com.jobportal.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import com.jobportal.util.ApiSupport;
import com.jobportal.util.DBconnection;
import com.jobportal.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Common JDBC CRUD servlet used by the administrative resource servlets.
 */
public class CrudServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Pattern SAFE_IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

    private final String tableName;
    private final String idColumn;
    private final String[] fields;
    private final String[] types;

    public CrudServlet(Object dao, String tableName, String idColumn, String... fieldDefinitions) {
        this.tableName = checkedIdentifier(tableName);
        this.idColumn = checkedIdentifier(idColumn);
        this.fields = new String[fieldDefinitions.length];
        this.types = new String[fieldDefinitions.length];

        for (int i = 0; i < fieldDefinitions.length; i++) {
            String[] parts = fieldDefinitions[i].split(":", 2);
            if (parts.length != 2 || !SAFE_IDENTIFIER.matcher(parts[0]).matches()) {
                throw new IllegalArgumentException("Invalid field definition: " + fieldDefinitions[i]);
            }
            this.fields[i] = parts[0];
            this.types[i] = parts[1];
        }
    }

    private static String checkedIdentifier(String value) {
        if (value == null || !SAFE_IDENTIFIER.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid SQL identifier: " + value);
        }
        return value;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if (ApiSupport.requireRole(request, response, ApiSupport.ROLE_ADMIN) == null) return;
        } catch (SQLException e) {
            throw new ServletException("Authorization check failed", e);
        }

        String id = request.getParameter("id");
        String sql = "SELECT * FROM " + tableName + (id == null || id.isBlank() ? "" : " WHERE " + idColumn + "=?");

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (id != null && !id.isBlank()) ps.setInt(1, Integer.parseInt(id.trim()));
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int count = md.getColumnCount();
                List<Map<String, Object>> rows = new ArrayList<>();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= count; i++) {
                        String col = md.getColumnLabel(i);
                        if ("password".equalsIgnoreCase(col)) continue;
                        row.put(col, rs.getObject(i));
                    }
                    rows.add(row);
                }
                ApiSupport.sendJson(response, HttpServletResponse.SC_OK, rows);
            }
        } catch (NumberFormatException e) {
            ApiSupport.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "id must be a number");
        } catch (SQLException e) {
            throw new ServletException("Unable to read " + tableName, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if (ApiSupport.requireRole(request, response, ApiSupport.ROLE_ADMIN) == null) return;
        } catch (SQLException e) {
            throw new ServletException("Authorization check failed", e);
        }

        StringBuilder columns = new StringBuilder();
        StringBuilder marks = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) { columns.append(','); marks.append(','); }
            columns.append(fields[i]);
            marks.append('?');
        }
        String sql = "INSERT INTO " + tableName + " (" + columns + ") VALUES (" + marks + ")";
        try (Connection con = DBconnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            bindRequestValues(ps, request);
            int count = ps.executeUpdate();
            response.setStatus(HttpServletResponse.SC_CREATED);
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().write(count > 0 ? "Record inserted successfully" : "Record was not inserted");
        } catch (IllegalArgumentException e) {
            ApiSupport.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid field value: " + e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Unable to insert into " + tableName + ". Check the submitted fields.", e);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if (ApiSupport.requireRole(request, response, ApiSupport.ROLE_ADMIN) == null) return;
        } catch (SQLException e) {
            throw new ServletException("Authorization check failed", e);
        }

        String id = request.getParameter("id");
        if (id == null || id.isBlank()) {
            ApiSupport.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Provide the record id as ?id=...");
            return;
        }
        StringBuilder set = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) set.append(',');
            set.append(fields[i]).append("=?");
        }
        String sql = "UPDATE " + tableName + " SET " + set + " WHERE " + idColumn + "=?";
        try (Connection con = DBconnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            bindRequestValues(ps, request);
            ps.setInt(fields.length + 1, Integer.parseInt(id.trim()));
            int count = ps.executeUpdate();
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().write(count > 0 ? "Record updated successfully" : "Record not found");
        } catch (IllegalArgumentException e) {
            ApiSupport.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid field value: " + e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Unable to update " + tableName, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if (ApiSupport.requireRole(request, response, ApiSupport.ROLE_ADMIN) == null) return;
        } catch (SQLException e) {
            throw new ServletException("Authorization check failed", e);
        }

        String id = request.getParameter("id");
        if (id == null || id.isBlank()) {
            ApiSupport.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Provide the record id as ?id=...");
            return;
        }
        String sql = "DELETE FROM " + tableName + " WHERE " + idColumn + "=?";
        try (Connection con = DBconnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(id.trim()));
            int count = ps.executeUpdate();
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().write(count > 0 ? "Record deleted successfully" : "Record not found");
        } catch (NumberFormatException e) {
            ApiSupport.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "id must be a number");
        } catch (SQLException e) {
            throw new ServletException("Unable to delete from " + tableName, e);
        }
    }

    private void bindRequestValues(PreparedStatement ps, HttpServletRequest request) throws SQLException {
        for (int i = 0; i < fields.length; i++) {
            String value = request.getParameter(fields[i]);
            if (value == null || value.isEmpty()) {
                ps.setObject(i + 1, null);
            } else if ("password".equalsIgnoreCase(fields[i]) && PasswordUtil.needsRehash(value)) {
                ps.setString(i + 1, PasswordUtil.hash(value));
            } else if ("i".equals(types[i])) {
                ps.setInt(i + 1, Integer.parseInt(value.trim()));
            } else if ("d".equals(types[i])) {
                ps.setDate(i + 1, java.sql.Date.valueOf(value.trim()));
            } else {
                ps.setString(i + 1, value);
            }
        }
    }
}

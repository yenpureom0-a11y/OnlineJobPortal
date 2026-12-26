package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.AuditLog;
import com.jobportal.util.DBconnection;

public class AuditLogDAO {

    public void insertAuditLog(AuditLog obj) {
        String sql = "INSERT INTO audit_logs (user_id, action, description, ip_address) VALUES (?, ?, ?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getUser_id());
            ps.setObject(2, obj.getAction());
            ps.setObject(3, obj.getDescription());
            ps.setObject(4, obj.getIp_address());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setLog_id(rs.getInt(1));
            }
            System.out.println("AuditLog inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllAuditLog() {
        String sql = "SELECT * FROM audit_logs";
        try (Connection con = DBconnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData md = rs.getMetaData();
            int count = md.getColumnCount();
            while (rs.next()) {
                for (int i = 1; i <= count; i++) {
                    System.out.print(md.getColumnName(i) + ": " + rs.getObject(i) + " | ");
                }
                System.out.println();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateAuditLog(AuditLog obj) {
        String sql = "UPDATE audit_logs SET user_id=?, action=?, description=?, ip_address=?, created_at=? WHERE log_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getUser_id());
            ps.setObject(2, obj.getAction());
            ps.setObject(3, obj.getDescription());
            ps.setObject(4, obj.getIp_address());
            ps.setObject(5, obj.getCreated_at());
            ps.setInt(6, obj.getLog_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "AuditLog updated successfully!" : "AuditLog not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteAuditLog(int id) {
        String sql = "DELETE FROM audit_logs WHERE log_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "AuditLog deleted successfully!" : "AuditLog not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

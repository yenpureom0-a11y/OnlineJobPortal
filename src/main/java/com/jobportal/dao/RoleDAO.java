package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.Role;
import com.jobportal.util.DBconnection;

public class RoleDAO {

    public void insertRole(Role obj) {
        String sql = "INSERT INTO roles (role_name, description) VALUES (?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getRole_name());
            ps.setObject(2, obj.getDescription());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setRole_id(rs.getInt(1));
            }
            System.out.println("Role inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllRole() {
        String sql = "SELECT * FROM roles";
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

    public void updateRole(Role obj) {
        String sql = "UPDATE roles SET role_name=?, description=? WHERE role_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getRole_name());
            ps.setObject(2, obj.getDescription());
            ps.setInt(3, obj.getRole_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Role updated successfully!" : "Role not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteRole(int id) {
        String sql = "DELETE FROM roles WHERE role_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Role deleted successfully!" : "Role not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

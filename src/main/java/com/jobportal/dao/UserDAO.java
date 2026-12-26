package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.User;
import com.jobportal.util.DBconnection;

public class UserDAO {

    public void insertUser(User obj) {
        String sql = "INSERT INTO users (name, email, password, role_id, phone, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getName());
            ps.setObject(2, obj.getEmail());
            ps.setObject(3, obj.getPassword());
            ps.setObject(4, obj.getRole_id());
            ps.setObject(5, obj.getPhone());
            ps.setObject(6, obj.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setUser_id(rs.getInt(1));
            }
            System.out.println("User inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllUser() {
        String sql = "SELECT * FROM users";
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

    public void updateUser(User obj) {
        String sql = "UPDATE users SET name=?, email=?, password=?, role_id=?, phone=?, status=?, created_at=? WHERE user_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getName());
            ps.setObject(2, obj.getEmail());
            ps.setObject(3, obj.getPassword());
            ps.setObject(4, obj.getRole_id());
            ps.setObject(5, obj.getPhone());
            ps.setObject(6, obj.getStatus());
            ps.setObject(7, obj.getCreated_at());
            ps.setInt(8, obj.getUser_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "User updated successfully!" : "User not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteUser(int id) {
        String sql = "DELETE FROM users WHERE user_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "User deleted successfully!" : "User not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

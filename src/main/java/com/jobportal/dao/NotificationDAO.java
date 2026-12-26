package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.Notification;
import com.jobportal.util.DBconnection;

public class NotificationDAO {

    public void insertNotification(Notification obj) {
        String sql = "INSERT INTO notifications (user_id, title, message, is_read) VALUES (?, ?, ?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getUser_id());
            ps.setObject(2, obj.getTitle());
            ps.setObject(3, obj.getMessage());
            ps.setObject(4, obj.isIs_read());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setNotification_id(rs.getInt(1));
            }
            System.out.println("Notification inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllNotification() {
        String sql = "SELECT * FROM notifications";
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

    public void updateNotification(Notification obj) {
        String sql = "UPDATE notifications SET user_id=?, title=?, message=?, is_read=?, created_at=? WHERE notification_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getUser_id());
            ps.setObject(2, obj.getTitle());
            ps.setObject(3, obj.getMessage());
            ps.setObject(4, obj.isIs_read());
            ps.setObject(5, obj.getCreated_at());
            ps.setInt(6, obj.getNotification_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Notification updated successfully!" : "Notification not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteNotification(int id) {
        String sql = "DELETE FROM notifications WHERE notification_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Notification deleted successfully!" : "Notification not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

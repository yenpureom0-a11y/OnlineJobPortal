package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.Message;
import com.jobportal.util.DBconnection;

public class MessageDAO {

    public void insertMessage(Message obj) {
        String sql = "INSERT INTO messages (sender_id, receiver_id, message_text, is_read) VALUES (?, ?, ?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getSender_id());
            ps.setObject(2, obj.getReceiver_id());
            ps.setObject(3, obj.getMessage_text());
            ps.setObject(4, obj.isIs_read());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setMessage_id(rs.getInt(1));
            }
            System.out.println("Message inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllMessage() {
        String sql = "SELECT * FROM messages";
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

    public void updateMessage(Message obj) {
        String sql = "UPDATE messages SET sender_id=?, receiver_id=?, message_text=?, sent_at=?, is_read=? WHERE message_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getSender_id());
            ps.setObject(2, obj.getReceiver_id());
            ps.setObject(3, obj.getMessage_text());
            ps.setObject(4, obj.getSent_at());
            ps.setObject(5, obj.isIs_read());
            ps.setInt(6, obj.getMessage_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Message updated successfully!" : "Message not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteMessage(int id) {
        String sql = "DELETE FROM messages WHERE message_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Message deleted successfully!" : "Message not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

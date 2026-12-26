package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.Subscription;
import com.jobportal.util.DBconnection;

public class SubscriptionDAO {

    public void insertSubscription(Subscription obj) {
        String sql = "INSERT INTO subscriptions (employer_id, plan_name, price, start_date, end_date, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getEmployer_id());
            ps.setObject(2, obj.getPlan_name());
            ps.setObject(3, obj.getPrice());
            ps.setObject(4, obj.getStart_date());
            ps.setObject(5, obj.getEnd_date());
            ps.setObject(6, obj.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setSubscription_id(rs.getInt(1));
            }
            System.out.println("Subscription inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllSubscription() {
        String sql = "SELECT * FROM subscriptions";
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

    public void updateSubscription(Subscription obj) {
        String sql = "UPDATE subscriptions SET employer_id=?, plan_name=?, price=?, start_date=?, end_date=?, status=? WHERE subscription_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getEmployer_id());
            ps.setObject(2, obj.getPlan_name());
            ps.setObject(3, obj.getPrice());
            ps.setObject(4, obj.getStart_date());
            ps.setObject(5, obj.getEnd_date());
            ps.setObject(6, obj.getStatus());
            ps.setInt(7, obj.getSubscription_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Subscription updated successfully!" : "Subscription not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteSubscription(int id) {
        String sql = "DELETE FROM subscriptions WHERE subscription_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Subscription deleted successfully!" : "Subscription not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

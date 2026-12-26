package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.Payment;
import com.jobportal.util.DBconnection;

public class PaymentDAO {

    public void insertPayment(Payment obj) {
        String sql = "INSERT INTO payments (subscription_id, transaction_id, amount, payment_method, payment_status) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getSubscription_id());
            ps.setObject(2, obj.getTransaction_id());
            ps.setObject(3, obj.getAmount());
            ps.setObject(4, obj.getPayment_method());
            ps.setObject(5, obj.getPayment_status());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setPayment_id(rs.getInt(1));
            }
            System.out.println("Payment inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllPayment() {
        String sql = "SELECT * FROM payments";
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

    public void updatePayment(Payment obj) {
        String sql = "UPDATE payments SET subscription_id=?, transaction_id=?, amount=?, payment_method=?, payment_status=?, payment_date=? WHERE payment_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getSubscription_id());
            ps.setObject(2, obj.getTransaction_id());
            ps.setObject(3, obj.getAmount());
            ps.setObject(4, obj.getPayment_method());
            ps.setObject(5, obj.getPayment_status());
            ps.setObject(6, obj.getPayment_date());
            ps.setInt(7, obj.getPayment_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Payment updated successfully!" : "Payment not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deletePayment(int id) {
        String sql = "DELETE FROM payments WHERE payment_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Payment deleted successfully!" : "Payment not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

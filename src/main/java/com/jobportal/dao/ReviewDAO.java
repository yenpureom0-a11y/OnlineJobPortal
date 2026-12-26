package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.Review;
import com.jobportal.util.DBconnection;

public class ReviewDAO {

    public void insertReview(Review obj) {
        String sql = "INSERT INTO reviews (seeker_id, company_id, rating, review_text) VALUES (?, ?, ?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getSeeker_id());
            ps.setObject(2, obj.getCompany_id());
            ps.setObject(3, obj.getRating());
            ps.setObject(4, obj.getReview_text());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setReview_id(rs.getInt(1));
            }
            System.out.println("Review inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllReview() {
        String sql = "SELECT * FROM reviews";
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

    public void updateReview(Review obj) {
        String sql = "UPDATE reviews SET seeker_id=?, company_id=?, rating=?, review_text=?, created_at=? WHERE review_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getSeeker_id());
            ps.setObject(2, obj.getCompany_id());
            ps.setObject(3, obj.getRating());
            ps.setObject(4, obj.getReview_text());
            ps.setObject(5, obj.getCreated_at());
            ps.setInt(6, obj.getReview_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Review updated successfully!" : "Review not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteReview(int id) {
        String sql = "DELETE FROM reviews WHERE review_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Review deleted successfully!" : "Review not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

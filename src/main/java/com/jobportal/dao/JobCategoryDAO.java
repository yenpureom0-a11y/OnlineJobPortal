package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.JobCategory;
import com.jobportal.util.DBconnection;

public class JobCategoryDAO {

    public void insertJobCategory(JobCategory obj) {
        String sql = "INSERT INTO job_categories (category_name, description) VALUES (?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getCategory_name());
            ps.setObject(2, obj.getDescription());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setCategory_id(rs.getInt(1));
            }
            System.out.println("JobCategory inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllJobCategory() {
        String sql = "SELECT * FROM job_categories";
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

    public void updateJobCategory(JobCategory obj) {
        String sql = "UPDATE job_categories SET category_name=?, description=? WHERE category_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getCategory_name());
            ps.setObject(2, obj.getDescription());
            ps.setInt(3, obj.getCategory_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "JobCategory updated successfully!" : "JobCategory not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteJobCategory(int id) {
        String sql = "DELETE FROM job_categories WHERE category_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "JobCategory deleted successfully!" : "JobCategory not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

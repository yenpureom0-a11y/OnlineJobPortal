package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.Job;
import com.jobportal.util.DBconnection;

public class JobDAO {

    public void insertJob(Job obj) {
        String sql = "INSERT INTO jobs (employer_id, category_id, job_title, job_description, location, salary_min, salary_max, job_type, experience_required, deadline, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getEmployer_id());
            ps.setObject(2, obj.getCategory_id());
            ps.setObject(3, obj.getJob_title());
            ps.setObject(4, obj.getJob_description());
            ps.setObject(5, obj.getLocation());
            ps.setObject(6, obj.getSalary_min());
            ps.setObject(7, obj.getSalary_max());
            ps.setObject(8, obj.getJob_type());
            ps.setObject(9, obj.getExperience_required());
            ps.setObject(10, obj.getDeadline());
            ps.setObject(11, obj.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setJob_id(rs.getInt(1));
            }
            System.out.println("Job inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllJob() {
        String sql = "SELECT * FROM jobs";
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

    public void updateJob(Job obj) {
        String sql = "UPDATE jobs SET employer_id=?, category_id=?, job_title=?, job_description=?, location=?, salary_min=?, salary_max=?, job_type=?, experience_required=?, deadline=?, status=?, created_at=? WHERE job_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getEmployer_id());
            ps.setObject(2, obj.getCategory_id());
            ps.setObject(3, obj.getJob_title());
            ps.setObject(4, obj.getJob_description());
            ps.setObject(5, obj.getLocation());
            ps.setObject(6, obj.getSalary_min());
            ps.setObject(7, obj.getSalary_max());
            ps.setObject(8, obj.getJob_type());
            ps.setObject(9, obj.getExperience_required());
            ps.setObject(10, obj.getDeadline());
            ps.setObject(11, obj.getStatus());
            ps.setObject(12, obj.getCreated_at());
            ps.setInt(13, obj.getJob_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Job updated successfully!" : "Job not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteJob(int id) {
        String sql = "DELETE FROM jobs WHERE job_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Job deleted successfully!" : "Job not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

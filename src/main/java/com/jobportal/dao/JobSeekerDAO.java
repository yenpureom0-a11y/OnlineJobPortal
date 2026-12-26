package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.JobSeeker;
import com.jobportal.util.DBconnection;

public class JobSeekerDAO {

    public void insertJobSeeker(JobSeeker obj) {
        String sql = "INSERT INTO job_seekers (user_id, qualification, experience, date_of_birth, gender, address, city, expected_salary) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getUser_id());
            ps.setObject(2, obj.getQualification());
            ps.setObject(3, obj.getExperience());
            ps.setObject(4, obj.getDate_of_birth());
            ps.setObject(5, obj.getGender());
            ps.setObject(6, obj.getAddress());
            ps.setObject(7, obj.getCity());
            ps.setObject(8, obj.getExpected_salary());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setSeeker_id(rs.getInt(1));
            }
            System.out.println("JobSeeker inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllJobSeeker() {
        String sql = "SELECT * FROM job_seekers";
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

    public void updateJobSeeker(JobSeeker obj) {
        String sql = "UPDATE job_seekers SET user_id=?, qualification=?, experience=?, date_of_birth=?, gender=?, address=?, city=?, expected_salary=? WHERE seeker_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getUser_id());
            ps.setObject(2, obj.getQualification());
            ps.setObject(3, obj.getExperience());
            ps.setObject(4, obj.getDate_of_birth());
            ps.setObject(5, obj.getGender());
            ps.setObject(6, obj.getAddress());
            ps.setObject(7, obj.getCity());
            ps.setObject(8, obj.getExpected_salary());
            ps.setInt(9, obj.getSeeker_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "JobSeeker updated successfully!" : "JobSeeker not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteJobSeeker(int id) {
        String sql = "DELETE FROM job_seekers WHERE seeker_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "JobSeeker deleted successfully!" : "JobSeeker not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

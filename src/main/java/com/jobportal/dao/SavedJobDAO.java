package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.SavedJob;
import com.jobportal.util.DBconnection;

public class SavedJobDAO {

    public void insertSavedJob(SavedJob obj) {
        String sql = "INSERT INTO saved_jobs (seeker_id, job_id) VALUES (?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getSeeker_id());
            ps.setObject(2, obj.getJob_id());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setSaved_id(rs.getInt(1));
            }
            System.out.println("SavedJob inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllSavedJob() {
        String sql = "SELECT * FROM saved_jobs";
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

    public void updateSavedJob(SavedJob obj) {
        String sql = "UPDATE saved_jobs SET seeker_id=?, job_id=?, saved_at=? WHERE saved_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getSeeker_id());
            ps.setObject(2, obj.getJob_id());
            ps.setObject(3, obj.getSaved_at());
            ps.setInt(4, obj.getSaved_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "SavedJob updated successfully!" : "SavedJob not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteSavedJob(int id) {
        String sql = "DELETE FROM saved_jobs WHERE saved_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "SavedJob deleted successfully!" : "SavedJob not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

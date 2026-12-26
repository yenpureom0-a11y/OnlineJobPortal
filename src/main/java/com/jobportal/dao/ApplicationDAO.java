package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.Application;
import com.jobportal.util.DBconnection;

public class ApplicationDAO {

    public void insertApplication(Application obj) {
        String sql = "INSERT INTO applications (job_id, seeker_id, resume_id, cover_letter, application_status) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getJob_id());
            ps.setObject(2, obj.getSeeker_id());
            ps.setObject(3, obj.getResume_id());
            ps.setObject(4, obj.getCover_letter());
            ps.setObject(5, obj.getApplication_status());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setApplication_id(rs.getInt(1));
            }
            System.out.println("Application inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllApplication() {
        String sql = "SELECT * FROM applications";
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

    public void updateApplication(Application obj) {
        String sql = "UPDATE applications SET job_id=?, seeker_id=?, resume_id=?, cover_letter=?, application_status=?, applied_at=? WHERE application_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getJob_id());
            ps.setObject(2, obj.getSeeker_id());
            ps.setObject(3, obj.getResume_id());
            ps.setObject(4, obj.getCover_letter());
            ps.setObject(5, obj.getApplication_status());
            ps.setObject(6, obj.getApplied_at());
            ps.setInt(7, obj.getApplication_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Application updated successfully!" : "Application not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteApplication(int id) {
        String sql = "DELETE FROM applications WHERE application_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Application deleted successfully!" : "Application not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

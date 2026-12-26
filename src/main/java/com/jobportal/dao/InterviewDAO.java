package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.Interview;
import com.jobportal.util.DBconnection;

public class InterviewDAO {

    public void insertInterview(Interview obj) {
        String sql = "INSERT INTO interviews (application_id, interview_date, interview_mode, interview_link, interview_status, remarks) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getApplication_id());
            ps.setObject(2, obj.getInterview_date());
            ps.setObject(3, obj.getInterview_mode());
            ps.setObject(4, obj.getInterview_link());
            ps.setObject(5, obj.getInterview_status());
            ps.setObject(6, obj.getRemarks());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setInterview_id(rs.getInt(1));
            }
            System.out.println("Interview inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllInterview() {
        String sql = "SELECT * FROM interviews";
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

    public void updateInterview(Interview obj) {
        String sql = "UPDATE interviews SET application_id=?, interview_date=?, interview_mode=?, interview_link=?, interview_status=?, remarks=? WHERE interview_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getApplication_id());
            ps.setObject(2, obj.getInterview_date());
            ps.setObject(3, obj.getInterview_mode());
            ps.setObject(4, obj.getInterview_link());
            ps.setObject(5, obj.getInterview_status());
            ps.setObject(6, obj.getRemarks());
            ps.setInt(7, obj.getInterview_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Interview updated successfully!" : "Interview not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteInterview(int id) {
        String sql = "DELETE FROM interviews WHERE interview_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Interview deleted successfully!" : "Interview not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

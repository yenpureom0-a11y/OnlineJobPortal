package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.Employer;
import com.jobportal.util.DBconnection;

public class EmployerDAO {

    public void insertEmployer(Employer obj) {
        String sql = "INSERT INTO employers (user_id, company_id, designation, verification_status) VALUES (?, ?, ?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getUser_id());
            ps.setObject(2, obj.getCompany_id());
            ps.setObject(3, obj.getDesignation());
            ps.setObject(4, obj.getVerification_status());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setEmployer_id(rs.getInt(1));
            }
            System.out.println("Employer inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllEmployer() {
        String sql = "SELECT * FROM employers";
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

    public void updateEmployer(Employer obj) {
        String sql = "UPDATE employers SET user_id=?, company_id=?, designation=?, verification_status=? WHERE employer_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getUser_id());
            ps.setObject(2, obj.getCompany_id());
            ps.setObject(3, obj.getDesignation());
            ps.setObject(4, obj.getVerification_status());
            ps.setInt(5, obj.getEmployer_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Employer updated successfully!" : "Employer not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteEmployer(int id) {
        String sql = "DELETE FROM employers WHERE employer_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Employer deleted successfully!" : "Employer not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

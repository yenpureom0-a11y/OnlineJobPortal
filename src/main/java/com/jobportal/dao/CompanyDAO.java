package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.Company;
import com.jobportal.util.DBconnection;

public class CompanyDAO {

    public void insertCompany(Company obj) {
        String sql = "INSERT INTO companies (company_name, industry, website, location, description, logo) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getCompany_name());
            ps.setObject(2, obj.getIndustry());
            ps.setObject(3, obj.getWebsite());
            ps.setObject(4, obj.getLocation());
            ps.setObject(5, obj.getDescription());
            ps.setObject(6, obj.getLogo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setCompany_id(rs.getInt(1));
            }
            System.out.println("Company inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllCompany() {
        String sql = "SELECT * FROM companies";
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

    public void updateCompany(Company obj) {
        String sql = "UPDATE companies SET company_name=?, industry=?, website=?, location=?, description=?, logo=? WHERE company_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getCompany_name());
            ps.setObject(2, obj.getIndustry());
            ps.setObject(3, obj.getWebsite());
            ps.setObject(4, obj.getLocation());
            ps.setObject(5, obj.getDescription());
            ps.setObject(6, obj.getLogo());
            ps.setInt(7, obj.getCompany_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Company updated successfully!" : "Company not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteCompany(int id) {
        String sql = "DELETE FROM companies WHERE company_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Company deleted successfully!" : "Company not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

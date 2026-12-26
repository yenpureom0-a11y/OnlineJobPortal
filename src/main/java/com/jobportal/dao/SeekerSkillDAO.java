package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.SeekerSkill;
import com.jobportal.util.DBconnection;

public class SeekerSkillDAO {

    public void insertSeekerSkill(SeekerSkill obj) {
        String sql = "INSERT INTO seeker_skills (seeker_id, skill_id, proficiency_level) VALUES (?, ?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getSeeker_id());
            ps.setObject(2, obj.getSkill_id());
            ps.setObject(3, obj.getProficiency_level());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setSeeker_skill_id(rs.getInt(1));
            }
            System.out.println("SeekerSkill inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllSeekerSkill() {
        String sql = "SELECT * FROM seeker_skills";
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

    public void updateSeekerSkill(SeekerSkill obj) {
        String sql = "UPDATE seeker_skills SET seeker_id=?, skill_id=?, proficiency_level=? WHERE seeker_skill_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getSeeker_id());
            ps.setObject(2, obj.getSkill_id());
            ps.setObject(3, obj.getProficiency_level());
            ps.setInt(4, obj.getSeeker_skill_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "SeekerSkill updated successfully!" : "SeekerSkill not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteSeekerSkill(int id) {
        String sql = "DELETE FROM seeker_skills WHERE seeker_skill_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "SeekerSkill deleted successfully!" : "SeekerSkill not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

package com.jobportal.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import com.jobportal.model.Skill;
import com.jobportal.util.DBconnection;

public class SkillDAO {

    public void insertSkill(Skill obj) {
        String sql = "INSERT INTO skills (skill_name, description) VALUES (?, ?)";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getSkill_name());
            ps.setObject(2, obj.getDescription());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) obj.setSkill_id(rs.getInt(1));
            }
            System.out.println("Skill inserted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewAllSkill() {
        String sql = "SELECT * FROM skills";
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

    public void updateSkill(Skill obj) {
        String sql = "UPDATE skills SET skill_name=?, description=? WHERE skill_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getSkill_name());
            ps.setObject(2, obj.getDescription());
            ps.setInt(3, obj.getSkill_id());
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Skill updated successfully!" : "Skill not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteSkill(int id) {
        String sql = "DELETE FROM skills WHERE skill_id=?";
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Skill deleted successfully!" : "Skill not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

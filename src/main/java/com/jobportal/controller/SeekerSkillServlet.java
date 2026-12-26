package com.jobportal.controller;

import com.jobportal.dao.SeekerSkillDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/seeker-skills")
public class SeekerSkillServlet extends CrudServlet {
    public SeekerSkillServlet() {
        super(new SeekerSkillDAO(), "seeker_skills", "seeker_skill_id", "seeker_id:i", "skill_id:i", "proficiency_level:v");
    }
}

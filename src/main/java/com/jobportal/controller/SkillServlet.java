package com.jobportal.controller;

import com.jobportal.dao.SkillDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/skills")
public class SkillServlet extends CrudServlet {
    public SkillServlet() {
        super(new SkillDAO(), "skills", "skill_id", "skill_name:v", "description:v");
    }
}

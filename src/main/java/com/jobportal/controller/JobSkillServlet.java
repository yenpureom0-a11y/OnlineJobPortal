package com.jobportal.controller;

import com.jobportal.dao.JobSkillDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/job-skills")
public class JobSkillServlet extends CrudServlet {
    public JobSkillServlet() {
        super(new JobSkillDAO(), "job_skills", "job_skill_id", "job_id:i", "skill_id:i");
    }
}

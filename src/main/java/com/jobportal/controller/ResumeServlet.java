package com.jobportal.controller;

import com.jobportal.dao.ResumeDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/resumes")
public class ResumeServlet extends CrudServlet {
    public ResumeServlet() {
        super(new ResumeDAO(), "resumes", "resume_id", "seeker_id:i", "resume_title:v", "file_path:v");
    }
}

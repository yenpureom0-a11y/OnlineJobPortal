package com.jobportal.controller;

import com.jobportal.dao.ApplicationDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/applications")
public class ApplicationServlet extends CrudServlet {
    public ApplicationServlet() {
        super(new ApplicationDAO(), "applications", "application_id", "job_id:i", "seeker_id:i", "resume_id:i", "cover_letter:v", "application_status:v");
    }
}

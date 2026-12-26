package com.jobportal.controller;

import com.jobportal.dao.InterviewDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/interviews")
public class InterviewServlet extends CrudServlet {
    public InterviewServlet() {
        super(new InterviewDAO(), "interviews", "interview_id", "application_id:i", "interview_date:v", "interview_mode:v", "interview_link:v", "interview_status:v", "remarks:v");
    }
}

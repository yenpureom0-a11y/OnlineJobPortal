package com.jobportal.controller;

import com.jobportal.dao.JobSeekerDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/job-seekers")
public class JobSeekerServlet extends CrudServlet {
    public JobSeekerServlet() {
        super(new JobSeekerDAO(), "job_seekers", "seeker_id", "user_id:i", "qualification:v", "experience:i", "date_of_birth:d", "gender:v", "address:v", "city:v", "expected_salary:v");
    }
}

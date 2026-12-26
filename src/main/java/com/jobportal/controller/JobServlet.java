package com.jobportal.controller;

import com.jobportal.dao.JobDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/jobs")
public class JobServlet extends CrudServlet {
    public JobServlet() {
        super(new JobDAO(), "jobs", "job_id", "employer_id:i", "category_id:i", "job_title:v", "job_description:v", "location:v", "salary_min:v", "salary_max:v", "job_type:v", "experience_required:i", "deadline:d", "status:v");
    }
}

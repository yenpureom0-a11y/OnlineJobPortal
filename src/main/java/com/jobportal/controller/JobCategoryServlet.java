package com.jobportal.controller;

import com.jobportal.dao.JobCategoryDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/job-categories")
public class JobCategoryServlet extends CrudServlet {
    public JobCategoryServlet() {
        super(new JobCategoryDAO(), "job_categories", "category_id", "category_name:v", "description:v");
    }
}

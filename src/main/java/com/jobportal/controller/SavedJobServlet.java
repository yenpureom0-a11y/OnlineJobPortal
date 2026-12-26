package com.jobportal.controller;

import com.jobportal.dao.SavedJobDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/saved-jobs")
public class SavedJobServlet extends CrudServlet {
    public SavedJobServlet() {
        super(new SavedJobDAO(), "saved_jobs", "saved_id", "seeker_id:i", "job_id:i");
    }
}

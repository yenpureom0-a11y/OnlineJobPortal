package com.jobportal.controller;

import com.jobportal.dao.EmployerDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/employers")
public class EmployerServlet extends CrudServlet {
    public EmployerServlet() {
        super(new EmployerDAO(), "employers", "employer_id", "user_id:i", "company_id:i", "designation:v", "verification_status:v");
    }
}

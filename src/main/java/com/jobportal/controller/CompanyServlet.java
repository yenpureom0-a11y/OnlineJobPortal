package com.jobportal.controller;

import com.jobportal.dao.CompanyDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/companies")
public class CompanyServlet extends CrudServlet {
    public CompanyServlet() {
        super(new CompanyDAO(), "companies", "company_id", "company_name:v", "industry:v", "website:v", "location:v", "description:v", "logo:v");
    }
}

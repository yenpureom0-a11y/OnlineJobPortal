package com.jobportal.controller;

import com.jobportal.dao.RoleDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/roles")
public class RoleServlet extends CrudServlet {
    public RoleServlet() {
        super(new RoleDAO(), "roles", "role_id", "role_name:v", "description:v");
    }
}

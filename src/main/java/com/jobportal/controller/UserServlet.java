package com.jobportal.controller;

import com.jobportal.dao.UserDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/users")
public class UserServlet extends CrudServlet {
    public UserServlet() {
        super(new UserDAO(), "users", "user_id", "name:v", "email:v", "password:v", "role_id:i", "phone:v", "status:v");
    }
}

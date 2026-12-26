package com.jobportal.controller;

import com.jobportal.dao.NotificationDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/notifications")
public class NotificationServlet extends CrudServlet {
    public NotificationServlet() {
        super(new NotificationDAO(), "notifications", "notification_id", "user_id:i", "title:v", "message:v", "is_read:v");
    }
}

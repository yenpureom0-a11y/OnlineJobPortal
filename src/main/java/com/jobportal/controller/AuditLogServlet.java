package com.jobportal.controller;

import com.jobportal.dao.AuditLogDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/audit-logs")
public class AuditLogServlet extends CrudServlet {
    public AuditLogServlet() {
        super(new AuditLogDAO(), "audit_logs", "log_id", "user_id:i", "action:v", "description:v", "ip_address:v");
    }
}

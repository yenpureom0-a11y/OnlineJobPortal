package com.jobportal.model;

import java.time.LocalDateTime;

public class AuditLog {
    private int log_id;
    private int user_id;
    private String action;
    private String description;
    private String ip_address;
    private LocalDateTime created_at;

    public AuditLog(int user_id, String action, String description, String ip_address) {
        this.user_id = user_id;
        this.action = action;
        this.description = description;
        this.ip_address = ip_address;
    }

    public int getLog_id() {
        return log_id;
    }

    public void setLog_id(int log_id) {
        this.log_id = log_id;
    }

    public int getUser_id() {
        return user_id;
    }

    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIp_address() {
        return ip_address;
    }

    public void setIp_address(String ip_address) {
        this.ip_address = ip_address;
    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }

    public void setCreated_at(LocalDateTime created_at) {
        this.created_at = created_at;
    }

}
package com.jobportal.model;

import java.time.LocalDateTime;

public class Notification {
    private int notification_id;
    private int user_id;
    private String title;
    private String message;
    private boolean is_read;
    private LocalDateTime created_at;

    public Notification(int user_id, String title, String message, boolean is_read) {
        this.user_id = user_id;
        this.title = title;
        this.message = message;
        this.is_read = is_read;
    }

    public int getNotification_id() {
        return notification_id;
    }

    public void setNotification_id(int notification_id) {
        this.notification_id = notification_id;
    }

    public int getUser_id() {
        return user_id;
    }

    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isIs_read() {
        return is_read;
    }

    public void setIs_read(boolean is_read) {
        this.is_read = is_read;
    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }

    public void setCreated_at(LocalDateTime created_at) {
        this.created_at = created_at;
    }

}
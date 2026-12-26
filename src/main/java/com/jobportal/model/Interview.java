package com.jobportal.model;

import java.time.LocalDateTime;

public class Interview {
    private int interview_id;
    private int application_id;
    private LocalDateTime interview_date;
    private String interview_mode;
    private String interview_link;
    private String interview_status;
    private String remarks;

    public Interview(int application_id, LocalDateTime interview_date, String interview_mode, String interview_link, String interview_status, String remarks) {
        this.application_id = application_id;
        this.interview_date = interview_date;
        this.interview_mode = interview_mode;
        this.interview_link = interview_link;
        this.interview_status = interview_status;
        this.remarks = remarks;
    }

    public int getInterview_id() {
        return interview_id;
    }

    public void setInterview_id(int interview_id) {
        this.interview_id = interview_id;
    }

    public int getApplication_id() {
        return application_id;
    }

    public void setApplication_id(int application_id) {
        this.application_id = application_id;
    }

    public LocalDateTime getInterview_date() {
        return interview_date;
    }

    public void setInterview_date(LocalDateTime interview_date) {
        this.interview_date = interview_date;
    }

    public String getInterview_mode() {
        return interview_mode;
    }

    public void setInterview_mode(String interview_mode) {
        this.interview_mode = interview_mode;
    }

    public String getInterview_link() {
        return interview_link;
    }

    public void setInterview_link(String interview_link) {
        this.interview_link = interview_link;
    }

    public String getInterview_status() {
        return interview_status;
    }

    public void setInterview_status(String interview_status) {
        this.interview_status = interview_status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

}
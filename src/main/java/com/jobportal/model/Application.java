package com.jobportal.model;

import java.time.LocalDateTime;

public class Application {
    private int application_id;
    private int job_id;
    private int seeker_id;
    private int resume_id;
    private String cover_letter;
    private String application_status;
    private LocalDateTime applied_at;

    public Application(int job_id, int seeker_id, int resume_id, String cover_letter, String application_status) {
        this.job_id = job_id;
        this.seeker_id = seeker_id;
        this.resume_id = resume_id;
        this.cover_letter = cover_letter;
        this.application_status = application_status;
    }

    public int getApplication_id() {
        return application_id;
    }

    public void setApplication_id(int application_id) {
        this.application_id = application_id;
    }

    public int getJob_id() {
        return job_id;
    }

    public void setJob_id(int job_id) {
        this.job_id = job_id;
    }

    public int getSeeker_id() {
        return seeker_id;
    }

    public void setSeeker_id(int seeker_id) {
        this.seeker_id = seeker_id;
    }

    public int getResume_id() {
        return resume_id;
    }

    public void setResume_id(int resume_id) {
        this.resume_id = resume_id;
    }

    public String getCover_letter() {
        return cover_letter;
    }

    public void setCover_letter(String cover_letter) {
        this.cover_letter = cover_letter;
    }

    public String getApplication_status() {
        return application_status;
    }

    public void setApplication_status(String application_status) {
        this.application_status = application_status;
    }

    public LocalDateTime getApplied_at() {
        return applied_at;
    }

    public void setApplied_at(LocalDateTime applied_at) {
        this.applied_at = applied_at;
    }

}
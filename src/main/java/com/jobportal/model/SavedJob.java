package com.jobportal.model;

import java.time.LocalDateTime;

public class SavedJob {
    private int saved_id;
    private int seeker_id;
    private int job_id;
    private LocalDateTime saved_at;

    public SavedJob(int seeker_id, int job_id) {
        this.seeker_id = seeker_id;
        this.job_id = job_id;
    }

    public int getSaved_id() {
        return saved_id;
    }

    public void setSaved_id(int saved_id) {
        this.saved_id = saved_id;
    }

    public int getSeeker_id() {
        return seeker_id;
    }

    public void setSeeker_id(int seeker_id) {
        this.seeker_id = seeker_id;
    }

    public int getJob_id() {
        return job_id;
    }

    public void setJob_id(int job_id) {
        this.job_id = job_id;
    }

    public LocalDateTime getSaved_at() {
        return saved_at;
    }

    public void setSaved_at(LocalDateTime saved_at) {
        this.saved_at = saved_at;
    }

}
package com.jobportal.model;

import java.time.LocalDateTime;

public class Resume {
    private int resume_id;
    private int seeker_id;
    private String resume_title;
    private String file_path;
    private LocalDateTime uploaded_at;

    public Resume(int seeker_id, String resume_title, String file_path) {
        this.seeker_id = seeker_id;
        this.resume_title = resume_title;
        this.file_path = file_path;
    }

    public int getResume_id() {
        return resume_id;
    }

    public void setResume_id(int resume_id) {
        this.resume_id = resume_id;
    }

    public int getSeeker_id() {
        return seeker_id;
    }

    public void setSeeker_id(int seeker_id) {
        this.seeker_id = seeker_id;
    }

    public String getResume_title() {
        return resume_title;
    }

    public void setResume_title(String resume_title) {
        this.resume_title = resume_title;
    }

    public String getFile_path() {
        return file_path;
    }

    public void setFile_path(String file_path) {
        this.file_path = file_path;
    }

    public LocalDateTime getUploaded_at() {
        return uploaded_at;
    }

    public void setUploaded_at(LocalDateTime uploaded_at) {
        this.uploaded_at = uploaded_at;
    }

}
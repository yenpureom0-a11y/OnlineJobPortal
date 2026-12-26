package com.jobportal.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Job {
    private int job_id;
    private int employer_id;
    private int category_id;
    private String job_title;
    private String job_description;
    private String location;
    private BigDecimal salary_min;
    private BigDecimal salary_max;
    private String job_type;
    private int experience_required;
    private LocalDate deadline;
    private String status;
    private LocalDateTime created_at;

    public Job(int employer_id, int category_id, String job_title, String job_description, String location, BigDecimal salary_min, BigDecimal salary_max, String job_type, int experience_required, LocalDate deadline, String status) {
        this.employer_id = employer_id;
        this.category_id = category_id;
        this.job_title = job_title;
        this.job_description = job_description;
        this.location = location;
        this.salary_min = salary_min;
        this.salary_max = salary_max;
        this.job_type = job_type;
        this.experience_required = experience_required;
        this.deadline = deadline;
        this.status = status;
    }

    public int getJob_id() {
        return job_id;
    }

    public void setJob_id(int job_id) {
        this.job_id = job_id;
    }

    public int getEmployer_id() {
        return employer_id;
    }

    public void setEmployer_id(int employer_id) {
        this.employer_id = employer_id;
    }

    public int getCategory_id() {
        return category_id;
    }

    public void setCategory_id(int category_id) {
        this.category_id = category_id;
    }

    public String getJob_title() {
        return job_title;
    }

    public void setJob_title(String job_title) {
        this.job_title = job_title;
    }

    public String getJob_description() {
        return job_description;
    }

    public void setJob_description(String job_description) {
        this.job_description = job_description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public BigDecimal getSalary_min() {
        return salary_min;
    }

    public void setSalary_min(BigDecimal salary_min) {
        this.salary_min = salary_min;
    }

    public BigDecimal getSalary_max() {
        return salary_max;
    }

    public void setSalary_max(BigDecimal salary_max) {
        this.salary_max = salary_max;
    }

    public String getJob_type() {
        return job_type;
    }

    public void setJob_type(String job_type) {
        this.job_type = job_type;
    }

    public int getExperience_required() {
        return experience_required;
    }

    public void setExperience_required(int experience_required) {
        this.experience_required = experience_required;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }

    public void setCreated_at(LocalDateTime created_at) {
        this.created_at = created_at;
    }

}
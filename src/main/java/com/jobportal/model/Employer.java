package com.jobportal.model;

public class Employer {
    private int employer_id;
    private int user_id;
    private int company_id;
    private String designation;
    private String verification_status;

    public Employer(int user_id, int company_id, String designation, String verification_status) {
        this.user_id = user_id;
        this.company_id = company_id;
        this.designation = designation;
        this.verification_status = verification_status;
    }

    public int getEmployer_id() {
        return employer_id;
    }

    public void setEmployer_id(int employer_id) {
        this.employer_id = employer_id;
    }

    public int getUser_id() {
        return user_id;
    }

    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }

    public int getCompany_id() {
        return company_id;
    }

    public void setCompany_id(int company_id) {
        this.company_id = company_id;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getVerification_status() {
        return verification_status;
    }

    public void setVerification_status(String verification_status) {
        this.verification_status = verification_status;
    }

}
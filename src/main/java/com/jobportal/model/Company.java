package com.jobportal.model;

public class Company {
    private int company_id;
    private String company_name;
    private String industry;
    private String website;
    private String location;
    private String description;
    private String logo;

    public Company(String company_name, String industry, String website, String location, String description, String logo) {
        this.company_name = company_name;
        this.industry = industry;
        this.website = website;
        this.location = location;
        this.description = description;
        this.logo = logo;
    }

    public int getCompany_id() {
        return company_id;
    }

    public void setCompany_id(int company_id) {
        this.company_id = company_id;
    }

    public String getCompany_name() {
        return company_name;
    }

    public void setCompany_name(String company_name) {
        this.company_name = company_name;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

}
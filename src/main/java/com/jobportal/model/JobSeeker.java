package com.jobportal.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class JobSeeker {
    private int seeker_id;
    private int user_id;
    private String qualification;
    private int experience;
    private LocalDate date_of_birth;
    private String gender;
    private String address;
    private String city;
    private BigDecimal expected_salary;

    public JobSeeker(int user_id, String qualification, int experience, LocalDate date_of_birth, String gender, String address, String city, BigDecimal expected_salary) {
        this.user_id = user_id;
        this.qualification = qualification;
        this.experience = experience;
        this.date_of_birth = date_of_birth;
        this.gender = gender;
        this.address = address;
        this.city = city;
        this.expected_salary = expected_salary;
    }

    public int getSeeker_id() {
        return seeker_id;
    }

    public void setSeeker_id(int seeker_id) {
        this.seeker_id = seeker_id;
    }

    public int getUser_id() {
        return user_id;
    }

    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    public LocalDate getDate_of_birth() {
        return date_of_birth;
    }

    public void setDate_of_birth(LocalDate date_of_birth) {
        this.date_of_birth = date_of_birth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public BigDecimal getExpected_salary() {
        return expected_salary;
    }

    public void setExpected_salary(BigDecimal expected_salary) {
        this.expected_salary = expected_salary;
    }

}
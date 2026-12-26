package com.jobportal.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Subscription {
    private int subscription_id;
    private int employer_id;
    private String plan_name;
    private BigDecimal price;
    private LocalDate start_date;
    private LocalDate end_date;
    private String status;

    public Subscription(int employer_id, String plan_name, BigDecimal price, LocalDate start_date, LocalDate end_date, String status) {
        this.employer_id = employer_id;
        this.plan_name = plan_name;
        this.price = price;
        this.start_date = start_date;
        this.end_date = end_date;
        this.status = status;
    }

    public int getSubscription_id() {
        return subscription_id;
    }

    public void setSubscription_id(int subscription_id) {
        this.subscription_id = subscription_id;
    }

    public int getEmployer_id() {
        return employer_id;
    }

    public void setEmployer_id(int employer_id) {
        this.employer_id = employer_id;
    }

    public String getPlan_name() {
        return plan_name;
    }

    public void setPlan_name(String plan_name) {
        this.plan_name = plan_name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public LocalDate getStart_date() {
        return start_date;
    }

    public void setStart_date(LocalDate start_date) {
        this.start_date = start_date;
    }

    public LocalDate getEnd_date() {
        return end_date;
    }

    public void setEnd_date(LocalDate end_date) {
        this.end_date = end_date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}
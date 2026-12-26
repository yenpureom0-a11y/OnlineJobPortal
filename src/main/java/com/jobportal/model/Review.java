package com.jobportal.model;

import java.time.LocalDateTime;

public class Review {
    private int review_id;
    private int seeker_id;
    private int company_id;
    private int rating;
    private String review_text;
    private LocalDateTime created_at;

    public Review(int seeker_id, int company_id, int rating, String review_text) {
        this.seeker_id = seeker_id;
        this.company_id = company_id;
        this.rating = rating;
        this.review_text = review_text;
    }

    public int getReview_id() {
        return review_id;
    }

    public void setReview_id(int review_id) {
        this.review_id = review_id;
    }

    public int getSeeker_id() {
        return seeker_id;
    }

    public void setSeeker_id(int seeker_id) {
        this.seeker_id = seeker_id;
    }

    public int getCompany_id() {
        return company_id;
    }

    public void setCompany_id(int company_id) {
        this.company_id = company_id;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getReview_text() {
        return review_text;
    }

    public void setReview_text(String review_text) {
        this.review_text = review_text;
    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }

    public void setCreated_at(LocalDateTime created_at) {
        this.created_at = created_at;
    }

}
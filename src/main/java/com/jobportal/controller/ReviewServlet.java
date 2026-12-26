package com.jobportal.controller;

import com.jobportal.dao.ReviewDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/reviews")
public class ReviewServlet extends CrudServlet {
    public ReviewServlet() {
        super(new ReviewDAO(), "reviews", "review_id", "seeker_id:i", "company_id:i", "rating:i", "review_text:v");
    }
}

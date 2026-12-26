package com.jobportal.controller;

import com.jobportal.dao.SubscriptionDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/subscriptions")
public class SubscriptionServlet extends CrudServlet {
    public SubscriptionServlet() {
        super(new SubscriptionDAO(), "subscriptions", "subscription_id", "employer_id:i", "plan_name:v", "price:v", "start_date:d", "end_date:d", "status:v");
    }
}

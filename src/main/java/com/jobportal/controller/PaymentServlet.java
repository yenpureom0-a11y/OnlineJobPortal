package com.jobportal.controller;

import com.jobportal.dao.PaymentDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/payments")
public class PaymentServlet extends CrudServlet {
    public PaymentServlet() {
        super(new PaymentDAO(), "payments", "payment_id", "subscription_id:i", "transaction_id:v", "amount:v", "payment_method:v", "payment_status:v");
    }
}

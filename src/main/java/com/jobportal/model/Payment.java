package com.jobportal.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {
    private int payment_id;
    private int subscription_id;
    private String transaction_id;
    private BigDecimal amount;
    private String payment_method;
    private String payment_status;
    private LocalDateTime payment_date;

    public Payment(int subscription_id, String transaction_id, BigDecimal amount, String payment_method, String payment_status) {
        this.subscription_id = subscription_id;
        this.transaction_id = transaction_id;
        this.amount = amount;
        this.payment_method = payment_method;
        this.payment_status = payment_status;
    }

    public int getPayment_id() {
        return payment_id;
    }

    public void setPayment_id(int payment_id) {
        this.payment_id = payment_id;
    }

    public int getSubscription_id() {
        return subscription_id;
    }

    public void setSubscription_id(int subscription_id) {
        this.subscription_id = subscription_id;
    }

    public String getTransaction_id() {
        return transaction_id;
    }

    public void setTransaction_id(String transaction_id) {
        this.transaction_id = transaction_id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getPayment_method() {
        return payment_method;
    }

    public void setPayment_method(String payment_method) {
        this.payment_method = payment_method;
    }

    public String getPayment_status() {
        return payment_status;
    }

    public void setPayment_status(String payment_status) {
        this.payment_status = payment_status;
    }

    public LocalDateTime getPayment_date() {
        return payment_date;
    }

    public void setPayment_date(LocalDateTime payment_date) {
        this.payment_date = payment_date;
    }

}
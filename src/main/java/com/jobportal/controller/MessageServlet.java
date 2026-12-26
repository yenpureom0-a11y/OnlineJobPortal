package com.jobportal.controller;

import com.jobportal.dao.MessageDAO;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/messages")
public class MessageServlet extends CrudServlet {
    public MessageServlet() {
        super(new MessageDAO(), "messages", "message_id", "sender_id:i", "receiver_id:i", "message_text:v", "is_read:v");
    }
}

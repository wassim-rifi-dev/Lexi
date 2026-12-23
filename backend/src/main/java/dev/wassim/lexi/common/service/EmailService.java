package dev.wassim.lexi.common.service;

public interface EmailService {

    void sendEmail(String to, String subject, String body);
}

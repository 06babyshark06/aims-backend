package com.group.four.aimsbackend.service;

import com.group.four.aimsbackend.entity.Order;
import com.group.four.aimsbackend.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Async
    public void sendWelcomeEmail(User user) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("Welcome to AIMS!");
            message.setText("Hello " + user.getFullName() + ",\n\n" +
                    "Welcome to AIMS - An Internet Media Store!\n\n" +
                    "Your account has been successfully created.\n" +
                    "Username: " + user.getUsername() + "\n\n" +
                    "Thank you for joining us!\n\n" +
                    "Best regards,\nAIMS Team");

            mailSender.send(message);
            log.info("Welcome email sent to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send welcome email to: {}", user.getEmail(), e);
        }
    }

    @Async
    public void sendAccountBlockedEmail(User user) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("Account Blocked - AIMS");
            message.setText("Hello " + user.getFullName() + ",\n\n" +
                    "Your account has been blocked by administrator.\n" +
                    "Please contact support for more information.\n\n" +
                    "Best regards,\nAIMS Team");

            mailSender.send(message);
            log.info("Account blocked email sent to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send account blocked email to: {}", user.getEmail(), e);
        }
    }

    @Async
    public void sendAccountUnblockedEmail(User user) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("Account Unblocked - AIMS");
            message.setText("Hello " + user.getFullName() + ",\n\n" +
                    "Your account has been unblocked.\n" +
                    "You can now login to your account.\n\n" +
                    "Best regards,\nAIMS Team");

            mailSender.send(message);
            log.info("Account unblocked email sent to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send account unblocked email to: {}", user.getEmail(), e);
        }
    }

    @Async
    public void sendPasswordResetEmail(User user) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("Password Reset - AIMS");
            message.setText("Hello " + user.getFullName() + ",\n\n" +
                    "Your password has been reset by administrator.\n" +
                    "Please check with administrator for your new password.\n\n" +
                    "Best regards,\nAIMS Team");

            mailSender.send(message);
            log.info("Password reset email sent to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send password reset email to: {}", user.getEmail(), e);
        }
    }

    @Async
    public void sendOrderConfirmationEmail(Order order) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(order.getCustomerEmail());
            message.setSubject("Order Confirmation - " + order.getOrderNumber());
            message.setText("Hello " + order.getCustomerName() + ",\n\n" +
                    "Thank you for your order!\n\n" +
                    "Order Number: " + order.getOrderNumber() + "\n" +
                    "Total Amount: " + order.getTotalAmount() + " VND\n" +
                    "Status: " + order.getStatus() + "\n\n" +
                    "Your order is being processed.\n\n" +
                    "Best regards,\nAIMS Team");

            mailSender.send(message);
            log.info("Order confirmation email sent to: {}", order.getCustomerEmail());
        } catch (Exception e) {
            log.error("Failed to send order confirmation email to: {}", order.getCustomerEmail(), e);
        }
    }

    @Async
    public void sendOrderCancellationEmail(Order order) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(order.getCustomerEmail());
            message.setSubject("Order Cancelled - " + order.getOrderNumber());
            message.setText("Hello " + order.getCustomerName() + ",\n\n" +
                    "Your order has been cancelled.\n\n" +
                    "Order Number: " + order.getOrderNumber() + "\n" +
                    "Refund Amount: " + order.getTotalAmount() + " VND\n\n" +
                    "The refund will be processed shortly.\n\n" +
                    "Best regards,\nAIMS Team");

            mailSender.send(message);
            log.info("Order cancellation email sent to: {}", order.getCustomerEmail());
        } catch (Exception e) {
            log.error("Failed to send order cancellation email to: {}", order.getCustomerEmail(), e);
        }
    }

    @Async
    public void sendOrderApprovedEmail(Order order) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(order.getCustomerEmail());
            message.setSubject("Order Approved - " + order.getOrderNumber());
            message.setText("Hello " + order.getCustomerName() + ",\n\n" +
                    "Great news! Your order has been approved.\n\n" +
                    "Order Number: " + order.getOrderNumber() + "\n" +
                    "Total Amount: " + order.getTotalAmount() + " VND\n\n" +
                    "Your order will be shipped soon.\n\n" +
                    "Best regards,\nAIMS Team");

            mailSender.send(message);
            log.info("Order approved email sent to: {}", order.getCustomerEmail());
        } catch (Exception e) {
            log.error("Failed to send order approved email to: {}", order.getCustomerEmail(), e);
        }
    }

    @Async
    public void sendOrderRejectedEmail(Order order) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(order.getCustomerEmail());
            message.setSubject("Order Rejected - " + order.getOrderNumber());
            message.setText("Hello " + order.getCustomerName() + ",\n\n" +
                    "We're sorry, but your order has been rejected.\n\n" +
                    "Order Number: " + order.getOrderNumber() + "\n" +
                    "Reason: " + (order.getRejectionReason() != null ? order.getRejectionReason() : "Not specified") + "\n\n" +
                    "Refund Amount: " + order.getTotalAmount() + " VND\n\n" +
                    "The refund will be processed shortly.\n\n" +
                    "Best regards,\nAIMS Team");

            mailSender.send(message);
            log.info("Order rejected email sent to: {}", order.getCustomerEmail());
        } catch (Exception e) {
            log.error("Failed to send order rejected email to: {}", order.getCustomerEmail(), e);
        }
    }
}

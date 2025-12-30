package com.dsa.payment.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "student_payments")
public class StudentPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String paymentId;
    private String gatewayPaymentId; // p_gateway_id
    private String telegramUsername;
    private String validationStatus; // e.g., VALID, INVALID
    private boolean addedToTelegram;
    private Instant telegramAttemptedAt;

    // Getters and setters (explicit to avoid Lombok dependency at compile time)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getGatewayPaymentId() {
        return gatewayPaymentId;
    }

    public void setGatewayPaymentId(String gatewayPaymentId) {
        this.gatewayPaymentId = gatewayPaymentId;
    }

    public String getTelegramUsername() {
        return telegramUsername;
    }

    public void setTelegramUsername(String telegramUsername) {
        this.telegramUsername = telegramUsername;
    }

    public String getValidationStatus() {
        return validationStatus;
    }

    public void setValidationStatus(String validationStatus) {
        this.validationStatus = validationStatus;
    }

    public boolean isAddedToTelegram() {
        return addedToTelegram;
    }

    public void setAddedToTelegram(boolean addedToTelegram) {
        this.addedToTelegram = addedToTelegram;
    }

    public Instant getTelegramAttemptedAt() {
        return telegramAttemptedAt;
    }

    public void setTelegramAttemptedAt(Instant telegramAttemptedAt) {
        this.telegramAttemptedAt = telegramAttemptedAt;
    }
}

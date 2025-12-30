package com.dsa.payment.service.dto;

public class PaymentResponse {
    private Long id;
    private String validationStatus;
    private String deepLink;

    public PaymentResponse() {}

    public PaymentResponse(Long id, String validationStatus, String deepLink) {
        this.id = id;
        this.validationStatus = validationStatus;
        this.deepLink = deepLink;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getValidationStatus() {
        return validationStatus;
    }

    public void setValidationStatus(String validationStatus) {
        this.validationStatus = validationStatus;
    }

    public String getDeepLink() {
        return deepLink;
    }

    public void setDeepLink(String deepLink) {
        this.deepLink = deepLink;
    }
}


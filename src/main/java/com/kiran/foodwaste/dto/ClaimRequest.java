package com.kiran.foodwaste.dto;

import jakarta.validation.constraints.NotNull;

public class ClaimRequest {

    @NotNull(message = "Recipient id is required")
    private Long recipientId;

    public Long getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(Long recipientId) {
        this.recipientId = recipientId;
    }
}

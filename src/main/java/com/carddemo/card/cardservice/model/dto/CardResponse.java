package com.carddemo.card.cardservice.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO for card data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardResponse {
    
    private String cardNumber;
    private String maskedCardNumber;
    private Long accountId;
    private Long customerId;
    private String embossedName;
    private LocalDate expirationDate;
    private String activeStatus;
    private String cardType;
    private LocalDate issueDate;
    private Boolean isActive;
    private Boolean isBlocked;
    private Boolean isExpired;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

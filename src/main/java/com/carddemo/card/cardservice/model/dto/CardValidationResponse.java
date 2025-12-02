package com.carddemo.card.cardservice.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for card validation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardValidationResponse {
    
    private String cardNumber;
    private Boolean isValid;
    private String message;
}

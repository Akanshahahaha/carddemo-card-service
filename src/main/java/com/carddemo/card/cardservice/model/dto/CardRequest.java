package com.carddemo.card.cardservice.model.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Request DTO for creating or issuing a new card.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardRequest {
    
    @NotBlank(message = "Card number is required")
    @Pattern(regexp = "^[0-9]{16}$", message = "Card number must be exactly 16 digits")
    private String cardNumber;
    
    @NotNull(message = "Account ID is required")
    @Min(value = 1, message = "Account ID must be positive")
    private Long accountId;
    
    @NotNull(message = "Customer ID is required")
    @Min(value = 1, message = "Customer ID must be positive")
    private Long customerId;
    
    @NotBlank(message = "CVV code is required")
    @Pattern(regexp = "^[0-9]{3}$", message = "CVV code must be exactly 3 digits")
    private String cvvCode;
    
    @NotBlank(message = "Embossed name is required")
    @Size(max = 50, message = "Embossed name must not exceed 50 characters")
    private String embossedName;
    
    @NotNull(message = "Expiration date is required")
    @Future(message = "Expiration date must be in the future")
    private LocalDate expirationDate;
    
    @NotBlank(message = "Active status is required")
    @Pattern(regexp = "^[YNBE]$", message = "Active status must be Y, N, B, or E")
    private String activeStatus;
    
    @NotBlank(message = "Card type is required")
    @Size(max = 20, message = "Card type must not exceed 20 characters")
    private String cardType;
    
    private LocalDate issueDate;
}

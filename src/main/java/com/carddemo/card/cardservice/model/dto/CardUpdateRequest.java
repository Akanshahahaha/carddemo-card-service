package com.carddemo.card.cardservice.model.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Request DTO for updating card information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardUpdateRequest {
    
    @Size(max = 50, message = "Embossed name must not exceed 50 characters")
    private String embossedName;
    
    @Future(message = "Expiration date must be in the future")
    private LocalDate expirationDate;
    
    @Pattern(regexp = "^[YNBE]$", message = "Active status must be Y, N, B, or E")
    private String activeStatus;
}

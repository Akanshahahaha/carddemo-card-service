package com.carddemo.card.cardservice.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating card status.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardStatusUpdateRequest {
    
    @NotBlank(message = "Active status is required")
    @Pattern(regexp = "^[YNBE]$", message = "Active status must be Y (Active), N (Inactive), B (Blocked), or E (Expired)")
    private String activeStatus;
    
    private String reason;
}

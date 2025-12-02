package com.carddemo.card.cardservice.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Card entity representing card data.
 * Migrated from mainframe CARDDAT VSAM file (CVACT02Y copybook).
 * 
 * Maps all CARDDAT fields from COBOL to PostgreSQL:
 * - CARD-NUM -> card_number
 * - CARD-ACCT-ID -> account_id
 * - CARD-CVV-CD -> cvv_code
 * - CARD-EMBOSSED-NAME -> embossed_name
 * - CARD-EXPIRATION-DATE -> expiration_date
 * - CARD-ACTIVE-STATUS -> active_status
 * 
 * Also includes CARDXREF relationship data:
 * - customer_id (from XREF-CUST-ID)
 */
@Entity
@Table(name = "cards", indexes = {
    @Index(name = "idx_cards_account", columnList = "account_id"),
    @Index(name = "idx_cards_customer", columnList = "customer_id"),
    @Index(name = "idx_cards_status", columnList = "active_status"),
    @Index(name = "idx_cards_expiration", columnList = "expiration_date")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Card {
    
    @Id
    @Column(name = "card_number", length = 16, nullable = false)
    private String cardNumber;
    
    @Column(name = "account_id", nullable = false)
    private Long accountId;
    
    @Column(name = "customer_id", nullable = false)
    private Long customerId;
    
    @Column(name = "cvv_code", length = 3, nullable = false)
    private String cvvCode;
    
    @Column(name = "embossed_name", length = 50, nullable = false)
    private String embossedName;
    
    @Column(name = "expiration_date", nullable = false)
    private LocalDate expirationDate;
    
    @Column(name = "active_status", length = 1, nullable = false)
    private String activeStatus;  // Y = Active, N = Inactive, B = Blocked, E = Expired
    
    @Column(name = "card_type", length = 20, nullable = false)
    private String cardType;  // CREDIT, DEBIT, etc.
    
    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Version
    @Column(name = "version", nullable = false)
    private Integer version;
    
    /**
     * Check if card is active.
     */
    public boolean isActive() {
        return "Y".equals(activeStatus);
    }
    
    /**
     * Check if card is blocked.
     */
    public boolean isBlocked() {
        return "B".equals(activeStatus);
    }
    
    /**
     * Check if card is expired by status.
     */
    public boolean isExpiredByStatus() {
        return "E".equals(activeStatus);
    }
    
    /**
     * Check if card is expired by date.
     */
    public boolean isExpiredByDate() {
        return expirationDate != null && expirationDate.isBefore(LocalDate.now());
    }
    
    /**
     * Check if card is expired (either by status or date).
     */
    public boolean isExpired() {
        return isExpiredByStatus() || isExpiredByDate();
    }
    
    /**
     * Get masked card number (show only last 4 digits).
     */
    public String getMaskedCardNumber() {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        return "************" + cardNumber.substring(cardNumber.length() - 4);
    }
}

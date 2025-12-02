package com.carddemo.card.cardservice.service;

import com.carddemo.card.cardservice.model.dto.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for card operations.
 */
public interface CardService {
    
    /**
     * Issue a new card.
     */
    CardResponse issueCard(CardRequest request);
    
    /**
     * Get card by card number.
     */
    CardResponse getCardByNumber(String cardNumber);
    
    /**
     * Get all cards.
     */
    List<CardResponse> getAllCards();
    
    /**
     * Update card information.
     */
    CardResponse updateCard(String cardNumber, CardUpdateRequest request);
    
    /**
     * Update card status.
     */
    CardResponse updateCardStatus(String cardNumber, CardStatusUpdateRequest request);
    
    /**
     * Delete card.
     */
    void deleteCard(String cardNumber);
    
    /**
     * Get cards by account ID.
     */
    List<CardResponse> getCardsByAccountId(Long accountId);
    
    /**
     * Get cards by customer ID.
     */
    List<CardResponse> getCardsByCustomerId(Long customerId);
    
    /**
     * Get cards by active status.
     */
    List<CardResponse> getCardsByStatus(String activeStatus);
    
    /**
     * Get active cards.
     */
    List<CardResponse> getActiveCards();
    
    /**
     * Get blocked cards.
     */
    List<CardResponse> getBlockedCards();
    
    /**
     * Get expired cards.
     */
    List<CardResponse> getExpiredCards();
    
    /**
     * Get cards expiring soon (within specified days).
     */
    List<CardResponse> getCardsExpiringSoon(int days);
    
    /**
     * Get cards by card type.
     */
    List<CardResponse> getCardsByType(String cardType);
    
    /**
     * Get cards issued between dates.
     */
    List<CardResponse> getCardsIssuedBetween(LocalDate startDate, LocalDate endDate);
    
    /**
     * Validate card number using Luhn algorithm.
     */
    CardValidationResponse validateCardNumber(String cardNumber);
    
    /**
     * Activate card.
     */
    CardResponse activateCard(String cardNumber);
    
    /**
     * Block card.
     */
    CardResponse blockCard(String cardNumber, String reason);
    
    /**
     * Mark card as expired.
     */
    CardResponse expireCard(String cardNumber);
}

package com.carddemo.card.cardservice.util;

import com.carddemo.card.cardservice.model.dto.CardRequest;
import com.carddemo.card.cardservice.model.dto.CardResponse;
import com.carddemo.card.cardservice.model.dto.CardUpdateRequest;
import com.carddemo.card.cardservice.model.entity.Card;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Mapper for converting between Card entity and DTOs.
 */
@Component
public class CardMapper {
    
    /**
     * Convert CardRequest to Card entity.
     */
    public Card toEntity(CardRequest request) {
        return Card.builder()
                .cardNumber(request.getCardNumber())
                .accountId(request.getAccountId())
                .customerId(request.getCustomerId())
                .cvvCode(request.getCvvCode())
                .embossedName(request.getEmbossedName().toUpperCase())
                .expirationDate(request.getExpirationDate())
                .activeStatus(request.getActiveStatus())
                .cardType(request.getCardType())
                .issueDate(request.getIssueDate() != null ? request.getIssueDate() : LocalDate.now())
                .build();
    }
    
    /**
     * Convert Card entity to CardResponse.
     */
    public CardResponse toResponse(Card card) {
        return CardResponse.builder()
                .cardNumber(card.getCardNumber())
                .maskedCardNumber(card.getMaskedCardNumber())
                .accountId(card.getAccountId())
                .customerId(card.getCustomerId())
                .embossedName(card.getEmbossedName())
                .expirationDate(card.getExpirationDate())
                .activeStatus(card.getActiveStatus())
                .cardType(card.getCardType())
                .issueDate(card.getIssueDate())
                .isActive(card.isActive())
                .isBlocked(card.isBlocked())
                .isExpired(card.isExpired())
                .createdAt(card.getCreatedAt())
                .updatedAt(card.getUpdatedAt())
                .build();
    }
    
    /**
     * Update existing Card entity with data from CardUpdateRequest.
     */
    public void updateEntity(CardUpdateRequest request, Card card) {
        if (request.getEmbossedName() != null) {
            card.setEmbossedName(request.getEmbossedName().toUpperCase());
        }
        if (request.getExpirationDate() != null) {
            card.setExpirationDate(request.getExpirationDate());
        }
        if (request.getActiveStatus() != null) {
            card.setActiveStatus(request.getActiveStatus());
        }
    }
}

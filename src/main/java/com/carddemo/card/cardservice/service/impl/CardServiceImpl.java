package com.carddemo.card.cardservice.service.impl;

import com.carddemo.card.cardservice.exception.DuplicateResourceException;
import com.carddemo.card.cardservice.exception.InvalidDataException;
import com.carddemo.card.cardservice.exception.ResourceNotFoundException;
import com.carddemo.card.cardservice.model.dto.*;
import com.carddemo.card.cardservice.model.entity.Card;
import com.carddemo.card.cardservice.repository.CardRepository;
import com.carddemo.card.cardservice.service.CardService;
import com.carddemo.card.cardservice.util.CardMapper;
import com.carddemo.card.cardservice.util.LuhnValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of CardService interface.
 * Handles card management operations including issuance, activation, and status management.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CardServiceImpl implements CardService {
    
    private final CardRepository cardRepository;
    private final CardMapper cardMapper;
    private final LuhnValidator luhnValidator;
    
    @Override
    public CardResponse issueCard(CardRequest request) {
        log.info("Issuing card with number: {}", maskCardNumber(request.getCardNumber()));
        
        if (cardRepository.existsById(request.getCardNumber())) {
            throw new DuplicateResourceException("Card with number " + maskCardNumber(request.getCardNumber()) + " already exists");
        }
        
        validateCardRequest(request);
        
        Card card = cardMapper.toEntity(request);
        Card savedCard = cardRepository.save(card);
        
        log.info("Card issued successfully: {}", maskCardNumber(savedCard.getCardNumber()));
        return cardMapper.toResponse(savedCard);
    }
    
    @Override
    @Transactional(readOnly = true)
    public CardResponse getCardByNumber(String cardNumber) {
        log.info("Fetching card with number: {}", maskCardNumber(cardNumber));
        Card card = cardRepository.findById(cardNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with number: " + maskCardNumber(cardNumber)));
        return cardMapper.toResponse(card);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CardResponse> getAllCards() {
        log.info("Fetching all cards");
        return cardRepository.findAll().stream()
                .map(cardMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public CardResponse updateCard(String cardNumber, CardUpdateRequest request) {
        log.info("Updating card with number: {}", maskCardNumber(cardNumber));
        
        Card card = cardRepository.findById(cardNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with number: " + maskCardNumber(cardNumber)));
        
        validateCardUpdateRequest(request, card);
        
        cardMapper.updateEntity(request, card);
        Card updatedCard = cardRepository.save(card);
        
        log.info("Card updated successfully: {}", maskCardNumber(cardNumber));
        return cardMapper.toResponse(updatedCard);
    }
    
    @Override
    public CardResponse updateCardStatus(String cardNumber, CardStatusUpdateRequest request) {
        log.info("Updating card status for: {} to {}", maskCardNumber(cardNumber), request.getActiveStatus());
        
        Card card = cardRepository.findById(cardNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with number: " + maskCardNumber(cardNumber)));
        
        card.setActiveStatus(request.getActiveStatus());
        Card updatedCard = cardRepository.save(card);
        
        log.info("Card status updated successfully: {} - Status: {}, Reason: {}", 
                maskCardNumber(cardNumber), request.getActiveStatus(), request.getReason());
        return cardMapper.toResponse(updatedCard);
    }
    
    @Override
    public void deleteCard(String cardNumber) {
        log.info("Deleting card with number: {}", maskCardNumber(cardNumber));
        
        Card card = cardRepository.findById(cardNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with number: " + maskCardNumber(cardNumber)));
        
        cardRepository.delete(card);
        log.info("Card deleted successfully: {}", maskCardNumber(cardNumber));
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CardResponse> getCardsByAccountId(Long accountId) {
        log.info("Fetching cards for account ID: {}", accountId);
        return cardRepository.findByAccountId(accountId).stream()
                .map(cardMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CardResponse> getCardsByCustomerId(Long customerId) {
        log.info("Fetching cards for customer ID: {}", customerId);
        return cardRepository.findByCustomerId(customerId).stream()
                .map(cardMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CardResponse> getCardsByStatus(String activeStatus) {
        log.info("Fetching cards by status: {}", activeStatus);
        return cardRepository.findByActiveStatus(activeStatus).stream()
                .map(cardMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CardResponse> getActiveCards() {
        log.info("Fetching active cards");
        return cardRepository.findActiveCards().stream()
                .map(cardMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CardResponse> getBlockedCards() {
        log.info("Fetching blocked cards");
        return cardRepository.findBlockedCards().stream()
                .map(cardMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CardResponse> getExpiredCards() {
        log.info("Fetching expired cards");
        List<Card> expiredByStatus = cardRepository.findExpiredCardsByStatus();
        List<Card> expiredByDate = cardRepository.findExpiredCardsByDate(LocalDate.now());
        
        expiredByStatus.addAll(expiredByDate);
        return expiredByStatus.stream()
                .distinct()
                .map(cardMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CardResponse> getCardsExpiringSoon(int days) {
        log.info("Fetching cards expiring within {} days", days);
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(days);
        return cardRepository.findCardsExpiringSoon(startDate, endDate).stream()
                .map(cardMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CardResponse> getCardsByType(String cardType) {
        log.info("Fetching cards by type: {}", cardType);
        return cardRepository.findByCardType(cardType).stream()
                .map(cardMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CardResponse> getCardsIssuedBetween(LocalDate startDate, LocalDate endDate) {
        log.info("Fetching cards issued between {} and {}", startDate, endDate);
        return cardRepository.findCardsIssuedBetween(startDate, endDate).stream()
                .map(cardMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public CardValidationResponse validateCardNumber(String cardNumber) {
        log.info("Validating card number: {}", maskCardNumber(cardNumber));
        
        boolean isValid = luhnValidator.validateCardNumber(cardNumber);
        
        String message = isValid 
                ? "Card number is valid according to Luhn algorithm" 
                : "Card number is invalid according to Luhn algorithm";
        
        return CardValidationResponse.builder()
                .cardNumber(maskCardNumber(cardNumber))
                .isValid(isValid)
                .message(message)
                .build();
    }
    
    @Override
    public CardResponse activateCard(String cardNumber) {
        log.info("Activating card: {}", maskCardNumber(cardNumber));
        
        Card card = cardRepository.findById(cardNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with number: " + maskCardNumber(cardNumber)));
        
        if (card.isExpiredByDate()) {
            throw new InvalidDataException("Cannot activate expired card");
        }
        
        card.setActiveStatus("Y");
        Card updatedCard = cardRepository.save(card);
        
        log.info("Card activated successfully: {}", maskCardNumber(cardNumber));
        return cardMapper.toResponse(updatedCard);
    }
    
    @Override
    public CardResponse blockCard(String cardNumber, String reason) {
        log.info("Blocking card: {} - Reason: {}", maskCardNumber(cardNumber), reason);
        
        Card card = cardRepository.findById(cardNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with number: " + maskCardNumber(cardNumber)));
        
        card.setActiveStatus("B");
        Card updatedCard = cardRepository.save(card);
        
        log.info("Card blocked successfully: {}", maskCardNumber(cardNumber));
        return cardMapper.toResponse(updatedCard);
    }
    
    @Override
    public CardResponse expireCard(String cardNumber) {
        log.info("Expiring card: {}", maskCardNumber(cardNumber));
        
        Card card = cardRepository.findById(cardNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with number: " + maskCardNumber(cardNumber)));
        
        card.setActiveStatus("E");
        Card updatedCard = cardRepository.save(card);
        
        log.info("Card expired successfully: {}", maskCardNumber(cardNumber));
        return cardMapper.toResponse(updatedCard);
    }
    
    private void validateCardRequest(CardRequest request) {
        if (!luhnValidator.validateCardNumber(request.getCardNumber())) {
            throw new InvalidDataException("Invalid card number: does not pass Luhn algorithm validation");
        }
        
        if (request.getExpirationDate().isBefore(LocalDate.now())) {
            throw new InvalidDataException("Expiration date must be in the future");
        }
        
        if (request.getCvvCode() == null || !request.getCvvCode().matches("^[0-9]{3}$")) {
            throw new InvalidDataException("CVV code must be exactly 3 digits");
        }
    }
    
    private void validateCardUpdateRequest(CardUpdateRequest request, Card card) {
        if (request.getExpirationDate() != null && request.getExpirationDate().isBefore(card.getIssueDate())) {
            throw new InvalidDataException("Expiration date must be after issue date");
        }
    }
    
    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        return "************" + cardNumber.substring(cardNumber.length() - 4);
    }
}

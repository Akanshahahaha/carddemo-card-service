package com.carddemo.card.cardservice.controller;

import com.carddemo.card.cardservice.model.dto.*;
import com.carddemo.card.cardservice.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller for card operations.
 * Provides endpoints for card management including issuance, activation, and status management.
 */
@RestController
@RequestMapping("/cards")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Card Management", description = "APIs for card management including issuance, activation, and status management")
public class CardController {
    
    private final CardService cardService;
    
    @PostMapping
    @Operation(summary = "Issue a new card", description = "Issues a new card with the provided information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Card issued successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "409", description = "Card already exists")
    })
    public ResponseEntity<CardResponse> issueCard(@Valid @RequestBody CardRequest request) {
        log.info("REST request to issue card");
        CardResponse response = cardService.issueCard(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @GetMapping("/{cardNumber}")
    @Operation(summary = "Get card by number", description = "Retrieves card information by card number")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Card found"),
        @ApiResponse(responseCode = "404", description = "Card not found")
    })
    public ResponseEntity<CardResponse> getCardByNumber(
            @Parameter(description = "Card number (16 digits)", required = true)
            @PathVariable String cardNumber) {
        log.info("REST request to get card");
        CardResponse response = cardService.getCardByNumber(cardNumber);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "Get all cards", description = "Retrieves all cards in the system")
    @ApiResponse(responseCode = "200", description = "Cards retrieved successfully")
    public ResponseEntity<List<CardResponse>> getAllCards() {
        log.info("REST request to get all cards");
        List<CardResponse> cards = cardService.getAllCards();
        return ResponseEntity.ok(cards);
    }
    
    @PutMapping("/{cardNumber}")
    @Operation(summary = "Update card", description = "Updates card information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Card updated successfully"),
        @ApiResponse(responseCode = "404", description = "Card not found"),
        @ApiResponse(responseCode = "400", description = "Invalid data")
    })
    public ResponseEntity<CardResponse> updateCard(
            @Parameter(description = "Card number (16 digits)", required = true)
            @PathVariable String cardNumber,
            @Valid @RequestBody CardUpdateRequest request) {
        log.info("REST request to update card");
        CardResponse response = cardService.updateCard(cardNumber, request);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{cardNumber}/status")
    @Operation(summary = "Update card status", description = "Updates card status (Y=Active, N=Inactive, B=Blocked, E=Expired)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Card status updated successfully"),
        @ApiResponse(responseCode = "404", description = "Card not found"),
        @ApiResponse(responseCode = "400", description = "Invalid status")
    })
    public ResponseEntity<CardResponse> updateCardStatus(
            @Parameter(description = "Card number (16 digits)", required = true)
            @PathVariable String cardNumber,
            @Valid @RequestBody CardStatusUpdateRequest request) {
        log.info("REST request to update card status");
        CardResponse response = cardService.updateCardStatus(cardNumber, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{cardNumber}")
    @Operation(summary = "Delete card", description = "Deletes a card")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Card deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Card not found")
    })
    public ResponseEntity<Void> deleteCard(
            @Parameter(description = "Card number (16 digits)", required = true)
            @PathVariable String cardNumber) {
        log.info("REST request to delete card");
        cardService.deleteCard(cardNumber);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/account/{accountId}")
    @Operation(summary = "Get cards by account ID", description = "Retrieves all cards linked to a specific account")
    @ApiResponse(responseCode = "200", description = "Cards retrieved successfully")
    public ResponseEntity<List<CardResponse>> getCardsByAccountId(
            @Parameter(description = "Account ID", required = true)
            @PathVariable Long accountId) {
        log.info("REST request to get cards for account: {}", accountId);
        List<CardResponse> cards = cardService.getCardsByAccountId(accountId);
        return ResponseEntity.ok(cards);
    }
    
    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get cards by customer ID", description = "Retrieves all cards for a specific customer")
    @ApiResponse(responseCode = "200", description = "Cards retrieved successfully")
    public ResponseEntity<List<CardResponse>> getCardsByCustomerId(
            @Parameter(description = "Customer ID", required = true)
            @PathVariable Long customerId) {
        log.info("REST request to get cards for customer: {}", customerId);
        List<CardResponse> cards = cardService.getCardsByCustomerId(customerId);
        return ResponseEntity.ok(cards);
    }
    
    @GetMapping("/status/{status}")
    @Operation(summary = "Get cards by status", description = "Retrieves cards by active status (Y, N, B, or E)")
    @ApiResponse(responseCode = "200", description = "Cards retrieved successfully")
    public ResponseEntity<List<CardResponse>> getCardsByStatus(
            @Parameter(description = "Active status (Y, N, B, or E)", required = true)
            @PathVariable String status) {
        log.info("REST request to get cards by status: {}", status);
        List<CardResponse> cards = cardService.getCardsByStatus(status);
        return ResponseEntity.ok(cards);
    }
    
    @GetMapping("/active")
    @Operation(summary = "Get active cards", description = "Retrieves all active cards")
    @ApiResponse(responseCode = "200", description = "Active cards retrieved successfully")
    public ResponseEntity<List<CardResponse>> getActiveCards() {
        log.info("REST request to get active cards");
        List<CardResponse> cards = cardService.getActiveCards();
        return ResponseEntity.ok(cards);
    }
    
    @GetMapping("/blocked")
    @Operation(summary = "Get blocked cards", description = "Retrieves all blocked cards")
    @ApiResponse(responseCode = "200", description = "Blocked cards retrieved successfully")
    public ResponseEntity<List<CardResponse>> getBlockedCards() {
        log.info("REST request to get blocked cards");
        List<CardResponse> cards = cardService.getBlockedCards();
        return ResponseEntity.ok(cards);
    }
    
    @GetMapping("/expired")
    @Operation(summary = "Get expired cards", description = "Retrieves all expired cards")
    @ApiResponse(responseCode = "200", description = "Expired cards retrieved successfully")
    public ResponseEntity<List<CardResponse>> getExpiredCards() {
        log.info("REST request to get expired cards");
        List<CardResponse> cards = cardService.getExpiredCards();
        return ResponseEntity.ok(cards);
    }
    
    @GetMapping("/expiring-soon")
    @Operation(summary = "Get cards expiring soon", description = "Retrieves cards expiring within specified days")
    @ApiResponse(responseCode = "200", description = "Cards retrieved successfully")
    public ResponseEntity<List<CardResponse>> getCardsExpiringSoon(
            @Parameter(description = "Number of days", required = true)
            @RequestParam(defaultValue = "30") int days) {
        log.info("REST request to get cards expiring within {} days", days);
        List<CardResponse> cards = cardService.getCardsExpiringSoon(days);
        return ResponseEntity.ok(cards);
    }
    
    @GetMapping("/type/{cardType}")
    @Operation(summary = "Get cards by type", description = "Retrieves cards by card type (CREDIT, DEBIT, etc.)")
    @ApiResponse(responseCode = "200", description = "Cards retrieved successfully")
    public ResponseEntity<List<CardResponse>> getCardsByType(
            @Parameter(description = "Card type", required = true)
            @PathVariable String cardType) {
        log.info("REST request to get cards by type: {}", cardType);
        List<CardResponse> cards = cardService.getCardsByType(cardType);
        return ResponseEntity.ok(cards);
    }
    
    @GetMapping("/issued-between")
    @Operation(summary = "Get cards issued between dates", description = "Retrieves cards issued between start and end dates")
    @ApiResponse(responseCode = "200", description = "Cards retrieved successfully")
    public ResponseEntity<List<CardResponse>> getCardsIssuedBetween(
            @Parameter(description = "Start date (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("REST request to get cards issued between {} and {}", startDate, endDate);
        List<CardResponse> cards = cardService.getCardsIssuedBetween(startDate, endDate);
        return ResponseEntity.ok(cards);
    }
    
    @PostMapping("/{cardNumber}/validate")
    @Operation(summary = "Validate card number", description = "Validates card number using Luhn algorithm")
    @ApiResponse(responseCode = "200", description = "Validation result returned")
    public ResponseEntity<CardValidationResponse> validateCardNumber(
            @Parameter(description = "Card number to validate", required = true)
            @PathVariable String cardNumber) {
        log.info("REST request to validate card number");
        CardValidationResponse response = cardService.validateCardNumber(cardNumber);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{cardNumber}/activate")
    @Operation(summary = "Activate card", description = "Activates a card")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Card activated successfully"),
        @ApiResponse(responseCode = "404", description = "Card not found"),
        @ApiResponse(responseCode = "400", description = "Cannot activate expired card")
    })
    public ResponseEntity<CardResponse> activateCard(
            @Parameter(description = "Card number (16 digits)", required = true)
            @PathVariable String cardNumber) {
        log.info("REST request to activate card");
        CardResponse response = cardService.activateCard(cardNumber);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{cardNumber}/block")
    @Operation(summary = "Block card", description = "Blocks a card")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Card blocked successfully"),
        @ApiResponse(responseCode = "404", description = "Card not found")
    })
    public ResponseEntity<CardResponse> blockCard(
            @Parameter(description = "Card number (16 digits)", required = true)
            @PathVariable String cardNumber,
            @Parameter(description = "Reason for blocking")
            @RequestParam(required = false) String reason) {
        log.info("REST request to block card");
        CardResponse response = cardService.blockCard(cardNumber, reason);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{cardNumber}/expire")
    @Operation(summary = "Expire card", description = "Marks a card as expired")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Card expired successfully"),
        @ApiResponse(responseCode = "404", description = "Card not found")
    })
    public ResponseEntity<CardResponse> expireCard(
            @Parameter(description = "Card number (16 digits)", required = true)
            @PathVariable String cardNumber) {
        log.info("REST request to expire card");
        CardResponse response = cardService.expireCard(cardNumber);
        return ResponseEntity.ok(response);
    }
}

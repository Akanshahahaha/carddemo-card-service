package com.carddemo.card.cardservice.util;

import org.springframework.stereotype.Component;

/**
 * Utility class for validating card numbers using the Luhn algorithm.
 * 
 * The Luhn algorithm (also known as the modulus 10 or mod 10 algorithm) is a simple
 * checksum formula used to validate a variety of identification numbers, such as
 * credit card numbers.
 */
@Component
public class LuhnValidator {
    
    /**
     * Validate a card number using the Luhn algorithm.
     * 
     * @param cardNumber the card number to validate (must be numeric)
     * @return true if the card number is valid according to Luhn algorithm, false otherwise
     */
    public boolean validateCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.isEmpty()) {
            return false;
        }
        
        cardNumber = cardNumber.replaceAll("[\\s-]", "");
        
        if (!cardNumber.matches("^[0-9]+$")) {
            return false;
        }
        
        if (cardNumber.length() < 13 || cardNumber.length() > 19) {
            return false;
        }
        
        int sum = 0;
        boolean alternate = false;
        
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(cardNumber.charAt(i));
            
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit = (digit % 10) + 1;
                }
            }
            
            sum += digit;
            alternate = !alternate;
        }
        
        return (sum % 10 == 0);
    }
    
    /**
     * Generate a valid card number with a given prefix using the Luhn algorithm.
     * 
     * @param prefix the prefix for the card number (e.g., "4000" for Visa test cards)
     * @param totalLength the total length of the card number (typically 16)
     * @return a valid card number with the given prefix
     */
    public String generateValidCardNumber(String prefix, int totalLength) {
        if (prefix == null || prefix.isEmpty()) {
            throw new IllegalArgumentException("Prefix cannot be null or empty");
        }
        
        if (totalLength < 13 || totalLength > 19) {
            throw new IllegalArgumentException("Total length must be between 13 and 19");
        }
        
        if (prefix.length() >= totalLength) {
            throw new IllegalArgumentException("Prefix length must be less than total length");
        }
        
        StringBuilder cardNumber = new StringBuilder(prefix);
        int remainingDigits = totalLength - prefix.length() - 1; // -1 for check digit
        
        for (int i = 0; i < remainingDigits; i++) {
            cardNumber.append((int) (Math.random() * 10));
        }
        
        int checkDigit = calculateCheckDigit(cardNumber.toString());
        cardNumber.append(checkDigit);
        
        return cardNumber.toString();
    }
    
    /**
     * Calculate the check digit for a partial card number.
     * 
     * @param partialCardNumber the partial card number (without check digit)
     * @return the check digit
     */
    private int calculateCheckDigit(String partialCardNumber) {
        int sum = 0;
        boolean alternate = true; // Start with true because we're adding a digit at the end
        
        for (int i = partialCardNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(partialCardNumber.charAt(i));
            
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit = (digit % 10) + 1;
                }
            }
            
            sum += digit;
            alternate = !alternate;
        }
        
        return (10 - (sum % 10)) % 10;
    }
}

package com.bfhl.service;

import com.bfhl.dto.BfhlRequestDTO;
import com.bfhl.dto.BfhlResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of {@link BfhlService}.
 *
 * Processes a list of string tokens and separates them into:
 *  - odd numbers
 *  - even numbers
 *  - alphabets (uppercased)
 *  - special characters
 *
 * Also computes:
 *  - numeric sum (as string)
 *  - concat_string: alphabets joined → reversed → alternating-caps
 */
@Slf4j
@Service
public class BfhlServiceImpl implements BfhlService {

    // ---------------------------------------------------------------
    // User identity values injected from application.properties
    // ---------------------------------------------------------------
    @Value("${app.user.firstname}")
    private String firstName;

    @Value("${app.user.lastname}")
    private String lastName;

    @Value("${app.user.dob}")
    private String dob;   // expected format: ddmmyyyy

    @Value("${app.user.email}")
    private String email;

    @Value("${app.user.roll_number}")
    private String rollNumber;

    // ---------------------------------------------------------------
    // Public API
    // ---------------------------------------------------------------

    @Override
    public BfhlResponseDTO processData(BfhlRequestDTO request) {
        log.debug("Processing input: {}", request.getData());

        List<String> data = request.getData();

        // Buckets for categorised tokens
        List<String> oddNumbers        = new ArrayList<>();
        List<String> evenNumbers       = new ArrayList<>();
        List<String> alphabets         = new ArrayList<>();
        List<String> specialCharacters = new ArrayList<>();
        long numericSum = 0;

        for (String token : data) {
            if (token == null || token.isEmpty()) {
                continue;
            }

            if (isNumeric(token)) {
                // ----- numeric token -----
                long value = Long.parseLong(token);
                numericSum += value;

                if (value % 2 == 0) {
                    evenNumbers.add(token);
                } else {
                    oddNumbers.add(token);
                }

            } else if (isAlphabetic(token)) {
                // ----- alphabetic token -----
                alphabets.add(token.toUpperCase());

            } else {
                // ----- special character token -----
                // A token that is neither purely numeric nor purely alphabetic
                // is treated as a special character (e.g. "$", "@!", "3a$")
                specialCharacters.add(token);
            }
        }

        // Build concat_string from the collected alphabets
        String concatString = buildConcatString(alphabets);

        // Build user_id
        String userId = String.format("%s_%s_%s", firstName, lastName, dob);

        BfhlResponseDTO response = BfhlResponseDTO.builder()
                .isSuccess(true)
                .userId(userId)
                .email(email)
                .rollNumber(rollNumber)
                .oddNumbers(oddNumbers)
                .evenNumbers(evenNumbers)
                .alphabets(alphabets)
                .specialCharacters(specialCharacters)
                .sum(String.valueOf(numericSum))
                .concatString(concatString)
                .build();

        log.debug("Produced response: {}", response);
        return response;
    }

    // ---------------------------------------------------------------
    // Private helpers
    // ---------------------------------------------------------------

    /**
     * Returns true if the entire token represents an integer (optionally
     * prefixed with a '-' sign for negative numbers).
     */
    private boolean isNumeric(String token) {
        if (token.isEmpty()) return false;
        int start = 0;
        if (token.charAt(0) == '-') {
            if (token.length() == 1) return false;
            start = 1;
        }
        for (int i = start; i < token.length(); i++) {
            if (!Character.isDigit(token.charAt(i))) return false;
        }
        return true;
    }

    /**
     * Returns true if every character in the token is a letter (A-Z / a-z).
     */
    private boolean isAlphabetic(String token) {
        if (token.isEmpty()) return false;
        for (char c : token.toCharArray()) {
            if (!Character.isLetter(c)) return false;
        }
        return true;
    }

    /**
     * Constructs the concat_string field:
     *  1. Join all alphabetic tokens (already uppercased) into one string.
     *  2. Reverse that string.
     *  3. Apply alternating-caps: even indices (0-based) → uppercase,
     *                              odd  indices           → lowercase.
     *
     * Example:
     *   alphabets   = ["A", "ABCD", "DOE"]
     *   joined      = "AABCDDOE"
     *   reversed    = "EODDCBAA"
     *   alt-caps    = "EoDdCbAa"
     */
    private String buildConcatString(List<String> alphabets) {
        if (alphabets.isEmpty()) {
            return "";
        }

        // Step 1 – join
        StringBuilder joined = new StringBuilder();
        for (String alpha : alphabets) {
            joined.append(alpha);
        }

        // Step 2 – reverse
        String reversed = joined.reverse().toString();

        // Step 3 – alternating caps
        StringBuilder result = new StringBuilder(reversed.length());
        for (int i = 0; i < reversed.length(); i++) {
            char c = reversed.charAt(i);
            result.append(i % 2 == 0 ? Character.toUpperCase(c) : Character.toLowerCase(c));
        }

        return result.toString();
    }
}

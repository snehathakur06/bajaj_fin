package com.bfhl.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO representing the response payload for the POST /bfhl endpoint.
 *
 * Example response:
 * {
 *   "is_success": true,
 *   "user_id": "tamanna_singla_24062026",
 *   "email": "tamanna.singla@example.com",
 *   "roll_number": "21BEC1234",
 *   "odd_numbers": ["1", "335"],
 *   "even_numbers": ["334", "4"],
 *   "alphabets": ["A", "R"],
 *   "special_characters": ["$"],
 *   "sum": "340",
 *   "concat_string": "ArA"
 * }
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BfhlResponseDTO {

    /** Indicates whether the request was processed successfully. */
    @JsonProperty("is_success")
    private boolean isSuccess;

    /** Unique user identifier in the format firstname_lastname_ddmmyyyy. */
    @JsonProperty("user_id")
    private String userId;

    /** Email address of the user. */
    @JsonProperty("email")
    private String email;

    /** Roll number of the user. */
    @JsonProperty("roll_number")
    private String rollNumber;

    /** List of odd numbers found in the input (returned as strings). */
    @JsonProperty("odd_numbers")
    private List<String> oddNumbers;

    /** List of even numbers found in the input (returned as strings). */
    @JsonProperty("even_numbers")
    private List<String> evenNumbers;

    /** List of alphabetical characters found in the input (uppercased). */
    @JsonProperty("alphabets")
    private List<String> alphabets;

    /** List of special (non-alphanumeric) characters found in the input. */
    @JsonProperty("special_characters")
    private List<String> specialCharacters;

    /**
     * Sum of all numeric values parsed from the input, returned as a string.
     * Multi-digit tokens like "334" count as the number 334.
     */
    @JsonProperty("sum")
    private String sum;

    /**
     * Result of concatenating all alphabetical characters, reversing the
     * combined string, then applying alternating-caps transformation.
     * Example: ["A","ABCD","DOE"] → "AABCDDOE" → reversed "EODDCBAA" → "EoDdCbAa"
     */
    @JsonProperty("concat_string")
    private String concatString;
}

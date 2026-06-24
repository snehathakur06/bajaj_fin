package com.bfhl.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO representing the incoming POST /bfhl request body.
 * Expects a JSON object with a "data" field containing a list of strings.
 *
 * Example:
 * {
 *   "data": ["a", "1", "334", "4", "R", "$"]
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BfhlRequestDTO {

    /**
     * The input array of strings to be processed.
     * Each element can be an alphabet, a number, or a special character.
     */
    @NotNull(message = "data field must not be null")
    @JsonProperty("data")
    private List<String> data;
}

package com.bfhl.service;

import com.bfhl.dto.BfhlRequestDTO;
import com.bfhl.dto.BfhlResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit / integration tests for {@link BfhlServiceImpl}.
 *
 * Uses @SpringBootTest so that @Value properties are injected from
 * application.properties (avoids manual field injection).
 */
@SpringBootTest
class BfhlServiceTest {

    @Autowired
    private BfhlService bfhlService;

    // ------------------------------------------------------------------
    // 1. Mixed input
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Mixed input: alphabets, odd numbers, even numbers and special characters")
    void testMixedInput() {
        BfhlRequestDTO request = new BfhlRequestDTO(
                List.of("a", "1", "334", "4", "R", "$"));

        BfhlResponseDTO response = bfhlService.processData(request);

        assertThat(response.isSuccess()).isTrue();

        // Numbers
        assertThat(response.getOddNumbers()).containsExactly("1");
        assertThat(response.getEvenNumbers()).containsExactlyInAnyOrder("334", "4");

        // Alphabets are uppercased
        assertThat(response.getAlphabets()).containsExactlyInAnyOrder("A", "R");

        // Special characters
        assertThat(response.getSpecialCharacters()).containsExactly("$");

        // Sum = 1 + 334 + 4 = 339
        assertThat(response.getSum()).isEqualTo("339");

        // concat_string derivation:
        //   alphabets joined  = "AR"
        //   reversed          = "RA"
        //   alternating-caps  = "Ra"
        assertThat(response.getConcatString()).isEqualTo("Ra");
    }

    // ------------------------------------------------------------------
    // 2. Only alphabets
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Only alphabets: no numbers or special characters")
    void testOnlyAlphabets() {
        BfhlRequestDTO request = new BfhlRequestDTO(
                List.of("A", "ABCD", "DOE"));

        BfhlResponseDTO response = bfhlService.processData(request);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getOddNumbers()).isEmpty();
        assertThat(response.getEvenNumbers()).isEmpty();
        assertThat(response.getSpecialCharacters()).isEmpty();
        assertThat(response.getAlphabets()).containsExactly("A", "ABCD", "DOE");
        assertThat(response.getSum()).isEqualTo("0");

        // alphabets joined = "AABCDDOE"  → reversed = "EODDCBAA" → "EoDdCbAa"
        assertThat(response.getConcatString()).isEqualTo("EoDdCbAa");
    }

    // ------------------------------------------------------------------
    // 3. Only numbers
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Only numbers: mix of odd and even values")
    void testOnlyNumbers() {
        BfhlRequestDTO request = new BfhlRequestDTO(
                List.of("2", "3", "10", "7"));

        BfhlResponseDTO response = bfhlService.processData(request);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getAlphabets()).isEmpty();
        assertThat(response.getSpecialCharacters()).isEmpty();
        assertThat(response.getEvenNumbers()).containsExactlyInAnyOrder("2", "10");
        assertThat(response.getOddNumbers()).containsExactlyInAnyOrder("3", "7");
        assertThat(response.getSum()).isEqualTo("22");   // 2+3+10+7
        assertThat(response.getConcatString()).isEmpty();
    }

    // ------------------------------------------------------------------
    // 4. Only special characters
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Only special characters: no numbers or alphabets")
    void testOnlySpecialCharacters() {
        BfhlRequestDTO request = new BfhlRequestDTO(
                List.of("$", "@", "#", "!"));

        BfhlResponseDTO response = bfhlService.processData(request);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getOddNumbers()).isEmpty();
        assertThat(response.getEvenNumbers()).isEmpty();
        assertThat(response.getAlphabets()).isEmpty();
        assertThat(response.getSpecialCharacters()).containsExactly("$", "@", "#", "!");
        assertThat(response.getSum()).isEqualTo("0");
        assertThat(response.getConcatString()).isEmpty();
    }

    // ------------------------------------------------------------------
    // 5. Empty array
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Empty array: all lists empty, sum is 0, concat_string is empty")
    void testEmptyArray() {
        BfhlRequestDTO request = new BfhlRequestDTO(Collections.emptyList());

        BfhlResponseDTO response = bfhlService.processData(request);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getOddNumbers()).isEmpty();
        assertThat(response.getEvenNumbers()).isEmpty();
        assertThat(response.getAlphabets()).isEmpty();
        assertThat(response.getSpecialCharacters()).isEmpty();
        assertThat(response.getSum()).isEqualTo("0");
        assertThat(response.getConcatString()).isEmpty();
    }

    // ------------------------------------------------------------------
    // 6. Multi-digit numbers
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Multi-digit numbers are classified and summed correctly")
    void testMultiDigitNumbers() {
        BfhlRequestDTO request = new BfhlRequestDTO(
                List.of("100", "201", "500"));

        BfhlResponseDTO response = bfhlService.processData(request);

        assertThat(response.getEvenNumbers()).containsExactlyInAnyOrder("100", "500");
        assertThat(response.getOddNumbers()).containsExactly("201");
        assertThat(response.getSum()).isEqualTo("801");
    }

    // ------------------------------------------------------------------
    // 7. User identity fields are populated
    // ------------------------------------------------------------------

    @Test
    @DisplayName("User identity fields are non-blank in every response")
    void testUserIdentityFields() {
        BfhlRequestDTO request = new BfhlRequestDTO(List.of("1"));

        BfhlResponseDTO response = bfhlService.processData(request);

        assertThat(response.getUserId()).isNotBlank();
        assertThat(response.getEmail()).isNotBlank();
        assertThat(response.getRollNumber()).isNotBlank();
    }
}

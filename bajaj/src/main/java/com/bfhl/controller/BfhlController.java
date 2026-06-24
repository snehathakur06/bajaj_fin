package com.bfhl.controller;

import com.bfhl.dto.BfhlRequestDTO;
import com.bfhl.dto.BfhlResponseDTO;
import com.bfhl.service.BfhlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing the BFHL challenge endpoint.
 *
 * Route : POST /bfhl
 * Status: Always 200 OK for valid (parseable) requests.
 */
@Slf4j
@RestController
@RequestMapping("/bfhl")
@RequiredArgsConstructor
public class BfhlController {

    private final BfhlService bfhlService;

    /**
     * Accepts a JSON body with a "data" array, processes it, and returns
     * the categorised result.
     *
     * @param request validated request DTO
     * @return 200 OK with the populated {@link BfhlResponseDTO}
     */
    @PostMapping
    public ResponseEntity<BfhlResponseDTO> processData(
            @Valid @RequestBody BfhlRequestDTO request) {

        log.info("POST /bfhl called with {} item(s)", request.getData().size());
        BfhlResponseDTO response = bfhlService.processData(request);
        return ResponseEntity.ok(response);
    }
}

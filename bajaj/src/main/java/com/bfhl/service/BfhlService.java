package com.bfhl.service;

import com.bfhl.dto.BfhlRequestDTO;
import com.bfhl.dto.BfhlResponseDTO;

/**
 * Service interface defining the contract for the BFHL processing logic.
 */
public interface BfhlService {

    /**
     * Processes the incoming request data and produces a structured response.
     *
     * @param request the request DTO containing the input data array
     * @return a fully populated {@link BfhlResponseDTO}
     */
    BfhlResponseDTO processData(BfhlRequestDTO request);
}

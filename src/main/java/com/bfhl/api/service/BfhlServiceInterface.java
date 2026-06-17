package com.bfhl.api.service;

import com.bfhl.api.dto.BfhlRequest;
import com.bfhl.api.dto.BfhlResponse;

import java.util.List;

/**
 * Service interface defining the contract for BFHL data processing operations.
 */
public interface BfhlServiceInterface {

    /**
     * Process the incoming request and categorize data elements.
     *
     * @param request   the incoming request containing raw data
     * @param requestId the X-Request-Id header value
     * @return a fully populated BfhlResponse
     */
    BfhlResponse processData(BfhlRequest request, String requestId);

    /**
     * Determine if a string represents a pure number (integer or decimal, including negatives).
     */
    boolean isNumber(String value);

    /**
     * Determine if a string is purely alphabetic.
     */
    boolean isAlphabetic(String value);

    /**
     * Determine if a string is alphanumeric (contains both letters and digits).
     */
    boolean isAlphanumeric(String value);

    /**
     * Determine if a string is a special character element.
     */
    boolean isSpecialCharacter(String value);

    /**
     * Sanitize and normalize the raw list (remove nulls, empty strings, whitespace-only strings).
     */
    List<String> sanitizeInput(List<Object> rawData);
}

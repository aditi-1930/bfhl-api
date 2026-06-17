package com.bfhl.api.controller;

import com.bfhl.api.dto.BfhlRequest;
import com.bfhl.api.dto.BfhlResponse;
import com.bfhl.api.service.BfhlServiceInterface;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/bfhl")
@RequiredArgsConstructor
public class BfhlController {

    private final BfhlServiceInterface bfhlService;

    /**
     * POST /bfhl - Process mixed data array and return categorized results.
     */
    @PostMapping
    public ResponseEntity<BfhlResponse> processData(
            @RequestHeader(value = "X-Request-Id", defaultValue = "DEFAULT") String requestId,
            @Valid @RequestBody BfhlRequest request) {

        log.info("Received POST /bfhl with X-Request-Id: {}", requestId);
        BfhlResponse response = bfhlService.processData(request, requestId);

        return ResponseEntity.ok()
                .header("X-Request-Id", requestId)
                .body(response);
    }

    /**
     * GET /health - Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        log.debug("Health check called");
        return ResponseEntity.ok("OK");
    }
}

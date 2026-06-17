package com.bfhl.api.controller;

import com.bfhl.api.dto.BfhlRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BfhlControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /bfhl/health returns 200 OK")
    void healthEndpoint_returns200() throws Exception {
        mockMvc.perform(get("/bfhl/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));
    }

    @Test
    @DisplayName("POST /bfhl with valid data returns 200 and correct structure")
    void postBfhl_validData_returns200() throws Exception {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("A", "1", "22", "$", "B", "7"));

        mockMvc.perform(post("/bfhl")
                        .header("X-Request-Id", "REQ-1001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Request-Id", "REQ-1001"))
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.request_id").value("REQ-1001"))
                .andExpect(jsonPath("$.sum").value("30"))
                .andExpect(jsonPath("$.largest_number").value("22"))
                .andExpect(jsonPath("$.smallest_number").value("1"))
                .andExpect(jsonPath("$.alphabet_count").value(2))
                .andExpect(jsonPath("$.number_count").value(3))
                .andExpect(jsonPath("$.special_character_count").value(1))
                .andExpect(jsonPath("$.contains_duplicates").value(false))
                .andExpect(jsonPath("$.processing_time_ms").isNumber());
    }

    @Test
    @DisplayName("POST /bfhl with missing data field returns 400")
    void postBfhl_missingData_returns400() throws Exception {
        mockMvc.perform(post("/bfhl")
                        .header("X-Request-Id", "REQ-BAD")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    @Test
    @DisplayName("POST /bfhl with malformed JSON returns 400")
    void postBfhl_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/bfhl")
                        .header("X-Request-Id", "REQ-BAD")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    @Test
    @DisplayName("POST /bfhl handles duplicates correctly")
    void postBfhl_withDuplicates() throws Exception {
        BfhlRequest req = new BfhlRequest();
        req.setData(Arrays.asList("10", "10", "A", "A", "", null, "&", "5"));

        mockMvc.perform(post("/bfhl")
                        .header("X-Request-Id", "REQ-1003")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contains_duplicates").value(true))
                .andExpect(jsonPath("$.unique_element_count").value(4))
                .andExpect(jsonPath("$.summary.total_elements_received").value(8))
                .andExpect(jsonPath("$.summary.invalid_elements_ignored").value(2));
    }

    @Test
    @DisplayName("POST /bfhl with alphanumeric strings splits correctly")
    void postBfhl_alphanumericSplitting() throws Exception {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("A1B2", "100", "#", "Test123", "Z", "55"));

        mockMvc.perform(post("/bfhl")
                        .header("X-Request-Id", "REQ-1002")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.special_character_count").value(1));
    }

    @Test
    @DisplayName("POST /bfhl echoes X-Request-Id in response header")
    void postBfhl_echoesRequestId() throws Exception {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("1"));

        mockMvc.perform(post("/bfhl")
                        .header("X-Request-Id", "MY-CUSTOM-ID")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Request-Id", "MY-CUSTOM-ID"))
                .andExpect(jsonPath("$.request_id").value("MY-CUSTOM-ID"));
    }

    @Test
    @DisplayName("POST /bfhl handles a token mixing letters, digits, and special characters without losing data")
    void postBfhl_mixedAlphaNumericSpecialToken() throws Exception {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("A1$B2"));

        mockMvc.perform(post("/bfhl")
                        .header("X-Request-Id", "REQ-MIXED")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alphabet_count").value(2))
                .andExpect(jsonPath("$.number_count").value(2))
                .andExpect(jsonPath("$.special_character_count").value(1));
    }
}

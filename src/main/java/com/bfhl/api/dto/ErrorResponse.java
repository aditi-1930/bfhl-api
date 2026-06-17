package com.bfhl.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ErrorResponse {

    // Renamed from isSuccess to success for the same reason as in BfhlResponse:
    // avoids Jackson registering both "success" and "is_success" as separate
    // JSON keys for an is-prefixed boolean getter.
    @JsonProperty("is_success")
    private boolean success;

    @JsonProperty("error")
    private String error;

    @JsonProperty("details")
    private List<String> details;
}

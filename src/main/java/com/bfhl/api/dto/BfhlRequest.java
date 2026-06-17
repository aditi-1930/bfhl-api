package com.bfhl.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class BfhlRequest {

    @NotNull(message = "data field is required")
    private List<Object> data;
}

package com.ngo.nbfcms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CaseResponseRequest {

    @NotBlank(message = "Message is required")
    private String message;

    private boolean internal = false;
}

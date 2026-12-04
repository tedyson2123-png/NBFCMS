package com.ngo.nbfcms.dto;

import com.ngo.nbfcms.enums.CaseType;
import com.ngo.nbfcms.enums.PriorityLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CaseSubmissionRequest {

    // Beneficiary info (for public submission)
    private String beneficiaryFullName;
    private String beneficiaryPhone;
    private String beneficiaryEmail;
    private String beneficiaryNationalId;

    // Case details
    @NotNull(message = "Case type is required")
    private CaseType caseType;

    private PriorityLevel priorityLevel = PriorityLevel.MEDIUM;

    @NotBlank(message = "Subject is required")
    @Size(max = 200, message = "Subject must not exceed 200 characters")
    private String subject;

    @NotBlank(message = "Description is required")
    private String description;

    private Long programId;
    private Long serviceId;

    private boolean anonymous = false;
}

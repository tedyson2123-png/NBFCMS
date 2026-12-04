package com.ngo.nbfcms.dto;

import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.enums.CaseType;
import com.ngo.nbfcms.enums.PriorityLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Used by staff (case managers / admins) when creating or updating a case
 * on behalf of a beneficiary through the internal portal.
 */
@Data
public class FeedbackCaseRequest {

    @NotNull(message = "Beneficiary ID is required")
    private Long beneficiaryId;

    @NotNull(message = "Case type is required")
    private CaseType caseType;

    private PriorityLevel priorityLevel = PriorityLevel.MEDIUM;

    private CaseStatus status = CaseStatus.SUBMITTED;

    @NotBlank(message = "Subject is required")
    @Size(max = 200, message = "Subject must not exceed 200 characters")
    private String subject;

    @NotBlank(message = "Description is required")
    private String description;

    private Long programId;
    private Long serviceId;
    private boolean anonymous = false;
}

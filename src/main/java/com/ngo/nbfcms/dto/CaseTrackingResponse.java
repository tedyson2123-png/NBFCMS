package com.ngo.nbfcms.dto;

import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.enums.CaseType;
import com.ngo.nbfcms.enums.PriorityLevel;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class CaseTrackingResponse {

    private String caseNumber;
    private String trackingId;
    private CaseType caseType;
    private CaseStatus status;
    private PriorityLevel priorityLevel;
    private String subject;
    private String description;
    private LocalDateTime submittedAt;
    private LocalDateTime resolvedAt;
    private String programName;
    private String serviceName;
    private List<ResponseEntry> responses;

    @Data
    @Builder
    public static class ResponseEntry {
        private String responderName;
        private String message;
        private LocalDateTime respondedAt;
    }
}

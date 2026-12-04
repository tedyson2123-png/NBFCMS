package com.ngo.nbfcms.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class ReportSummaryResponse {

    private long totalCases;
    private long resolvedCases;
    private long pendingCases;
    private long rejectedCases;

    private Map<String, Long> casesByType;
    private Map<String, Long> casesByStatus;
    private Map<String, Long> casesByPriority;
    private Map<String, Long> casesByProgram;

    private double averageResolutionDays;
}

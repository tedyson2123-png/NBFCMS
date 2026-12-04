package com.ngo.nbfcms.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * A pageable list of case rows used by the Reports page export.
 */
@Data
@Builder
public class ReportResponse {

    private int page;
    private int pageSize;
    private long totalItems;
    private int totalPages;
    private List<Row> rows;

    @Data
    @Builder
    public static class Row {
        private String caseNumber;
        private String beneficiaryName;
        private String caseType;
        private String status;
        private String priorityLevel;
        private String programName;
        private LocalDateTime submittedAt;
        private LocalDateTime resolvedAt;
    }
}

package com.ngo.nbfcms.service;

import com.ngo.nbfcms.dto.ReportSummaryResponse;
import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.repository.FeedbackCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final FeedbackCaseRepository feedbackCaseRepository;

    @Transactional(readOnly = true)
    public ReportSummaryResponse getSummary() {
        long total    = feedbackCaseRepository.count();
        long resolved = feedbackCaseRepository.countByStatus(CaseStatus.RESOLVED);
        long closed   = feedbackCaseRepository.countByStatus(CaseStatus.CLOSED);
        long rejected = feedbackCaseRepository.countByStatus(CaseStatus.REJECTED);
        long pending  = Math.max(0, total - resolved - closed - rejected);

        return ReportSummaryResponse.builder()
                .totalCases(total)
                .resolvedCases(resolved + closed)
                .pendingCases(pending)
                .rejectedCases(rejected)
                .casesByType(toMap(feedbackCaseRepository.countGroupedByCaseType()))
                .casesByStatus(toMap(feedbackCaseRepository.countGroupedByStatus()))
                .casesByPriority(toMap(feedbackCaseRepository.countGroupedByPriority()))
                .casesByProgram(toMap(feedbackCaseRepository.countGroupedByProgram()))
                .build();
    }

    private Map<String, Long> toMap(List<Object[]> rows) {
        Map<String, Long> map = new LinkedHashMap<>();
        for (Object[] row : rows) {
            map.put(row[0].toString(), (Long) row[1]);
        }
        return map;
    }
}

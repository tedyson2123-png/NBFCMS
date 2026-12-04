package com.ngo.nbfcms.service;

import com.ngo.nbfcms.dto.FeedbackCaseDTO;
import com.ngo.nbfcms.dto.ReportResponse;
import com.ngo.nbfcms.dto.ReportSummaryResponse;
import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.repository.FeedbackCaseRepository;
import com.ngo.nbfcms.repository.ResolutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final FeedbackCaseRepository feedbackCaseRepository;
    private final ResolutionRepository resolutionRepository;

    @Transactional(readOnly = true)
    public ReportSummaryResponse getSummary() {
        long total    = feedbackCaseRepository.count();
        long resolved = feedbackCaseRepository.countByStatus(CaseStatus.RESOLVED);
        long closed   = feedbackCaseRepository.countByStatus(CaseStatus.CLOSED);
        long rejected = feedbackCaseRepository.countByStatus(CaseStatus.REJECTED);
        long pending  = total - resolved - closed - rejected;

        double avgDays = feedbackCaseRepository.averageResolutionDays();

        return ReportSummaryResponse.builder()
                .totalCases(total)
                .resolvedCases(resolved + closed)
                .pendingCases(Math.max(pending, 0))
                .rejectedCases(rejected)
                .averageResolutionDays(Double.isNaN(avgDays) ? 0.0 : Math.round(avgDays * 10.0) / 10.0)
                .casesByType(toMap(feedbackCaseRepository.countGroupedByCaseType()))
                .casesByStatus(toMap(feedbackCaseRepository.countGroupedByStatus()))
                .casesByPriority(toMap(feedbackCaseRepository.countGroupedByPriority()))
                .casesByProgram(toMap(feedbackCaseRepository.countGroupedByProgram()))
                .build();
    }

    @Transactional(readOnly = true)
    public List<FeedbackCaseDTO> getOverdueCases(int thresholdDays) {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(thresholdDays);
        return feedbackCaseRepository
                .findOverdueCases(cutoff, List.of(CaseStatus.SUBMITTED, CaseStatus.ASSIGNED, CaseStatus.IN_PROGRESS))
                .stream()
                .map(FeedbackCaseDTO::from)
                .collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public ReportResponse getCasesPage(int page, int size) {

        var pageResult = feedbackCaseRepository.findAll(
                PageRequest.of(
                        page,
                        size,
                        Sort.by(Sort.Direction.DESC, "submittedAt")
                )
        );

        List<ReportResponse.Row> rows = pageResult.getContent()
                .stream()
                .map(c -> ReportResponse.Row.builder()
                        .caseNumber(c.getCaseNumber())
                        .beneficiaryName("")
                        .caseType(c.getCaseType().name())
                        .status(c.getStatus().name())
                        .priorityLevel(c.getPriorityLevel().name())
                        .programName("")
                        .submittedAt(c.getSubmittedAt())
                        .resolvedAt(c.getResolvedAt())
                        .build())
                .collect(Collectors.toList());

        return ReportResponse.builder()
                .page(pageResult.getNumber())
                .pageSize(pageResult.getSize())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .rows(rows)
                .build();
    }

    private Map<String, Long> toMap(List<Object[]> rows) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (Object[] row : rows) {
            result.put(row[0].toString(), (Long) row[1]);
        }
        return result;
    }
}

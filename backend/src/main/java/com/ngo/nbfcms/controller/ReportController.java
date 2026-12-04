package com.ngo.nbfcms.controller;

import com.ngo.nbfcms.dto.FeedbackCaseDTO;
import com.ngo.nbfcms.dto.ReportResponse;
import com.ngo.nbfcms.dto.ReportSummaryResponse;
import com.ngo.nbfcms.entity.FeedbackCase;
import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.service.FeedbackCaseService;
import com.ngo.nbfcms.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final FeedbackCaseService feedbackCaseService;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN','PROGRAM_MANAGER','CASE_MANAGER')")
    public ResponseEntity<ReportSummaryResponse> getSummary() {
        return ResponseEntity.ok(reportService.getSummary());
    }

    /** Returns all cases with SUBMITTED or ASSIGNED status older than the given days threshold (default 7). */
    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('ADMIN','PROGRAM_MANAGER','CASE_MANAGER')")
    public ResponseEntity<List<FeedbackCaseDTO>> getOverdueCases(
            @RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(reportService.getOverdueCases(days));
    }

    /** Paginated case list for export, sorted by submission date descending. */
    @GetMapping("/cases")
    @PreAuthorize("hasAnyRole('ADMIN','PROGRAM_MANAGER','CASE_MANAGER')")
    public ResponseEntity<ReportResponse> getCasesPage(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(reportService.getCasesPage(page, size));
    }
}

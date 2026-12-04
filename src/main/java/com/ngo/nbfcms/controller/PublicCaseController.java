package com.ngo.nbfcms.controller;

import com.ngo.nbfcms.dto.CaseSubmissionRequest;
import com.ngo.nbfcms.dto.CaseTrackingResponse;
import com.ngo.nbfcms.entity.FeedbackCase;
import com.ngo.nbfcms.service.CaseSubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/public/cases")
@RequiredArgsConstructor
public class PublicCaseController {

    private final CaseSubmissionService caseSubmissionService;

    /** Submit a new case — no authentication required. */
    @PostMapping
    public ResponseEntity<Map<String, String>> submit(
            @Valid @RequestBody CaseSubmissionRequest request) {

        FeedbackCase saved = caseSubmissionService.submitCase(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "caseNumber", saved.getCaseNumber(),
                "trackingId", saved.getBeneficiary().getTrackingId(),
                "message",    "Case submitted. Use your tracking ID to follow up."
        ));
    }

    /** Track by beneficiary tracking ID — no authentication required. */
    @GetMapping("/track/{trackingId}")
    public ResponseEntity<CaseTrackingResponse> trackByTrackingId(
            @PathVariable String trackingId) {
        return ResponseEntity.ok(caseSubmissionService.trackByTrackingId(trackingId));
    }

    /** Track by exact case number — no authentication required. */
    @GetMapping("/track/case/{caseNumber}")
    public ResponseEntity<CaseTrackingResponse> trackByCaseNumber(
            @PathVariable String caseNumber) {
        return ResponseEntity.ok(caseSubmissionService.trackByCaseNumber(caseNumber));
    }
}

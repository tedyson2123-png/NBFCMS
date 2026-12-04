package com.ngo.nbfcms.controller;

import com.ngo.nbfcms.dto.FeedbackCaseResponse;
import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.enums.CaseType;
import com.ngo.nbfcms.service.FeedbackCaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cases")
@RequiredArgsConstructor
public class FeedbackCaseController {

    private final FeedbackCaseService feedbackCaseService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER','PROGRAM_MANAGER')")
    public ResponseEntity<List<FeedbackCaseResponse>> getAllCases() {
        return ResponseEntity.ok(feedbackCaseService.getAllCases());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER','PROGRAM_MANAGER')")
    public ResponseEntity<FeedbackCaseResponse> getCaseById(@PathVariable Long id) {
        return ResponseEntity.ok(feedbackCaseService.getCaseById(id));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER','PROGRAM_MANAGER')")
    public ResponseEntity<List<FeedbackCaseResponse>> getByStatus(
            @PathVariable CaseStatus status) {
        return ResponseEntity.ok(feedbackCaseService.getCasesByStatus(status));
    }

    @GetMapping("/type/{type}")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','PROGRAM_MANAGER')")
    public ResponseEntity<List<FeedbackCaseResponse>> getByType(@PathVariable CaseType type) {
        return ResponseEntity.ok(feedbackCaseService.getCasesByType(type));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER')")
    public ResponseEntity<FeedbackCaseResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        CaseStatus newStatus = CaseStatus.valueOf(body.get("status").toUpperCase());
        return ResponseEntity.ok(feedbackCaseService.updateStatus(id, newStatus));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCase(@PathVariable Long id) {
        feedbackCaseService.deleteCase(id);
        return ResponseEntity.noContent().build();
    }
}

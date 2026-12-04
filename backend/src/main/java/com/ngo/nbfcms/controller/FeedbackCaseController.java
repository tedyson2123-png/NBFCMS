package com.ngo.nbfcms.controller;

import com.ngo.nbfcms.dto.FeedbackCaseDTO;
import com.ngo.nbfcms.entity.Resolution;
import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.enums.CaseType;
import com.ngo.nbfcms.service.FeedbackCaseService;
import com.ngo.nbfcms.service.ResolutionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
    private final ResolutionService   resolutionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER','PROGRAM_MANAGER')")
    public ResponseEntity<List<FeedbackCaseDTO>> getAllCases() {
        return ResponseEntity.ok(feedbackCaseService.getAllCasesAsDTO());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER','PROGRAM_MANAGER')")
    public ResponseEntity<FeedbackCaseDTO> getCaseById(@PathVariable Long id) {
        return ResponseEntity.ok(feedbackCaseService.getCaseByIdAsDTO(id));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER','PROGRAM_MANAGER')")
    public ResponseEntity<List<FeedbackCaseDTO>> getCasesByStatus(@PathVariable CaseStatus status) {
        return ResponseEntity.ok(feedbackCaseService.getCasesByStatusAsDTO(status));
    }

    @GetMapping("/type/{type}")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','PROGRAM_MANAGER')")
    public ResponseEntity<List<FeedbackCaseDTO>> getCasesByType(@PathVariable CaseType type) {
        return ResponseEntity.ok(feedbackCaseService.getCasesByTypeAsDTO(type));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER')")
    public ResponseEntity<FeedbackCaseDTO> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        CaseStatus newStatus = CaseStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(FeedbackCaseDTO.from(feedbackCaseService.updateCaseStatus(id, newStatus)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCase(@PathVariable Long id) {
        feedbackCaseService.deleteCase(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Resolution sub-resource ----

    @PostMapping("/{id}/resolution")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER')")
    public ResponseEntity<Resolution> resolveCase(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        String summary              = (String) body.get("summary");
        String actionTaken          = (String) body.getOrDefault("actionTaken", null);
        Object satisfiedRaw         = body.get("beneficiarySatisfied");
        Boolean satisfied           = satisfiedRaw == null ? null : Boolean.parseBoolean(satisfiedRaw.toString());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(resolutionService.resolveCase(id, summary, actionTaken, satisfied));
    }

    @GetMapping("/{id}/resolution")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER','PROGRAM_MANAGER')")
    public ResponseEntity<Resolution> getResolution(@PathVariable Long id) {
        return ResponseEntity.ok(resolutionService.getResolutionByCaseId(id));
    }
}

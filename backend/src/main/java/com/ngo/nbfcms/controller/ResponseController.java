package com.ngo.nbfcms.controller;

import com.ngo.nbfcms.dto.CaseResponseRequest;
import com.ngo.nbfcms.entity.CaseResponse;
import com.ngo.nbfcms.service.CaseResponseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cases/{caseId}/responses")
@RequiredArgsConstructor
public class ResponseController {

    private final CaseResponseService caseResponseService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER')")
    public ResponseEntity<CaseResponse> addResponse(
            @PathVariable Long caseId,
            @Valid @RequestBody CaseResponseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(caseResponseService.addResponse(caseId, request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER','PROGRAM_MANAGER')")
    public ResponseEntity<List<CaseResponse>> getResponses(
            @PathVariable Long caseId,
            @RequestParam(defaultValue = "false") boolean includeInternal) {
        return ResponseEntity.ok(caseResponseService.getResponsesForCase(caseId, includeInternal));
    }
}

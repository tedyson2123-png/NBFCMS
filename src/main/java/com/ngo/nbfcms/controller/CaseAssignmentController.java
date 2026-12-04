package com.ngo.nbfcms.controller;

import com.ngo.nbfcms.entity.CaseAssignment;
import com.ngo.nbfcms.service.CaseAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/case-assignments")
@RequiredArgsConstructor
public class CaseAssignmentController {

    private final CaseAssignmentService caseAssignmentService;

    @PostMapping("/{caseId}")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER')")
    public ResponseEntity<CaseAssignment> assign(
            @PathVariable Long caseId,
            @RequestBody Map<String, Object> body) {
        Long officerId = Long.valueOf(body.get("officerId").toString());
        String notes   = (String) body.getOrDefault("notes", null);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(caseAssignmentService.assign(caseId, officerId, notes));
    }

    @GetMapping("/{caseId}")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER')")
    public ResponseEntity<List<CaseAssignment>> getByCase(@PathVariable Long caseId) {
        return ResponseEntity.ok(caseAssignmentService.getByCase(caseId));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('FIELD_OFFICER','CASE_MANAGER')")
    public ResponseEntity<List<CaseAssignment>> getMine() {
        return ResponseEntity.ok(caseAssignmentService.getMine());
    }
}

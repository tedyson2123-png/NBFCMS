package com.ngo.nbfcms.controller;

import com.ngo.nbfcms.entity.CaseAssignment;
import com.ngo.nbfcms.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping("/cases/{caseId}/assign")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER')")
    public ResponseEntity<CaseAssignment> assignCase(
            @PathVariable Long caseId,
            @RequestBody Map<String, Object> body) {

        Long officerId = Long.valueOf(body.get("officerId").toString());
        String notes   = (String) body.getOrDefault("notes", null);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assignmentService.assignCase(caseId, officerId, notes));
    }

    @GetMapping("/cases/{caseId}")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER')")
    public ResponseEntity<List<CaseAssignment>> getAssignmentsForCase(@PathVariable Long caseId) {
        return ResponseEntity.ok(assignmentService.getAssignmentsForCase(caseId));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('FIELD_OFFICER','CASE_MANAGER')")
    public ResponseEntity<List<CaseAssignment>> getMyAssignments() {
        return ResponseEntity.ok(assignmentService.getMyAssignments());
    }
}

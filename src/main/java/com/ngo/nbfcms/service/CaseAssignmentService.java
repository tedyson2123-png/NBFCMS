package com.ngo.nbfcms.service;

import com.ngo.nbfcms.entity.CaseAssignment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Thin façade over AssignmentService used by CaseAssignmentController
 * to keep REST mapping concerns separate from core assignment logic.
 */
@Service
@RequiredArgsConstructor
public class CaseAssignmentService {

    private final AssignmentService assignmentService;

    public CaseAssignment assign(Long caseId, Long officerId, String notes) {
        return assignmentService.assignCase(caseId, officerId, notes);
    }

    public List<CaseAssignment> getByCase(Long caseId) {
        return assignmentService.getAssignmentsForCase(caseId);
    }

    public List<CaseAssignment> getMine() {
        return assignmentService.getMyAssignments();
    }
}

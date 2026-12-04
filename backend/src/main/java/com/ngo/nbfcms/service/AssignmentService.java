package com.ngo.nbfcms.service;

import com.ngo.nbfcms.entity.CaseAssignment;
import com.ngo.nbfcms.entity.FeedbackCase;
import com.ngo.nbfcms.entity.User;
import com.ngo.nbfcms.enums.CaseStatus;
import com.ngo.nbfcms.exception.ResourceNotFoundException;
import com.ngo.nbfcms.repository.CaseAssignmentRepository;
import com.ngo.nbfcms.repository.FeedbackCaseRepository;
import com.ngo.nbfcms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final CaseAssignmentRepository assignmentRepository;
    private final FeedbackCaseRepository feedbackCaseRepository;
    private final UserRepository userRepository;
    private final AuthService authService;

    @Transactional
    public CaseAssignment assignCase(Long caseId, Long officerId, String notes) {
        FeedbackCase feedbackCase = feedbackCaseRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("FeedbackCase", "id", caseId));

        User assignedTo = userRepository.findById(officerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", officerId));

        User assignedBy = authService.getCurrentUser();

        // Deactivate previous assignments for this case
        List<CaseAssignment> existing = assignmentRepository.findByFeedbackCaseIdAndActiveTrue(caseId);
        existing.forEach(a -> a.setActive(false));
        assignmentRepository.saveAll(existing);

        // Update case status
        feedbackCase.setStatus(CaseStatus.ASSIGNED);
        feedbackCaseRepository.save(feedbackCase);

        CaseAssignment assignment = CaseAssignment.builder()
                .feedbackCase(feedbackCase)
                .assignedTo(assignedTo)
                .assignedBy(assignedBy)
                .notes(notes)
                .build();

        return assignmentRepository.save(assignment);
    }

    @Transactional(readOnly = true)
    public List<CaseAssignment> getAssignmentsForCase(Long caseId) {
        return assignmentRepository.findByFeedbackCaseId(caseId);
    }

    @Transactional(readOnly = true)
    public List<CaseAssignment> getMyAssignments() {
        User currentUser = authService.getCurrentUser();
        return assignmentRepository.findByAssignedToId(currentUser.getId());
    }
}

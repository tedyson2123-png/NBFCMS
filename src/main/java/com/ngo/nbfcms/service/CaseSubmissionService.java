package com.ngo.nbfcms.service;

import com.ngo.nbfcms.dto.CaseSubmissionRequest;
import com.ngo.nbfcms.dto.CaseTrackingResponse;
import com.ngo.nbfcms.entity.Beneficiary;
import com.ngo.nbfcms.entity.FeedbackCase;
import com.ngo.nbfcms.entity.Program;
import com.ngo.nbfcms.entity.Service;
import com.ngo.nbfcms.exception.ResourceNotFoundException;
import com.ngo.nbfcms.repository.BeneficiaryRepository;
import com.ngo.nbfcms.repository.FeedbackCaseRepository;
import com.ngo.nbfcms.repository.ProgramRepository;
import com.ngo.nbfcms.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class CaseSubmissionService {

    private final FeedbackCaseRepository feedbackCaseRepository;
    private final BeneficiaryRepository  beneficiaryRepository;
    private final ProgramRepository      programRepository;
    private final ServiceRepository      serviceRepository;

    /** Public endpoint: submit a case (no authentication required). */
    @Transactional
    public FeedbackCase submitCase(CaseSubmissionRequest req) {
        Beneficiary beneficiary = resolveOrCreate(req);

        Program program = req.getProgramId() != null
                ? programRepository.findById(req.getProgramId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Program", "id", req.getProgramId()))
                : null;

        Service service = req.getServiceId() != null
                ? serviceRepository.findById(req.getServiceId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Service", "id", req.getServiceId()))
                : null;

        FeedbackCase fc = FeedbackCase.builder()
                .caseNumber(generateCaseNumber())
                .beneficiary(beneficiary)
                .program(program)
                .service(service)
                .caseType(req.getCaseType())
                .priorityLevel(req.getPriorityLevel())
                .subject(req.getSubject())
                .description(req.getDescription())
                .anonymous(req.isAnonymous())
                .build();

        return feedbackCaseRepository.save(fc);
    }

    /** Track all cases for a beneficiary tracking ID. */
    @Transactional(readOnly = true)
    public CaseTrackingResponse trackByTrackingId(String trackingId) {
        List<FeedbackCase> cases = feedbackCaseRepository
                .findByBeneficiaryTrackingId(trackingId);
        if (cases.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No cases found for tracking ID: " + trackingId);
        }
        // Return the most recently submitted case
        FeedbackCase fc = cases.stream()
                .max((a, b) -> a.getSubmittedAt().compareTo(b.getSubmittedAt()))
                .get();
        return toTrackingResponse(fc);
    }

    /** Track a single case by its unique case number. */
    @Transactional(readOnly = true)
    public CaseTrackingResponse trackByCaseNumber(String caseNumber) {
        FeedbackCase fc = feedbackCaseRepository.findByCaseNumber(caseNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Case", "caseNumber", caseNumber));
        return toTrackingResponse(fc);
    }

    // ---- helpers ----

    private Beneficiary resolveOrCreate(CaseSubmissionRequest req) {
        if (req.isAnonymous()) {
            return beneficiaryRepository.save(
                    Beneficiary.builder()
                            .fullName("Anonymous")
                            .trackingId(generateTrackingId())
                            .build());
        }
        if (req.getBeneficiaryPhone() != null) {
            return beneficiaryRepository.findByPhone(req.getBeneficiaryPhone())
                    .orElseGet(() -> createBeneficiary(req));
        }
        return createBeneficiary(req);
    }

    private Beneficiary createBeneficiary(CaseSubmissionRequest req) {
        return beneficiaryRepository.save(
                Beneficiary.builder()
                        .fullName(req.getBeneficiaryFullName())
                        .phone(req.getBeneficiaryPhone())
                        .email(req.getBeneficiaryEmail())
                        .nationalId(req.getBeneficiaryNationalId())
                        .trackingId(generateTrackingId())
                        .build());
    }

    private CaseTrackingResponse toTrackingResponse(FeedbackCase fc) {
        List<CaseTrackingResponse.ResponseEntry> entries = fc.getResponses()
                .stream()
                .filter(r -> !r.isInternal())
                .map(r -> CaseTrackingResponse.ResponseEntry.builder()
                        .responderName(r.getResponder().getFullName())
                        .message(r.getMessage())
                        .respondedAt(r.getRespondedAt())
                        .build())
                .collect(Collectors.toList());

        return CaseTrackingResponse.builder()
                .caseNumber(fc.getCaseNumber())
                .trackingId(fc.getBeneficiary().getTrackingId())
                .caseType(fc.getCaseType())
                .status(fc.getStatus())
                .priorityLevel(fc.getPriorityLevel())
                .subject(fc.getSubject())
                .description(fc.isAnonymous() ? "[Anonymous]" : fc.getDescription())
                .submittedAt(fc.getSubmittedAt())
                .resolvedAt(fc.getResolvedAt())
                .programName(fc.getProgram() != null ? fc.getProgram().getName() : null)
                .serviceName(fc.getService() != null ? fc.getService().getName() : null)
                .responses(entries)
                .build();
    }

    private String generateCaseNumber()  { return "CASE-" + System.currentTimeMillis(); }
    private String generateTrackingId()  { return "TRK-" + (100000 + new Random().nextInt(900000)); }
}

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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class CaseSubmissionService {

    private final FeedbackCaseRepository feedbackCaseRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final ProgramRepository programRepository;
    private final ServiceRepository serviceRepository;

    @Transactional
    public FeedbackCase submitCase(CaseSubmissionRequest request) {
        Beneficiary beneficiary = resolveOrCreateBeneficiary(request);

        Program program = null;
        if (request.getProgramId() != null) {
            program = programRepository.findById(request.getProgramId())
                    .orElseThrow(() -> new ResourceNotFoundException("Program", "id", request.getProgramId()));
        }

        Service service = null;
        if (request.getServiceId() != null) {
            service = serviceRepository.findById(request.getServiceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Service", "id", request.getServiceId()));
        }

        FeedbackCase feedbackCase = FeedbackCase.builder()
                .caseNumber(generateCaseNumber())
                .beneficiary(beneficiary)
                .program(program)
                .service(service)
                .caseType(request.getCaseType())
                .priorityLevel(request.getPriorityLevel())
                .subject(request.getSubject())
                .description(request.getDescription())
                .anonymous(request.isAnonymous())
                .build();

        return feedbackCaseRepository.save(feedbackCase);
    }

    @Transactional(readOnly = true)
    public CaseTrackingResponse trackCase(String trackingId) {
        List<FeedbackCase> cases = feedbackCaseRepository.findByBeneficiaryTrackingId(trackingId);
        if (cases.isEmpty()) {
            throw new ResourceNotFoundException("No cases found for tracking ID: " + trackingId);
        }
        // Return the most recent case
        FeedbackCase fc = cases.stream()
                .max((a, b) -> a.getSubmittedAt().compareTo(b.getSubmittedAt()))
                .get();
        return mapToTrackingResponse(fc);
    }

    @Transactional(readOnly = true)
    public CaseTrackingResponse trackByCaseNumber(String caseNumber) {
        FeedbackCase fc = feedbackCaseRepository.findByCaseNumber(caseNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Case", "caseNumber", caseNumber));
        return mapToTrackingResponse(fc);
    }

    private Beneficiary resolveOrCreateBeneficiary(CaseSubmissionRequest request) {
        if (request.isAnonymous()) {
            return beneficiaryRepository.save(
                    Beneficiary.builder()
                            .fullName("Anonymous")
                            .trackingId(generateTrackingId())
                            .build());
        }

        // Try to find existing by phone or national ID
        if (request.getBeneficiaryPhone() != null) {
            return beneficiaryRepository.findByPhone(request.getBeneficiaryPhone())
                    .orElseGet(() -> createBeneficiary(request));
        }
        return createBeneficiary(request);
    }

    private Beneficiary createBeneficiary(CaseSubmissionRequest request) {
        return beneficiaryRepository.save(
                Beneficiary.builder()
                        .fullName(request.getBeneficiaryFullName())
                        .phone(request.getBeneficiaryPhone())
                        .email(request.getBeneficiaryEmail())
                        .nationalId(request.getBeneficiaryNationalId())
                        .trackingId(generateTrackingId())
                        .build());
    }

    private String generateCaseNumber() {
        return "CASE-" + System.currentTimeMillis();
    }

    private String generateTrackingId() {
        return "TRK-" + (100000 + new Random().nextInt(900000));
    }

    private CaseTrackingResponse mapToTrackingResponse(FeedbackCase fc) {
        List<CaseTrackingResponse.ResponseEntry> entries = fc.getResponses().stream()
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
                .description(fc.isAnonymous() ? "[Anonymous submission]" : fc.getDescription())
                .submittedAt(fc.getSubmittedAt())
                .resolvedAt(fc.getResolvedAt())
                .programName(fc.getProgram() != null ? fc.getProgram().getName() : null)
                .serviceName(fc.getService() != null ? fc.getService().getName() : null)
                .responses(entries)
                .build();
    }
}

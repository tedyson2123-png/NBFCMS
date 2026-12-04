package com.ngo.nbfcms.controller;

import com.ngo.nbfcms.entity.Referral;
import com.ngo.nbfcms.service.ReferralService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReferralController {

    private final ReferralService referralService;

    @PostMapping("/cases/{caseId}/referrals")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER')")
    public ResponseEntity<Referral> createReferral(
            @PathVariable Long caseId,
            @RequestBody Map<String, Object> body) {

        String org          = (String) body.get("referredToOrganization");
        String contact      = (String) body.getOrDefault("referredToContact", null);
        String reason       = (String) body.getOrDefault("reason", null);
        boolean followUp    = Boolean.parseBoolean(body.getOrDefault("followUpRequired", "false").toString());
        String followUpNotes = (String) body.getOrDefault("followUpNotes", null);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(referralService.createReferral(caseId, org, contact, reason, followUp, followUpNotes));
    }

    @GetMapping("/cases/{caseId}/referrals")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER','PROGRAM_MANAGER')")
    public ResponseEntity<List<Referral>> getReferralsForCase(@PathVariable Long caseId) {
        return ResponseEntity.ok(referralService.getReferralsByCase(caseId));
    }

    @GetMapping("/referrals/follow-ups")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER')")
    public ResponseEntity<List<Referral>> getPendingFollowUps() {
        return ResponseEntity.ok(referralService.getPendingFollowUps());
    }

    @PatchMapping("/referrals/{referralId}/follow-up")
    @PreAuthorize("hasAnyRole('ADMIN','CASE_MANAGER','FIELD_OFFICER')")
    public ResponseEntity<Referral> updateFollowUp(
            @PathVariable Long referralId,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(referralService.updateFollowUpNotes(referralId, body.get("notes")));
    }
}

package com.re.ex.controller;

import com.re.ex.dto.CertificateClaimResponse;
import com.re.ex.dto.ProgressSummaryDTO;
import com.re.ex.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/elearning/study")
@RequiredArgsConstructor
public class StudyController {

    private final StudyService studyService;

    @GetMapping("/my-progress")
    public ResponseEntity<ProgressSummaryDTO> getMyProgress() {
        return ResponseEntity.ok(studyService.getMyProgress());
    }

    @PostMapping("/{courseId}/claim-certificate")
    public ResponseEntity<CertificateClaimResponse> claimCertificate(@PathVariable Long courseId) {
        return ResponseEntity.ok(studyService.claimCertificate(courseId));
    }
}

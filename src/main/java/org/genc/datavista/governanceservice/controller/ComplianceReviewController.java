package org.genc.datavista.governanceservice.controller;

import lombok.RequiredArgsConstructor;
import org.genc.datavista.governanceservice.dto.ComplianceReviewResponseDTO;
import org.genc.datavista.governanceservice.dto.ComplianceReviewUpdateDTO;
import org.genc.datavista.governanceservice.service.ComplianceReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for Compliance Reviews.
 */
@RestController
@RequestMapping("/api/v1/compliance_reviews")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Allow any origin for simplicity
public class ComplianceReviewController {

    private final ComplianceReviewService reviewService;

    @GetMapping
    public ResponseEntity<List<ComplianceReviewResponseDTO>> getAllReviews() {
        return ResponseEntity.ok(reviewService.getAllReviews());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplianceReviewResponseDTO> getReview(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.getReview(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ComplianceReviewResponseDTO> updateReview(
            @PathVariable Long id,
            @RequestBody ComplianceReviewUpdateDTO updateDTO) {
        return ResponseEntity.ok(reviewService.updateReview(id, updateDTO));
    }

    @PostMapping("/seed")
    public ResponseEntity<String> seedData() {
        reviewService.seedTestData();
        return ResponseEntity.ok("Seeding initiated. Note: Dates might need manual adjustment if not using special logic.");
    }


}

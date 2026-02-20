package org.genc.datavista.governanceservice.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.genc.datavista.governanceservice.dto.ComplianceReviewResponseDTO;
import org.genc.datavista.governanceservice.dto.ComplianceReviewUpdateDTO;
import org.genc.datavista.governanceservice.entity.ComplianceReview;
import org.genc.datavista.governanceservice.mapping.ComplianceReviewMapper;
import org.genc.datavista.governanceservice.repository.ComplianceReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing compliance reviews.
 */
@Service
@RequiredArgsConstructor
public class ComplianceReviewService {

    private final ComplianceReviewRepository reviewRepository;
    private final ComplianceReviewMapper mapper;

    public List<ComplianceReviewResponseDTO> getAllReviews() {
        return reviewRepository.findAll().stream()
                .peek(review -> calculateStatuses(review, false)) // Dashboard View
                .map(mapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public ComplianceReviewResponseDTO getReview(Long id) {
        ComplianceReview review = reviewRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Review not found"));
        calculateStatuses(review, true); // Detail View
        return mapper.toResponseDTO(review);
    }

    @Transactional
    public ComplianceReviewResponseDTO updateReview(Long id, ComplianceReviewUpdateDTO updateDTO) {
        ComplianceReview review = reviewRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Review not found"));

        if (updateDTO.getComplianceStatus() != null && !updateDTO.getComplianceStatus().isEmpty()) {
            review.setComplianceStatus(updateDTO.getComplianceStatus());
        }

        if (updateDTO.getEncryptionPolicyStatus() != null && !updateDTO.getEncryptionPolicyStatus().isEmpty()) {
            review.setEncryptionPolicyStatus(updateDTO.getEncryptionPolicyStatus());
        }

        if (updateDTO.getRetentionPolicyStatus() != null && !updateDTO.getRetentionPolicyStatus().isEmpty()) {
            review.setRetentionPolicyStatus(updateDTO.getRetentionPolicyStatus());
        }

        if (updateDTO.getComment() != null) {
            review.setComment(updateDTO.getComment());
        }

        review.setLastReviewed(LocalDateTime.now());

        ComplianceReview saved = reviewRepository.save(review);
        return mapper.toResponseDTO(saved);
    }

    /**
     * Daily Cron Job to check for expired retention periods and update the database.
     * Runs every day at midnight.
     */
    @org.springframework.scheduling.annotation.Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void runDailyComplianceCheck() {
        List<ComplianceReview> reviews = reviewRepository.findAll();
        for (ComplianceReview review : reviews) {
            // We want to force a check and SAVE if it's violated.
            // We use isDetailView=true logic to get the REAL technical status.
            calculateStatuses(review, true); 
            
            // If the calculation shows VIOLATED, we must save it to DB to reflect reality
            reviewRepository.save(review);
        }
    }

    private void calculateStatuses(ComplianceReview review, boolean isDetailView) {
        // 1. Calculate Technical Reality (Active/Violated)
        String technicalEncryptionStatus;
        if (Boolean.TRUE.equals(review.getEncryptionApplied())) {
            technicalEncryptionStatus = "ACTIVE";
        } else {
            technicalEncryptionStatus = "VIOLATED";
        }

        String technicalRetentionStatus = "VIOLATED"; // Default
        String rPeriod = review.getRetentionPeriod();
        if (rPeriod != null && !rPeriod.isEmpty()) {
            try {
                String lowerPeriod = rPeriod.toLowerCase();
                long totalDaysToAdd = 0;
                String[] parts = lowerPeriod.split(" ");
                for (int i = 0; i < parts.length - 1; i++) {
                    if (Character.isDigit(parts[i].charAt(0))) {
                        int val = Integer.parseInt(parts[i]);
                        String unit = parts[i+1];
                        if (unit.contains("year")) totalDaysToAdd += val * 365L;
                        else if (unit.contains("month")) totalDaysToAdd += val * 30L;
                        else if (unit.contains("day")) totalDaysToAdd += val;
                    }
                }
                if (totalDaysToAdd == 0 && lowerPeriod.contains("year")) {
                     try {
                         int val = Integer.parseInt(parts[0]);
                         if (lowerPeriod.contains("year")) totalDaysToAdd = val * 365L;
                         else if (lowerPeriod.contains("month")) totalDaysToAdd = val * 30L;
                         else if (lowerPeriod.contains("day")) totalDaysToAdd = val;
                     } catch (NumberFormatException ignored) {}
                }
                if (totalDaysToAdd > 0) {
                     LocalDateTime expirationDate = review.getCreatedAt().plusDays(totalDaysToAdd);
                     if (LocalDateTime.now().isAfter(expirationDate)) {
                         technicalRetentionStatus = "VIOLATED";
                     } else {
                         technicalRetentionStatus = "ACTIVE";
                     }
                } else {
                     technicalRetentionStatus = "ACTIVE"; 
                }
            } catch (Exception e) {
                 technicalRetentionStatus = "ACTIVE";
            }
        }

        // 2. Logic to determine what to SHOW
        if (review.getLastReviewed() != null) {
            // CASE A: Already Reviewed (Monitoring Mode)
            review.setEncryptionPolicyStatus(technicalEncryptionStatus);
            review.setRetentionPolicyStatus(technicalRetentionStatus);

            boolean encViolated = "VIOLATED".equals(technicalEncryptionStatus);
            boolean retViolated = "VIOLATED".equals(technicalRetentionStatus);

            if (encViolated || retViolated) {
                review.setComplianceStatus("Non-Compliant");
            } else {
                review.setComplianceStatus("Compliant");
            }

        } else {
            // CASE B: Never Reviewed (Initial State)
            if (isDetailView) {
                // On Review Page: Show technical facts so Officer CAN review
                review.setEncryptionPolicyStatus(technicalEncryptionStatus);
                review.setRetentionPolicyStatus(technicalRetentionStatus);
                review.setComplianceStatus("Pending");
            } else {
                // On Dashboard: Show "Under Review"
                review.setEncryptionPolicyStatus("Under Review");
                review.setRetentionPolicyStatus("Under Review");
                review.setComplianceStatus("Under Review");
            }
        }
    }

    @Transactional
    public void seedTestData() {
        if (reviewRepository.count() > 0) {
            return; // Already populated
        }
        
        List<ComplianceReview> seedData = new java.util.ArrayList<>();

        // Case 1: Active, Under Review
        seedData.add(ComplianceReview.builder()
                .datasetId(101L)
                .encryptionApplied(true)
                .retentionPeriod("1 Year")
                .complianceStatus("Pending")
                .encryptionPolicyStatus("Active")
                .retentionPolicyStatus("Active")
                .lastReviewed(null) 
                .build());

        // Case 2: Expired Retention (Created 7 months ago, Retention 6 Months)
        seedData.add(ComplianceReview.builder()
                .datasetId(102L)
                .encryptionApplied(true)
                .retentionPeriod("6 Months")
                .complianceStatus("Pending")
                .encryptionPolicyStatus("Active")
                .retentionPolicyStatus("Violated")
                .lastReviewed(null)
                .createdAt(LocalDateTime.now().minusMonths(7))
                .build());

        // Case 3: Encryption Violated
        seedData.add(ComplianceReview.builder()
                .datasetId(103L)
                .encryptionApplied(false)
                .retentionPeriod("2 Years")
                .complianceStatus("Pending")
                .encryptionPolicyStatus("Violated")
                .retentionPolicyStatus("Active")
                .lastReviewed(null)
                .build());

        // Case 4: Compliant & Reviewed (Should be "Compliant" / Green)
        seedData.add(ComplianceReview.builder()
                .datasetId(104L)
                .encryptionApplied(true)
                .retentionPeriod("5 Years")
                .complianceStatus("Compliant")
                .encryptionPolicyStatus("ACTIVE")
                .retentionPolicyStatus("ACTIVE")
                .lastReviewed(LocalDateTime.now())
                .build());
        
        // Case 5: Was Compliant, Now Expired (Created 40 days ago, Retention 30 days)
        seedData.add(ComplianceReview.builder()
                .datasetId(105L)
                .encryptionApplied(true)
                .retentionPeriod("30 Days")
                .complianceStatus("Compliant")
                .encryptionPolicyStatus("ACTIVE")
                // technically retention is violated now, but stored as Active until check runs?
                // No, we want to simulate state. If "Compliant" stored, but "Violated" calculation 
                // happens on load, it should show Red.
                .retentionPolicyStatus("ACTIVE") 
                .lastReviewed(LocalDateTime.now().minusDays(5))
                .createdAt(LocalDateTime.now().minusDays(40))
                .build());

        reviewRepository.saveAll(seedData);
    }
}

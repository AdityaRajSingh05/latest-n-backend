package org.genc.datavista.governanceservice.dto;

import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO for sending compliance review details to the frontend.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ComplianceReviewResponseDTO {
    private Long id;
    private Long datasetId;
    private Boolean encryptionApplied;
    private String retentionPeriod;
    private String encryptionPolicyStatus;
    private String retentionPolicyStatus;
    private String complianceStatus;
    private String comment;
    private String datasetName;
    private LocalDateTime lastReviewed;
}

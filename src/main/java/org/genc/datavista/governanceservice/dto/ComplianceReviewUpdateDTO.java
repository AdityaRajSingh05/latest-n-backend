package org.genc.datavista.governanceservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for updating an existing compliance review.
 * Only contains fields that the Compliance Officer can modify.
 * Status fields are auto-derived by the backend.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ComplianceReviewUpdateDTO {
    private Long datasetId;
    private Boolean encryptionApplied;
    private String retentionPeriod;
    private String encryptionPolicyStatus;
    private String retentionPolicyStatus;
    private String complianceStatus;
    private String comment;
}


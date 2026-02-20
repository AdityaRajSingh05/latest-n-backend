package org.genc.datavista.governanceservice.mapping;

import org.genc.datavista.governanceservice.dto.ComplianceReviewResponseDTO;
import org.genc.datavista.governanceservice.entity.ComplianceReview;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between ComplianceReview entities and DTOs.
 */
@Component
public class ComplianceReviewMapper {

    public ComplianceReviewResponseDTO toResponseDTO(ComplianceReview entity) {
        if (entity == null) {
            return null;
        }
        return ComplianceReviewResponseDTO.builder()
                .id(entity.getId())
                .datasetId(entity.getDatasetId())
                .encryptionApplied(entity.getEncryptionApplied())
                .retentionPeriod(entity.getRetentionPeriod())
                .encryptionPolicyStatus(entity.getEncryptionPolicyStatus())
                .retentionPolicyStatus(entity.getRetentionPolicyStatus())
                .complianceStatus(entity.getComplianceStatus())
                .comment(entity.getComment())
                .datasetName(getMockDatasetName(entity.getDatasetId()))
                .lastReviewed(entity.getLastReviewed())
                .build();
    }

    private static String getMockDatasetName(Long id) {
        if (id == null) return "Unknown Dataset";
        return switch (id.intValue()) {
            case 10 -> "crm_ferrari";
            case 11 -> "hr_analytics_secure";
            case 12 -> "financial_report_q1";
            default -> "Dataset_" + id;
        };
    }
}

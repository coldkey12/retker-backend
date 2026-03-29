package kz.retker.api.dto;

import kz.retker.api.models.SubsidyApplication;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ApplicationResponse {
    private Long id;
    private Long applicantId;
    private String applicantName;
    private String programName;
    private Double requestedAmount;
    private String purpose;
    private String plannedUsage;
    private String status;
    private ScoringResultResponse scoringResult;
    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;

    public static ApplicationResponse from(SubsidyApplication app) {
        return ApplicationResponse.builder()
                .id(app.getId())
                .applicantId(app.getApplicant().getId())
                .applicantName(app.getApplicant().getBusinessName())
                .programName(app.getProgramName())
                .requestedAmount(app.getRequestedAmount())
                .purpose(app.getPurpose())
                .plannedUsage(app.getPlannedUsage())
                .status(app.getStatus().name())
                .scoringResult(app.getScoringResult() != null
                        ? ScoringResultResponse.from(app.getScoringResult())
                        : null)
                .submittedAt(app.getSubmittedAt())
                .reviewedAt(app.getReviewedAt())
                .build();
    }
}

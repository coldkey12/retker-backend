package kz.retker.api.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ShortlistResponse {
    private int totalCandidates;
    private Double minScore;
    private Double maxScore;
    private Double averageScore;
    private LocalDateTime generatedAt;
    private List<ShortlistEntry> entries;

    @Data
    @Builder
    public static class ShortlistEntry {
        private int rank;
        private Long applicationId;
        private Long applicantId;
        private String businessName;
        private String region;
        private String farmType;
        private Double requestedAmount;
        private Double totalScore;
        private String recommendation;
        private List<ScoreBreakdownDto> topFactors;
    }
}

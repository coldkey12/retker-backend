package kz.retker.api.dto;

import kz.retker.api.models.ScoringResult;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ScoringResultResponse {
    private Long id;
    private Long applicationId;
    private Double totalScore;
    private Integer rank;
    private String recommendation;
    private String modelVersion;
    private String summary;
    private List<ScoreBreakdownDto> breakdowns;
    private LocalDateTime scoredAt;

    public static ScoringResultResponse from(ScoringResult sr) {
        return ScoringResultResponse.builder()
                .id(sr.getId())
                .applicationId(sr.getApplication().getId())
                .totalScore(sr.getTotalScore())
                .rank(sr.getRank())
                .recommendation(sr.getRecommendation().name())
                .modelVersion(sr.getModelVersion())
                .summary(sr.getSummary())
                .breakdowns(sr.getBreakdowns().stream()
                        .map(ScoreBreakdownDto::from)
                        .toList())
                .scoredAt(sr.getScoredAt())
                .build();
    }
}

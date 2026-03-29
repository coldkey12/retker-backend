package kz.retker.api.dto;

import kz.retker.api.models.ScoreBreakdown;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ScoreBreakdownDto {
    private String criterionName;
    private Double weight;
    private Double rawValue;
    private Double normalizedScore;
    private Double weightedContribution;
    private String explanation;

    public static ScoreBreakdownDto from(ScoreBreakdown b) {
        return ScoreBreakdownDto.builder()
                .criterionName(b.getCriterionName())
                .weight(b.getWeight())
                .rawValue(b.getRawValue())
                .normalizedScore(b.getNormalizedScore())
                .weightedContribution(b.getWeightedContribution())
                .explanation(b.getExplanation())
                .build();
    }
}

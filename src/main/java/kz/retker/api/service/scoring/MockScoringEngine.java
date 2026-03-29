package kz.retker.api.service.scoring;

import kz.retker.api.models.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Random;

@Component
@Profile("test")
public class MockScoringEngine implements ScoringEngine {

    private static final String MODEL_VERSION = "v0.1.0-dev";

    private static final LinkedHashMap<String, Double> CRITERIA_WEIGHTS = new LinkedHashMap<>();

    static {
        CRITERIA_WEIGHTS.put("LAND_AREA", 0.12);
        CRITERIA_WEIGHTS.put("YEARS_IN_OPERATION", 0.10);
        CRITERIA_WEIGHTS.put("FINANCIAL_HEALTH", 0.15);
        CRITERIA_WEIGHTS.put("EMPLOYEE_COUNT", 0.08);
        CRITERIA_WEIGHTS.put("SUBSIDY_HISTORY", 0.15);
        CRITERIA_WEIGHTS.put("COMPLIANCE", 0.10);
        CRITERIA_WEIGHTS.put("PRODUCTION_EFFICIENCY", 0.10);
        CRITERIA_WEIGHTS.put("MODERNIZATION", 0.10);
        CRITERIA_WEIGHTS.put("DEBT_RATIO", 0.10);
    }

    private final Random random = new Random();

    @Override
    public String getModelVersion() {
        return MODEL_VERSION;
    }

    @Override
    public ScoringResult score(Applicant applicant, SubsidyApplication application) {
        ScoringResult result = new ScoringResult();
        result.setApplication(application);
        result.setModelVersion(MODEL_VERSION);
        result.setScoredAt(LocalDateTime.now());

        double totalScore = 0.0;

        for (var entry : CRITERIA_WEIGHTS.entrySet()) {
            double normalizedScore = 30 + random.nextDouble() * 65;
            double weightedContribution = Math.round(normalizedScore * entry.getValue() * 100.0) / 100.0;

            ScoreBreakdown b = new ScoreBreakdown();
            b.setCriterionName(entry.getKey());
            b.setWeight(entry.getValue());
            b.setRawValue(Math.round(random.nextDouble() * 100.0 * 100.0) / 100.0);
            b.setNormalizedScore(Math.round(normalizedScore * 100.0) / 100.0);
            b.setWeightedContribution(weightedContribution);
            b.setExplanation(String.format("%s — evaluated score: %.0f/100", entry.getKey(), normalizedScore));
            result.addBreakdown(b);

            totalScore += weightedContribution;
        }

        totalScore = Math.round(totalScore * 100.0) / 100.0;
        result.setTotalScore(totalScore);
        result.setRecommendation(determineRecommendation(totalScore));
        result.setSummary(String.format("%s scored %.1f/100 across %d criteria.",
                applicant.getBusinessName(), totalScore, CRITERIA_WEIGHTS.size()));

        return result;
    }

    private Recommendation determineRecommendation(double score) {
        if (score >= 80) return Recommendation.HIGHLY_RECOMMENDED;
        if (score >= 60) return Recommendation.RECOMMENDED;
        if (score >= 40) return Recommendation.NEUTRAL;
        return Recommendation.NOT_RECOMMENDED;
    }
}

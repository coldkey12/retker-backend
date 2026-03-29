package kz.retker.api.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class AnalyticsResponse {
    private Overview overview;
    private ScoreDistribution scoreDistribution;
    private List<RegionStats> regionStats;
    private List<FarmTypeStats> farmTypeStats;
    private List<ScoreHistogramBucket> scoreHistogram;
    private List<RecommendationStats> recommendationStats;
    private List<TopApplicant> topApplicants;
    private List<TopApplicant> bottomApplicants;
    private List<CriterionAverage> criterionAverages;
    private StatusBreakdown statusBreakdown;

    @Data
    @Builder
    public static class Overview {
        private long totalApplicants;
        private long totalApplications;
        private long scoredApplications;
        private long shortlistedApplications;
        private long approvedApplications;
        private long rejectedApplications;
        private long pendingApplications;
        private Double averageScore;
        private Double medianScore;
        private Double highestScore;
        private Double lowestScore;
        private Double totalRequestedAmount;
        private Double averageRequestedAmount;
    }

    @Data
    @Builder
    public static class ScoreDistribution {
        private long excellent;
        private long good;
        private long average;
        private long belowAverage;
    }

    @Data
    @Builder
    public static class RegionStats {
        private String region;
        private Double averageScore;
        private Double minScore;
        private Double maxScore;
        private long applicationCount;
        private long applicantCount;
        private Double totalRequestedAmount;
    }

    @Data
    @Builder
    public static class FarmTypeStats {
        private String farmType;
        private Double averageScore;
        private long applicationCount;
        private long applicantCount;
        private Double averageLandArea;
        private Double averageRevenue;
    }

    @Data
    @Builder
    public static class ScoreHistogramBucket {
        private String range;
        private int rangeStart;
        private int rangeEnd;
        private long count;
    }

    @Data
    @Builder
    public static class RecommendationStats {
        private String recommendation;
        private long count;
        private Double percentage;
    }

    @Data
    @Builder
    public static class TopApplicant {
        private int rank;
        private Long applicantId;
        private Long applicationId;
        private String businessName;
        private String region;
        private String farmType;
        private Double totalScore;
        private String recommendation;
    }

    @Data
    @Builder
    public static class CriterionAverage {
        private String criterionName;
        private Double averageNormalizedScore;
        private Double averageWeightedContribution;
        private Double weight;
    }

    @Data
    @Builder
    public static class StatusBreakdown {
        private long pending;
        private long underReview;
        private long scored;
        private long shortlisted;
        private long approved;
        private long rejected;
    }
}

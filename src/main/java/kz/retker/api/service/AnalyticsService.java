package kz.retker.api.service;

import kz.retker.api.dto.AnalyticsResponse;
import kz.retker.api.dto.AnalyticsResponse.*;
import kz.retker.api.models.ApplicationStatus;
import kz.retker.api.models.Recommendation;
import kz.retker.api.models.ScoringResult;
import kz.retker.api.repository.ApplicantRepository;
import kz.retker.api.repository.ScoringResultRepository;
import kz.retker.api.repository.SubsidyApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final ApplicantRepository applicantRepository;
    private final SubsidyApplicationRepository applicationRepository;
    private final ScoringResultRepository scoringResultRepository;

    @Transactional(readOnly = true)
    public AnalyticsResponse getFullAnalytics() {
        return AnalyticsResponse.builder()
                .overview(buildOverview())
                .scoreDistribution(buildScoreDistribution())
                .scoreHistogram(buildScoreHistogram())
                .regionStats(buildRegionStats())
                .farmTypeStats(buildFarmTypeStats())
                .recommendationStats(buildRecommendationStats())
                .topApplicants(buildTopApplicants())
                .bottomApplicants(buildBottomApplicants())
                .criterionAverages(buildCriterionAverages())
                .statusBreakdown(buildStatusBreakdown())
                .build();
    }

    @Transactional(readOnly = true)
    public Overview getOverview() {
        return buildOverview();
    }

    @Transactional(readOnly = true)
    public List<RegionStats> getRegionStats() {
        return buildRegionStats();
    }

    @Transactional(readOnly = true)
    public List<FarmTypeStats> getFarmTypeStats() {
        return buildFarmTypeStats();
    }

    @Transactional(readOnly = true)
    public List<ScoreHistogramBucket> getScoreHistogram() {
        return buildScoreHistogram();
    }

    @Transactional(readOnly = true)
    public List<RecommendationStats> getRecommendationStats() {
        return buildRecommendationStats();
    }

    @Transactional(readOnly = true)
    public List<CriterionAverage> getCriterionAverages() {
        return buildCriterionAverages();
    }

    @Transactional(readOnly = true)
    public StatusBreakdown getStatusBreakdown() {
        return buildStatusBreakdown();
    }

    private Overview buildOverview() {
        List<Double> scores = scoringResultRepository.findAllScoresSorted();
        Double median = scores.isEmpty() ? null : scores.get(scores.size() / 2);

        return Overview.builder()
                .totalApplicants(applicantRepository.count())
                .totalApplications(applicationRepository.count())
                .scoredApplications(
                        applicationRepository.countByStatus(ApplicationStatus.SCORED)
                        + applicationRepository.countByStatus(ApplicationStatus.SHORTLISTED)
                        + applicationRepository.countByStatus(ApplicationStatus.APPROVED))
                .shortlistedApplications(applicationRepository.countByStatus(ApplicationStatus.SHORTLISTED))
                .approvedApplications(applicationRepository.countByStatus(ApplicationStatus.APPROVED))
                .rejectedApplications(applicationRepository.countByStatus(ApplicationStatus.REJECTED))
                .pendingApplications(
                        applicationRepository.countByStatus(ApplicationStatus.PENDING)
                        + applicationRepository.countByStatus(ApplicationStatus.UNDER_REVIEW))
                .averageScore(scoringResultRepository.findAverageScore())
                .medianScore(median)
                .highestScore(scoringResultRepository.findMaxScore())
                .lowestScore(scoringResultRepository.findMinScore())
                .totalRequestedAmount(scoringResultRepository.findTotalRequestedAmount())
                .averageRequestedAmount(scoringResultRepository.findAverageRequestedAmount())
                .build();
    }

    private ScoreDistribution buildScoreDistribution() {
        Object[] dist = scoringResultRepository.findScoreDistribution();
        if (dist == null || dist[0] == null) {
            return ScoreDistribution.builder()
                    .excellent(0).good(0).average(0).belowAverage(0).build();
        }
        Object[] row = (dist[0] instanceof Object[]) ? (Object[]) dist[0] : dist;
        return ScoreDistribution.builder()
                .excellent(toLong(row[0]))
                .good(toLong(row[1]))
                .average(toLong(row[2]))
                .belowAverage(toLong(row[3]))
                .build();
    }

    private List<ScoreHistogramBucket> buildScoreHistogram() {
        Object[] hist = scoringResultRepository.findScoreHistogram();
        if (hist == null || hist[0] == null) return List.of();

        Object[] row = (hist[0] instanceof Object[]) ? (Object[]) hist[0] : hist;
        String[] labels = {"0-9", "10-19", "20-29", "30-39", "40-49", "50-59", "60-69", "70-79", "80-89", "90-100"};
        List<ScoreHistogramBucket> buckets = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            buckets.add(ScoreHistogramBucket.builder()
                    .range(labels[i])
                    .rangeStart(i * 10)
                    .rangeEnd(i == 9 ? 100 : (i + 1) * 10 - 1)
                    .count(toLong(row[i]))
                    .build());
        }
        return buckets;
    }

    private List<RegionStats> buildRegionStats() {
        Map<String, Long> applicantsByRegion = applicantRepository.countByRegionGrouped().stream()
                .collect(Collectors.toMap(r -> (String) r[0], r -> (Long) r[1]));

        Map<String, Double> requestedByRegion = applicantRepository.findTotalRequestedByRegion().stream()
                .collect(Collectors.toMap(r -> (String) r[0], r -> ((Number) r[1]).doubleValue()));

        return scoringResultRepository.findStatsByRegion().stream()
                .map(row -> RegionStats.builder()
                        .region((String) row[0])
                        .averageScore((Double) row[1])
                        .minScore((Double) row[2])
                        .maxScore((Double) row[3])
                        .applicationCount((Long) row[4])
                        .applicantCount(applicantsByRegion.getOrDefault((String) row[0], 0L))
                        .totalRequestedAmount(requestedByRegion.getOrDefault((String) row[0], 0.0))
                        .build())
                .toList();
    }

    private List<FarmTypeStats> buildFarmTypeStats() {
        Map<String, Long> applicantsByType = applicantRepository.countByFarmTypeGrouped().stream()
                .collect(Collectors.toMap(r -> r[0].toString(), r -> (Long) r[1]));

        return scoringResultRepository.findStatsByFarmType().stream()
                .map(row -> FarmTypeStats.builder()
                        .farmType(row[0].toString())
                        .averageScore((Double) row[1])
                        .applicationCount((Long) row[2])
                        .applicantCount(applicantsByType.getOrDefault(row[0].toString(), 0L))
                        .averageLandArea((Double) row[3])
                        .averageRevenue((Double) row[4])
                        .build())
                .toList();
    }

    private List<RecommendationStats> buildRecommendationStats() {
        long total = scoringResultRepository.count();
        if (total == 0) return List.of();

        return Arrays.stream(Recommendation.values())
                .map(rec -> {
                    long count = scoringResultRepository.countByRecommendation(rec);
                    return RecommendationStats.builder()
                            .recommendation(rec.name())
                            .count(count)
                            .percentage(Math.round(count * 10000.0 / total) / 100.0)
                            .build();
                })
                .filter(r -> r.getCount() > 0)
                .toList();
    }

    private List<TopApplicant> buildTopApplicants() {
        return mapToTopApplicants(scoringResultRepository.findTop5());
    }

    private List<TopApplicant> buildBottomApplicants() {
        return mapToTopApplicants(scoringResultRepository.findBottom5());
    }

    private List<TopApplicant> mapToTopApplicants(List<ScoringResult> results) {
        List<TopApplicant> list = new ArrayList<>();
        for (int i = 0; i < results.size(); i++) {
            ScoringResult sr = results.get(i);
            var a = sr.getApplication().getApplicant();
            list.add(TopApplicant.builder()
                    .rank(i + 1)
                    .applicantId(a.getId())
                    .applicationId(sr.getApplication().getId())
                    .businessName(a.getBusinessName())
                    .region(a.getRegion())
                    .farmType(a.getFarmType().name())
                    .totalScore(sr.getTotalScore())
                    .recommendation(sr.getRecommendation().name())
                    .build());
        }
        return list;
    }

    private List<CriterionAverage> buildCriterionAverages() {
        return scoringResultRepository.findCriterionAverages().stream()
                .map(row -> CriterionAverage.builder()
                        .criterionName((String) row[0])
                        .averageNormalizedScore((Double) row[1])
                        .averageWeightedContribution((Double) row[2])
                        .weight((Double) row[3])
                        .build())
                .toList();
    }

    private StatusBreakdown buildStatusBreakdown() {
        return StatusBreakdown.builder()
                .pending(applicationRepository.countByStatus(ApplicationStatus.PENDING))
                .underReview(applicationRepository.countByStatus(ApplicationStatus.UNDER_REVIEW))
                .scored(applicationRepository.countByStatus(ApplicationStatus.SCORED))
                .shortlisted(applicationRepository.countByStatus(ApplicationStatus.SHORTLISTED))
                .approved(applicationRepository.countByStatus(ApplicationStatus.APPROVED))
                .rejected(applicationRepository.countByStatus(ApplicationStatus.REJECTED))
                .build();
    }

    private long toLong(Object value) {
        return value != null ? ((Number) value).longValue() : 0;
    }
}

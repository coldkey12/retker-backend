package kz.retker.api.service;

import kz.retker.api.dto.*;
import kz.retker.api.models.*;
import kz.retker.api.repository.ScoredApplicationSpec;
import kz.retker.api.repository.ScoringResultRepository;
import kz.retker.api.repository.SubsidyApplicationRepository;
import kz.retker.api.service.scoring.ScoringEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScoringService {

    private final ScoringEngine scoringEngine;
    private final ScoringResultRepository scoringResultRepository;
    private final SubsidyApplicationRepository applicationRepository;
    private final ApplicationService applicationService;

    @Transactional
    public ScoringResultResponse scoreApplication(Long applicationId) {
        SubsidyApplication application = applicationService.getApplication(applicationId);
        Applicant applicant = application.getApplicant();

        if (application.getScoringResult() != null) {
            scoringResultRepository.delete(application.getScoringResult());
            application.setScoringResult(null);
        }

        ScoringResult result = scoringEngine.score(applicant, application);

        application.setStatus(ApplicationStatus.SCORED);

        scoringResultRepository.save(result);
        applicationRepository.save(application);

        log.info("Scored application {} for '{}' using {}: score={}, recommendation={}",
                applicationId, applicant.getBusinessName(), scoringEngine.getModelVersion(),
                result.getTotalScore(), result.getRecommendation());

        return ScoringResultResponse.from(result);
    }

    @Transactional
    public List<ScoringResultResponse> scoreAllPending() {
        List<SubsidyApplication> unscored = applicationRepository.findUnscored();
        log.info("Scoring {} pending applications with engine: {}", unscored.size(), scoringEngine.getModelVersion());

        return unscored.stream()
                .map(app -> scoreApplication(app.getId()))
                .toList();
    }

    @Transactional
    public ShortlistResponse generateShortlist(int limit, Double minScore) {
        List<SubsidyApplication> scored = applicationRepository.findScoredOrderByScoreDesc();

        List<SubsidyApplication> filtered = scored.stream()
                .filter(app -> app.getScoringResult() != null)
                .filter(app -> minScore == null || app.getScoringResult().getTotalScore() >= minScore)
                .limit(limit)
                .toList();

        AtomicInteger rankCounter = new AtomicInteger(1);

        List<ShortlistResponse.ShortlistEntry> entries = filtered.stream()
                .map(app -> {
                    ScoringResult sr = app.getScoringResult();
                    int rank = rankCounter.getAndIncrement();

                    sr.setRank(rank);
                    app.setStatus(ApplicationStatus.SHORTLISTED);

                    List<ScoreBreakdownDto> topFactors = sr.getBreakdowns().stream()
                            .sorted(Comparator.comparingDouble(ScoreBreakdown::getWeightedContribution).reversed())
                            .limit(3)
                            .map(ScoreBreakdownDto::from)
                            .toList();

                    return ShortlistResponse.ShortlistEntry.builder()
                            .rank(rank)
                            .applicationId(app.getId())
                            .applicantId(app.getApplicant().getId())
                            .businessName(app.getApplicant().getBusinessName())
                            .region(app.getApplicant().getRegion())
                            .farmType(app.getApplicant().getFarmType().name())
                            .requestedAmount(app.getRequestedAmount())
                            .totalScore(sr.getTotalScore())
                            .recommendation(sr.getRecommendation().name())
                            .topFactors(topFactors)
                            .build();
                })
                .toList();

        DoubleSummaryStatistics stats = entries.stream()
                .mapToDouble(ShortlistResponse.ShortlistEntry::getTotalScore)
                .summaryStatistics();

        return ShortlistResponse.builder()
                .totalCandidates(entries.size())
                .minScore(entries.isEmpty() ? null : stats.getMin())
                .maxScore(entries.isEmpty() ? null : stats.getMax())
                .averageScore(entries.isEmpty() ? null : Math.round(stats.getAverage() * 100.0) / 100.0)
                .generatedAt(LocalDateTime.now())
                .entries(entries)
                .build();
    }

    @Transactional(readOnly = true)
    public RankingResponse getRanking(RankingFilter filter) {
        List<SubsidyApplication> results = applicationRepository.findAll(
                ScoredApplicationSpec.withFilters(filter));

        AtomicInteger rankCounter = new AtomicInteger(1);

        List<RankingResponse.RankedEntry> entries = results.stream()
                .map(app -> {
                    Applicant a = app.getApplicant();
                    ScoringResult sr = app.getScoringResult();

                    return RankingResponse.RankedEntry.builder()
                            .rank(rankCounter.getAndIncrement())
                            .applicationId(app.getId())
                            .applicantId(a.getId())
                            .businessName(a.getBusinessName())
                            .region(a.getRegion())
                            .district(a.getDistrict())
                            .farmType(a.getFarmType().name())
                            .landAreaHectares(a.getLandAreaHectares())
                            .yearsInOperation(a.getYearsInOperation())
                            .employeeCount(a.getEmployeeCount())
                            .annualRevenue(a.getAnnualRevenue())
                            .requestedAmount(app.getRequestedAmount())
                            .programName(app.getProgramName())
                            .totalScore(sr.getTotalScore())
                            .recommendation(sr.getRecommendation().name())
                            .breakdowns(sr.getBreakdowns().stream()
                                    .map(ScoreBreakdownDto::from).toList())
                            .build();
                })
                .toList();

        Map<String, Object> appliedFilters = new LinkedHashMap<>();
        if (filter.getRegion() != null) appliedFilters.put("region", filter.getRegion());
        if (filter.getFarmType() != null) appliedFilters.put("farmType", filter.getFarmType());
        if (filter.getProgramName() != null) appliedFilters.put("programName", filter.getProgramName());
        if (filter.getRecommendation() != null) appliedFilters.put("recommendation", filter.getRecommendation());
        if (filter.getMinScore() != null) appliedFilters.put("minScore", filter.getMinScore());
        if (filter.getMaxScore() != null) appliedFilters.put("maxScore", filter.getMaxScore());
        if (filter.getMinLandArea() != null) appliedFilters.put("minLandArea", filter.getMinLandArea());
        if (filter.getMaxLandArea() != null) appliedFilters.put("maxLandArea", filter.getMaxLandArea());
        if (filter.getMinYears() != null) appliedFilters.put("minYears", filter.getMinYears());
        if (filter.getMaxYears() != null) appliedFilters.put("maxYears", filter.getMaxYears());
        if (filter.getMinRevenue() != null) appliedFilters.put("minRevenue", filter.getMinRevenue());
        if (filter.getMaxRevenue() != null) appliedFilters.put("maxRevenue", filter.getMaxRevenue());

        return RankingResponse.builder()
                .totalResults(entries.size())
                .appliedFilters(appliedFilters)
                .sortedBy(filter.getSortBy() != null ? filter.getSortBy() : "totalScore")
                .sortDirection(filter.getSortDirection() != null ? filter.getSortDirection() : "desc")
                .entries(entries)
                .build();
    }
}

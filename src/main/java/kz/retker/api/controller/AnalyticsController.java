package kz.retker.api.controller;

import kz.retker.api.dto.AnalyticsResponse;
import kz.retker.api.dto.AnalyticsResponse.*;
import kz.retker.api.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping
    public AnalyticsResponse getFullAnalytics() {
        return analyticsService.getFullAnalytics();
    }

    @GetMapping("/overview")
    public Overview getOverview() {
        return analyticsService.getOverview();
    }

    @GetMapping("/regions")
    public List<RegionStats> getRegionStats() {
        return analyticsService.getRegionStats();
    }

    @GetMapping("/farm-types")
    public List<FarmTypeStats> getFarmTypeStats() {
        return analyticsService.getFarmTypeStats();
    }

    @GetMapping("/score-histogram")
    public List<ScoreHistogramBucket> getScoreHistogram() {
        return analyticsService.getScoreHistogram();
    }

    @GetMapping("/recommendations")
    public List<RecommendationStats> getRecommendationStats() {
        return analyticsService.getRecommendationStats();
    }

    @GetMapping("/criteria")
    public List<CriterionAverage> getCriterionAverages() {
        return analyticsService.getCriterionAverages();
    }

    @GetMapping("/status")
    public StatusBreakdown getStatusBreakdown() {
        return analyticsService.getStatusBreakdown();
    }
}

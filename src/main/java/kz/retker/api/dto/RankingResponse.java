package kz.retker.api.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class RankingResponse {
    private int totalResults;
    private Map<String, Object> appliedFilters;
    private String sortedBy;
    private String sortDirection;
    private List<RankedEntry> entries;

    @Data
    @Builder
    public static class RankedEntry {
        private int rank;
        private Long applicationId;
        private Long applicantId;
        private String businessName;
        private String region;
        private String district;
        private String farmType;
        private Double landAreaHectares;
        private Integer yearsInOperation;
        private Integer employeeCount;
        private Double annualRevenue;
        private Double requestedAmount;
        private String programName;
        private Double totalScore;
        private String recommendation;
        private List<ScoreBreakdownDto> breakdowns;
    }
}

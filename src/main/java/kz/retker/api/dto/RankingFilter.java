package kz.retker.api.dto;

import lombok.Data;

@Data
public class RankingFilter {
    private String region;
    private String farmType;
    private String programName;
    private String recommendation;
    private Double minScore;
    private Double maxScore;
    private Double minLandArea;
    private Double maxLandArea;
    private Integer minYears;
    private Integer maxYears;
    private Double minRevenue;
    private Double maxRevenue;
    private String sortBy;
    private String sortDirection;
}

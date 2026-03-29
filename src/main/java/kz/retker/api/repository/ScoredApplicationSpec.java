package kz.retker.api.repository;

import kz.retker.api.dto.RankingFilter;
import kz.retker.api.models.*;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ScoredApplicationSpec {

    private ScoredApplicationSpec() {}

    public static Specification<SubsidyApplication> withFilters(RankingFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            Join<SubsidyApplication, Applicant> applicant = root.join("applicant", JoinType.INNER);
            Join<SubsidyApplication, ScoringResult> scoring = root.join("scoringResult", JoinType.INNER);

            predicates.add(root.get("status").in(
                    ApplicationStatus.SCORED, ApplicationStatus.SHORTLISTED, ApplicationStatus.APPROVED));

            if (filter.getRegion() != null) {
                predicates.add(cb.equal(cb.lower(applicant.get("region")), filter.getRegion().toLowerCase()));
            }

            if (filter.getFarmType() != null) {
                predicates.add(cb.equal(applicant.get("farmType"), FarmType.valueOf(filter.getFarmType())));
            }

            if (filter.getProgramName() != null) {
                predicates.add(cb.like(cb.lower(root.get("programName")),
                        "%" + filter.getProgramName().toLowerCase() + "%"));
            }

            if (filter.getRecommendation() != null) {
                predicates.add(cb.equal(scoring.get("recommendation"),
                        Recommendation.valueOf(filter.getRecommendation())));
            }

            if (filter.getMinScore() != null) {
                predicates.add(cb.greaterThanOrEqualTo(scoring.get("totalScore"), filter.getMinScore()));
            }
            if (filter.getMaxScore() != null) {
                predicates.add(cb.lessThanOrEqualTo(scoring.get("totalScore"), filter.getMaxScore()));
            }

            if (filter.getMinLandArea() != null) {
                predicates.add(cb.greaterThanOrEqualTo(applicant.get("landAreaHectares"), filter.getMinLandArea()));
            }
            if (filter.getMaxLandArea() != null) {
                predicates.add(cb.lessThanOrEqualTo(applicant.get("landAreaHectares"), filter.getMaxLandArea()));
            }

            if (filter.getMinYears() != null) {
                predicates.add(cb.greaterThanOrEqualTo(applicant.get("yearsInOperation"), filter.getMinYears()));
            }
            if (filter.getMaxYears() != null) {
                predicates.add(cb.lessThanOrEqualTo(applicant.get("yearsInOperation"), filter.getMaxYears()));
            }

            if (filter.getMinRevenue() != null) {
                predicates.add(cb.greaterThanOrEqualTo(applicant.get("annualRevenue"), filter.getMinRevenue()));
            }
            if (filter.getMaxRevenue() != null) {
                predicates.add(cb.lessThanOrEqualTo(applicant.get("annualRevenue"), filter.getMaxRevenue()));
            }

            String sortBy = filter.getSortBy() != null ? filter.getSortBy() : "totalScore";
            boolean asc = "asc".equalsIgnoreCase(filter.getSortDirection());

            Path<?> sortPath = switch (sortBy) {
                case "totalScore" -> scoring.get("totalScore");
                case "landArea" -> applicant.get("landAreaHectares");
                case "revenue" -> applicant.get("annualRevenue");
                case "years" -> applicant.get("yearsInOperation");
                case "employees" -> applicant.get("employeeCount");
                case "requestedAmount" -> root.get("requestedAmount");
                case "region" -> applicant.get("region");
                case "businessName" -> applicant.get("businessName");
                default -> scoring.get("totalScore");
            };

            query.orderBy(asc ? cb.asc(sortPath) : cb.desc(sortPath));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

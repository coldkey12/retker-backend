package kz.retker.api.repository;

import kz.retker.api.models.Recommendation;
import kz.retker.api.models.ScoringResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ScoringResultRepository extends JpaRepository<ScoringResult, Long> {

    Optional<ScoringResult> findByApplicationId(Long applicationId);

    @Query("SELECT AVG(sr.totalScore) FROM ScoringResult sr")
    Double findAverageScore();

    @Query("SELECT MAX(sr.totalScore) FROM ScoringResult sr")
    Double findMaxScore();

    @Query("SELECT MIN(sr.totalScore) FROM ScoringResult sr")
    Double findMinScore();

    long countByRecommendation(Recommendation recommendation);

    @Query("""
        SELECT a.region, AVG(sr.totalScore), MIN(sr.totalScore), MAX(sr.totalScore), COUNT(sr)
        FROM ScoringResult sr
        JOIN sr.application sa
        JOIN sa.applicant a
        GROUP BY a.region
        ORDER BY AVG(sr.totalScore) DESC
    """)
    List<Object[]> findStatsByRegion();

    @Query("""
        SELECT a.farmType, AVG(sr.totalScore), COUNT(sr), AVG(a.landAreaHectares), AVG(a.annualRevenue)
        FROM ScoringResult sr
        JOIN sr.application sa
        JOIN sa.applicant a
        GROUP BY a.farmType
        ORDER BY AVG(sr.totalScore) DESC
    """)
    List<Object[]> findStatsByFarmType();

    @Query("""
        SELECT
            SUM(CASE WHEN sr.totalScore >= 80 THEN 1 ELSE 0 END),
            SUM(CASE WHEN sr.totalScore >= 60 AND sr.totalScore < 80 THEN 1 ELSE 0 END),
            SUM(CASE WHEN sr.totalScore >= 40 AND sr.totalScore < 60 THEN 1 ELSE 0 END),
            SUM(CASE WHEN sr.totalScore < 40 THEN 1 ELSE 0 END)
        FROM ScoringResult sr
    """)
    Object[] findScoreDistribution();

    @Query("""
        SELECT
            SUM(CASE WHEN sr.totalScore >= 0 AND sr.totalScore < 10 THEN 1 ELSE 0 END),
            SUM(CASE WHEN sr.totalScore >= 10 AND sr.totalScore < 20 THEN 1 ELSE 0 END),
            SUM(CASE WHEN sr.totalScore >= 20 AND sr.totalScore < 30 THEN 1 ELSE 0 END),
            SUM(CASE WHEN sr.totalScore >= 30 AND sr.totalScore < 40 THEN 1 ELSE 0 END),
            SUM(CASE WHEN sr.totalScore >= 40 AND sr.totalScore < 50 THEN 1 ELSE 0 END),
            SUM(CASE WHEN sr.totalScore >= 50 AND sr.totalScore < 60 THEN 1 ELSE 0 END),
            SUM(CASE WHEN sr.totalScore >= 60 AND sr.totalScore < 70 THEN 1 ELSE 0 END),
            SUM(CASE WHEN sr.totalScore >= 70 AND sr.totalScore < 80 THEN 1 ELSE 0 END),
            SUM(CASE WHEN sr.totalScore >= 80 AND sr.totalScore < 90 THEN 1 ELSE 0 END),
            SUM(CASE WHEN sr.totalScore >= 90 THEN 1 ELSE 0 END)
        FROM ScoringResult sr
    """)
    Object[] findScoreHistogram();

    @Query("""
        SELECT sr FROM ScoringResult sr
        JOIN FETCH sr.application sa
        JOIN FETCH sa.applicant
        ORDER BY sr.totalScore DESC
        LIMIT 5
    """)
    List<ScoringResult> findTop5();

    @Query("""
        SELECT sr FROM ScoringResult sr
        JOIN FETCH sr.application sa
        JOIN FETCH sa.applicant
        ORDER BY sr.totalScore ASC
        LIMIT 5
    """)
    List<ScoringResult> findBottom5();

    @Query("""
        SELECT b.criterionName, AVG(b.normalizedScore), AVG(b.weightedContribution), b.weight
        FROM ScoreBreakdown b
        GROUP BY b.criterionName, b.weight
        ORDER BY AVG(b.weightedContribution) DESC
    """)
    List<Object[]> findCriterionAverages();

    @Query("SELECT sr.totalScore FROM ScoringResult sr ORDER BY sr.totalScore")
    List<Double> findAllScoresSorted();

    @Query("SELECT SUM(sa.requestedAmount) FROM SubsidyApplication sa")
    Double findTotalRequestedAmount();

    @Query("SELECT AVG(sa.requestedAmount) FROM SubsidyApplication sa")
    Double findAverageRequestedAmount();
}

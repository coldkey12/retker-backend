package kz.retker.api.repository;

import kz.retker.api.models.ApplicationStatus;
import kz.retker.api.models.SubsidyApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SubsidyApplicationRepository extends JpaRepository<SubsidyApplication, Long>, JpaSpecificationExecutor<SubsidyApplication> {

    Page<SubsidyApplication> findByStatus(ApplicationStatus status, Pageable pageable);

    List<SubsidyApplication> findByApplicantId(Long applicantId);

    long countByStatus(ApplicationStatus status);

    @Query("SELECT sa FROM SubsidyApplication sa WHERE sa.status = 'PENDING' OR sa.status = 'UNDER_REVIEW'")
    List<SubsidyApplication> findUnscored();

    @Query("""
        SELECT sa FROM SubsidyApplication sa
        JOIN sa.scoringResult sr
        WHERE sa.status = 'SCORED' OR sa.status = 'SHORTLISTED'
        ORDER BY sr.totalScore DESC
    """)
    List<SubsidyApplication> findScoredOrderByScoreDesc();

    @Query("SELECT sa FROM SubsidyApplication sa WHERE sa.status = 'SHORTLISTED' ORDER BY sa.scoringResult.totalScore DESC")
    List<SubsidyApplication> findShortlisted();
}

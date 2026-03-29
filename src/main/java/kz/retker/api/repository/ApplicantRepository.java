package kz.retker.api.repository;

import kz.retker.api.models.Applicant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ApplicantRepository extends JpaRepository<Applicant, Long> {

    Optional<Applicant> findByIin(String iin);

    boolean existsByIin(String iin);

    Page<Applicant> findByRegion(String region, Pageable pageable);

    @Query("SELECT DISTINCT a.region FROM Applicant a ORDER BY a.region")
    List<String> findAllRegions();

    long countByRegion(String region);

    @Query("SELECT a.region, COUNT(a) FROM Applicant a GROUP BY a.region")
    List<Object[]> countByRegionGrouped();

    @Query("SELECT a.farmType, COUNT(a) FROM Applicant a GROUP BY a.farmType")
    List<Object[]> countByFarmTypeGrouped();

    @Query("SELECT a.region, SUM(sa.requestedAmount) FROM Applicant a JOIN SubsidyApplication sa ON sa.applicant = a GROUP BY a.region")
    List<Object[]> findTotalRequestedByRegion();
}

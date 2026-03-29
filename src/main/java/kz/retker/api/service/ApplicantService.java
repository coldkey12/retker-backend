package kz.retker.api.service;

import kz.retker.api.dto.ApplicantRequest;
import kz.retker.api.dto.ApplicantResponse;
import kz.retker.api.models.Applicant;
import kz.retker.api.models.FarmType;
import kz.retker.api.exception.ResourceNotFoundException;
import kz.retker.api.repository.ApplicantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicantService {

    private final ApplicantRepository applicantRepository;

    @Transactional(readOnly = true)
    public Page<ApplicantResponse> findAll(Pageable pageable) {
        return applicantRepository.findAll(pageable).map(ApplicantResponse::from);
    }

    @Transactional(readOnly = true)
    public ApplicantResponse findById(Long id) {
        return ApplicantResponse.from(getApplicant(id));
    }

    @Transactional(readOnly = true)
    public Page<ApplicantResponse> findByRegion(String region, Pageable pageable) {
        return applicantRepository.findByRegion(region, pageable).map(ApplicantResponse::from);
    }

    @Transactional(readOnly = true)
    public List<String> getAllRegions() {
        return applicantRepository.findAllRegions();
    }

    @Transactional
    public ApplicantResponse create(ApplicantRequest request) {
        if (applicantRepository.existsByIin(request.getIin())) {
            throw new IllegalStateException("Applicant with IIN " + request.getIin() + " already exists");
        }
        Applicant applicant = mapToEntity(request, new Applicant());
        return ApplicantResponse.from(applicantRepository.save(applicant));
    }

    @Transactional
    public ApplicantResponse update(Long id, ApplicantRequest request) {
        Applicant applicant = getApplicant(id);
        mapToEntity(request, applicant);
        return ApplicantResponse.from(applicantRepository.save(applicant));
    }

    @Transactional
    public void delete(Long id) {
        if (!applicantRepository.existsById(id)) {
            throw new ResourceNotFoundException("Applicant", id);
        }
        applicantRepository.deleteById(id);
    }

    public Applicant getApplicant(Long id) {
        return applicantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Applicant", id));
    }

    private Applicant mapToEntity(ApplicantRequest req, Applicant entity) {
        entity.setBusinessName(req.getBusinessName());
        entity.setIin(req.getIin());
        entity.setRegion(req.getRegion());
        entity.setDistrict(req.getDistrict());
        entity.setFarmType(FarmType.valueOf(req.getFarmType()));
        entity.setLandAreaHectares(req.getLandAreaHectares());
        entity.setYearsInOperation(req.getYearsInOperation());
        entity.setEmployeeCount(req.getEmployeeCount());
        entity.setAnnualRevenue(req.getAnnualRevenue());
        entity.setLivestockCount(req.getLivestockCount());
        entity.setCropYieldTonnes(req.getCropYieldTonnes());
        if (req.getHasIrrigation() != null) entity.setHasIrrigation(req.getHasIrrigation());
        if (req.getModernEquipmentCount() != null) entity.setModernEquipmentCount(req.getModernEquipmentCount());
        if (req.getPreviousSubsidyCount() != null) entity.setPreviousSubsidyCount(req.getPreviousSubsidyCount());
        if (req.getPreviousSubsidyTotalAmount() != null) entity.setPreviousSubsidyTotalAmount(req.getPreviousSubsidyTotalAmount());
        if (req.getPreviousSubsidyRepaymentRate() != null) entity.setPreviousSubsidyRepaymentRate(req.getPreviousSubsidyRepaymentRate());
        if (req.getOutstandingDebtAmount() != null) entity.setOutstandingDebtAmount(req.getOutstandingDebtAmount());
        if (req.getComplianceViolationCount() != null) entity.setComplianceViolationCount(req.getComplianceViolationCount());
        if (req.getOrganicCertified() != null) entity.setOrganicCertified(req.getOrganicCertified());
        if (req.getExportCapable() != null) entity.setExportCapable(req.getExportCapable());
        entity.setContactEmail(req.getContactEmail());
        entity.setContactPhone(req.getContactPhone());
        return entity;
    }
}

package kz.retker.api.dto;

import kz.retker.api.models.Applicant;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ApplicantResponse {
    private Long id;
    private String businessName;
    private String iin;
    private String region;
    private String district;
    private String farmType;
    private Double landAreaHectares;
    private Integer yearsInOperation;
    private Integer employeeCount;
    private Double annualRevenue;
    private Integer livestockCount;
    private Double cropYieldTonnes;
    private Boolean hasIrrigation;
    private Integer modernEquipmentCount;
    private Integer previousSubsidyCount;
    private Double previousSubsidyTotalAmount;
    private Double previousSubsidyRepaymentRate;
    private Double outstandingDebtAmount;
    private Integer complianceViolationCount;
    private Boolean organicCertified;
    private Boolean exportCapable;
    private String contactEmail;
    private String contactPhone;
    private LocalDateTime createdAt;

    public static ApplicantResponse from(Applicant a) {
        return ApplicantResponse.builder()
                .id(a.getId())
                .businessName(a.getBusinessName())
                .iin(a.getIin())
                .region(a.getRegion())
                .district(a.getDistrict())
                .farmType(a.getFarmType().name())
                .landAreaHectares(a.getLandAreaHectares())
                .yearsInOperation(a.getYearsInOperation())
                .employeeCount(a.getEmployeeCount())
                .annualRevenue(a.getAnnualRevenue())
                .livestockCount(a.getLivestockCount())
                .cropYieldTonnes(a.getCropYieldTonnes())
                .hasIrrigation(a.getHasIrrigation())
                .modernEquipmentCount(a.getModernEquipmentCount())
                .previousSubsidyCount(a.getPreviousSubsidyCount())
                .previousSubsidyTotalAmount(a.getPreviousSubsidyTotalAmount())
                .previousSubsidyRepaymentRate(a.getPreviousSubsidyRepaymentRate())
                .outstandingDebtAmount(a.getOutstandingDebtAmount())
                .complianceViolationCount(a.getComplianceViolationCount())
                .organicCertified(a.getOrganicCertified())
                .exportCapable(a.getExportCapable())
                .contactEmail(a.getContactEmail())
                .contactPhone(a.getContactPhone())
                .createdAt(a.getCreatedAt())
                .build();
    }
}

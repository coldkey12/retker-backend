package kz.retker.api.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ApplicantRequest {
    @NotBlank
    private String businessName;

    @NotBlank
    @Size(min = 12, max = 12)
    private String iin;

    @NotBlank
    private String region;

    private String district;

    @NotBlank
    private String farmType;

    @NotNull
    @Positive
    private Double landAreaHectares;

    @NotNull
    @Min(0)
    private Integer yearsInOperation;

    @NotNull
    @Min(0)
    private Integer employeeCount;

    @NotNull
    @Min(0)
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
}

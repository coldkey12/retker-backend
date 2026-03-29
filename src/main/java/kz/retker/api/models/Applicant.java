package kz.retker.api.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "applicants")
@Getter
@Setter
@NoArgsConstructor
public class Applicant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String businessName;

    @Column(nullable = false, unique = true, length = 12)
    private String iin;

    @Column(nullable = false)
    private String region;

    private String district;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FarmType farmType;

    @Column(nullable = false)
    private Double landAreaHectares;

    @Column(nullable = false)
    private Integer yearsInOperation;

    @Column(nullable = false)
    private Integer employeeCount;

    @Column(nullable = false)
    private Double annualRevenue;

    private Integer livestockCount;

    private Double cropYieldTonnes;

    @Column(nullable = false)
    private Boolean hasIrrigation = false;

    @Column(nullable = false)
    private Integer modernEquipmentCount = 0;

    @Column(nullable = false)
    private Integer previousSubsidyCount = 0;

    @Column(nullable = false)
    private Double previousSubsidyTotalAmount = 0.0;

    @Column(nullable = false)
    private Double previousSubsidyRepaymentRate = 1.0;

    @Column(nullable = false)
    private Double outstandingDebtAmount = 0.0;

    @Column(nullable = false)
    private Integer complianceViolationCount = 0;

    @Column(nullable = false)
    private Boolean organicCertified = false;

    @Column(nullable = false)
    private Boolean exportCapable = false;

    private String contactEmail;

    private String contactPhone;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}

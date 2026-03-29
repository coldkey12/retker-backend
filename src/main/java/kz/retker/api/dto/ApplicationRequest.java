package kz.retker.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ApplicationRequest {
    @NotNull
    private Long applicantId;

    @NotBlank
    private String programName;

    @NotNull
    @Positive
    private Double requestedAmount;

    private String purpose;
    private String plannedUsage;
}

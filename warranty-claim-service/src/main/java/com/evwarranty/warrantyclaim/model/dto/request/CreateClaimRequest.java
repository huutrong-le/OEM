package com.evwarranty.warrantyclaim.model.dto.request;

import com.evwarranty.warrantyclaim.model.enums.FaultCategory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateClaimRequest {

    @NotNull(message = "Vehicle ID is required")
    @Positive(message = "Vehicle ID must be positive")
    private Long vehicleId;

    @NotBlank(message = "Vehicle VIN is required")
    @Size(min = 17, max = 17, message = "VIN must be exactly 17 characters")
    @Pattern(regexp = "^[A-HJ-NPR-Z0-9]{17}$", message = "Invalid VIN format")
    private String vehicleVin;

    @NotNull(message = "Service center ID is required")
    @Positive(message = "Service center ID must be positive")
    private Long serviceCenterId;

    @NotBlank(message = "Service center name is required")
    @Size(max = 255, message = "Service center name too long")
    private String serviceCenterName;

    @NotBlank(message = "Fault description is required")
    @Size(min = 20, max = 5000, message = "Fault description must be between 20 and 5000 characters")
    private String faultDescription;

    @Size(max = 5000, message = "Diagnostic info too long")
    private String diagnosticInfo;

    @NotNull(message = "Fault category is required")
    private FaultCategory faultCategory;

    @NotNull(message = "Estimated cost is required")
    @DecimalMin(value = "0.01", message = "Estimated cost must be greater than 0")
    @DecimalMax(value = "999999.99", message = "Estimated cost too large")
    @Digits(integer = 7, fraction = 2, message = "Invalid cost format")
    private BigDecimal estimatedCost;

    @Size(max = 100, message = "Assigned technician name too long")
    private String assignedTechnician;

    @Valid
    private List<ClaimPartRequest> parts;
}
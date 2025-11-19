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
public class UpdateClaimRequest {

    @Size(min = 20, max = 5000, message = "Fault description must be between 20 and 5000 characters")
    private String faultDescription;

    @Size(max = 5000, message = "Diagnostic info too long")
    private String diagnosticInfo;

    private FaultCategory faultCategory;

    @DecimalMin(value = "0.01", message = "Estimated cost must be greater than 0")
    @Digits(integer = 7, fraction = 2, message = "Invalid cost format")
    private BigDecimal estimatedCost;

    @Size(max = 100, message = "Assigned technician name too long")
    private String assignedTechnician;

    @Valid
    private List<ClaimPartRequest> parts;
}
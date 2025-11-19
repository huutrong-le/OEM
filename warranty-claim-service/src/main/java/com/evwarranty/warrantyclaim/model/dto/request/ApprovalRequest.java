package com.evwarranty.warrantyclaim.model.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalRequest {

    @NotNull(message = "Approved cost is required")
    @DecimalMin(value = "0.01", message = "Approved cost must be greater than 0")
    @DecimalMax(value = "999999.99", message = "Approved cost too large")
    @Digits(integer = 7, fraction = 2, message = "Invalid cost format")
    private BigDecimal approvedCost;

    @Size(max = 1000, message = "Approval notes too long")
    private String approvalNotes;

    @NotBlank(message = "Approver name is required")
    @Size(max = 100, message = "Approver name too long")
    private String approvedBy;
}
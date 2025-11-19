package com.evwarranty.warrantyclaim.model.dto.response;

import com.evwarranty.warrantyclaim.model.enums.ClaimStatus;
import com.evwarranty.warrantyclaim.model.enums.FaultCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimSummaryResponse {

    private Long id;
    private String claimNumber;
    private String vehicleVin;
    private String serviceCenterName;
    private ClaimStatus status;
    private FaultCategory faultCategory;
    private BigDecimal estimatedCost;
    private LocalDateTime submittedDate;
    private LocalDateTime createdAt;
}
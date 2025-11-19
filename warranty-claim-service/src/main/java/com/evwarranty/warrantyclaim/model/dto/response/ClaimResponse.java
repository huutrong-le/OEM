package com.evwarranty.warrantyclaim.model.dto.response;

import com.evwarranty.warrantyclaim.model.enums.ClaimStatus;
import com.evwarranty.warrantyclaim.model.enums.FaultCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimResponse {

    private Long id;
    private String claimNumber;
    private Long vehicleId;
    private String vehicleVin;
    private Long serviceCenterId;
    private String serviceCenterName;
    private String faultDescription;
    private String diagnosticInfo;
    private ClaimStatus status;
    private FaultCategory faultCategory;
    private BigDecimal estimatedCost;
    private BigDecimal approvedCost;
    private String rejectionReason;
    private LocalDateTime submittedDate;
    private LocalDateTime approvedDate;
    private LocalDateTime rejectedDate;
    private LocalDateTime completedDate;
    private String assignedTechnician;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ClaimPartResponse> parts;
    private List<ClaimAttachmentResponse> attachments;
}
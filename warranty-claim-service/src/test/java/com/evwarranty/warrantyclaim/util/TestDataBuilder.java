package com.evwarranty.warrantyclaim.util;

import com.evwarranty.warrantyclaim.model.dto.request.*;
import com.evwarranty.warrantyclaim.model.dto.response.*;
import com.evwarranty.warrantyclaim.model.entity.*;
import com.evwarranty.warrantyclaim.model.enums.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Test Data Builder - Provides reusable test data for warranty claim tests
 * Following Builder pattern for flexibility and readability
 */
public class TestDataBuilder {

    // ================ VALID TEST DATA ================

    public static final String VALID_VIN = "1HGBH41JXMN109186";
    public static final String VALID_VIN_2 = "5YJSA1E14HF212345";
    public static final String VALID_CLAIM_NUMBER = "WC-20241115-000001";
    public static final Long VALID_VEHICLE_ID = 1L;
    public static final Long VALID_SERVICE_CENTER_ID = 100L;
    public static final String VALID_SERVICE_CENTER_NAME = "Tesla Service Center - Downtown";
    public static final String VALID_TECHNICIAN = "John Smith";
    public static final BigDecimal VALID_ESTIMATED_COST = new BigDecimal("5000.00");
    public static final BigDecimal VALID_APPROVED_COST = new BigDecimal("4500.00");
    public static final String VALID_FAULT_DESCRIPTION = "Battery degradation detected - capacity dropped to 75%. Customer reports reduced range and slow charging. Requires diagnostic and possible battery module replacement.";
    public static final String VALID_DIAGNOSTIC_INFO = "Diagnostic code: P0A7F - Battery pack voltage sensor issue. Temperature readings normal. No physical damage visible.";

    // ================ CREATE REQUEST BUILDERS ================

    public static CreateClaimRequest buildValidCreateClaimRequest() {
        return CreateClaimRequest.builder()
                .vehicleId(VALID_VEHICLE_ID)
                .vehicleVin(VALID_VIN)
                .serviceCenterId(VALID_SERVICE_CENTER_ID)
                .serviceCenterName(VALID_SERVICE_CENTER_NAME)
                .faultDescription(VALID_FAULT_DESCRIPTION)
                .diagnosticInfo(VALID_DIAGNOSTIC_INFO)
                .faultCategory(FaultCategory.BATTERY)
                .estimatedCost(VALID_ESTIMATED_COST)
                .assignedTechnician(VALID_TECHNICIAN)
                .parts(buildValidPartRequests())
                .build();
    }

    public static CreateClaimRequest buildMinimalCreateClaimRequest() {
        return CreateClaimRequest.builder()
                .vehicleId(VALID_VEHICLE_ID)
                .vehicleVin(VALID_VIN)
                .serviceCenterId(VALID_SERVICE_CENTER_ID)
                .serviceCenterName(VALID_SERVICE_CENTER_NAME)
                .faultDescription(VALID_FAULT_DESCRIPTION)
                .faultCategory(FaultCategory.BATTERY)
                .estimatedCost(VALID_ESTIMATED_COST)
                .build();
    }

    public static CreateClaimRequest buildInvalidCreateClaimRequest() {
        return CreateClaimRequest.builder()
                .vehicleId(null) // Missing required field
                .vehicleVin("INVALID_VIN") // Invalid VIN format
                .serviceCenterId(-1L) // Negative ID
                .serviceCenterName("")
                .faultDescription("Too short") // Less than 20 chars
                .faultCategory(null)
                .estimatedCost(new BigDecimal("-100")) // Negative cost
                .build();
    }

    public static List<ClaimPartRequest> buildValidPartRequests() {
        List<ClaimPartRequest> parts = new ArrayList<>();
        parts.add(ClaimPartRequest.builder()
                .partCode("BAT-MODULE-2024")
                .partName("Battery Module 85kWh")
                .serialNumber("BAT-SN-20241115-001")
                .partAction(PartAction.REPLACE)
                .quantity(1)
                .unitCost(new BigDecimal("3000.00"))
                .notes("Main battery module replacement")
                .build());
        parts.add(ClaimPartRequest.builder()
                .partCode("SEAL-BAT-001")
                .partName("Battery Seal Kit")
                .serialNumber("SEAL-SN-20241115-002")
                .partAction(PartAction.REPLACE)
                .quantity(1)
                .unitCost(new BigDecimal("150.00"))
                .notes("Battery sealing component")
                .build());
        return parts;
    }

    // ================ UPDATE REQUEST BUILDERS ================

    public static UpdateClaimRequest buildValidUpdateClaimRequest() {
        return UpdateClaimRequest.builder()
                .faultDescription("Updated fault description - additional diagnostics performed showing thermal sensor malfunction")
                .diagnosticInfo("Updated diagnostic: Voltage readings fluctuating between 350-380V. Recommend full battery system inspection.")
                .faultCategory(FaultCategory.BATTERY)
                .estimatedCost(new BigDecimal("5500.00"))
                .assignedTechnician("Jane Doe")
                .parts(buildValidPartRequests())
                .build();
    }

    // ================ APPROVAL/REJECTION BUILDERS ================

    public static ApprovalRequest buildValidApprovalRequest() {
        return ApprovalRequest.builder()
                .approvedCost(VALID_APPROVED_COST)
                .approvedBy("Manager - Mike Wilson")
                .approvalNotes("Approved after review. Cost within warranty limits. Priority repair.")
                .build();
    }

    public static ApprovalRequest buildApprovalRequestWithHigherCost() {
        return ApprovalRequest.builder()
                .approvedCost(new BigDecimal("6000.00")) // Higher than estimated
                .approvedBy("Manager - Mike Wilson")
                .approvalNotes("Approved with increased budget due to additional issues found.")
                .build();
    }

    public static RejectionRequest buildValidRejectionRequest() {
        return RejectionRequest.builder()
                .reason("Claim rejected: Damage caused by customer misuse. Not covered under warranty terms and conditions. Evidence of water damage found.")
                .rejectedBy("Manager - Sarah Johnson")
                .build();
    }

    public static RejectionRequest buildRejectionRequestInsufficientInfo() {
        return RejectionRequest.builder()
                .reason("Insufficient documentation provided. Please submit detailed diagnostic report and photos of damaged components.")
                .rejectedBy("Manager - Sarah Johnson")
                .build();
    }

    // ================ ENTITY BUILDERS ================

    public static WarrantyClaim buildDraftClaim() {
        return WarrantyClaim.builder()
                .id(1L)
                .claimNumber(VALID_CLAIM_NUMBER)
                .vehicleId(VALID_VEHICLE_ID)
                .vehicleVin(VALID_VIN)
                .serviceCenterId(VALID_SERVICE_CENTER_ID)
                .serviceCenterName(VALID_SERVICE_CENTER_NAME)
                .faultDescription(VALID_FAULT_DESCRIPTION)
                .diagnosticInfo(VALID_DIAGNOSTIC_INFO)
                .status(ClaimStatus.DRAFT)
                .faultCategory(FaultCategory.BATTERY)
                .estimatedCost(VALID_ESTIMATED_COST)
                .assignedTechnician(VALID_TECHNICIAN)
                .createdBy("SYSTEM")
                .createdAt(LocalDateTime.now().minusDays(1))
                .updatedAt(LocalDateTime.now().minusDays(1))
                .parts(new ArrayList<>())
                .attachments(new ArrayList<>())
                .history(new ArrayList<>())
                .build();
    }

    public static WarrantyClaim buildSubmittedClaim() {
        WarrantyClaim claim = buildDraftClaim();
        claim.setId(2L);
        claim.setClaimNumber("WC-20241115-000002");
        claim.setStatus(ClaimStatus.SUBMITTED);
        claim.setSubmittedDate(LocalDateTime.now().minusHours(2));
        return claim;
    }

    public static WarrantyClaim buildApprovedClaim() {
        WarrantyClaim claim = buildSubmittedClaim();
        claim.setId(3L);
        claim.setClaimNumber("WC-20241115-000003");
        claim.setStatus(ClaimStatus.APPROVED);
        claim.setApprovedCost(VALID_APPROVED_COST);
        claim.setApprovedDate(LocalDateTime.now().minusHours(1));
        return claim;
    }

    public static WarrantyClaim buildRejectedClaim() {
        WarrantyClaim claim = buildSubmittedClaim();
        claim.setId(4L);
        claim.setClaimNumber("WC-20241115-000004");
        claim.setStatus(ClaimStatus.REJECTED);
        claim.setRejectionReason("Not covered under warranty");
        claim.setRejectedDate(LocalDateTime.now().minusHours(1));
        return claim;
    }

    public static WarrantyClaim buildInProgressClaim() {
        WarrantyClaim claim = buildApprovedClaim();
        claim.setId(5L);
        claim.setClaimNumber("WC-20241115-000005");
        claim.setStatus(ClaimStatus.IN_PROGRESS);
        return claim;
    }

    public static WarrantyClaim buildCompletedClaim() {
        WarrantyClaim claim = buildInProgressClaim();
        claim.setId(6L);
        claim.setClaimNumber("WC-20241115-000006");
        claim.setStatus(ClaimStatus.COMPLETED);
        claim.setCompletedDate(LocalDateTime.now());
        return claim;
    }

    // ================ RESPONSE BUILDERS ================

    public static VehicleResponse buildValidVehicleResponse() {
        return VehicleResponse.builder()
                .id(VALID_VEHICLE_ID)
                .vin(VALID_VIN)
                .manufacturer("Tesla")
                .model("Model 3")
                .manufacturingYear(2023)
                .batteryCapacity(75.0)
                .motorPower(283.0)
                .warrantyStartDate(LocalDateTime.now().minusYears(1))
                .warrantyEndDate(LocalDateTime.now().plusYears(2))
                .status("ACTIVE")
                .customerName("John Doe")
                .customerEmail("john.doe@email.com")
                .customerPhone("+1-555-0123")
                .build();
    }

    public static VehicleResponse buildExpiredWarrantyVehicleResponse() {
        return VehicleResponse.builder()
                .id(VALID_VEHICLE_ID)
                .vin(VALID_VIN)
                .manufacturer("Tesla")
                .model("Model S")
                .manufacturingYear(2018)
                .batteryCapacity(85.0)
                .motorPower(310.0)
                .warrantyStartDate(LocalDateTime.now().minusYears(5))
                .warrantyEndDate(LocalDateTime.now().minusYears(2))
                .status("EXPIRED")
                .customerName("Jane Smith")
                .customerEmail("jane.smith@email.com")
                .customerPhone("+1-555-0456")
                .build();
    }

    public static ClaimResponse buildClaimResponse(WarrantyClaim claim) {
        return ClaimResponse.builder()
                .id(claim.getId())
                .claimNumber(claim.getClaimNumber())
                .vehicleId(claim.getVehicleId())
                .vehicleVin(claim.getVehicleVin())
                .serviceCenterId(claim.getServiceCenterId())
                .serviceCenterName(claim.getServiceCenterName())
                .faultDescription(claim.getFaultDescription())
                .diagnosticInfo(claim.getDiagnosticInfo())
                .status(claim.getStatus())
                .faultCategory(claim.getFaultCategory())
                .estimatedCost(claim.getEstimatedCost())
                .approvedCost(claim.getApprovedCost())
                .rejectionReason(claim.getRejectionReason())
                .submittedDate(claim.getSubmittedDate())
                .approvedDate(claim.getApprovedDate())
                .rejectedDate(claim.getRejectedDate())
                .completedDate(claim.getCompletedDate())
                .assignedTechnician(claim.getAssignedTechnician())
                .createdAt(claim.getCreatedAt())
                .updatedAt(claim.getUpdatedAt())
                .build();
    }

    // ================ CLAIM PART BUILDERS ================

    public static ClaimPart buildClaimPart(WarrantyClaim claim) {
        return ClaimPart.builder()
                .id(1L)
                .warrantyClaim(claim)
                .partCode("BAT-MODULE-2024")
                .partName("Battery Module 85kWh")
                .serialNumber("BAT-SN-20241115-001")
                .partAction(PartAction.REPLACE)
                .quantity(1)
                .unitCost(new BigDecimal("3000.00"))
                .notes("Main battery module replacement")
                .build();
    }

    // ================ ATTACHMENT BUILDERS ================

    public static ClaimAttachment buildClaimAttachment(WarrantyClaim claim) {
        return ClaimAttachment.builder()
                .id(1L)
                .warrantyClaim(claim)
                .fileName("diagnostic_report.pdf")
                .fileType("application/pdf")
                .fileSize(2048000L)
                .fileUrl("https://storage.example.com/claims/1/diagnostic_report.pdf")
                .uploadedBy("SYSTEM")
                .uploadedAt(LocalDateTime.now())
                .build();
    }

    // ================ HISTORY BUILDERS ================

    public static ClaimHistory buildClaimHistory(WarrantyClaim claim, ClaimStatus fromStatus, ClaimStatus toStatus) {
        return ClaimHistory.builder()
                .id(1L)
                .warrantyClaim(claim)
                .previousStatus(fromStatus)
                .newStatus(toStatus)
                .action("Status transition")
                .notes("Status changed from " + fromStatus + " to " + toStatus)
                .changedBy("SYSTEM")
                .changedAt(LocalDateTime.now())
                .build();
    }

    // ================ MULTIPLE CLAIMS BUILDERS ================

    public static List<WarrantyClaim> buildMultipleClaims(int count) {
        List<WarrantyClaim> claims = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            WarrantyClaim claim = buildDraftClaim();
            claim.setId((long) i);
            claim.setClaimNumber("WC-20241115-" + String.format("%06d", i));
            claims.add(claim);
        }
        return claims;
    }

    public static List<WarrantyClaim> buildClaimsWithDifferentStatuses() {
        List<WarrantyClaim> claims = new ArrayList<>();
        claims.add(buildDraftClaim());
        claims.add(buildSubmittedClaim());
        claims.add(buildApprovedClaim());
        claims.add(buildRejectedClaim());
        claims.add(buildInProgressClaim());
        claims.add(buildCompletedClaim());
        return claims;
    }
}


package com.evwarranty.warrantyclaim.service.impl;

import com.evwarranty.warrantyclaim.client.VehicleServiceClient;
import com.evwarranty.warrantyclaim.exception.*;
import com.evwarranty.warrantyclaim.model.dto.request.*;
import com.evwarranty.warrantyclaim.model.dto.response.*;
import com.evwarranty.warrantyclaim.model.entity.*;
import com.evwarranty.warrantyclaim.model.enums.ClaimStatus;
import com.evwarranty.warrantyclaim.model.enums.FaultCategory;
import com.evwarranty.warrantyclaim.repository.*;
import com.evwarranty.warrantyclaim.service.EventPublisher;
import com.evwarranty.warrantyclaim.service.WarrantyClaimService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class WarrantyClaimServiceImpl implements WarrantyClaimService {

    private static final Logger log = LoggerFactory.getLogger(WarrantyClaimServiceImpl.class);

    private final WarrantyClaimRepository claimRepository;
    private final ClaimPartRepository partRepository;
    private final ClaimHistoryRepository historyRepository;
    private final VehicleServiceClient vehicleServiceClient;
    private final EventPublisher eventPublisher;

    public WarrantyClaimServiceImpl(WarrantyClaimRepository claimRepository, ClaimPartRepository partRepository, ClaimHistoryRepository historyRepository, VehicleServiceClient vehicleServiceClient, EventPublisher eventPublisher) {
        this.claimRepository = claimRepository;
        this.partRepository = partRepository;
        this.historyRepository = historyRepository;
        this.vehicleServiceClient = vehicleServiceClient;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public ClaimResponse createClaim(CreateClaimRequest request) {
        log.info("Creating warranty claim for vehicle VIN: {}", request.getVehicleVin());

        // Validate vehicle exists and is under warranty
        validateVehicle(request.getVehicleId(), request.getVehicleVin());

        // Generate unique claim number
        String claimNumber = generateClaimNumber();

        // Create claim entity
        WarrantyClaim claim = WarrantyClaim.builder()
                .claimNumber(claimNumber)
                .vehicleId(request.getVehicleId())
                .vehicleVin(request.getVehicleVin())
                .serviceCenterId(request.getServiceCenterId())
                .serviceCenterName(request.getServiceCenterName())
                .faultDescription(request.getFaultDescription())
                .diagnosticInfo(request.getDiagnosticInfo())
                .faultCategory(request.getFaultCategory())
                .estimatedCost(request.getEstimatedCost())
                .assignedTechnician(request.getAssignedTechnician())
                .status(ClaimStatus.DRAFT)
                .createdBy("SYSTEM") // TODO: Get from security context
                .build();

        // Add parts if provided
        if (request.getParts() != null && !request.getParts().isEmpty()) {
            request.getParts().forEach(partRequest -> {
                ClaimPart part = mapToPartEntity(partRequest);
                claim.addPart(part);
            });
        }

        // Save claim
        WarrantyClaim savedClaim = claimRepository.save(claim);

        // Add history entry
        addHistoryEntry(savedClaim, null, ClaimStatus.DRAFT, "Claim created", "SYSTEM");

        log.info("Warranty claim created successfully with number: {}", claimNumber);

        return mapToResponse(savedClaim);
    }

    @Override
    public ClaimResponse updateClaim(Long claimId, UpdateClaimRequest request) {
        log.info("Updating warranty claim ID: {}", claimId);

        WarrantyClaim claim = findClaimById(claimId);

        // Only DRAFT claims can be updated
        if (!claim.isEditable()) {
            throw new InvalidClaimException(
                    "Only DRAFT claims can be updated. Current status: " + claim.getStatus()
            );
        }

        // Update fields
        if (request.getFaultDescription() != null) {
            claim.setFaultDescription(request.getFaultDescription());
        }
        if (request.getDiagnosticInfo() != null) {
            claim.setDiagnosticInfo(request.getDiagnosticInfo());
        }
        if (request.getFaultCategory() != null) {
            claim.setFaultCategory(request.getFaultCategory());
        }
        if (request.getEstimatedCost() != null) {
            claim.setEstimatedCost(request.getEstimatedCost());
        }
        if (request.getAssignedTechnician() != null) {
            claim.setAssignedTechnician(request.getAssignedTechnician());
        }

        // Update parts if provided
        if (request.getParts() != null) {
            // Remove existing parts
            partRepository.deleteByWarrantyClaimId(claimId);
            claim.getParts().clear();

            // Add new parts
            request.getParts().forEach(partRequest -> {
                ClaimPart part = mapToPartEntity(partRequest);
                claim.addPart(part);
            });
        }

        claim.setUpdatedBy("SYSTEM"); // TODO: Get from security context

        WarrantyClaim updatedClaim = claimRepository.save(claim);

        // Add history entry
        addHistoryEntry(updatedClaim, ClaimStatus.DRAFT, ClaimStatus.DRAFT, "Claim updated", "SYSTEM");

        log.info("Warranty claim updated successfully: {}", claim.getClaimNumber());

        return mapToResponse(updatedClaim);
    }

    @Override
    public void deleteClaim(Long claimId) {
        log.info("Deleting warranty claim ID: {}", claimId);

        WarrantyClaim claim = findClaimById(claimId);

        // Only DRAFT claims can be deleted
        if (claim.getStatus() != ClaimStatus.DRAFT) {
            throw new InvalidClaimException(
                    "Only DRAFT claims can be deleted. Current status: " + claim.getStatus()
            );
        }

        claimRepository.delete(claim);

        log.info("Warranty claim deleted successfully: {}", claim.getClaimNumber());
    }

    @Override
    public ClaimResponse submitClaim(Long claimId) {
        log.info("Submitting warranty claim ID: {}", claimId);

        WarrantyClaim claim = findClaimById(claimId);

        // Validate claim can be submitted
        if (!claim.canBeSubmitted()) {
            throw new InvalidClaimException(
                    "Claim cannot be submitted. Please ensure all required information is provided."
            );
        }

        // Update status
        ClaimStatus previousStatus = claim.getStatus();
        claim.setStatus(ClaimStatus.SUBMITTED);
        claim.setSubmittedDate(LocalDateTime.now());
        claim.setUpdatedBy("SYSTEM");

        WarrantyClaim updatedClaim = claimRepository.save(claim);

        // Add history entry
        addHistoryEntry(updatedClaim, previousStatus, ClaimStatus.SUBMITTED,
                "Claim submitted to EVM for review", "SYSTEM");

        // Publish event to notify EVM
        eventPublisher.publishClaimSubmittedEvent(updatedClaim);

        log.info("Warranty claim submitted successfully: {}", claim.getClaimNumber());

        return mapToResponse(updatedClaim);
    }

    @Override
    public ClaimResponse approveClaim(Long claimId, ApprovalRequest request) {
        log.info("Approving warranty claim ID: {}", claimId);

        WarrantyClaim claim = findClaimById(claimId);

        // Validate claim can be approved
        if (!claim.canBeApproved()) {
            throw new InvalidClaimException(
                    "Claim cannot be approved. Current status: " + claim.getStatus()
            );
        }

        // Validate approved cost
        if (request.getApprovedCost().compareTo(claim.getEstimatedCost()) > 0) {
            log.warn("Approved cost ({}) is greater than estimated cost ({})",
                    request.getApprovedCost(), claim.getEstimatedCost());
        }

        // Update status
        ClaimStatus previousStatus = claim.getStatus();
        claim.setStatus(ClaimStatus.APPROVED);
        claim.setApprovedCost(request.getApprovedCost());
        claim.setApprovedDate(LocalDateTime.now());
        claim.setUpdatedBy(request.getApprovedBy());

        WarrantyClaim updatedClaim = claimRepository.save(claim);

        // Add history entry
        addHistoryEntry(updatedClaim, previousStatus, ClaimStatus.APPROVED,
                "Claim approved with cost: " + request.getApprovedCost() +
                        (request.getApprovalNotes() != null ? ". Notes: " + request.getApprovalNotes() : ""),
                request.getApprovedBy());

        // Publish event
        eventPublisher.publishClaimApprovedEvent(updatedClaim);

        log.info("Warranty claim approved successfully: {}", claim.getClaimNumber());

        return mapToResponse(updatedClaim);
    }

    @Override
    public ClaimResponse rejectClaim(Long claimId, RejectionRequest request) {
        log.info("Rejecting warranty claim ID: {}", claimId);

        WarrantyClaim claim = findClaimById(claimId);

        // Validate claim can be rejected
        if (!claim.canBeRejected()) {
            throw new InvalidClaimException(
                    "Claim cannot be rejected. Current status: " + claim.getStatus()
            );
        }

        // Update status
        ClaimStatus previousStatus = claim.getStatus();
        claim.setStatus(ClaimStatus.REJECTED);
        claim.setRejectionReason(request.getReason());
        claim.setRejectedDate(LocalDateTime.now());
        claim.setUpdatedBy(request.getRejectedBy());

        WarrantyClaim updatedClaim = claimRepository.save(claim);

        // Add history entry
        addHistoryEntry(updatedClaim, previousStatus, ClaimStatus.REJECTED,
                "Claim rejected. Reason: " + request.getReason(),
                request.getRejectedBy());

        // Publish event
        eventPublisher.publishClaimRejectedEvent(updatedClaim);

        log.info("Warranty claim rejected: {}", claim.getClaimNumber());

        return mapToResponse(updatedClaim);
    }

    @Override
    public ClaimResponse startProgress(Long claimId) {
        log.info("Starting progress on warranty claim ID: {}", claimId);

        WarrantyClaim claim = findClaimById(claimId);

        // Only APPROVED claims can be started
        if (claim.getStatus() != ClaimStatus.APPROVED) {
            throw new InvalidClaimException(
                    "Only APPROVED claims can be started. Current status: " + claim.getStatus()
            );
        }

        // Update status
        ClaimStatus previousStatus = claim.getStatus();
        claim.setStatus(ClaimStatus.IN_PROGRESS);
        claim.setUpdatedBy("SYSTEM");

        WarrantyClaim updatedClaim = claimRepository.save(claim);

        // Add history entry
        addHistoryEntry(updatedClaim, previousStatus, ClaimStatus.IN_PROGRESS,
                "Repair work started", "SYSTEM");

        log.info("Warranty claim work started: {}", claim.getClaimNumber());

        return mapToResponse(updatedClaim);
    }

    @Override
    public ClaimResponse completeClaim(Long claimId) {
        log.info("Completing warranty claim ID: {}", claimId);

        WarrantyClaim claim = findClaimById(claimId);

        // Validate claim can be completed
        if (!claim.canBeCompleted()) {
            throw new InvalidClaimException(
                    "Only IN_PROGRESS claims can be completed. Current status: " + claim.getStatus()
            );
        }

        // Update status
        ClaimStatus previousStatus = claim.getStatus();
        claim.setStatus(ClaimStatus.COMPLETED);
        claim.setCompletedDate(LocalDateTime.now());
        claim.setUpdatedBy("SYSTEM");

        WarrantyClaim updatedClaim = claimRepository.save(claim);

        // Add history entry
        addHistoryEntry(updatedClaim, previousStatus, ClaimStatus.COMPLETED,
                "Repair work completed and vehicle delivered", "SYSTEM");

        // Publish event
        eventPublisher.publishClaimCompletedEvent(updatedClaim);

        log.info("Warranty claim completed successfully: {}", claim.getClaimNumber());

        return mapToResponse(updatedClaim);
    }

    @Override
    public ClaimResponse cancelClaim(Long claimId, String reason) {
        log.info("Cancelling warranty claim ID: {}", claimId);

        WarrantyClaim claim = findClaimById(claimId);

        // Cannot cancel COMPLETED claims
        if (claim.getStatus() == ClaimStatus.COMPLETED) {
            throw new InvalidClaimException("Cannot cancel a COMPLETED claim");
        }

        // Update status
        ClaimStatus previousStatus = claim.getStatus();
        claim.setStatus(ClaimStatus.CANCELLED);
        claim.setRejectionReason(reason); // Reuse rejection_reason field
        claim.setUpdatedBy("SYSTEM");

        WarrantyClaim updatedClaim = claimRepository.save(claim);

        // Add history entry
        addHistoryEntry(updatedClaim, previousStatus, ClaimStatus.CANCELLED,
                "Claim cancelled. Reason: " + reason, "SYSTEM");

        log.info("Warranty claim cancelled: {}", claim.getClaimNumber());

        return mapToResponse(updatedClaim);
    }

    @Override
    @Transactional(readOnly = true)
    public ClaimResponse getClaimById(Long claimId) {
        log.debug("Fetching warranty claim by ID: {}", claimId);

        WarrantyClaim claim = findClaimById(claimId);
        return mapToResponse(claim);
    }

    @Override
    @Transactional(readOnly = true)
    public ClaimDetailResponse getClaimDetailById(Long claimId) {
        log.debug("Fetching warranty claim details by ID: {}", claimId);

        WarrantyClaim claim = findClaimById(claimId);

        // Get vehicle details
        VehicleResponse vehicle = vehicleServiceClient.getVehicleById(claim.getVehicleId());

        // Get history
        List<ClaimHistoryResponse> history = historyRepository
                .findByWarrantyClaimIdOrderByChangedAtDesc(claimId)
                .stream()
                .map(this::mapToHistoryResponse)
                .collect(Collectors.toList());

        return ClaimDetailResponse.builder()
                .claim(mapToResponse(claim))
                .vehicle(vehicle)
                .history(history)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ClaimResponse getClaimByNumber(String claimNumber) {
        log.debug("Fetching warranty claim by number: {}", claimNumber);

        WarrantyClaim claim = claimRepository.findByClaimNumber(claimNumber)
                .orElseThrow(() -> new ClaimNotFoundException(
                        "Claim with number " + claimNumber + " not found"
                ));

        return mapToResponse(claim);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getAllClaims() {
        log.debug("Fetching all warranty claims");

        return claimRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClaimSummaryResponse> getClaimsSummary(Pageable pageable) {
        log.debug("Fetching warranty claims summary with pagination");

        return claimRepository.findAll(pageable)
                .map(this::mapToSummaryResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getClaimsByVehicle(Long vehicleId) {
        log.debug("Fetching claims for vehicle ID: {}", vehicleId);

        return claimRepository.findByVehicleId(vehicleId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getClaimsByServiceCenter(Long serviceCenterId) {
        log.debug("Fetching claims for service center ID: {}", serviceCenterId);

        return claimRepository.findByServiceCenterId(serviceCenterId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getClaimsByStatus(ClaimStatus status) {
        log.debug("Fetching claims by status: {}", status);

        return claimRepository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getClaimsByFaultCategory(FaultCategory faultCategory) {
        log.debug("Fetching claims by fault category: {}", faultCategory);

        return claimRepository.findByFaultCategory(faultCategory).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getClaimsByTechnician(String technicianName) {
        log.debug("Fetching claims by technician: {}", technicianName);

        return claimRepository.findByAssignedTechnician(technicianName).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getPendingClaims() {
        log.debug("Fetching pending claims");

        return claimRepository.findPendingClaims().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getOverdueClaims(int daysOverdue) {
        log.debug("Fetching overdue claims (more than {} days)", daysOverdue);

        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysOverdue);

        return claimRepository.findOverdueClaims(cutoffDate).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getHighValueClaims(BigDecimal threshold) {
        log.debug("Fetching high value claims (threshold: {})", threshold);

        return claimRepository.findHighValueClaims(threshold).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClaimSummaryResponse> searchClaims(String keyword, Pageable pageable) {
        log.debug("Searching claims with keyword: {}", keyword);

        return claimRepository.searchClaims(keyword, pageable)
                .map(this::mapToSummaryResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countClaimsByStatus(ClaimStatus status) {
        return claimRepository.countByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countClaimsByServiceCenter(Long serviceCenterId) {
        return claimRepository.countByServiceCenterId(serviceCenterId);
    }

    // ============= PRIVATE HELPER METHODS =============

    private WarrantyClaim findClaimById(Long claimId) {
        return claimRepository.findById(claimId)
                .orElseThrow(() -> new ClaimNotFoundException(
                        "Claim with ID " + claimId + " not found"
                ));
    }

    private void validateVehicle(Long vehicleId, String vin) {
        try {
            VehicleResponse vehicle = vehicleServiceClient.getVehicleById(vehicleId);

            // Validate VIN matches
            if (!vehicle.getVin().equals(vin)) {
                throw new InvalidClaimException(
                        "VIN mismatch. Provided: " + vin + ", Expected: " + vehicle.getVin()
                );
            }

            // Check warranty is still valid
            if (vehicle.getWarrantyEndDate().isBefore(LocalDateTime.now())) {
                throw new InvalidClaimException(
                        "Vehicle warranty has expired on " + vehicle.getWarrantyEndDate()
                );
            }

        } catch (Exception e) {
            log.error("Failed to validate vehicle", e);
            throw new VehicleServiceException("Failed to validate vehicle: " + e.getMessage());
        }
    }

    private String generateClaimNumber() {
        String prefix = "WC";
        String date = LocalDateTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")
        );
        String random = UUID.randomUUID().toString()
                .substring(0, 8)
                .toUpperCase();

        String claimNumber = prefix + "-" + date + "-" + random;

        // Ensure uniqueness
        while (claimRepository.existsByClaimNumber(claimNumber)) {
            random = UUID.randomUUID().toString()
                    .substring(0, 8)
                    .toUpperCase();
            claimNumber = prefix + "-" + date + "-" + random;
        }

        return claimNumber;
    }

    private void addHistoryEntry(WarrantyClaim claim, ClaimStatus previousStatus,
                                 ClaimStatus newStatus, String action, String changedBy) {
        ClaimHistory history = ClaimHistory.builder()
                .warrantyClaim(claim)
                .previousStatus(previousStatus)
                .newStatus(newStatus)
                .action(action)
                .changedBy(changedBy)
                .build();

        claim.addHistoryEntry(history);
        historyRepository.save(history);
    }

    private ClaimPart mapToPartEntity(ClaimPartRequest request) {
        return ClaimPart.builder()
                .partCode(request.getPartCode())
                .partName(request.getPartName())
                .serialNumber(request.getSerialNumber())
                .quantity(request.getQuantity())
                .unitCost(request.getUnitCost())
                .partAction(request.getPartAction())
                .notes(request.getNotes())
                .build();
    }

    private ClaimResponse mapToResponse(WarrantyClaim claim) {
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
                .createdBy(claim.getCreatedBy())
                .updatedBy(claim.getUpdatedBy())
                .createdAt(claim.getCreatedAt())
                .updatedAt(claim.getUpdatedAt())
                .parts(claim.getParts().stream()
                        .map(this::mapToPartResponse)
                        .collect(Collectors.toList()))
                .attachments(claim.getAttachments().stream()
                        .map(this::mapToAttachmentResponse)
                        .collect(Collectors.toList()))
                .build();
    }

    private ClaimSummaryResponse mapToSummaryResponse(WarrantyClaim claim) {
        return ClaimSummaryResponse.builder()
                .id(claim.getId())
                .claimNumber(claim.getClaimNumber())
                .vehicleVin(claim.getVehicleVin())
                .serviceCenterName(claim.getServiceCenterName())
                .status(claim.getStatus())
                .faultCategory(claim.getFaultCategory())
                .estimatedCost(claim.getEstimatedCost())
                .submittedDate(claim.getSubmittedDate())
                .createdAt(claim.getCreatedAt())
                .build();
    }

    private ClaimPartResponse mapToPartResponse(ClaimPart part) {
        return ClaimPartResponse.builder()
                .id(part.getId())
                .partCode(part.getPartCode())
                .partName(part.getPartName())
                .serialNumber(part.getSerialNumber())
                .quantity(part.getQuantity())
                .unitCost(part.getUnitCost())
                .totalCost(part.getTotalCost())
                .partAction(part.getPartAction())
                .notes(part.getNotes())
                .createdAt(part.getCreatedAt())
                .build();
    }

    private ClaimAttachmentResponse mapToAttachmentResponse(ClaimAttachment attachment) {
        return ClaimAttachmentResponse.builder()
                .id(attachment.getId())
                .fileName(attachment.getFileName())
                .fileType(attachment.getFileType())
                .fileUrl(attachment.getFileUrl())
                .fileSize(attachment.getFileSize())
                .attachmentType(attachment.getAttachmentType())
                .description(attachment.getDescription())
                .uploadedAt(attachment.getUploadedAt())
                .uploadedBy(attachment.getUploadedBy())
                .build();
    }

    private ClaimHistoryResponse mapToHistoryResponse(ClaimHistory history) {
        return ClaimHistoryResponse.builder()
                .id(history.getId())
                .previousStatus(history.getPreviousStatus())
                .newStatus(history.getNewStatus())
                .action(history.getAction())
                .notes(history.getNotes())
                .changedBy(history.getChangedBy())
                .changedAt(history.getChangedAt())
                .build();
    }
}
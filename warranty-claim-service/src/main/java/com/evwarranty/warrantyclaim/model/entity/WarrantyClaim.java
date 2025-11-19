package com.evwarranty.warrantyclaim.model.entity;

import com.evwarranty.warrantyclaim.model.enums.ClaimStatus;
import com.evwarranty.warrantyclaim.model.enums.FaultCategory;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "warranty_claims")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WarrantyClaim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "claim_number", unique = true, nullable = false, length = 50)
    private String claimNumber;

    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;

    @Column(name = "vehicle_vin", nullable = false, length = 17)
    private String vehicleVin;

    @Column(name = "service_center_id", nullable = false)
    private Long serviceCenterId;

    @Column(name = "service_center_name", nullable = false)
    private String serviceCenterName;

    @Column(name = "fault_description", nullable = false, columnDefinition = "TEXT")
    private String faultDescription;

    @Column(name = "diagnostic_info", columnDefinition = "TEXT")
    private String diagnosticInfo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    @Builder.Default
    private ClaimStatus status = ClaimStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "fault_category", nullable = false, length = 50)
    private FaultCategory faultCategory;

    @Column(name = "estimated_cost", precision = 10, scale = 2)
    private BigDecimal estimatedCost;

    @Column(name = "approved_cost", precision = 10, scale = 2)
    private BigDecimal approvedCost;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "submitted_date")
    private LocalDateTime submittedDate;

    @Column(name = "approved_date")
    private LocalDateTime approvedDate;

    @Column(name = "rejected_date")
    private LocalDateTime rejectedDate;

    @Column(name = "completed_date")
    private LocalDateTime completedDate;

    @Column(name = "assigned_technician", length = 100)
    private String assignedTechnician;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "warrantyClaim", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ClaimPart> parts = new ArrayList<>();

    @OneToMany(mappedBy = "warrantyClaim", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ClaimAttachment> attachments = new ArrayList<>();

    @OneToMany(mappedBy = "warrantyClaim", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ClaimHistory> history = new ArrayList<>();

    // Helper methods
    public void addPart(ClaimPart part) {
        parts.add(part);
        part.setWarrantyClaim(this);
    }

    public void removePart(ClaimPart part) {
        parts.remove(part);
        part.setWarrantyClaim(null);
    }

    public void addAttachment(ClaimAttachment attachment) {
        attachments.add(attachment);
        attachment.setWarrantyClaim(this);
    }

    public void removeAttachment(ClaimAttachment attachment) {
        attachments.remove(attachment);
        attachment.setWarrantyClaim(null);
    }

    public void addHistoryEntry(ClaimHistory historyEntry) {
        history.add(historyEntry);
        historyEntry.setWarrantyClaim(this);
    }

    // Business logic methods
    public boolean canBeSubmitted() {
        return status == ClaimStatus.DRAFT &&
                faultDescription != null &&
                !faultDescription.isBlank() &&
                estimatedCost != null &&
                estimatedCost.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean canBeApproved() {
        return status == ClaimStatus.SUBMITTED ||
                status == ClaimStatus.UNDER_REVIEW;
    }

    public boolean canBeRejected() {
        return status == ClaimStatus.SUBMITTED ||
                status == ClaimStatus.UNDER_REVIEW;
    }

    public boolean canBeCompleted() {
        return status == ClaimStatus.IN_PROGRESS;
    }

    public boolean isEditable() {
        return status == ClaimStatus.DRAFT;
    }
}
package com.evwarranty.warrantyclaim.repository;

import com.evwarranty.warrantyclaim.model.entity.WarrantyClaim;
import com.evwarranty.warrantyclaim.model.enums.ClaimStatus;
import com.evwarranty.warrantyclaim.model.enums.FaultCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WarrantyClaimRepository extends JpaRepository<WarrantyClaim, Long> {

    /**
     * Find claim by claim number
     */
    Optional<WarrantyClaim> findByClaimNumber(String claimNumber);

    /**
     * Check if claim number exists
     */
    boolean existsByClaimNumber(String claimNumber);

    /**
     * Find all claims for a specific vehicle
     */
    List<WarrantyClaim> findByVehicleId(Long vehicleId);

    /**
     * Find all claims for a specific vehicle with pagination
     */
    Page<WarrantyClaim> findByVehicleId(Long vehicleId, Pageable pageable);

    /**
     * Find all claims by service center
     */
    List<WarrantyClaim> findByServiceCenterId(Long serviceCenterId);

    /**
     * Find all claims by service center with pagination
     */
    Page<WarrantyClaim> findByServiceCenterId(Long serviceCenterId, Pageable pageable);

    /**
     * Find all claims by status
     */
    List<WarrantyClaim> findByStatus(ClaimStatus status);

    /**
     * Find all claims by status with pagination
     */
    Page<WarrantyClaim> findByStatus(ClaimStatus status, Pageable pageable);

    /**
     * Find claims by status and service center
     */
    @Query("SELECT c FROM WarrantyClaim c WHERE c.status = :status AND c.serviceCenterId = :serviceCenterId")
    List<WarrantyClaim> findByStatusAndServiceCenter(
            @Param("status") ClaimStatus status,
            @Param("serviceCenterId") Long serviceCenterId
    );

    /**
     * Find claims by fault category
     */
    List<WarrantyClaim> findByFaultCategory(FaultCategory faultCategory);

    /**
     * Find claims submitted within date range
     */
    @Query("SELECT c FROM WarrantyClaim c WHERE c.submittedDate BETWEEN :startDate AND :endDate")
    List<WarrantyClaim> findBySubmittedDateBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    /**
     * Find pending claims (submitted but not yet approved/rejected)
     */
    @Query("SELECT c FROM WarrantyClaim c WHERE c.status IN ('SUBMITTED', 'UNDER_REVIEW')")
    List<WarrantyClaim> findPendingClaims();

    /**
     * Find overdue claims (submitted more than X days ago and still pending)
     */
    @Query("SELECT c FROM WarrantyClaim c WHERE c.status IN ('SUBMITTED', 'UNDER_REVIEW') " +
            "AND c.submittedDate < :cutoffDate")
    List<WarrantyClaim> findOverdueClaims(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Count claims by status
     */
    Long countByStatus(ClaimStatus status);

    /**
     * Count claims by service center
     */
    Long countByServiceCenterId(Long serviceCenterId);

    /**
     * Find claims with estimated cost greater than threshold
     */
    @Query("SELECT c FROM WarrantyClaim c WHERE c.estimatedCost > :threshold")
    List<WarrantyClaim> findHighValueClaims(@Param("threshold") java.math.BigDecimal threshold);

    /**
     * Get claims statistics by fault category
     */
    @Query("SELECT c.faultCategory, COUNT(c) FROM WarrantyClaim c GROUP BY c.faultCategory")
    List<Object[]> getClaimStatisticsByFaultCategory();

    /**
     * Find claims by assigned technician
     */
    List<WarrantyClaim> findByAssignedTechnician(String technicianName);

    /**
     * Search claims (for admin dashboard)
     */
    @Query("SELECT c FROM WarrantyClaim c WHERE " +
            "LOWER(c.claimNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.vehicleVin) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.faultDescription) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<WarrantyClaim> searchClaims(@Param("keyword") String keyword, Pageable pageable);
}
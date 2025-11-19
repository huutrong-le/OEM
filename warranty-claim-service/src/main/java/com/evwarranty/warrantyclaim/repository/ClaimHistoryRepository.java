package com.evwarranty.warrantyclaim.repository;

import com.evwarranty.warrantyclaim.model.entity.ClaimHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ClaimHistoryRepository extends JpaRepository<ClaimHistory, Long> {

    /**
     * Find all history entries for a claim
     */
    List<ClaimHistory> findByWarrantyClaimIdOrderByChangedAtDesc(Long claimId);

    /**
     * Find history by user
     */
    List<ClaimHistory> findByChangedBy(String changedBy);

    /**
     * Find history within date range
     */
    List<ClaimHistory> findByChangedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
}
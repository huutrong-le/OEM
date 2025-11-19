package com.evwarranty.warrantyclaim.repository;

import com.evwarranty.warrantyclaim.model.entity.ClaimPart;
import com.evwarranty.warrantyclaim.model.enums.PartAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClaimPartRepository extends JpaRepository<ClaimPart, Long> {

    /**
     * Find all parts for a claim
     */
    List<ClaimPart> findByWarrantyClaimId(Long claimId);

    /**
     * Find parts by part code
     */
    List<ClaimPart> findByPartCode(String partCode);

    /**
     * Find parts by action type
     */
    List<ClaimPart> findByPartAction(PartAction partAction);

    /**
     * Get most frequently replaced parts
     */
    @Query("SELECT p.partCode, p.partName, COUNT(p) as count " +
            "FROM ClaimPart p WHERE p.partAction = 'REPLACE' " +
            "GROUP BY p.partCode, p.partName ORDER BY count DESC")
    List<Object[]> getMostReplacedParts();

    /**
     * Delete all parts for a claim
     */
    void deleteByWarrantyClaimId(Long claimId);
}
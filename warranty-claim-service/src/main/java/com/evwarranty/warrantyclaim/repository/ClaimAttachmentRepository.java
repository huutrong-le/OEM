package com.evwarranty.warrantyclaim.repository;

import com.evwarranty.warrantyclaim.model.entity.ClaimAttachment;
import com.evwarranty.warrantyclaim.model.entity.ClaimAttachment.AttachmentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClaimAttachmentRepository extends JpaRepository<ClaimAttachment, Long> {

    /**
     * Find all attachments for a claim
     */
    List<ClaimAttachment> findByWarrantyClaimId(Long claimId);

    /**
     * Find attachments by type
     */
    List<ClaimAttachment> findByAttachmentType(AttachmentType attachmentType);

    /**
     * Find attachments by uploader
     */
    List<ClaimAttachment> findByUploadedBy(String uploadedBy);

    /**
     * Delete all attachments for a claim
     */
    void deleteByWarrantyClaimId(Long claimId);
}
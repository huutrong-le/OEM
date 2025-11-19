package com.evwarranty.warrantyclaim.model.dto.response;

import com.evwarranty.warrantyclaim.model.entity.ClaimAttachment.AttachmentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimAttachmentResponse {

    private Long id;
    private String fileName;
    private String fileType;
    private String fileUrl;
    private Long fileSize;
    private AttachmentType attachmentType;
    private String description;
    private LocalDateTime uploadedAt;
    private String uploadedBy;
}
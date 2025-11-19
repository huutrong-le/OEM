package com.evwarranty.warrantyclaim.service;

import com.evwarranty.warrantyclaim.config.RabbitMQConfig;
import com.evwarranty.warrantyclaim.event.*;
import com.evwarranty.warrantyclaim.model.entity.WarrantyClaim;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
public class EventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public EventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishClaimSubmittedEvent(WarrantyClaim claim) {
        try {
            ClaimSubmittedEvent event = ClaimSubmittedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventTimestamp(LocalDateTime.now())
                    .eventType("CLAIM_SUBMITTED")
                    .claimId(claim.getId())
                    .claimNumber(claim.getClaimNumber())
                    .vehicleId(claim.getVehicleId())
                    .vehicleVin(claim.getVehicleVin())
                    .serviceCenterId(claim.getServiceCenterId())
                    .serviceCenterName(claim.getServiceCenterName())
                    .faultCategory(claim.getFaultCategory())
                    .estimatedCost(claim.getEstimatedCost())
                    .faultDescription(claim.getFaultDescription())
                    .build();

            log.info("Publishing ClaimSubmittedEvent for claim: {}", claim.getClaimNumber());

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.WARRANTY_EXCHANGE,
                    RabbitMQConfig.CLAIM_SUBMITTED_KEY,
                    event
            );

            log.info("ClaimSubmittedEvent published successfully");

        } catch (Exception e) {
            log.error("Failed to publish ClaimSubmittedEvent", e);
            // Don't throw exception - event publishing should not break main flow
        }
    }

    public void publishClaimApprovedEvent(WarrantyClaim claim) {
        try {
            ClaimApprovedEvent event = ClaimApprovedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventTimestamp(LocalDateTime.now())
                    .eventType("CLAIM_APPROVED")
                    .claimId(claim.getId())
                    .claimNumber(claim.getClaimNumber())
                    .approvedCost(claim.getApprovedCost())
                    .approvedBy(claim.getUpdatedBy())
                    .serviceCenterId(claim.getServiceCenterId())
                    .vehicleVin(claim.getVehicleVin())
                    .build();

            log.info("Publishing ClaimApprovedEvent for claim: {}", claim.getClaimNumber());

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.WARRANTY_EXCHANGE,
                    RabbitMQConfig.CLAIM_APPROVED_KEY,
                    event
            );

            log.info("ClaimApprovedEvent published successfully");

        } catch (Exception e) {
            log.error("Failed to publish ClaimApprovedEvent", e);
        }
    }

    public void publishClaimRejectedEvent(WarrantyClaim claim) {
        try {
            ClaimRejectedEvent event = ClaimRejectedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventTimestamp(LocalDateTime.now())
                    .eventType("CLAIM_REJECTED")
                    .claimId(claim.getId())
                    .claimNumber(claim.getClaimNumber())
                    .rejectionReason(claim.getRejectionReason())
                    .rejectedBy(claim.getUpdatedBy())
                    .serviceCenterId(claim.getServiceCenterId())
                    .vehicleVin(claim.getVehicleVin())
                    .build();

            log.info("Publishing ClaimRejectedEvent for claim: {}", claim.getClaimNumber());

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.WARRANTY_EXCHANGE,
                    RabbitMQConfig.CLAIM_REJECTED_KEY,
                    event
            );

            log.info("ClaimRejectedEvent published successfully");

        } catch (Exception e) {
            log.error("Failed to publish ClaimRejectedEvent", e);
        }
    }

    public void publishClaimCompletedEvent(WarrantyClaim claim) {
        try {
            ClaimCompletedEvent event = ClaimCompletedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventTimestamp(LocalDateTime.now())
                    .eventType("CLAIM_COMPLETED")
                    .claimId(claim.getId())
                    .claimNumber(claim.getClaimNumber())
                    .serviceCenterId(claim.getServiceCenterId())
                    .vehicleVin(claim.getVehicleVin())
                    .finalCost(claim.getApprovedCost())
                    .build();

            log.info("Publishing ClaimCompletedEvent for claim: {}", claim.getClaimNumber());

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.WARRANTY_EXCHANGE,
                    RabbitMQConfig.CLAIM_COMPLETED_KEY,
                    event
            );

            log.info("ClaimCompletedEvent published successfully");

        } catch (Exception e) {
            log.error("Failed to publish ClaimCompletedEvent", e);
        }
    }
}
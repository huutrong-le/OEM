package com.evwarranty.warrantyclaim.event.listener;

import com.evwarranty.warrantyclaim.config.RabbitMQConfig;
import com.evwarranty.warrantyclaim.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ClaimEventListener {

    /**
     * Listen to claim submitted events
     * Use case: Send notification to EVM staff, update dashboard
     */
    @RabbitListener(queues = RabbitMQConfig.CLAIM_SUBMITTED_QUEUE)
    public void handleClaimSubmitted(ClaimSubmittedEvent event) {
        try {
            log.info("Processing ClaimSubmittedEvent for claim: {}", event.getClaimNumber());

            // Business logic:
            // 1. Send email notification to EVM staff
            // 2. Update real-time dashboard
            // 3. Trigger analytics update

            log.info("Claim {} submitted by service center {} for review",
                    event.getClaimNumber(), event.getServiceCenterName());

            // TODO: Implement notification service call

        } catch (Exception e) {
            log.error("Error processing ClaimSubmittedEvent", e);
            throw e;
        }
    }

    /**
     * Listen to claim approved events
     * Use case: Notify service center, trigger parts allocation
     */
    @RabbitListener(queues = RabbitMQConfig.CLAIM_APPROVED_QUEUE)
    public void handleClaimApproved(ClaimApprovedEvent event) {
        try {
            log.info("Processing ClaimApprovedEvent for claim: {}", event.getClaimNumber());

            // Business logic:
            // 1. Send approval notification to service center
            // 2. Trigger parts inventory allocation
            // 3. Update financial system

            log.info("Claim {} approved with cost: {} by {}",
                    event.getClaimNumber(), event.getApprovedCost(), event.getApprovedBy());

            // TODO: Implement parts allocation logic

        } catch (Exception e) {
            log.error("Error processing ClaimApprovedEvent", e);
            throw e;
        }
    }

    /**
     * Listen to claim rejected events
     * Use case: Notify service center with rejection reason
     */
    @RabbitListener(queues = RabbitMQConfig.CLAIM_REJECTED_QUEUE)
    public void handleClaimRejected(ClaimRejectedEvent event) {
        try {
            log.info("Processing ClaimRejectedEvent for claim: {}", event.getClaimNumber());

            // Business logic:
            // 1. Send rejection notification to service center
            // 2. Log rejection for analytics

            log.info("Claim {} rejected by {}. Reason: {}",
                    event.getClaimNumber(), event.getRejectedBy(), event.getRejectionReason());

        } catch (Exception e) {
            log.error("Error processing ClaimRejectedEvent", e);
            throw e;
        }
    }

    /**
     * Listen to claim completed events
     * Use case: Update vehicle service history, close financials
     */
    @RabbitListener(queues = RabbitMQConfig.CLAIM_COMPLETED_QUEUE)
    public void handleClaimCompleted(ClaimCompletedEvent event) {
        try {
            log.info("Processing ClaimCompletedEvent for claim: {}", event.getClaimNumber());

            // Business logic:
            // 1. Update vehicle service history
            // 2. Close financial records
            // 3. Send completion notification to customer

            log.info("Claim {} completed with final cost: {}",
                    event.getClaimNumber(), event.getFinalCost());

        } catch (Exception e) {
            log.error("Error processing ClaimCompletedEvent", e);
            throw e;
        }
    }
}
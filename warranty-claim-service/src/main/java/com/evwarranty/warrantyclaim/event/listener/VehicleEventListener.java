package com.evwarranty.warrantyclaim.event.listener;

import com.evwarranty.warrantyclaim.config.RabbitMQConfig;
import com.evwarranty.warrantyclaim.event.VehicleRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class VehicleEventListener {

    /**
     * Listen to vehicle registered events
     * Use case: Cache vehicle information, pre-validate warranty eligibility
     */
    @RabbitListener(queues = RabbitMQConfig.VEHICLE_REGISTERED_QUEUE)
    public void handleVehicleRegistered(VehicleRegisteredEvent event) {
        try {
            log.info("Received VehicleRegisteredEvent for VIN: {}", event.getVin());

            // Business logic:
            // 1. Cache vehicle information for faster claim creation
            // 2. Validate warranty dates
            // 3. Send welcome email to customer about warranty coverage

            log.info("Vehicle {} registered with warranty until: {}",
                    event.getVin(), event.getWarrantyEndDate());

            // TODO: Implement caching logic
            // TODO: Implement notification logic

        } catch (Exception e) {
            log.error("Error processing VehicleRegisteredEvent", e);
            throw e; // Re-throw to trigger retry mechanism
        }
    }
}
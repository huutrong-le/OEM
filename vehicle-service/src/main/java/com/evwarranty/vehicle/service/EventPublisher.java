package com.evwarranty.vehicle.service;

import com.evwarranty.vehicle.config.RabbitMQConfig;
import com.evwarranty.vehicle.event.VehicleRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishVehicleRegisteredEvent(VehicleRegisteredEvent event) {
        try {
            log.info("Publishing vehicle registered event for VIN: {}", event.getVin());

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.VEHICLE_EXCHANGE,
                    RabbitMQConfig.VEHICLE_REGISTERED_KEY,
                    event
            );

            log.info("Vehicle registered event published successfully");
        } catch (Exception e) {
            log.error("Failed to publish vehicle registered event", e);
            throw new RuntimeException("Failed to publish event", e);
        }
    }
}
package com.evwarranty.warrantyclaim.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Exchange names
    public static final String WARRANTY_EXCHANGE = "warranty.exchange";
    public static final String VEHICLE_EXCHANGE = "vehicle.exchange";

    // Queue names
    public static final String CLAIM_SUBMITTED_QUEUE = "claim.submitted.queue";
    public static final String CLAIM_APPROVED_QUEUE = "claim.approved.queue";
    public static final String CLAIM_REJECTED_QUEUE = "claim.rejected.queue";
    public static final String CLAIM_COMPLETED_QUEUE = "claim.completed.queue";
    public static final String VEHICLE_REGISTERED_QUEUE = "vehicle.registered.queue";

    // Routing keys
    public static final String CLAIM_SUBMITTED_KEY = "claim.submitted";
    public static final String CLAIM_APPROVED_KEY = "claim.approved";
    public static final String CLAIM_REJECTED_KEY = "claim.rejected";
    public static final String CLAIM_COMPLETED_KEY = "claim.completed";
    public static final String VEHICLE_REGISTERED_KEY = "vehicle.registered";

    // Dead Letter Exchange
    public static final String DLX_EXCHANGE = "warranty.dlx.exchange";
    public static final String DLX_QUEUE = "warranty.dlx.queue";
    public static final String DLX_ROUTING_KEY = "dlx.#";

    // ============= EXCHANGES =============

    @Bean
    public TopicExchange warrantyExchange() {
        return ExchangeBuilder
                .topicExchange(WARRANTY_EXCHANGE)
                .durable(true)
                .build();
    }

    @Bean
    public TopicExchange vehicleExchange() {
        return ExchangeBuilder
                .topicExchange(VEHICLE_EXCHANGE)
                .durable(true)
                .build();
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return ExchangeBuilder
                .directExchange(DLX_EXCHANGE)
                .durable(true)
                .build();
    }

    // ============= QUEUES =============

    @Bean
    public Queue claimSubmittedQueue() {
        return QueueBuilder
                .durable(CLAIM_SUBMITTED_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "dlx." + CLAIM_SUBMITTED_KEY)
                .withArgument("x-message-ttl", 86400000) // 24 hours
                .build();
    }

    @Bean
    public Queue claimApprovedQueue() {
        return QueueBuilder
                .durable(CLAIM_APPROVED_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "dlx." + CLAIM_APPROVED_KEY)
                .build();
    }

    @Bean
    public Queue claimRejectedQueue() {
        return QueueBuilder
                .durable(CLAIM_REJECTED_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "dlx." + CLAIM_REJECTED_KEY)
                .build();
    }

    @Bean
    public Queue claimCompletedQueue() {
        return QueueBuilder
                .durable(CLAIM_COMPLETED_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "dlx." + CLAIM_COMPLETED_KEY)
                .build();
    }

    @Bean
    public Queue vehicleRegisteredQueue() {
        return QueueBuilder
                .durable(VEHICLE_REGISTERED_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "dlx." + VEHICLE_REGISTERED_KEY)
                .build();
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder
                .durable(DLX_QUEUE)
                .build();
    }

    // ============= BINDINGS =============

    @Bean
    public Binding claimSubmittedBinding() {
        return BindingBuilder
                .bind(claimSubmittedQueue())
                .to(warrantyExchange())
                .with(CLAIM_SUBMITTED_KEY);
    }

    @Bean
    public Binding claimApprovedBinding() {
        return BindingBuilder
                .bind(claimApprovedQueue())
                .to(warrantyExchange())
                .with(CLAIM_APPROVED_KEY);
    }

    @Bean
    public Binding claimRejectedBinding() {
        return BindingBuilder
                .bind(claimRejectedQueue())
                .to(warrantyExchange())
                .with(CLAIM_REJECTED_KEY);
    }

    @Bean
    public Binding claimCompletedBinding() {
        return BindingBuilder
                .bind(claimCompletedQueue())
                .to(warrantyExchange())
                .with(CLAIM_COMPLETED_KEY);
    }

    @Bean
    public Binding vehicleRegisteredBinding() {
        return BindingBuilder
                .bind(vehicleRegisteredQueue())
                .to(vehicleExchange())
                .with(VEHICLE_REGISTERED_KEY);
    }

    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder
                .bind(deadLetterQueue())
                .to(deadLetterExchange())
                .with(DLX_ROUTING_KEY);
    }

    // ============= MESSAGE CONVERTER =============

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());

        // Enable publisher confirms
        template.setMandatory(true);

        // Set return callback
        template.setReturnsCallback(returned -> {
            System.err.println("Message returned: " + returned.getMessage());
            System.err.println("Reply code: " + returned.getReplyCode());
            System.err.println("Reply text: " + returned.getReplyText());
        });

        return template;
    }
}
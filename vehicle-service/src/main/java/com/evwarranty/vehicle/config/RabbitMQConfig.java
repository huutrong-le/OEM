package com.evwarranty.vehicle.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Exchange names
    public static final String VEHICLE_EXCHANGE = "vehicle.exchange";
    public static final String WARRANTY_EXCHANGE = "warranty.exchange";

    // Queue names
    public static final String VEHICLE_REGISTERED_QUEUE = "vehicle.registered.queue";
    public static final String VEHICLE_UPDATED_QUEUE = "vehicle.updated.queue";

    // Routing keys
    public static final String VEHICLE_REGISTERED_KEY = "vehicle.registered";
    public static final String VEHICLE_UPDATED_KEY = "vehicle.updated";

    // Exchange
    @Bean
    public TopicExchange vehicleExchange() {
        return new TopicExchange(VEHICLE_EXCHANGE);
    }

    // Queues
    @Bean
    public Queue vehicleRegisteredQueue() {
        return QueueBuilder.durable(VEHICLE_REGISTERED_QUEUE)
                .withArgument("x-dead-letter-exchange", VEHICLE_EXCHANGE + ".dlx")
                .build();
    }

    @Bean
    public Queue vehicleUpdatedQueue() {
        return QueueBuilder.durable(VEHICLE_UPDATED_QUEUE)
                .withArgument("x-dead-letter-exchange", VEHICLE_EXCHANGE + ".dlx")
                .build();
    }

    // Bindings
    @Bean
    public Binding vehicleRegisteredBinding() {
        return BindingBuilder
                .bind(vehicleRegisteredQueue())
                .to(vehicleExchange())
                .with(VEHICLE_REGISTERED_KEY);
    }

    @Bean
    public Binding vehicleUpdatedBinding() {
        return BindingBuilder
                .bind(vehicleUpdatedQueue())
                .to(vehicleExchange())
                .with(VEHICLE_UPDATED_KEY);
    }

    // Message Converter
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // RabbitTemplate
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
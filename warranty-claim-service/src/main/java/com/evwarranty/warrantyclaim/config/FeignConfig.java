package com.evwarranty.warrantyclaim.config;

import feign.Logger;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class FeignConfig {

    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL; // NONE, BASIC, HEADERS, FULL
    }

    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            // Add custom headers to all Feign requests
            requestTemplate.header("X-Service-Name", "warranty-claim-service");
            requestTemplate.header("X-Request-ID", java.util.UUID.randomUUID().toString());

            // TODO: Add authentication token when security is implemented
            // String token = SecurityContextHolder.getContext().getAuthentication().getCredentials().toString();
            // requestTemplate.header("Authorization", "Bearer " + token);
        };
    }

    @Bean
    public ErrorDecoder errorDecoder() {
        return new CustomFeignErrorDecoder();
    }
}
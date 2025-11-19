package com.evwarranty.warrantyclaim;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableFeignClients
@EnableAsync
@EnableScheduling
@OpenAPIDefinition(
        info = @Info(
                title = "Warranty Claim Service API",
                version = "1.0.0",
                description = "API for managing EV warranty claims",
                contact = @Contact(
                        name = "EV Warranty Team",
                        email = "support@evwarranty.com"
                ),
                license = @License(
                        name = "Apache 2.0",
                        url = "https://www.apache.org/licenses/LICENSE-2.0"
                )
        ),
        servers = {
                @Server(
                        description = "Local Development",
                        url = "http://localhost:8082"
                ),
                @Server(
                        description = "Production",
                        url = "https://api.evwarranty.com"
                )
        }
)
public class WarrantyClaimServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(WarrantyClaimServiceApplication.class, args);
    }
}
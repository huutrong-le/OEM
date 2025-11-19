package com.evwarranty.warrantyclaim.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Configuration for JPA Auditing
 * 
 * Separated from main application class to allow easy exclusion in tests
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}

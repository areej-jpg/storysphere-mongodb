package com.storysphere.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

/**
 * Persistence configuration. Enables MongoDB auditing.
 */
@Configuration
@EnableMongoAuditing
public class PersistenceConfig {
}

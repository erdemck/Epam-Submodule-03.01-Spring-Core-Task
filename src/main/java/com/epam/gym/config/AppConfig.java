package com.epam.gym.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;

/**
 * Root application configuration: enables component scanning, loads the
 * external property file and pulls in the Hibernate persistence layer.
 */
@Configuration(proxyBeanMethods = false)
@Import(PersistenceConfig.class)
@ComponentScan("com.epam.gym")
@PropertySource("classpath:application.properties")
public class AppConfig {
}

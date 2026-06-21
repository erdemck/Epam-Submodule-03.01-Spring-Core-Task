package com.epam.gym.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Root application configuration: enables component scanning for the
 */
@Configuration(proxyBeanMethods = false)
@Import(StorageConfig.class)
@ComponentScan("com.epam.gym")
public class AppConfig {
}

package com.lockstock.lockstockbackend.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name="lockstock.scheduler.attivo", havingValue = "true")
public class SchedulerConfig {
}

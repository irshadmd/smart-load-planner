package com.teleport.planner.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class CacheConfig {

    /**
     * Cache for optimization results.
     * Key: hash of truck + orders, Value: OptimizationResponse
     * TTL: 1 hour, Max size: 1000 entries
     */
    @Bean
    public Cache<String, Object> optimizationCache() {
        return Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(1, TimeUnit.HOURS)
                .recordStats()
                .build();
    }

    /**
     * Cache for constraint validation results.
     * Key: hash of order combination + truck constraints, Value: boolean
     * TTL: 1 hour, Max size: 5000 entries
     */
    @Bean
    public Cache<String, Boolean> constraintValidationCache() {
        return Caffeine.newBuilder()
                .maximumSize(5000)
                .expireAfterWrite(1, TimeUnit.HOURS)
                .recordStats()
                .build();
    }
}

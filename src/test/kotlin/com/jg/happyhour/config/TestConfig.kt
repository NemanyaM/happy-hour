package com.jg.happyhour.config

import com.jg.happyhour.infrastructure.service.GeocodingService
import com.jg.happyhour.infrastructure.service.TimezoneService
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary

@TestConfiguration
class TestConfig {
    
    @Bean
    @Primary
    fun mockGeocodingService(): GeocodingService {
        return GeocodingService("test-api-key").apply {
            // Mock implementations for test
        }
    }
    
    @Bean
    @Primary
    fun mockTimezoneService(): TimezoneService {
        return TimezoneService().apply {
            // Mock implementations for test
        }
    }
} 
package com.jg.happyhour.infrastructure.service

import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

@Service
class TimezoneService {
    
    /**
     * Convert a local time from one timezone to another
     * @param time The local time to convert
     * @param fromTimeZone The source timezone (e.g. "America/New_York")
     * @param toTimeZone The target timezone (e.g. "Europe/London")
     * @return The converted local time
     */
    fun convertTime(time: LocalTime, fromTimeZone: String, toTimeZone: String): LocalTime {
        // Create a LocalDateTime with the time and a dummy date (today)
        val localDateTime = LocalDateTime.of(LocalDateTime.now().toLocalDate(), time)
        
        // Create a ZonedDateTime with the source timezone
        val sourceZonedDateTime = ZonedDateTime.of(localDateTime, ZoneId.of(fromTimeZone))
        
        // Convert to the target timezone
        val targetZonedDateTime = sourceZonedDateTime.withZoneSameInstant(ZoneId.of(toTimeZone))
        
        // Return just the time component
        return targetZonedDateTime.toLocalTime()
    }
    
    /**
     * Get the timezone ID for a given location
     * @param latitude The latitude
     * @param longitude The longitude
     * @return The timezone ID (e.g. "America/New_York")
     */
    fun getTimezoneById(latitude: Double, longitude: Double): String {
        // In a real application, we would use a service like Google Time Zone API
        // For simplicity, we'll return a default timezone
        // This should be replaced with an actual implementation using Google Time Zone API or similar
        return ZoneId.systemDefault().id
    }
    
    /**
     * Get the current time in a specific timezone
     * @param timezone The timezone ID (e.g. "America/New_York")
     * @return The current time in the specified timezone
     */
    fun getCurrentTimeInTimezone(timezone: String): LocalTime {
        val zonedDateTime = ZonedDateTime.now(ZoneId.of(timezone))
        return zonedDateTime.toLocalTime()
    }
    
    /**
     * Check if the given timezone ID is valid
     * @param timezone The timezone ID to check
     * @return True if the timezone ID is valid, false otherwise
     */
    fun isValidTimezone(timezone: String): Boolean {
        return try {
            ZoneId.of(timezone)
            true
        } catch (e: Exception) {
            false
        }
    }
} 
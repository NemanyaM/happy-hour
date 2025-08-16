package com.jg.happyhour.application.dto

import com.jg.happyhour.domain.model.Restaurant
import com.jg.happyhour.domain.model.WorkingHours
import java.time.DayOfWeek
import java.time.LocalTime

// Request DTOs

data class CreateRestaurantRequest(
    val name: String,
    val address: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timezone: String,
    val workingHours: List<WorkingHoursDto> = emptyList()
)

data class UpdateRestaurantRequest(
    val name: String,
    val address: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timezone: String,
    val workingHours: List<WorkingHoursDto> = emptyList()
)

data class WorkingHoursDto(
    val dayOfWeek: DayOfWeek,
    val openTime: LocalTime,
    val closeTime: LocalTime
) {
    // Convert DTO to domain object
    fun toDomain(): WorkingHours {
        return WorkingHours(
            dayOfWeek = dayOfWeek,
            openTime = openTime,
            closeTime = closeTime
        )
    }
    
    companion object {
        // Convert domain object to DTO
        fun fromDomain(workingHours: WorkingHours): WorkingHoursDto {
            return WorkingHoursDto(
                dayOfWeek = workingHours.dayOfWeek,
                openTime = workingHours.openTime,
                closeTime = workingHours.closeTime
            )
        }
    }
}

// Response DTOs

data class RestaurantResponse(
    val id: Long?,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val workingHours: List<WorkingHoursDto>,
    val happyHours: List<HappyHourSummaryResponse>
) {
    companion object {
        fun fromDomain(restaurant: Restaurant): RestaurantResponse {
            return RestaurantResponse(
                id = restaurant.id,
                name = restaurant.name,
                address = restaurant.address,
                latitude = restaurant.latitude,
                longitude = restaurant.longitude,
                timezone = restaurant.timezone,
                workingHours = restaurant.workingHours.map { WorkingHoursDto.fromDomain(it) },
                happyHours = restaurant.happyHours.map { HappyHourSummaryResponse.fromDomain(it) }
            )
        }
    }
}

data class RestaurantSummaryResponse(
    val id: Long?,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val hasActiveHappyHour: Boolean
) {
    companion object {
        fun fromDomain(restaurant: Restaurant, hasActiveHappyHour: Boolean = false): RestaurantSummaryResponse {
            return RestaurantSummaryResponse(
                id = restaurant.id,
                name = restaurant.name,
                address = restaurant.address,
                latitude = restaurant.latitude,
                longitude = restaurant.longitude,
                timezone = restaurant.timezone,
                hasActiveHappyHour = hasActiveHappyHour
            )
        }
    }
} 
package com.jg.happyhour.application.dto

import com.jg.happyhour.domain.model.HappyHour
import com.jg.happyhour.domain.model.HappyHourSchedule
import com.jg.happyhour.domain.model.OfferTarget
import com.jg.happyhour.domain.model.OfferType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

// Request DTOs

data class CreateHappyHourRequest(
    val name: String,
    val description: String,
    val restaurantId: Long,
    val schedule: List<HappyHourScheduleDto>,
    val offerType: OfferType,
    val offerTarget: OfferTarget,
    val discountPercentage: Int? = null,
    val isTwoForOne: Boolean = false,
    val validFrom: LocalDate,
    val validUntil: LocalDate? = null
)

data class UpdateHappyHourRequest(
    val name: String,
    val description: String,
    val schedule: List<HappyHourScheduleDto>,
    val offerType: OfferType,
    val offerTarget: OfferTarget,
    val discountPercentage: Int? = null,
    val isTwoForOne: Boolean = false,
    val validFrom: LocalDate,
    val validUntil: LocalDate? = null
)

data class HappyHourScheduleDto(
    val dayOfWeek: DayOfWeek,
    val startTime: LocalTime,
    val endTime: LocalTime
) {
    // Convert DTO to domain object
    fun toDomain(): HappyHourSchedule {
        return HappyHourSchedule(
            dayOfWeek = dayOfWeek,
            startTime = startTime,
            endTime = endTime
        )
    }
    
    companion object {
        // Convert domain object to DTO
        fun fromDomain(schedule: HappyHourSchedule): HappyHourScheduleDto {
            return HappyHourScheduleDto(
                dayOfWeek = schedule.dayOfWeek,
                startTime = schedule.startTime,
                endTime = schedule.endTime
            )
        }
    }
}

// Response DTOs

data class HappyHourResponse(
    val id: Long?,
    val name: String,
    val description: String,
    val restaurant: RestaurantSummaryResponse,
    val schedule: List<HappyHourScheduleDto>,
    val offerType: OfferType,
    val offerTarget: OfferTarget,
    val discountPercentage: Int?,
    val isTwoForOne: Boolean,
    val validFrom: LocalDate,
    val validUntil: LocalDate?
) {
    companion object {
        fun fromDomain(happyHour: HappyHour): HappyHourResponse {
            return HappyHourResponse(
                id = happyHour.id,
                name = happyHour.name,
                description = happyHour.description,
                restaurant = RestaurantSummaryResponse.fromDomain(happyHour.restaurant),
                schedule = happyHour.schedule.map { HappyHourScheduleDto.fromDomain(it) },
                offerType = happyHour.offerType,
                offerTarget = happyHour.offerTarget,
                discountPercentage = happyHour.discountPercentage,
                isTwoForOne = happyHour.isTwoForOne,
                validFrom = happyHour.validFrom,
                validUntil = happyHour.validUntil
            )
        }
    }
}

data class HappyHourSummaryResponse(
    val id: Long?,
    val name: String,
    val description: String,
    val offerType: OfferType,
    val offerTarget: OfferTarget,
    val discountPercentage: Int?,
    val isTwoForOne: Boolean,
    val schedule: List<HappyHourScheduleDto>
) {
    companion object {
        fun fromDomain(happyHour: HappyHour): HappyHourSummaryResponse {
            return HappyHourSummaryResponse(
                id = happyHour.id,
                name = happyHour.name,
                description = happyHour.description,
                offerType = happyHour.offerType,
                offerTarget = happyHour.offerTarget,
                discountPercentage = happyHour.discountPercentage,
                isTwoForOne = happyHour.isTwoForOne,
                schedule = happyHour.schedule.map { HappyHourScheduleDto.fromDomain(it) }
            )
        }
    }
} 
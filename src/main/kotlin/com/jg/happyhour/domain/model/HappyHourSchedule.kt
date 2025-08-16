package com.jg.happyhour.domain.model

import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import java.time.DayOfWeek
import java.time.LocalTime

@Embeddable
class HappyHourSchedule(
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val dayOfWeek: DayOfWeek,
    
    @Column(nullable = false)
    val startTime: LocalTime,
    
    @Column(nullable = false)
    val endTime: LocalTime
) {
    init {
        // Domain validation
        if (endTime.isBefore(startTime) || endTime == startTime) {
            throw IllegalArgumentException("End time must be after start time")
        }
    }
    
    fun overlaps(other: HappyHourSchedule): Boolean {
        if (dayOfWeek != other.dayOfWeek) return false
        
        return !(endTime.isBefore(other.startTime) || other.endTime.isBefore(startTime))
    }
    
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as HappyHourSchedule

        if (dayOfWeek != other.dayOfWeek) return false
        if (startTime != other.startTime) return false
        if (endTime != other.endTime) return false

        return true
    }

    override fun hashCode(): Int {
        var result = dayOfWeek.hashCode()
        result = 31 * result + startTime.hashCode()
        result = 31 * result + endTime.hashCode()
        return result
    }
} 
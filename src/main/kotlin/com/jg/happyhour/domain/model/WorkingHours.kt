package com.jg.happyhour.domain.model

import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import java.time.DayOfWeek
import java.time.LocalTime

@Embeddable
class WorkingHours(
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val dayOfWeek: DayOfWeek,
    
    @Column(nullable = false)
    val openTime: LocalTime,
    
    @Column(nullable = false)
    val closeTime: LocalTime
) {
    init {
        // Domain validation
        if (closeTime.isBefore(openTime) || closeTime == openTime) {
            throw IllegalArgumentException("Close time must be after open time")
        }
    }
    
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as WorkingHours

        if (dayOfWeek != other.dayOfWeek) return false
        if (openTime != other.openTime) return false
        if (closeTime != other.closeTime) return false

        return true
    }

    override fun hashCode(): Int {
        var result = dayOfWeek.hashCode()
        result = 31 * result + openTime.hashCode()
        result = 31 * result + closeTime.hashCode()
        return result
    }
} 
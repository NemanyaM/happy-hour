package com.jg.happyhour.domain.model

import jakarta.persistence.*
import java.time.LocalDate

@Entity
@Table(name = "happy_hours")
class HappyHour(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    
    @Column(nullable = false)
    var name: String,
    
    @Column(nullable = false)
    var description: String,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    var restaurant: Restaurant,
    
    @ElementCollection
    @CollectionTable(
        name = "happy_hour_schedules",
        joinColumns = [JoinColumn(name = "happy_hour_id")]
    )
    var schedule: MutableSet<HappyHourSchedule> = mutableSetOf(),
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var offerType: OfferType,
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var offerTarget: OfferTarget,
    
    @Column(nullable = false)
    var discountPercentage: Int? = null,
    
    @Column(nullable = false)
    var isTwoForOne: Boolean = false,
    
    @Column(nullable = false)
    var validFrom: LocalDate,
    
    @Column
    var validUntil: LocalDate? = null
) {
    // Domain validations
    init {
        require(discountPercentage == null || (discountPercentage in 1..100)) {
            "Discount percentage must be between 1 and 100"
        }
        
        val currentValidUntil = validUntil
        require(currentValidUntil == null || currentValidUntil.isAfter(validFrom)) {
            "Valid until date must be after valid from date"
        }
        
        // Either discount percentage or two for one must be set based on offer type
        when (offerType) {
            OfferType.DISCOUNT -> require(discountPercentage != null && !isTwoForOne) {
                "Discount percentage must be set for DISCOUNT offer type and two for one must be false"
            }
            OfferType.TWO_FOR_ONE -> require(isTwoForOne && discountPercentage == null) {
                "Two for one must be true for TWO_FOR_ONE offer type and discount percentage must be null"
            }
        }
    }
    
    // Domain methods
    fun isActive(date: LocalDate): Boolean {
        return !date.isBefore(validFrom) && (validUntil == null || !date.isAfter(validUntil))
    }
    
    fun addSchedule(happyHourSchedule: HappyHourSchedule) {
        // Validate no overlapping schedules for the same day
        val hasOverlap = schedule.any { it.overlaps(happyHourSchedule) }
        if (hasOverlap) {
            throw IllegalArgumentException("Schedule overlaps with existing schedule")
        }
        schedule.add(happyHourSchedule)
    }
    
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as HappyHour

        return id == other.id
    }

    override fun hashCode(): Int {
        return id?.hashCode() ?: 0
    }
}

enum class OfferType {
    DISCOUNT,
    TWO_FOR_ONE
}

enum class OfferTarget {
    FOOD,
    DRINKS,
    BOTH
} 
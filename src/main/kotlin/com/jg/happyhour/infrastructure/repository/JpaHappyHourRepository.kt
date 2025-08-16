package com.jg.happyhour.infrastructure.repository

import com.jg.happyhour.domain.model.HappyHour
import com.jg.happyhour.domain.model.OfferTarget
import com.jg.happyhour.domain.model.OfferType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

@Repository
interface JpaHappyHourRepository : JpaRepository<HappyHour, Long> {
    
    fun findAllByRestaurantId(restaurantId: Long): List<HappyHour>
    
    @Query("""
        SELECT DISTINCT h FROM HappyHour h
        JOIN FETCH h.restaurant
        JOIN h.schedule s
        WHERE s.dayOfWeek = :dayOfWeek
        AND :time BETWEEN s.startTime AND s.endTime
        AND (h.validUntil IS NULL OR h.validUntil >= :date)
        AND h.validFrom <= :date
    """)
    fun findActiveHappyHours(dayOfWeek: DayOfWeek, time: LocalTime, date: LocalDate): List<HappyHour>
    
    @Query("""
        SELECT DISTINCT h FROM HappyHour h
        JOIN FETCH h.restaurant r
        JOIN h.schedule s
        WHERE r.id = :restaurantId
        AND s.dayOfWeek = :dayOfWeek
        AND :time BETWEEN s.startTime AND s.endTime
        AND (h.validUntil IS NULL OR h.validUntil >= :date)
        AND h.validFrom <= :date
    """)
    fun findActiveHappyHoursByRestaurant(
        restaurantId: Long,
        dayOfWeek: DayOfWeek,
        time: LocalTime,
        date: LocalDate
    ): List<HappyHour>
    
    fun findByOfferTypeAndOfferTarget(offerType: OfferType, offerTarget: OfferTarget): List<HappyHour>
} 
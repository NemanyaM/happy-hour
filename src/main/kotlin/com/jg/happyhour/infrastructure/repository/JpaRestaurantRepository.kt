package com.jg.happyhour.infrastructure.repository

import com.jg.happyhour.domain.model.Restaurant
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.DayOfWeek
import java.time.LocalTime

@Repository
interface JpaRestaurantRepository : JpaRepository<Restaurant, Long> {
    
    /**
     * The Haversine formula is used to calculate the great-circle distance between two points on a sphere (Earth)
     * 6371 is the Earth's radius in kilometers
     */
    @Query("""
        SELECT r FROM Restaurant r
        WHERE (6371 * acos(cos(radians(:latitude)) * cos(radians(r.latitude)) * 
        cos(radians(r.longitude) - radians(:longitude)) + 
        sin(radians(:latitude)) * sin(radians(r.latitude)))) <= :radiusInKm
    """)
    fun findNearby(latitude: Double, longitude: Double, radiusInKm: Double): List<Restaurant>
    
    @Query("""
        SELECT DISTINCT r FROM Restaurant r
        JOIN FETCH r.happyHours h
        JOIN h.schedule s
        WHERE s.dayOfWeek = :dayOfWeek
        AND :time BETWEEN s.startTime AND s.endTime
        AND (h.validUntil IS NULL OR h.validUntil >= CURRENT_DATE)
        AND h.validFrom <= CURRENT_DATE
    """)
    fun findWithActiveHappyHours(dayOfWeek: DayOfWeek, time: LocalTime): List<Restaurant>
    
    @Query("""
        SELECT DISTINCT r FROM Restaurant r
        JOIN FETCH r.happyHours h
        JOIN h.schedule s
        WHERE (6371 * acos(cos(radians(:latitude)) * cos(radians(r.latitude)) * 
        cos(radians(r.longitude) - radians(:longitude)) + 
        sin(radians(:latitude)) * sin(radians(r.latitude)))) <= :radiusInKm
        AND s.dayOfWeek = :dayOfWeek
        AND :time BETWEEN s.startTime AND s.endTime
        AND (h.validUntil IS NULL OR h.validUntil >= CURRENT_DATE)
        AND h.validFrom <= CURRENT_DATE
    """)
    fun findNearbyWithActiveHappyHours(
        latitude: Double,
        longitude: Double,
        radiusInKm: Double,
        dayOfWeek: DayOfWeek,
        time: LocalTime
    ): List<Restaurant>
} 
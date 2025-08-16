package com.jg.happyhour.domain.repository

import com.jg.happyhour.domain.model.Restaurant
import java.time.DayOfWeek
import java.time.LocalTime

interface RestaurantRepository {
    fun findById(id: Long): Restaurant?
    fun findAll(): List<Restaurant>
    fun save(restaurant: Restaurant): Restaurant
    fun delete(restaurant: Restaurant)
    
    /**
     * Find restaurants within a certain distance from the given coordinates
     * @param latitude The latitude of the center point
     * @param longitude The longitude of the center point
     * @param radiusInKm The radius in kilometers
     * @return List of restaurants within the radius
     */
    fun findNearby(latitude: Double, longitude: Double, radiusInKm: Double): List<Restaurant>
    
    /**
     * Find restaurants with active happy hours at the given day and time
     * @param dayOfWeek The day of the week
     * @param time The time
     * @return List of restaurants with active happy hours
     */
    fun findWithActiveHappyHours(dayOfWeek: DayOfWeek, time: LocalTime): List<Restaurant>
    
    /**
     * Find restaurants with active happy hours at the given day and time, within a certain distance
     * @param latitude The latitude of the center point
     * @param longitude The longitude of the center point
     * @param radiusInKm The radius in kilometers
     * @param dayOfWeek The day of the week
     * @param time The time
     * @return List of restaurants with active happy hours within the radius
     */
    fun findNearbyWithActiveHappyHours(
        latitude: Double,
        longitude: Double,
        radiusInKm: Double,
        dayOfWeek: DayOfWeek,
        time: LocalTime
    ): List<Restaurant>
} 
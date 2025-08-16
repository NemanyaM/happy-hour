package com.jg.happyhour.domain.service

import com.jg.happyhour.domain.model.Restaurant
import java.time.DayOfWeek
import java.time.LocalTime

interface RestaurantService {
    fun getRestaurantById(id: Long): Restaurant?
    fun getAllRestaurants(): List<Restaurant>
    fun createRestaurant(restaurant: Restaurant): Restaurant
    fun updateRestaurant(restaurant: Restaurant): Restaurant
    fun deleteRestaurant(id: Long)
    
    /**
     * Get restaurants within a specified radius from the given coordinates
     * @param latitude The latitude of the center point
     * @param longitude The longitude of the center point
     * @param radiusInKm The radius in kilometers
     * @return List of restaurants within the radius
     */
    fun getNearbyRestaurants(latitude: Double, longitude: Double, radiusInKm: Double): List<Restaurant>
    
    /**
     * Get restaurants with active happy hours at the given day and time
     * @param dayOfWeek The day of the week
     * @param time The time
     * @return List of restaurants with active happy hours
     */
    fun getRestaurantsWithActiveHappyHours(dayOfWeek: DayOfWeek, time: LocalTime): List<Restaurant>
    
    /**
     * Get restaurants with active happy hours at the given day and time, within a certain distance
     * @param latitude The latitude of the center point
     * @param longitude The longitude of the center point
     * @param radiusInKm The radius in kilometers
     * @param dayOfWeek The day of the week
     * @param time The time
     * @return List of restaurants with active happy hours within the radius
     */
    fun getNearbyRestaurantsWithActiveHappyHours(
        latitude: Double,
        longitude: Double,
        radiusInKm: Double,
        dayOfWeek: DayOfWeek,
        time: LocalTime
    ): List<Restaurant>
} 
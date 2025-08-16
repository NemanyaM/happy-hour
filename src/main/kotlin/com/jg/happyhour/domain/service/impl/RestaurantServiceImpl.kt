package com.jg.happyhour.domain.service.impl

import com.jg.happyhour.domain.model.Restaurant
import com.jg.happyhour.domain.repository.RestaurantRepository
import com.jg.happyhour.domain.service.RestaurantService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.DayOfWeek
import java.time.LocalTime

@Service
class RestaurantServiceImpl(
    private val restaurantRepository: RestaurantRepository
) : RestaurantService {
    
    override fun getRestaurantById(id: Long): Restaurant? {
        return restaurantRepository.findById(id)
    }
    
    override fun getAllRestaurants(): List<Restaurant> {
        return restaurantRepository.findAll()
    }
    
    @Transactional
    override fun createRestaurant(restaurant: Restaurant): Restaurant {
        return restaurantRepository.save(restaurant)
    }
    
    @Transactional
    override fun updateRestaurant(restaurant: Restaurant): Restaurant {
        // Validate restaurant exists
        restaurantRepository.findById(restaurant.id ?: 
            throw IllegalArgumentException("Restaurant ID must be provided for update"))
            ?: throw IllegalArgumentException("Restaurant not found with ID: ${restaurant.id}")
        
        return restaurantRepository.save(restaurant)
    }
    
    @Transactional
    override fun deleteRestaurant(id: Long) {
        val restaurant = restaurantRepository.findById(id)
            ?: throw IllegalArgumentException("Restaurant not found with ID: $id")
        
        restaurantRepository.delete(restaurant)
    }
    
    override fun getNearbyRestaurants(latitude: Double, longitude: Double, radiusInKm: Double): List<Restaurant> {
        return restaurantRepository.findNearby(latitude, longitude, radiusInKm)
    }
    
    override fun getRestaurantsWithActiveHappyHours(dayOfWeek: DayOfWeek, time: LocalTime): List<Restaurant> {
        return restaurantRepository.findWithActiveHappyHours(dayOfWeek, time)
    }
    
    override fun getNearbyRestaurantsWithActiveHappyHours(
        latitude: Double,
        longitude: Double,
        radiusInKm: Double,
        dayOfWeek: DayOfWeek,
        time: LocalTime
    ): List<Restaurant> {
        return restaurantRepository.findNearbyWithActiveHappyHours(
            latitude, longitude, radiusInKm, dayOfWeek, time
        )
    }
} 
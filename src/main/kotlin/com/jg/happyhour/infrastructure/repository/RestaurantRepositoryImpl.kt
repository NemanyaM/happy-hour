package com.jg.happyhour.infrastructure.repository

import com.jg.happyhour.domain.model.Restaurant
import com.jg.happyhour.domain.repository.RestaurantRepository
import org.springframework.stereotype.Component
import java.time.DayOfWeek
import java.time.LocalTime

@Component
class RestaurantRepositoryImpl(
    private val jpaRestaurantRepository: JpaRestaurantRepository
) : RestaurantRepository {
    
    override fun findById(id: Long): Restaurant? {
        return jpaRestaurantRepository.findById(id).orElse(null)
    }
    
    override fun findAll(): List<Restaurant> {
        return jpaRestaurantRepository.findAll()
    }
    
    override fun save(restaurant: Restaurant): Restaurant {
        return jpaRestaurantRepository.save(restaurant)
    }
    
    override fun delete(restaurant: Restaurant) {
        jpaRestaurantRepository.delete(restaurant)
    }
    
    override fun findNearby(latitude: Double, longitude: Double, radiusInKm: Double): List<Restaurant> {
        return jpaRestaurantRepository.findNearby(latitude, longitude, radiusInKm)
    }
    
    override fun findWithActiveHappyHours(dayOfWeek: DayOfWeek, time: LocalTime): List<Restaurant> {
        return jpaRestaurantRepository.findWithActiveHappyHours(dayOfWeek, time)
    }
    
    override fun findNearbyWithActiveHappyHours(
        latitude: Double,
        longitude: Double,
        radiusInKm: Double,
        dayOfWeek: DayOfWeek,
        time: LocalTime
    ): List<Restaurant> {
        return jpaRestaurantRepository.findNearbyWithActiveHappyHours(
            latitude, longitude, radiusInKm, dayOfWeek, time
        )
    }
} 
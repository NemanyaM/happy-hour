package com.jg.happyhour.domain.service.impl

import com.jg.happyhour.domain.model.HappyHour
import com.jg.happyhour.domain.model.OfferTarget
import com.jg.happyhour.domain.model.OfferType
import com.jg.happyhour.domain.repository.HappyHourRepository
import com.jg.happyhour.domain.repository.RestaurantRepository
import com.jg.happyhour.domain.service.HappyHourService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

@Service
class HappyHourServiceImpl(
    private val happyHourRepository: HappyHourRepository,
    private val restaurantRepository: RestaurantRepository
) : HappyHourService {
    
    override fun getHappyHourById(id: Long): HappyHour? {
        return happyHourRepository.findById(id)
    }
    
    override fun getHappyHoursByRestaurantId(restaurantId: Long): List<HappyHour> {
        return happyHourRepository.findAllByRestaurantId(restaurantId)
    }
    
    @Transactional
    override fun createHappyHour(happyHour: HappyHour): HappyHour {
        // Ensure restaurant exists
        val restaurant = restaurantRepository.findById(happyHour.restaurant.id ?: 
            throw IllegalArgumentException("Restaurant ID must be provided"))
            ?: throw IllegalArgumentException("Restaurant not found with ID: ${happyHour.restaurant.id}")
        
        // Set the restaurant on the happy hour
        happyHour.restaurant = restaurant
        
        return happyHourRepository.save(happyHour)
    }
    
    @Transactional
    override fun updateHappyHour(happyHour: HappyHour): HappyHour {
        // Validate happy hour exists
        happyHourRepository.findById(happyHour.id ?: 
            throw IllegalArgumentException("Happy Hour ID must be provided for update"))
            ?: throw IllegalArgumentException("Happy Hour not found with ID: ${happyHour.id}")
        
        return happyHourRepository.save(happyHour)
    }
    
    @Transactional
    override fun deleteHappyHour(id: Long) {
        val happyHour = happyHourRepository.findById(id)
            ?: throw IllegalArgumentException("Happy Hour not found with ID: $id")
        
        happyHourRepository.delete(happyHour)
    }
    
    override fun getActiveHappyHours(dayOfWeek: DayOfWeek, time: LocalTime, date: LocalDate): List<HappyHour> {
        return happyHourRepository.findActiveHappyHours(dayOfWeek, time, date)
    }
    
    override fun getActiveHappyHoursByRestaurant(
        restaurantId: Long,
        dayOfWeek: DayOfWeek,
        time: LocalTime,
        date: LocalDate
    ): List<HappyHour> {
        // Validate restaurant exists
        if (restaurantRepository.findById(restaurantId) == null) {
            throw IllegalArgumentException("Restaurant not found with ID: $restaurantId")
        }
        
        return happyHourRepository.findActiveHappyHoursByRestaurant(restaurantId, dayOfWeek, time, date)
    }
    
    override fun getHappyHoursByOfferTypeAndTarget(offerType: OfferType, offerTarget: OfferTarget): List<HappyHour> {
        return happyHourRepository.findByOfferTypeAndTarget(offerType, offerTarget)
    }
} 
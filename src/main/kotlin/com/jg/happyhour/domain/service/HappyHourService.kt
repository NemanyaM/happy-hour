package com.jg.happyhour.domain.service

import com.jg.happyhour.domain.model.HappyHour
import com.jg.happyhour.domain.model.OfferTarget
import com.jg.happyhour.domain.model.OfferType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

interface HappyHourService {
    fun getHappyHourById(id: Long): HappyHour?
    fun getHappyHoursByRestaurantId(restaurantId: Long): List<HappyHour>
    fun createHappyHour(happyHour: HappyHour): HappyHour
    fun updateHappyHour(happyHour: HappyHour): HappyHour
    fun deleteHappyHour(id: Long)
    
    /**
     * Get active happy hours at the given day and time
     * @param dayOfWeek The day of the week
     * @param time The time
     * @param date The date to check for validity (default to current date)
     * @return List of active happy hours
     */
    fun getActiveHappyHours(
        dayOfWeek: DayOfWeek,
        time: LocalTime,
        date: LocalDate = LocalDate.now()
    ): List<HappyHour>
    
    /**
     * Get active happy hours at the given day and time for a specific restaurant
     * @param restaurantId The restaurant ID
     * @param dayOfWeek The day of the week
     * @param time The time
     * @param date The date to check for validity (default to current date)
     * @return List of active happy hours for the restaurant
     */
    fun getActiveHappyHoursByRestaurant(
        restaurantId: Long,
        dayOfWeek: DayOfWeek,
        time: LocalTime,
        date: LocalDate = LocalDate.now()
    ): List<HappyHour>
    
    /**
     * Get happy hours by offer type and target
     * @param offerType The offer type (DISCOUNT, TWO_FOR_ONE)
     * @param offerTarget The offer target (FOOD, DRINKS, BOTH)
     * @return List of happy hours matching the criteria
     */
    fun getHappyHoursByOfferTypeAndTarget(offerType: OfferType, offerTarget: OfferTarget): List<HappyHour>
} 
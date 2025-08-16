package com.jg.happyhour.domain.repository

import com.jg.happyhour.domain.model.HappyHour
import com.jg.happyhour.domain.model.OfferTarget
import com.jg.happyhour.domain.model.OfferType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

interface HappyHourRepository {
    fun findById(id: Long): HappyHour?
    fun findAllByRestaurantId(restaurantId: Long): List<HappyHour>
    fun save(happyHour: HappyHour): HappyHour
    fun delete(happyHour: HappyHour)
    
    /**
     * Find active happy hours at the given day and time
     * @param dayOfWeek The day of the week
     * @param time The time
     * @param date The date to check for validity
     * @return List of active happy hours
     */
    fun findActiveHappyHours(dayOfWeek: DayOfWeek, time: LocalTime, date: LocalDate): List<HappyHour>
    
    /**
     * Find active happy hours at the given day and time for a specific restaurant
     * @param restaurantId The restaurant ID
     * @param dayOfWeek The day of the week
     * @param time The time
     * @param date The date to check for validity
     * @return List of active happy hours for the restaurant
     */
    fun findActiveHappyHoursByRestaurant(
        restaurantId: Long,
        dayOfWeek: DayOfWeek,
        time: LocalTime,
        date: LocalDate
    ): List<HappyHour>
    
    /**
     * Find happy hours by offer type and target
     * @param offerType The offer type (DISCOUNT, TWO_FOR_ONE)
     * @param offerTarget The offer target (FOOD, DRINKS, BOTH)
     * @return List of happy hours matching the criteria
     */
    fun findByOfferTypeAndTarget(offerType: OfferType, offerTarget: OfferTarget): List<HappyHour>
} 
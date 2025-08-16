package com.jg.happyhour.infrastructure.repository

import com.jg.happyhour.domain.model.HappyHour
import com.jg.happyhour.domain.model.OfferTarget
import com.jg.happyhour.domain.model.OfferType
import com.jg.happyhour.domain.repository.HappyHourRepository
import org.springframework.stereotype.Component
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

@Component
class HappyHourRepositoryImpl(
    private val jpaHappyHourRepository: JpaHappyHourRepository
) : HappyHourRepository {
    
    override fun findById(id: Long): HappyHour? {
        return jpaHappyHourRepository.findById(id).orElse(null)
    }
    
    override fun findAllByRestaurantId(restaurantId: Long): List<HappyHour> {
        return jpaHappyHourRepository.findAllByRestaurantId(restaurantId)
    }
    
    override fun save(happyHour: HappyHour): HappyHour {
        return jpaHappyHourRepository.save(happyHour)
    }
    
    override fun delete(happyHour: HappyHour) {
        jpaHappyHourRepository.delete(happyHour)
    }
    
    override fun findActiveHappyHours(dayOfWeek: DayOfWeek, time: LocalTime, date: LocalDate): List<HappyHour> {
        return jpaHappyHourRepository.findActiveHappyHours(dayOfWeek, time, date)
    }
    
    override fun findActiveHappyHoursByRestaurant(
        restaurantId: Long,
        dayOfWeek: DayOfWeek,
        time: LocalTime,
        date: LocalDate
    ): List<HappyHour> {
        return jpaHappyHourRepository.findActiveHappyHoursByRestaurant(restaurantId, dayOfWeek, time, date)
    }
    
    override fun findByOfferTypeAndTarget(offerType: OfferType, offerTarget: OfferTarget): List<HappyHour> {
        return jpaHappyHourRepository.findByOfferTypeAndOfferTarget(offerType, offerTarget)
    }
} 
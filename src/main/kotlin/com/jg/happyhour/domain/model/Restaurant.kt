package com.jg.happyhour.domain.model

import jakarta.persistence.*
import java.time.DayOfWeek
import java.time.LocalTime
import java.util.*

@Entity
@Table(name = "restaurants")
class Restaurant(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    
    @Column(nullable = false)
    var name: String,
    
    @Column(nullable = false)
    var address: String,
    
    @Column(nullable = false)
    var latitude: Double,
    
    @Column(nullable = false)
    var longitude: Double,
    
    @Column(nullable = false)
    var timezone: String,
    
    @ElementCollection
    @CollectionTable(
        name = "restaurant_working_hours",
        joinColumns = [JoinColumn(name = "restaurant_id")]
    )
    var workingHours: MutableSet<WorkingHours> = mutableSetOf(),
    
    @OneToMany(
        mappedBy = "restaurant",
        cascade = [CascadeType.ALL],
        orphanRemoval = true
    )
    var happyHours: MutableSet<HappyHour> = mutableSetOf()
) {
    // Domain methods
    fun isOpenAt(dayOfWeek: DayOfWeek, time: LocalTime): Boolean {
        return workingHours.any { 
            it.dayOfWeek == dayOfWeek && 
            !time.isBefore(it.openTime) && 
            time.isBefore(it.closeTime) 
        }
    }
    
    fun hasHappyHourAt(dayOfWeek: DayOfWeek, time: LocalTime): Boolean {
        return happyHours.any { happyHour ->
            happyHour.schedule.any { schedule ->
                schedule.dayOfWeek == dayOfWeek &&
                !time.isBefore(schedule.startTime) &&
                time.isBefore(schedule.endTime)
            }
        }
    }
    
    fun addHappyHour(happyHour: HappyHour) {
        happyHours.add(happyHour)
        happyHour.restaurant = this
    }
    
    fun addWorkingHours(workingHour: WorkingHours) {
        workingHours.add(workingHour)
    }
    
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        
        other as Restaurant
        
        return id == other.id
    }
    
    override fun hashCode(): Int {
        return id?.hashCode() ?: 0
    }
} 
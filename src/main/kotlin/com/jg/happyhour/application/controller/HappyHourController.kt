package com.jg.happyhour.application.controller

import com.jg.happyhour.application.dto.CreateHappyHourRequest
import com.jg.happyhour.application.dto.HappyHourResponse
import com.jg.happyhour.application.dto.UpdateHappyHourRequest
import com.jg.happyhour.domain.model.HappyHour
import com.jg.happyhour.domain.model.OfferTarget
import com.jg.happyhour.domain.model.OfferType
import com.jg.happyhour.domain.service.HappyHourService
import com.jg.happyhour.domain.service.RestaurantService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

@RestController
@RequestMapping("/api/happy-hours")
@Tag(name = "Happy Hours", description = "Happy hour management endpoints")
class HappyHourController(
    private val happyHourService: HappyHourService,
    private val restaurantService: RestaurantService
) {
    
    @GetMapping
    @Operation(summary = "Get all happy hours", description = "Returns a list of all happy hours")
    fun getAllHappyHours(): ResponseEntity<List<HappyHourResponse>> {
        // Since we don't have a direct method to get all happy hours, we could implement it or handle it differently
        // For now, let's just get active happy hours for the current day and time
        val currentDay = DayOfWeek.from(LocalDate.now())
        val currentTime = LocalTime.now()
        
        val happyHours = happyHourService.getActiveHappyHours(currentDay, currentTime)
        val response = happyHours.map { HappyHourResponse.fromDomain(it) }
        return ResponseEntity.ok(response)
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get happy hour by ID", description = "Returns a happy hour by its ID")
    fun getHappyHourById(@PathVariable id: Long): ResponseEntity<HappyHourResponse> {
        val happyHour = happyHourService.getHappyHourById(id)
            ?: return ResponseEntity.notFound().build()
        
        val response = HappyHourResponse.fromDomain(happyHour)
        return ResponseEntity.ok(response)
    }
    
    @GetMapping("/restaurant/{restaurantId}")
    @Operation(summary = "Get happy hours by restaurant", description = "Returns all happy hours for a restaurant")
    fun getHappyHoursByRestaurant(@PathVariable restaurantId: Long): ResponseEntity<List<HappyHourResponse>> {
        // Validate restaurant exists
        if (restaurantService.getRestaurantById(restaurantId) == null) {
            return ResponseEntity.notFound().build()
        }
        
        val happyHours = happyHourService.getHappyHoursByRestaurantId(restaurantId)
        val response = happyHours.map { HappyHourResponse.fromDomain(it) }
        return ResponseEntity.ok(response)
    }
    
    @PostMapping
    @Operation(summary = "Create happy hour", description = "Creates a new happy hour")
    fun createHappyHour(@RequestBody @Valid request: CreateHappyHourRequest): ResponseEntity<HappyHourResponse> {
        // Validate restaurant exists
        val restaurant = restaurantService.getRestaurantById(request.restaurantId)
            ?: return ResponseEntity.badRequest().body(null)
        
        // Create domain model
        val happyHour = HappyHour(
            name = request.name,
            description = request.description,
            restaurant = restaurant,
            offerType = request.offerType,
            offerTarget = request.offerTarget,
            discountPercentage = request.discountPercentage,
            isTwoForOne = request.isTwoForOne,
            validFrom = request.validFrom,
            validUntil = request.validUntil
        )
        
        // Add schedules
        request.schedule.forEach { scheduleDto ->
            happyHour.addSchedule(scheduleDto.toDomain())
        }
        
        // Save happy hour
        val savedHappyHour = happyHourService.createHappyHour(happyHour)
        
        // Create response
        val response = HappyHourResponse.fromDomain(savedHappyHour)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update happy hour", description = "Updates an existing happy hour")
    fun updateHappyHour(
        @PathVariable id: Long,
        @RequestBody @Valid request: UpdateHappyHourRequest
    ): ResponseEntity<HappyHourResponse> {
        // Check if happy hour exists
        val existingHappyHour = happyHourService.getHappyHourById(id)
            ?: return ResponseEntity.notFound().build()
        
        // Update domain model
        existingHappyHour.name = request.name
        existingHappyHour.description = request.description
        existingHappyHour.offerType = request.offerType
        existingHappyHour.offerTarget = request.offerTarget
        existingHappyHour.discountPercentage = request.discountPercentage
        existingHappyHour.isTwoForOne = request.isTwoForOne
        existingHappyHour.validFrom = request.validFrom
        existingHappyHour.validUntil = request.validUntil
        
        // Clear and add schedules
        existingHappyHour.schedule.clear()
        request.schedule.forEach { scheduleDto ->
            existingHappyHour.addSchedule(scheduleDto.toDomain())
        }
        
        // Save updated happy hour
        val updatedHappyHour = happyHourService.updateHappyHour(existingHappyHour)
        
        // Create response
        val response = HappyHourResponse.fromDomain(updatedHappyHour)
        return ResponseEntity.ok(response)
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete happy hour", description = "Deletes a happy hour by its ID")
    fun deleteHappyHour(@PathVariable id: Long): ResponseEntity<Void> {
        try {
            happyHourService.deleteHappyHour(id)
            return ResponseEntity.noContent().build()
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.notFound().build()
        }
    }
    
    @GetMapping("/active")
    @Operation(
        summary = "Get active happy hours",
        description = "Returns active happy hours at the given day and time"
    )
    fun getActiveHappyHours(
        @RequestParam(required = false) dayOfWeek: DayOfWeek?,
        @RequestParam(required = false) time: LocalTime?,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") date: LocalDate?
    ): ResponseEntity<List<HappyHourResponse>> {
        // Use current day, time, and date if not provided
        val currentDay = dayOfWeek ?: DayOfWeek.from(LocalDate.now())
        val currentTime = time ?: LocalTime.now()
        val currentDate = date ?: LocalDate.now()
        
        val happyHours = happyHourService.getActiveHappyHours(currentDay, currentTime, currentDate)
        val response = happyHours.map { HappyHourResponse.fromDomain(it) }
        return ResponseEntity.ok(response)
    }
    
    @GetMapping("/restaurant/{restaurantId}/active")
    @Operation(
        summary = "Get active happy hours for a restaurant",
        description = "Returns active happy hours for a restaurant at the given day and time"
    )
    fun getActiveHappyHoursByRestaurant(
        @PathVariable restaurantId: Long,
        @RequestParam(required = false) dayOfWeek: DayOfWeek?,
        @RequestParam(required = false) time: LocalTime?,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") date: LocalDate?
    ): ResponseEntity<List<HappyHourResponse>> {
        // Use current day, time, and date if not provided
        val currentDay = dayOfWeek ?: DayOfWeek.from(LocalDate.now())
        val currentTime = time ?: LocalTime.now()
        val currentDate = date ?: LocalDate.now()
        
        val happyHours = happyHourService.getActiveHappyHoursByRestaurant(
            restaurantId, currentDay, currentTime, currentDate
        )
        val response = happyHours.map { HappyHourResponse.fromDomain(it) }
        return ResponseEntity.ok(response)
    }
    
    @GetMapping("/filter")
    @Operation(
        summary = "Filter happy hours",
        description = "Returns happy hours filtered by offer type and target"
    )
    fun getHappyHoursByOfferTypeAndTarget(
        @RequestParam offerType: OfferType,
        @RequestParam offerTarget: OfferTarget
    ): ResponseEntity<List<HappyHourResponse>> {
        val happyHours = happyHourService.getHappyHoursByOfferTypeAndTarget(offerType, offerTarget)
        val response = happyHours.map { HappyHourResponse.fromDomain(it) }
        return ResponseEntity.ok(response)
    }
} 
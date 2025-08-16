package com.jg.happyhour.application.controller

import com.jg.happyhour.application.dto.CreateRestaurantRequest
import com.jg.happyhour.application.dto.RestaurantResponse
import com.jg.happyhour.application.dto.RestaurantSummaryResponse
import com.jg.happyhour.application.dto.UpdateRestaurantRequest
import com.jg.happyhour.domain.model.Restaurant
import com.jg.happyhour.domain.service.RestaurantService
import com.jg.happyhour.infrastructure.service.GeocodingService
import com.jg.happyhour.infrastructure.service.TimezoneService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId

@RestController
@RequestMapping("/api/restaurants")
@Tag(name = "Restaurants", description = "Restaurant management endpoints")
class RestaurantController(
    private val restaurantService: RestaurantService,
    private val geocodingService: GeocodingService,
    private val timezoneService: TimezoneService
) {
    
    @GetMapping
    @Operation(summary = "Get all restaurants", description = "Returns a list of all restaurants")
    fun getAllRestaurants(): ResponseEntity<List<RestaurantSummaryResponse>> {
        val restaurants = restaurantService.getAllRestaurants()
        val response = restaurants.map { RestaurantSummaryResponse.fromDomain(it) }
        return ResponseEntity.ok(response)
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get restaurant by ID", description = "Returns a restaurant by its ID")
    fun getRestaurantById(@PathVariable id: Long): ResponseEntity<RestaurantResponse> {
        val restaurant = restaurantService.getRestaurantById(id)
            ?: return ResponseEntity.notFound().build()
        
        val response = RestaurantResponse.fromDomain(restaurant)
        return ResponseEntity.ok(response)
    }
    
    @PostMapping
    @Operation(summary = "Create restaurant", description = "Creates a new restaurant")
    fun createRestaurant(@RequestBody @Valid request: CreateRestaurantRequest): ResponseEntity<RestaurantResponse> {
        // Get coordinates from address if not provided
        val (latitude, longitude) = if (request.latitude != null && request.longitude != null) {
            Pair(request.latitude, request.longitude)
        } else {
            geocodingService.getCoordinates(request.address)
                ?: return ResponseEntity.badRequest().build()
        }
        
        // Validate timezone
        if (!timezoneService.isValidTimezone(request.timezone)) {
            return ResponseEntity.badRequest().build()
        }
        
        // Create domain model
        val restaurant = Restaurant(
            name = request.name,
            address = request.address,
            latitude = latitude,
            longitude = longitude,
            timezone = request.timezone
        )
        
        // Add working hours
        request.workingHours.forEach { workingHoursDto ->
            restaurant.addWorkingHours(workingHoursDto.toDomain())
        }
        
        // Save restaurant
        val savedRestaurant = restaurantService.createRestaurant(restaurant)
        
        // Create response
        val response = RestaurantResponse.fromDomain(savedRestaurant)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update restaurant", description = "Updates an existing restaurant")
    fun updateRestaurant(
        @PathVariable id: Long,
        @RequestBody @Valid request: UpdateRestaurantRequest
    ): ResponseEntity<RestaurantResponse> {
        // Check if restaurant exists
        val existingRestaurant = restaurantService.getRestaurantById(id)
            ?: return ResponseEntity.notFound().build()
        
        // Get coordinates from address if not provided
        val (latitude, longitude) = if (request.latitude != null && request.longitude != null) {
            Pair(request.latitude, request.longitude)
        } else {
            geocodingService.getCoordinates(request.address)
                ?: return ResponseEntity.badRequest().build()
        }
        
        // Validate timezone
        if (!timezoneService.isValidTimezone(request.timezone)) {
            return ResponseEntity.badRequest().build()
        }
        
        // Update domain model
        existingRestaurant.name = request.name
        existingRestaurant.address = request.address
        existingRestaurant.latitude = latitude
        existingRestaurant.longitude = longitude
        existingRestaurant.timezone = request.timezone
        
        // Clear and add working hours
        existingRestaurant.workingHours.clear()
        request.workingHours.forEach { workingHoursDto ->
            existingRestaurant.addWorkingHours(workingHoursDto.toDomain())
        }
        
        // Save updated restaurant
        val updatedRestaurant = restaurantService.updateRestaurant(existingRestaurant)
        
        // Create response
        val response = RestaurantResponse.fromDomain(updatedRestaurant)
        return ResponseEntity.ok(response)
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete restaurant", description = "Deletes a restaurant by its ID")
    fun deleteRestaurant(@PathVariable id: Long): ResponseEntity<Void> {
        try {
            restaurantService.deleteRestaurant(id)
            return ResponseEntity.noContent().build()
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.notFound().build()
        }
    }
    
    @GetMapping("/nearby")
    @Operation(
        summary = "Get nearby restaurants",
        description = "Returns restaurants within a specified radius from given coordinates"
    )
    fun getNearbyRestaurants(
        @RequestParam latitude: Double,
        @RequestParam longitude: Double,
        @RequestParam(defaultValue = "5.0") radiusInKm: Double
    ): ResponseEntity<List<RestaurantSummaryResponse>> {
        val restaurants = restaurantService.getNearbyRestaurants(latitude, longitude, radiusInKm)
        val response = restaurants.map { RestaurantSummaryResponse.fromDomain(it) }
        return ResponseEntity.ok(response)
    }
    
    @GetMapping("/happy-hours")
    @Operation(
        summary = "Get restaurants with active happy hours",
        description = "Returns restaurants with active happy hours at the given day and time"
    )
    fun getRestaurantsWithActiveHappyHours(
        @RequestParam(required = false) dayOfWeek: DayOfWeek?,
        @RequestParam(required = false) time: LocalTime?,
        @RequestParam(required = false) userTimezone: String?
    ): ResponseEntity<List<RestaurantSummaryResponse>> {
        // Use current day and time if not provided
        val currentDay = dayOfWeek ?: DayOfWeek.from(java.time.LocalDate.now())
        val currentTime = time ?: LocalTime.now()
        
        val restaurants = restaurantService.getRestaurantsWithActiveHappyHours(currentDay, currentTime)
        val response = restaurants.map { 
            RestaurantSummaryResponse.fromDomain(it, hasActiveHappyHour = true)
        }
        return ResponseEntity.ok(response)
    }
    
    @GetMapping("/nearby-happy-hours")
    @Operation(
        summary = "Get nearby restaurants with active happy hours",
        description = "Returns restaurants with active happy hours within a specified radius"
    )
    fun getNearbyRestaurantsWithActiveHappyHours(
        @RequestParam latitude: Double,
        @RequestParam longitude: Double,
        @RequestParam(defaultValue = "5.0") radiusInKm: Double,
        @RequestParam(required = false) dayOfWeek: DayOfWeek?,
        @RequestParam(required = false) time: LocalTime?,
        @RequestParam(required = false) userTimezone: String?
    ): ResponseEntity<List<RestaurantSummaryResponse>> {
        // Use current day and time if not provided
        val currentDay = dayOfWeek ?: DayOfWeek.from(java.time.LocalDate.now())
        val currentTime = time ?: LocalTime.now()
        
        val restaurants = restaurantService.getNearbyRestaurantsWithActiveHappyHours(
            latitude, longitude, radiusInKm, currentDay, currentTime
        )
        val response = restaurants.map { 
            RestaurantSummaryResponse.fromDomain(it, hasActiveHappyHour = true)
        }
        return ResponseEntity.ok(response)
    }
} 
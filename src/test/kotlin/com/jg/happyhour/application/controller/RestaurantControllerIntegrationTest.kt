package com.jg.happyhour.application.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.jg.happyhour.application.dto.CreateRestaurantRequest
import com.jg.happyhour.application.dto.WorkingHoursDto
import com.jg.happyhour.config.TestConfig
import com.jg.happyhour.domain.model.Restaurant
import com.jg.happyhour.domain.model.WorkingHours
import com.jg.happyhour.domain.service.RestaurantService
import com.jg.happyhour.infrastructure.service.GeocodingService
import com.jg.happyhour.infrastructure.service.TimezoneService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import java.time.DayOfWeek
import java.time.LocalTime

@WebMvcTest(RestaurantController::class)
@Import(TestConfig::class)
@ActiveProfiles("test")
class RestaurantControllerIntegrationTest {
    
    @Autowired
    private lateinit var mockMvc: MockMvc
    
    @Autowired
    private lateinit var objectMapper: ObjectMapper
    
    @MockBean
    private lateinit var restaurantService: RestaurantService
    
    @MockBean
    private lateinit var geocodingService: GeocodingService
    
    @MockBean
    private lateinit var timezoneService: TimezoneService
    
    private lateinit var testRestaurant: Restaurant
    
    @BeforeEach
    fun setUp() {
        testRestaurant = Restaurant(
            id = 1L,
            name = "Test Restaurant",
            address = "123 Test Street",
            latitude = 40.7128,
            longitude = -74.0060,
            timezone = "America/New_York"
        )
        
        val workingHours = WorkingHours(
            dayOfWeek = DayOfWeek.MONDAY,
            openTime = LocalTime.of(8, 0),
            closeTime = LocalTime.of(22, 0)
        )
        
        testRestaurant.addWorkingHours(workingHours)
        
        // Mock timezone service
        whenever(timezoneService.isValidTimezone(any())).thenReturn(true)
        
        // Mock geocoding service for tests that need it
        whenever(geocodingService.getCoordinates(any()))
            .thenReturn(Pair(34.0522, -118.2437))
    }
    
    @Test
    fun `getAllRestaurants should return all restaurants`() {
        // Given
        val restaurants = listOf(testRestaurant)
        whenever(restaurantService.getAllRestaurants()).thenReturn(restaurants)
        
        // When/Then
        mockMvc.perform(get("/api/restaurants"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$[0].id").value(testRestaurant.id))
            .andExpect(jsonPath("$[0].name").value(testRestaurant.name))
            .andExpect(jsonPath("$[0].address").value(testRestaurant.address))
            .andExpect(jsonPath("$[0].latitude").value(testRestaurant.latitude))
            .andExpect(jsonPath("$[0].longitude").value(testRestaurant.longitude))
            .andExpect(jsonPath("$[0].timezone").value(testRestaurant.timezone))
    }
    
    @Test
    fun `getRestaurantById should return restaurant when found`() {
        // Given
        whenever(restaurantService.getRestaurantById(1L)).thenReturn(testRestaurant)
        
        // When/Then
        mockMvc.perform(get("/api/restaurants/1"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(testRestaurant.id))
            .andExpect(jsonPath("$.name").value(testRestaurant.name))
            .andExpect(jsonPath("$.address").value(testRestaurant.address))
    }
    
    @Test
    fun `getRestaurantById should return 404 when not found`() {
        // Given
        whenever(restaurantService.getRestaurantById(999L)).thenReturn(null)
        
        // When/Then
        mockMvc.perform(get("/api/restaurants/999"))
            .andExpect(status().isNotFound)
    }
    
    @Test
    fun `createRestaurant should create and return restaurant`() {
        // Given
        val createRequest = CreateRestaurantRequest(
            name = "New Restaurant",
            address = "456 New Street",
            latitude = 34.0522,
            longitude = -118.2437,
            timezone = "America/Los_Angeles",
            workingHours = listOf(
                WorkingHoursDto(
                    dayOfWeek = DayOfWeek.MONDAY,
                    openTime = LocalTime.of(9, 0),
                    closeTime = LocalTime.of(21, 0)
                )
            )
        )
        
        val createdRestaurant = Restaurant(
            id = 2L,
            name = createRequest.name,
            address = createRequest.address,
            latitude = createRequest.latitude!!,
            longitude = createRequest.longitude!!,
            timezone = createRequest.timezone
        )
        
        createdRestaurant.addWorkingHours(
            WorkingHours(
                dayOfWeek = DayOfWeek.MONDAY,
                openTime = LocalTime.of(9, 0),
                closeTime = LocalTime.of(21, 0)
            )
        )
        
        whenever(restaurantService.createRestaurant(any())).thenReturn(createdRestaurant)
        
        // When/Then
        mockMvc.perform(
            post("/api/restaurants")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest))
        )
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(createdRestaurant.id))
            .andExpect(jsonPath("$.name").value(createdRestaurant.name))
            .andExpect(jsonPath("$.address").value(createdRestaurant.address))
    }
    
    @Test
    fun `createRestaurant should use geocoding service when coordinates not provided`() {
        // Given
        val createRequest = CreateRestaurantRequest(
            name = "New Restaurant",
            address = "456 New Street",
            timezone = "America/Los_Angeles"
        )
        
        val coordinates = Pair(34.0522, -118.2437)
        whenever(geocodingService.getCoordinates(createRequest.address)).thenReturn(coordinates)
        
        val createdRestaurant = Restaurant(
            id = 2L,
            name = createRequest.name,
            address = createRequest.address,
            latitude = coordinates.first,
            longitude = coordinates.second,
            timezone = createRequest.timezone
        )
        
        whenever(restaurantService.createRestaurant(any())).thenReturn(createdRestaurant)
        
        // When/Then
        mockMvc.perform(
            post("/api/restaurants")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest))
        )
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(createdRestaurant.id))
            .andExpect(jsonPath("$.latitude").value(coordinates.first))
            .andExpect(jsonPath("$.longitude").value(coordinates.second))
    }
    
    @Test
    fun `deleteRestaurant should return 204 when restaurant deleted`() {
        // Given
        whenever(restaurantService.getRestaurantById(1L)).thenReturn(testRestaurant)
        
        // When/Then
        mockMvc.perform(delete("/api/restaurants/1"))
            .andExpect(status().isNoContent)
    }
    
    @Test
    fun `getNearbyRestaurants should return restaurants within radius`() {
        // Given
        val restaurants = listOf(testRestaurant)
        whenever(restaurantService.getNearbyRestaurants(40.7128, -74.0060, 5.0)).thenReturn(restaurants)
        
        // When/Then
        mockMvc.perform(
            get("/api/restaurants/nearby")
                .param("latitude", "40.7128")
                .param("longitude", "-74.0060")
                .param("radiusInKm", "5.0")
        )
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$[0].id").value(testRestaurant.id))
            .andExpect(jsonPath("$[0].name").value(testRestaurant.name))
    }
} 
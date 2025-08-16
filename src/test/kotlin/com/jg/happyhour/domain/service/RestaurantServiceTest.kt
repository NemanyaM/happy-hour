package com.jg.happyhour.domain.service

import com.jg.happyhour.domain.model.Restaurant
import com.jg.happyhour.domain.model.WorkingHours
import com.jg.happyhour.domain.repository.RestaurantRepository
import com.jg.happyhour.domain.service.impl.RestaurantServiceImpl
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.time.DayOfWeek
import java.time.LocalTime

@ExtendWith(MockitoExtension::class)
class RestaurantServiceTest {
    
    @Mock
    private lateinit var restaurantRepository: RestaurantRepository
    
    @InjectMocks
    private lateinit var restaurantService: RestaurantServiceImpl
    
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
    }
    
    @Test
    fun `getRestaurantById should return restaurant when found`() {
        // Given
        whenever(restaurantRepository.findById(1L)).thenReturn(testRestaurant)
        
        // When
        val result = restaurantService.getRestaurantById(1L)
        
        // Then
        assertNotNull(result)
        assertEquals(1L, result?.id)
        assertEquals("Test Restaurant", result?.name)
        verify(restaurantRepository, times(1)).findById(1L)
    }
    
    @Test
    fun `getRestaurantById should return null when not found`() {
        // Given
        whenever(restaurantRepository.findById(999L)).thenReturn(null)
        
        // When
        val result = restaurantService.getRestaurantById(999L)
        
        // Then
        assertNull(result)
        verify(restaurantRepository, times(1)).findById(999L)
    }
    
    @Test
    fun `getAllRestaurants should return all restaurants`() {
        // Given
        val restaurants = listOf(
            testRestaurant,
            Restaurant(
                id = 2L,
                name = "Another Restaurant",
                address = "456 Another Street",
                latitude = 34.0522,
                longitude = -118.2437,
                timezone = "America/Los_Angeles"
            )
        )
        
        whenever(restaurantRepository.findAll()).thenReturn(restaurants)
        
        // When
        val result = restaurantService.getAllRestaurants()
        
        // Then
        assertNotNull(result)
        assertEquals(2, result.size)
        assertEquals(1L, result[0].id)
        assertEquals(2L, result[1].id)
        verify(restaurantRepository, times(1)).findAll()
    }
    
    @Test
    fun `createRestaurant should save and return the restaurant`() {
        // Given
        whenever(restaurantRepository.save(any())).thenReturn(testRestaurant)
        
        // When
        val result = restaurantService.createRestaurant(testRestaurant)
        
        // Then
        assertNotNull(result)
        assertEquals(1L, result.id)
        assertEquals("Test Restaurant", result.name)
        verify(restaurantRepository, times(1)).save(testRestaurant)
    }
    
    @Test
    fun `updateRestaurant should update and return the restaurant when found`() {
        // Given
        whenever(restaurantRepository.findById(1L)).thenReturn(testRestaurant)
        whenever(restaurantRepository.save(any())).thenReturn(testRestaurant.apply { 
            name = "Updated Restaurant" 
        })
        
        // When
        testRestaurant.name = "Updated Restaurant"
        val result = restaurantService.updateRestaurant(testRestaurant)
        
        // Then
        assertNotNull(result)
        assertEquals(1L, result.id)
        assertEquals("Updated Restaurant", result.name)
        verify(restaurantRepository, times(1)).findById(1L)
        verify(restaurantRepository, times(1)).save(testRestaurant)
    }
    
    @Test
    fun `updateRestaurant should throw exception when restaurant not found`() {
        // Given
        val nonExistentRestaurant = Restaurant(
            id = 999L,
            name = "Non-existent Restaurant",
            address = "999 No Street",
            latitude = 0.0,
            longitude = 0.0,
            timezone = "America/New_York"
        )
        
        whenever(restaurantRepository.findById(999L)).thenReturn(null)
        
        // When / Then
        assertThrows(IllegalArgumentException::class.java) {
            restaurantService.updateRestaurant(nonExistentRestaurant)
        }
        
        verify(restaurantRepository, times(1)).findById(999L)
        verify(restaurantRepository, never()).save(any())
    }
    
    @Test
    fun `deleteRestaurant should delete restaurant when found`() {
        // Given
        whenever(restaurantRepository.findById(1L)).thenReturn(testRestaurant)
        doNothing().whenever(restaurantRepository).delete(testRestaurant)
        
        // When
        restaurantService.deleteRestaurant(1L)
        
        // Then
        verify(restaurantRepository, times(1)).findById(1L)
        verify(restaurantRepository, times(1)).delete(testRestaurant)
    }
    
    @Test
    fun `deleteRestaurant should throw exception when restaurant not found`() {
        // Given
        whenever(restaurantRepository.findById(999L)).thenReturn(null)
        
        // When / Then
        assertThrows(IllegalArgumentException::class.java) {
            restaurantService.deleteRestaurant(999L)
        }
        
        verify(restaurantRepository, times(1)).findById(999L)
        verify(restaurantRepository, never()).delete(any())
    }
    
    @Test
    fun `getNearbyRestaurants should return restaurants within radius`() {
        // Given
        val restaurants = listOf(testRestaurant)
        whenever(restaurantRepository.findNearby(40.7128, -74.0060, 5.0)).thenReturn(restaurants)
        
        // When
        val result = restaurantService.getNearbyRestaurants(40.7128, -74.0060, 5.0)
        
        // Then
        assertNotNull(result)
        assertEquals(1, result.size)
        assertEquals(1L, result[0].id)
        verify(restaurantRepository, times(1)).findNearby(40.7128, -74.0060, 5.0)
    }
    
    @Test
    fun `getRestaurantsWithActiveHappyHours should return restaurants with active happy hours`() {
        // Given
        val day = DayOfWeek.MONDAY
        val time = LocalTime.of(17, 0)
        val restaurants = listOf(testRestaurant)
        
        whenever(restaurantRepository.findWithActiveHappyHours(day, time)).thenReturn(restaurants)
        
        // When
        val result = restaurantService.getRestaurantsWithActiveHappyHours(day, time)
        
        // Then
        assertNotNull(result)
        assertEquals(1, result.size)
        assertEquals(1L, result[0].id)
        verify(restaurantRepository, times(1)).findWithActiveHappyHours(day, time)
    }
    
    @Test
    fun `getNearbyRestaurantsWithActiveHappyHours should return nearby restaurants with active happy hours`() {
        // Given
        val day = DayOfWeek.MONDAY
        val time = LocalTime.of(17, 0)
        val restaurants = listOf(testRestaurant)
        
        whenever(restaurantRepository.findNearbyWithActiveHappyHours(40.7128, -74.0060, 5.0, day, time))
            .thenReturn(restaurants)
        
        // When
        val result = restaurantService.getNearbyRestaurantsWithActiveHappyHours(40.7128, -74.0060, 5.0, day, time)
        
        // Then
        assertNotNull(result)
        assertEquals(1, result.size)
        assertEquals(1L, result[0].id)
        verify(restaurantRepository, times(1))
            .findNearbyWithActiveHappyHours(40.7128, -74.0060, 5.0, day, time)
    }
} 
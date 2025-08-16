package com.jg.happyhour.domain.service

import com.jg.happyhour.domain.model.HappyHour
import com.jg.happyhour.domain.model.HappyHourSchedule
import com.jg.happyhour.domain.model.OfferTarget
import com.jg.happyhour.domain.model.OfferType
import com.jg.happyhour.domain.model.Restaurant
import com.jg.happyhour.domain.repository.HappyHourRepository
import com.jg.happyhour.domain.repository.RestaurantRepository
import com.jg.happyhour.domain.service.impl.HappyHourServiceImpl
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

@ExtendWith(MockitoExtension::class)
class HappyHourServiceTest {
    
    @Mock
    private lateinit var happyHourRepository: HappyHourRepository
    
    @Mock
    private lateinit var restaurantRepository: RestaurantRepository
    
    @InjectMocks
    private lateinit var happyHourService: HappyHourServiceImpl
    
    private lateinit var testRestaurant: Restaurant
    private lateinit var testHappyHour: HappyHour
    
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
        
        testHappyHour = HappyHour(
            id = 1L,
            name = "Happy Hour Test",
            description = "Test happy hour",
            restaurant = testRestaurant,
            offerType = OfferType.DISCOUNT,
            offerTarget = OfferTarget.DRINKS,
            discountPercentage = 20,
            isTwoForOne = false,
            validFrom = LocalDate.now().minusDays(30),
            validUntil = LocalDate.now().plusDays(30)
        )
        
        val schedule = HappyHourSchedule(
            dayOfWeek = DayOfWeek.MONDAY,
            startTime = LocalTime.of(16, 0),
            endTime = LocalTime.of(19, 0)
        )
        
        testHappyHour.addSchedule(schedule)
    }
    
    @Test
    fun `getHappyHourById should return happy hour when found`() {
        // Given
        whenever(happyHourRepository.findById(1L)).thenReturn(testHappyHour)
        
        // When
        val result = happyHourService.getHappyHourById(1L)
        
        // Then
        assertNotNull(result)
        assertEquals(1L, result?.id)
        assertEquals("Happy Hour Test", result?.name)
        verify(happyHourRepository, times(1)).findById(1L)
    }
    
    @Test
    fun `getHappyHourById should return null when not found`() {
        // Given
        whenever(happyHourRepository.findById(999L)).thenReturn(null)
        
        // When
        val result = happyHourService.getHappyHourById(999L)
        
        // Then
        assertNull(result)
        verify(happyHourRepository, times(1)).findById(999L)
    }
    
    @Test
    fun `getHappyHoursByRestaurantId should return happy hours for a restaurant`() {
        // Given
        val happyHours = listOf(testHappyHour)
        whenever(happyHourRepository.findAllByRestaurantId(1L)).thenReturn(happyHours)
        
        // When
        val result = happyHourService.getHappyHoursByRestaurantId(1L)
        
        // Then
        assertNotNull(result)
        assertEquals(1, result.size)
        assertEquals(1L, result[0].id)
        assertEquals("Happy Hour Test", result[0].name)
        verify(happyHourRepository, times(1)).findAllByRestaurantId(1L)
    }
    
    @Test
    fun `createHappyHour should save and return the happy hour when restaurant exists`() {
        // Given
        whenever(restaurantRepository.findById(1L)).thenReturn(testRestaurant)
        whenever(happyHourRepository.save(any())).thenReturn(testHappyHour)
        
        // When
        val result = happyHourService.createHappyHour(testHappyHour)
        
        // Then
        assertNotNull(result)
        assertEquals(1L, result.id)
        assertEquals("Happy Hour Test", result.name)
        assertEquals(testRestaurant, result.restaurant)
        verify(restaurantRepository, times(1)).findById(testRestaurant.id!!)
        verify(happyHourRepository, times(1)).save(testHappyHour)
    }
    
    @Test
    fun `createHappyHour should throw exception when restaurant does not exist`() {
        // Given
        val happyHourWithNonExistentRestaurant = HappyHour(
            name = "Invalid Happy Hour",
            description = "Happy hour with non-existent restaurant",
            restaurant = Restaurant(id = 999L, name = "", address = "", latitude = 0.0, longitude = 0.0, timezone = ""),
            offerType = OfferType.DISCOUNT,
            offerTarget = OfferTarget.DRINKS,
            discountPercentage = 10,
            isTwoForOne = false,
            validFrom = LocalDate.now()
        )
        
        whenever(restaurantRepository.findById(999L)).thenReturn(null)
        
        // When / Then
        assertThrows(IllegalArgumentException::class.java) {
            happyHourService.createHappyHour(happyHourWithNonExistentRestaurant)
        }
        
        verify(restaurantRepository, times(1)).findById(999L)
        verify(happyHourRepository, never()).save(any())
    }
    
    @Test
    fun `updateHappyHour should update and return the happy hour when found`() {
        // Given
        whenever(happyHourRepository.findById(1L)).thenReturn(testHappyHour)
        whenever(happyHourRepository.save(any())).thenReturn(testHappyHour.apply {
            name = "Updated Happy Hour"
        })
        
        // When
        testHappyHour.name = "Updated Happy Hour"
        val result = happyHourService.updateHappyHour(testHappyHour)
        
        // Then
        assertNotNull(result)
        assertEquals(1L, result.id)
        assertEquals("Updated Happy Hour", result.name)
        verify(happyHourRepository, times(1)).findById(1L)
        verify(happyHourRepository, times(1)).save(testHappyHour)
    }
    
    @Test
    fun `updateHappyHour should throw exception when happy hour not found`() {
        // Given
        val nonExistentHappyHour = HappyHour(
            id = 999L,
            name = "Non-existent Happy Hour",
            description = "This happy hour does not exist",
            restaurant = testRestaurant,
            offerType = OfferType.DISCOUNT,
            offerTarget = OfferTarget.DRINKS,
            discountPercentage = 15,
            isTwoForOne = false,
            validFrom = LocalDate.now()
        )
        
        whenever(happyHourRepository.findById(999L)).thenReturn(null)
        
        // When / Then
        assertThrows(IllegalArgumentException::class.java) {
            happyHourService.updateHappyHour(nonExistentHappyHour)
        }
        
        verify(happyHourRepository, times(1)).findById(999L)
        verify(happyHourRepository, never()).save(any())
    }
    
    @Test
    fun `deleteHappyHour should delete happy hour when found`() {
        // Given
        whenever(happyHourRepository.findById(1L)).thenReturn(testHappyHour)
        doNothing().whenever(happyHourRepository).delete(testHappyHour)
        
        // When
        happyHourService.deleteHappyHour(1L)
        
        // Then
        verify(happyHourRepository, times(1)).findById(1L)
        verify(happyHourRepository, times(1)).delete(testHappyHour)
    }
    
    @Test
    fun `deleteHappyHour should throw exception when happy hour not found`() {
        // Given
        whenever(happyHourRepository.findById(999L)).thenReturn(null)
        
        // When / Then
        assertThrows(IllegalArgumentException::class.java) {
            happyHourService.deleteHappyHour(999L)
        }
        
        verify(happyHourRepository, times(1)).findById(999L)
        verify(happyHourRepository, never()).delete(any())
    }
    
    @Test
    fun `getActiveHappyHours should return active happy hours for given day and time`() {
        // Given
        val day = DayOfWeek.MONDAY
        val time = LocalTime.of(17, 0)
        val date = LocalDate.now()
        val activeHappyHours = listOf(testHappyHour)
        
        whenever(happyHourRepository.findActiveHappyHours(day, time, date)).thenReturn(activeHappyHours)
        
        // When
        val result = happyHourService.getActiveHappyHours(day, time, date)
        
        // Then
        assertNotNull(result)
        assertEquals(1, result.size)
        assertEquals(1L, result[0].id)
        verify(happyHourRepository, times(1)).findActiveHappyHours(day, time, date)
    }
    
    @Test
    fun `getActiveHappyHoursByRestaurant should return active happy hours for a restaurant`() {
        // Given
        val restaurantId = 1L
        val day = DayOfWeek.MONDAY
        val time = LocalTime.of(17, 0)
        val date = LocalDate.now()
        val activeHappyHours = listOf(testHappyHour)
        
        whenever(restaurantRepository.findById(restaurantId)).thenReturn(testRestaurant)
        whenever(happyHourRepository.findActiveHappyHoursByRestaurant(restaurantId, day, time, date))
            .thenReturn(activeHappyHours)
        
        // When
        val result = happyHourService.getActiveHappyHoursByRestaurant(restaurantId, day, time, date)
        
        // Then
        assertNotNull(result)
        assertEquals(1, result.size)
        assertEquals(1L, result[0].id)
        verify(restaurantRepository, times(1)).findById(restaurantId)
        verify(happyHourRepository, times(1)).findActiveHappyHoursByRestaurant(restaurantId, day, time, date)
    }
    
    @Test
    fun `getActiveHappyHoursByRestaurant should throw exception when restaurant not found`() {
        // Given
        val nonExistentRestaurantId = 999L
        val day = DayOfWeek.MONDAY
        val time = LocalTime.of(17, 0)
        val date = LocalDate.now()
        
        whenever(restaurantRepository.findById(nonExistentRestaurantId)).thenReturn(null)
        
        // When / Then
        assertThrows(IllegalArgumentException::class.java) {
            happyHourService.getActiveHappyHoursByRestaurant(nonExistentRestaurantId, day, time, date)
        }
        
        verify(restaurantRepository, times(1)).findById(nonExistentRestaurantId)
        verify(happyHourRepository, never()).findActiveHappyHoursByRestaurant(any(), any(), any(), any())
    }
    
    @Test
    fun `getHappyHoursByOfferTypeAndTarget should return happy hours by offer type and target`() {
        // Given
        val offerType = OfferType.DISCOUNT
        val offerTarget = OfferTarget.DRINKS
        val happyHours = listOf(testHappyHour)
        
        whenever(happyHourRepository.findByOfferTypeAndTarget(offerType, offerTarget)).thenReturn(happyHours)
        
        // When
        val result = happyHourService.getHappyHoursByOfferTypeAndTarget(offerType, offerTarget)
        
        // Then
        assertNotNull(result)
        assertEquals(1, result.size)
        assertEquals(1L, result[0].id)
        assertEquals(offerType, result[0].offerType)
        assertEquals(offerTarget, result[0].offerTarget)
        verify(happyHourRepository, times(1)).findByOfferTypeAndTarget(offerType, offerTarget)
    }
} 
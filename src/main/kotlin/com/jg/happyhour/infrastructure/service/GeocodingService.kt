package com.jg.happyhour.infrastructure.service

import com.google.maps.GeoApiContext
import com.google.maps.GeocodingApi
import com.google.maps.model.GeocodingResult
import com.google.maps.model.LatLng
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.concurrent.TimeUnit

@Service
class GeocodingService(
    @Value("\${google.maps.api.key}")
    private val apiKey: String
) {
    private val context: GeoApiContext = GeoApiContext.Builder()
        .apiKey(apiKey)
        .connectTimeout(2, TimeUnit.SECONDS)
        .readTimeout(2, TimeUnit.SECONDS)
        .maxRetries(3)
        .build()
    
    /**
     * Get coordinates (latitude and longitude) for a given address
     * @param address The address to geocode
     * @return Pair of latitude and longitude, or null if geocoding failed
     */
    fun getCoordinates(address: String): Pair<Double, Double>? {
        try {
            val results: Array<GeocodingResult> = GeocodingApi.geocode(context, address).await()
            
            if (results.isNotEmpty()) {
                val location = results[0].geometry.location
                return Pair(location.lat, location.lng)
            }
            
            return null
        } catch (e: Exception) {
            // Log the error
            e.printStackTrace()
            return null
        }
    }
    
    /**
     * Get address for a given set of coordinates
     * @param latitude The latitude
     * @param longitude The longitude
     * @return The formatted address, or null if reverse geocoding failed
     */
    fun getAddress(latitude: Double, longitude: Double): String? {
        try {
            val latLng = LatLng(latitude, longitude)
            val results = GeocodingApi.reverseGeocode(context, latLng).await()
            
            if (results.isNotEmpty()) {
                return results[0].formattedAddress
            }
            
            return null
        } catch (e: Exception) {
            // Log the error
            e.printStackTrace()
            return null
        }
    }
    
    /**
     * Calculate distance between two points using the Haversine formula
     * @param lat1 Latitude of first point
     * @param lon1 Longitude of first point
     * @param lat2 Latitude of second point
     * @param lon2 Longitude of second point
     * @return Distance in kilometers
     */
    fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Earth's radius in kilometers
        
        val latDistance = Math.toRadians(lat2 - lat1)
        val lonDistance = Math.toRadians(lon2 - lon1)
        
        val a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2)
        
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        
        return r * c
    }
} 
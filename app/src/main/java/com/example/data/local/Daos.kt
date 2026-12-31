package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ListingDao {
    @Query("SELECT * FROM listings ORDER BY isUserAdded DESC, availableToday DESC, distanceKm ASC")
    fun observeAllListings(): Flow<List<ListingEntity>>

    @Query("SELECT COUNT(*) FROM listings")
    suspend fun countListings(): Int

    @Query("SELECT COUNT(*) FROM listings WHERE category = :category")
    suspend fun countByCategory(category: String): Int

    @Query("SELECT COUNT(*) FROM listings WHERE isUserAdded = 0 AND (category IN ('FIVE_MOLDS', 'NINE_MOLDS') OR village NOT IN ('Tirupati', 'Chandragiri', 'Renigunta', 'Puttur', 'Srikalahasti', 'Pakala'))")
    suspend fun countOutdatedSamples(): Int

    @Query("DELETE FROM listings WHERE isUserAdded = 0")
    suspend fun deleteSampleListings()

    @Query("UPDATE listings SET village = 'Tirupati', district = 'Tirupati' WHERE LOWER(village) LIKE '%ukiah%' OR LOWER(village) LIKE '%mendocino%' OR LOWER(village) LIKE '%california%' OR LOWER(district) LIKE '%mendocino%' OR LOWER(district) LIKE '%california%'")
    suspend fun sanitizeListingLocations()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: ListingEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(listings: List<ListingEntity>)

    @Query("DELETE FROM listings WHERE id = :id AND isUserAdded = 1")
    suspend fun deleteUserListing(id: Long)
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun observeAllBookings(): Flow<List<BookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity): Long

    @Query("UPDATE bookings SET village = 'Tirupati, Andhra Pradesh' WHERE LOWER(village) LIKE '%ukiah%' OR LOWER(village) LIKE '%mendocino%' OR LOWER(village) LIKE '%california%' OR LOWER(village) LIKE '%live gps%' OR TRIM(village) = ''")
    suspend fun sanitizeBookingLocations()

    @Query("DELETE FROM bookings WHERE id = :id")
    suspend fun deleteBookingById(id: Long)
}

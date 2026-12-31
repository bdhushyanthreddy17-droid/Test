package com.example.data.repository

import com.example.data.local.BookingDao
import com.example.data.local.BookingEntity
import com.example.data.local.ListingDao
import com.example.data.local.ListingEntity
import com.example.data.local.SampleData
import com.example.data.model.CropDiseaseResult
import com.example.data.model.CropType
import kotlinx.coroutines.flow.Flow

class RaithuRepository(
    private val listingDao: ListingDao,
    private val bookingDao: BookingDao
) {
    val allListings: Flow<List<ListingEntity>> = listingDao.observeAllListings()
    val allBookings: Flow<List<BookingEntity>> = bookingDao.observeAllBookings()

    suspend fun ensureSeeded() {
        bookingDao.sanitizeBookingLocations()
        listingDao.sanitizeListingLocations()
        val total = listingDao.countListings()
        if (total == 0 || listingDao.countOutdatedSamples() > 0) {
            listingDao.deleteSampleListings()
            listingDao.insertAll(SampleData.initialListings)
            return
        }
        val grouped = SampleData.initialListings.groupBy { it.category }
        val toInsert = mutableListOf<ListingEntity>()
        for ((category, items) in grouped) {
            if (listingDao.countByCategory(category) == 0) {
                toInsert.addAll(items)
            }
        }
        if (toInsert.isNotEmpty()) {
            listingDao.insertAll(toInsert)
        }
    }

    suspend fun addListing(listing: ListingEntity): Long = listingDao.insertListing(listing)

    suspend fun deleteUserListing(id: Long) = listingDao.deleteUserListing(id)

    suspend fun createBooking(booking: BookingEntity): Long = bookingDao.insertBooking(booking)

    suspend fun deleteBooking(id: Long) = bookingDao.deleteBookingById(id)

    fun diagnoseCropSample(crop: CropType): CropDiseaseResult {
        return SampleData.getDiseaseResults(crop).first()
    }
}

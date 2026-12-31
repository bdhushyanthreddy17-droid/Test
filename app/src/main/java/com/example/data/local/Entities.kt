package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "listings")
data class ListingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String, // TRACTOR, HARVESTER, SPRAYER, LABOUR
    val ownerName: String,
    val driverName: String = "",
    val driverPhone: String = "",
    val titleEn: String,
    val titleTe: String,
    val village: String,
    val district: String,
    val distanceKm: Double,
    val priceAmount: Int,
    val priceUnit: String, // hour, acre, day
    val rating: Double,
    val reviewCount: Int,
    val availableToday: Boolean,
    val phone: String,
    val experienceNote: String,
    val isUserAdded: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listingId: Long,
    val category: String,
    val serviceTitle: String,
    val providerName: String,
    val providerPhone: String,
    val driverName: String = "",
    val driverPhone: String = "",
    val driverDistanceKm: Double = 0.0,
    val farmerName: String,
    val farmerPhone: String,
    val village: String,
    val bookingDate: String,
    val acres: Int,
    val priceLabel: String,
    val status: String = "Confirmed",
    val createdAt: Long = System.currentTimeMillis()
)

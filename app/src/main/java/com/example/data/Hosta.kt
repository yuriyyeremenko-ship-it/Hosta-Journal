package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hostas")
data class Hosta(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val imagesStr: String = "", // Semicolon separated image paths or URLs
    val dateAcquired: String = "", // e.g. "2024" or "May 2024"
    val nursery: String = "", // Seller/source
    val gardenLocation: String = "", // Location/planting area
    val locationComments: String = "", // Detailed garden location comments/notes
    val gpsLatitude: String = "", // Separate GPS coordinate: Latitude
    val gpsLongitude: String = "", // Separate GPS coordinate: Longitude
    val purchaseDate: String = "", // Info of when the plant was purchased
    val notes: String = "",
    val size: String = "Medium", // Mini, Small, Medium, Large, Gigantic
    val color: String = "Green", // Blue, Emerald, Yellow, Green, Variegated, White-centered
    val sunTolerance: String = "Part Shade", // Full Shade, Part Shade, Sun Tolerant, Full Sun
    val slugResistance: String = "Medium", // High, Medium, Low
    val fragrant: Boolean = false,
    val leafTexture: String = "Smooth", // Smooth, Pebbled, Corrugated, Wavy
    val pricePaid: Double = 0.0,
    val hybridizer: String = "",
    val sportOrSeedling: String = "Cultivar", // Cultivar, Sport, Seedling
    val parentHostaId: Int? = null, // Link to another hosta in garden
    val parentCultivarName: String = "", // Free-text parent name
    val growthRate: String = "Medium", // Fast, Medium, Slow
    val isFavorite: Boolean = false,
    val status: String = "Active", // Active, Lost, Divided
    val historyStr: String = "", // Semicolon separated log entries or notes
    val dateAdded: Long = System.currentTimeMillis()
) {
    // Helper to get back list of images
    fun getImages(): List<String> {
        if (imagesStr.isBlank()) return emptyList()
        return imagesStr.split(";").filter { it.isNotBlank() }
    }

    // Helper to get history items
    fun getHistory(): List<String> {
        if (historyStr.isBlank()) return emptyList()
        return historyStr.split(";").filter { it.isNotBlank() }
    }
}

@Entity(tableName = "wishlist_items")
data class WishlistItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val imageUrl: String = "", // Photo link or locally added photo
    val notes: String = "",
    val sourceUrl: String = "",
    val priority: String = "Medium", // Low, Medium, High
    val isFavorite: Boolean = false,
    val dateAdded: Long = System.currentTimeMillis()
)

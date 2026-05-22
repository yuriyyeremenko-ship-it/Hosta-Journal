package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.api.HostaProfile
import com.example.data.AppDatabase
import com.example.data.Hosta
import com.example.data.HostaRepository
import com.example.data.WishlistItem
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Filter structures for the intense filtering features
data class HostaFilterState(
    val searchQuery: String = "",
    val size: String = "All", // All, Mini, Small, Medium, Large, Gigantic
    val color: String = "All", // All, Blue, Emerald, Yellow, Green, Variegated, White-centered
    val sunTolerance: String = "All", // All, Full Shade, Part Shade, Sun Tolerant, Full Sun
    val slugResistance: String = "All", // All, High, Medium, Low
    val fragrant: String = "All", // All, Fragrant, Non-Fragrant
    val leafTexture: String = "All", // All, Smooth, Pebbled, Corrugated, Wavy
    val priceRange: String = "All", // All, Low (<$15), Medium ($15-$35), High (>$35)
    val growthRate: String = "All", // All, Fast, Medium, Slow
    val sportOrSeedling: String = "All", // All, Cultivar, Sport, Seedling
    val status: String = "Active", // Active, Lost, Divided, All
    val sortBy: String = "Alphabetical (A-Z)" // Alphabetical (A-Z), Alphabetical (Z-A), Acquired Date (Newest), Acquired Date (Oldest)
)

sealed interface GeminiUiState {
    object Idle : GeminiUiState
    object Loading : GeminiUiState
    data class Success(val profile: HostaProfile) : GeminiUiState
    data class Error(val message: String) : GeminiUiState
}

class HostaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HostaRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = HostaRepository(database.hostaDao())
    }

    // Hot streams for raw database objects
    val allHostas: StateFlow<List<Hosta>> = repository.allHostas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWishlistItems: StateFlow<List<WishlistItem>> = repository.allWishlistItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active screen filtering state
    private val _filterState = MutableStateFlow(HostaFilterState())
    val filterState: StateFlow<HostaFilterState> = _filterState.asStateFlow()

    // Gemini Auto-fill helper state
    private val _geminiState = MutableStateFlow<GeminiUiState>(GeminiUiState.Idle)
    val geminiState: StateFlow<GeminiUiState> = _geminiState.asStateFlow()

    // Computed filtered hostas list
    val filteredHostas: StateFlow<List<Hosta>> = combine(allHostas, _filterState) { list, filter ->
        var result = list

        // Apply Status Filter
        if (filter.status != "All") {
            result = result.filter { it.status.equals(filter.status, ignoreCase = true) }
        }

        // Apply Search (Cultivar Name, Notes, nursery, location, hybridizer)
        if (filter.searchQuery.isNotBlank()) {
            val q = filter.searchQuery.trim().lowercase()
            result = result.filter {
                it.name.lowercase().contains(q) ||
                it.notes.lowercase().contains(q) ||
                it.nursery.lowercase().contains(q) ||
                it.gardenLocation.lowercase().contains(q) ||
                it.hybridizer.lowercase().contains(q)
            }
        }

        // Apply Size Filter
        if (filter.size != "All") {
            result = result.filter { it.size.equals(filter.size, ignoreCase = true) }
        }

        // Apply Color Filter
        if (filter.color != "All") {
            result = result.filter { it.color.equals(filter.color, ignoreCase = true) }
        }

        // Apply Sun Tolerance
        if (filter.sunTolerance != "All") {
            result = result.filter { it.sunTolerance.equals(filter.sunTolerance, ignoreCase = true) }
        }

        // Apply Slug Resistance
        if (filter.slugResistance != "All") {
            result = result.filter { it.slugResistance.equals(filter.slugResistance, ignoreCase = true) }
        }

        // Apply Fragrant
        if (filter.fragrant != "All") {
            val isFrag = filter.fragrant.equals("Fragrant", ignoreCase = true)
            result = result.filter { it.fragrant == isFrag }
        }

        // Apply Leaf Texture
        if (filter.leafTexture != "All") {
            result = result.filter { it.leafTexture.equals(filter.leafTexture, ignoreCase = true) }
        }

        // Apply Price Range
        if (filter.priceRange != "All") {
            result = result.filter {
                when (filter.priceRange) {
                    "Low" -> it.pricePaid < 15.0
                    "Medium" -> it.pricePaid in 15.0..35.0
                    "High" -> it.pricePaid > 35.0
                    else -> true
                }
            }
        }

        // Apply Growth Rate
        if (filter.growthRate != "All") {
            result = result.filter { it.growthRate.equals(filter.growthRate, ignoreCase = true) }
        }

        // Apply Sport or Seedling Type
        if (filter.sportOrSeedling != "All") {
            result = result.filter { it.sportOrSeedling.equals(filter.sportOrSeedling, ignoreCase = true) }
        }

        // Sort items
        result = when (filter.sortBy) {
            "Alphabetical (A-Z)" -> result.sortedBy { it.name.lowercase() }
            "Alphabetical (Z-A)" -> result.sortedByDescending { it.name.lowercase() }
            "Acquired Date (Newest)" -> result.sortedWith { a, b ->
                // Sort by dateAcquired or dateAdded as fallback
                val yearA = a.dateAcquired.toIntOrNull() ?: 0
                val yearB = b.dateAcquired.toIntOrNull() ?: 0
                if (yearA != yearB) yearB.compareTo(yearA) // desc
                else b.dateAdded.compareTo(a.dateAdded)
            }
            "Acquired Date (Oldest)" -> result.sortedWith { a, b ->
                val yearA = a.dateAcquired.toIntOrNull() ?: 9999
                val yearB = b.dateAcquired.toIntOrNull() ?: 9999
                if (yearA != yearB) yearA.compareTo(yearB) // asc
                else a.dateAdded.compareTo(b.dateAdded)
            }
            else -> result.sortedBy { it.name.lowercase() }
        }

        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Update filters
    fun updateFilters(update: HostaFilterState.() -> HostaFilterState) {
        _filterState.value = _filterState.value.update()
    }

    fun resetFilters() {
        _filterState.value = HostaFilterState()
    }

    // --- Garden Operations ---

    fun addHosta(hosta: Hosta) {
        viewModelScope.launch {
            repository.insertHosta(hosta)
        }
    }

    fun updateHosta(hosta: Hosta) {
        viewModelScope.launch {
            repository.updateHosta(hosta)
        }
    }

    fun deleteHosta(hosta: Hosta) {
        viewModelScope.launch {
            repository.deleteHosta(hosta)
        }
    }

    fun addHistoryLog(hosta: Hosta, logMessage: String) {
        if (logMessage.isBlank()) return
        val currentLogs = hosta.historyStr
        val newLog = "$logMessage (Added: ${getCurrentDateFormatted()})"
        val updatedHistory = if (currentLogs.isBlank()) newLog else "$currentLogs;$newLog"
        updateHosta(hosta.copy(historyStr = updatedHistory))
    }

    // --- Wishlist Operations ---

    fun addWishlistItem(item: WishlistItem) {
        viewModelScope.launch {
            repository.insertWishlistItem(item)
        }
    }

    fun updateWishlistItem(item: WishlistItem) {
        viewModelScope.launch {
            repository.updateWishlistItem(item)
        }
    }

    fun deleteWishlistItem(item: WishlistItem) {
        viewModelScope.launch {
            repository.deleteWishlistItem(item)
        }
    }

    // Move a Hosta from Wishlist to Active Garden
    fun purchaseWishlistItem(
        item: WishlistItem,
        pricePaid: Double,
        nursery: String,
        gardenLocation: String,
        locationComments: String = "",
        gpsLatitude: String = "",
        gpsLongitude: String = "",
        purchaseDate: String = getCurrentDateFormatted()
    ) {
        viewModelScope.launch {
            // Check if wishlist item has image url; use it or fall back to standard asset
            val defaultImg = if (item.imageUrl.isNotBlank()) item.imageUrl else ""
            val newHosta = Hosta(
                name = item.name,
                imagesStr = defaultImg,
                notes = item.notes + "\n[Bought from Wishlist]",
                nursery = nursery,
                pricePaid = pricePaid,
                gardenLocation = gardenLocation,
                locationComments = locationComments,
                gpsLatitude = gpsLatitude,
                gpsLongitude = gpsLongitude,
                purchaseDate = purchaseDate,
                dateAcquired = getCurrentYear(),
                status = "Active"
            )
            repository.insertHosta(newHosta)
            repository.deleteWishlistItem(item)
        }
    }

    // --- AI Lookup Action ---

    fun lookupHostaProfile(cultivarName: String) {
        if (cultivarName.isBlank()) return
        _geminiState.value = GeminiUiState.Loading
        viewModelScope.launch {
            val result = GeminiClient.getHostaProfile(cultivarName)
            if (result != null) {
                _geminiState.value = GeminiUiState.Success(result)
            } else {
                _geminiState.value = GeminiUiState.Error("Could not retrieve AI profile. Verify Gemini API key in secrets.")
            }
        }
    }

    fun clearGeminiState() {
        _geminiState.value = GeminiUiState.Idle
    }

    // --- Lineage Tree Mapping ---

    /**
     * For a given hosta, returns:
     * - The absolute parent hosta (if tracked physically in AppDatabase)
     * - Physical sports list (children hostas in AppDatabase referencing this parentHostaId)
     * - Textual lineage connections
     */
    fun findHostaLineage(hosta: Hosta): LineageTreeInfo {
        val all = allHostas.value
        val parentHosta = hosta.parentHostaId?.let { pid -> all.firstOrNull { it.id == pid } }
        val physicalChildren = all.filter { it.parentHostaId == hosta.id }

        // Trace up the lineage chain (Ancestre trees) to construct a path
        val ancestors = mutableListOf<String>()
        var current: Hosta? = hosta
        var limit = 0
        while (current != null && limit < 10) {
            val parentName = current.parentCultivarName
            if (parentName.isNotBlank()) {
                ancestors.add(parentName)
            }
            // Move up physically if connected
            current = current.parentHostaId?.let { pid -> all.firstOrNull { it.id == pid } }
            if (current == null) {
                // If physical parent is null but free text name exists, we still stop ancestral tracing or do we look up free text matching Hosta?
                val possibleParentHosta = all.firstOrNull { it.name.equals(parentName, ignoreCase = true) }
                current = possibleParentHosta
            }
            limit++
        }

        return LineageTreeInfo(
            hosta = hosta,
            physicalParent = parentHosta,
            physicalSportsAndSeedlings = physicalChildren,
            ancestralPath = ancestors.reversed()
        )
    }

    // Helper functions

    fun getCurrentDateFormatted(): String {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        return sdf.format(java.util.Date())
    }

    private fun getCurrentYear(): String {
        val sdf = java.text.SimpleDateFormat("yyyy", java.util.Locale.getDefault())
        return sdf.format(java.util.Date())
    }

    // --- Demo Data Provisioning ---

    fun loadDemoContent() {
        viewModelScope.launch {
            // First clear any existing data to avoid cluttering or let them add on top?
            // Safer to insert if database is empty or simply insert a beautiful selection of 6 well-known hostas.
            if (allHostas.value.isNotEmpty()) {
                // Already has entries, don't double insert unless desired. But let's insert anyway if force is wanted,
                // or just skip. Let's make it insert a signature set of core Hostas if empty.
                return@launch
            }

            // Standard high-quality Hostas
            val h1 = Hosta(
                name = "Halcyon",
                size = "Medium",
                color = "Blue",
                sunTolerance = "Part Shade",
                slugResistance = "High",
                leafTexture = "Smooth",
                fragrant = false,
                hybridizer = "Eric Smith",
                dateAcquired = "2022",
                purchaseDate = "2022-05-15",
                nursery = "Valley Garden Nursery",
                gardenLocation = "East Cedar Bed",
                locationComments = "Under the main oak tree canopy, west border.",
                gpsLatitude = "44.9778",
                gpsLongitude = "-93.2650",
                notes = "A classic slug-resistant intense chalky blue hosta. Speeds up slowly but forms an absolutely gorgeous dense mound.",
                isFavorite = true,
                pricePaid = 12.0,
                sportOrSeedling = "Cultivar"
            )
            val h1Id = repository.insertHosta(h1).toInt()

            val h2 = Hosta(
                name = "June",
                size = "Medium",
                color = "Variegated",
                sunTolerance = "Sun Tolerant",
                slugResistance = "High",
                leafTexture = "Smooth",
                fragrant = false,
                hybridizer = "Neo Plants Ltd.",
                dateAcquired = "2023",
                nursery = "Sunny Shade Plants",
                gardenLocation = "East Cedar Bed",
                notes = "One of the absolute finest hostas ever created. A brilliant gold center with a clean blue-green margin. A sport of Halcyon.",
                isFavorite = true,
                pricePaid = 18.50,
                sportOrSeedling = "Sport",
                parentHostaId = h1Id,
                parentCultivarName = "Halcyon"
            )
            val h2Id = repository.insertHosta(h2).toInt()

            val h3 = Hosta(
                name = "High Society",
                size = "Small",
                color = "White-centered",
                sunTolerance = "Part Shade",
                slugResistance = "Medium",
                leafTexture = "Wavy",
                fragrant = false,
                hybridizer = "Hans Hansen",
                dateAcquired = "2024",
                nursery = "Grand Hosta Emporium",
                gardenLocation = "Front Porch Border",
                notes = "Stunning sport of June, showing very bright yellow-white centers and wide blue-green leaves. Grows slowly.",
                isFavorite = false,
                pricePaid = 24.0,
                sportOrSeedling = "Sport",
                parentHostaId = h2Id,
                parentCultivarName = "June"
            )
            repository.insertHosta(h3)

            val h4 = Hosta(
                name = "Guacamole",
                size = "Large",
                color = "Variegated",
                sunTolerance = "Full Sun",
                slugResistance = "Medium",
                leafTexture = "Smooth",
                fragrant = true,
                hybridizer = "Robert Solberg",
                dateAcquired = "2021",
                nursery = "Local Hardware Nursery",
                gardenLocation = "West Sun Terrace",
                notes = "Apple green center with dark margins. Extremely fragrant white flowers in late summer! Exceptional sun tolerance.",
                isFavorite = true,
                pricePaid = 15.0,
                sportOrSeedling = "Cultivar"
            )
            val h4Id = repository.insertHosta(h4).toInt()

            val h5 = Hosta(
                name = "Stained Glass",
                size = "Medium",
                color = "Yellow",
                sunTolerance = "Full Sun",
                slugResistance = "Medium",
                leafTexture = "Corrugated",
                fragrant = true,
                hybridizer = "Hans Hansen",
                dateAcquired = "2023",
                nursery = "Shade Garden Center",
                gardenLocation = "West Sun Terrace",
                notes = "The intense brilliant gold version of Guacamole. Captures sunlight perfectly and glistens. Fragrant sweet flowers.",
                isFavorite = true,
                pricePaid = 20.0,
                sportOrSeedling = "Sport",
                parentHostaId = h4Id,
                parentCultivarName = "Guacamole"
            )
            repository.insertHosta(h5)

            val h6 = Hosta(
                name = "Empress Wu",
                size = "Gigantic",
                color = "Green",
                sunTolerance = "Part Shade",
                slugResistance = "High",
                leafTexture = "Corrugated",
                fragrant = false,
                hybridizer = "Brian & Virginia Skaggs",
                dateAcquired = "2020",
                nursery = "NH Hostas",
                gardenLocation = "Back Woodland Row",
                notes = "One of the largest hostas in the world. Gigantic dark green leaves that can reach up to 1.5 feet across on a mature plant.",
                isFavorite = false,
                pricePaid = 28.0,
                sportOrSeedling = "Cultivar"
            )
            repository.insertHosta(h6)

            // Setup a few beautiful wishlisted items
            repository.insertWishlistItem(
                WishlistItem(
                    name = "Sum and Substance",
                    imageUrl = "",
                    notes = "Gigantic intense golden-yellow leaves with corrugated texture. Extremely slug-resistant.",
                    sourceUrl = "https://www.hostalibrary.org/",
                    priority = "High"
                )
            )
            repository.insertWishlistItem(
                WishlistItem(
                    name = "Patriot",
                    imageUrl = "",
                    notes = "Crisp deep green leaves with shocking, chalk-white wide margins. Strong upright habit.",
                    sourceUrl = "https://www.nhhostas.com/",
                    priority = "High"
                )
            )
            repository.insertWishlistItem(
                WishlistItem(
                    name = "Blue Mouse Ears",
                    imageUrl = "",
                    notes = "Perfect tiny miniature, thick blue-gray leaves like mouse ears. Lavender blossoms.",
                    sourceUrl = "https://www.myhostas.be/",
                    priority = "Medium"
                )
            )
        }
    }
}

data class LineageTreeInfo(
    val hosta: Hosta,
    val physicalParent: Hosta?,
    val physicalSportsAndSeedlings: List<Hosta>,
    val ancestralPath: List<String>
)

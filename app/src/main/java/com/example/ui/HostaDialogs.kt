package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.Hosta
import com.example.data.WishlistItem

// Dialog component for managing up to 6 images of a plant
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiImagePicker(
    modifier: Modifier = Modifier,
    imageUrls: List<String>,
    onImagesChanged: (List<String>) -> Unit,
    color: String
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var currentUrlInput by remember { mutableStateOf("") }
    
    // Unsplash premium simulated device photos
    val simulatedUploadPhotos = listOf(
        "https://images.unsplash.com/photo-1518531933037-91b2f5f229cc?w=600",
        "https://images.unsplash.com/photo-1475018081219-0b15b0cdd533?w=600",
        "https://images.unsplash.com/photo-1545167622-3a6ac756afa4?w=600",
        "https://images.unsplash.com/photo-1502082553048-f009c37129b9?w=600",
        "https://images.unsplash.com/photo-1413752362258-7af2a667b540?w=600",
        "https://images.unsplash.com/photo-1466692476868-aef1dfb1e735?w=600",
        "https://images.unsplash.com/photo-1585320806297-9794b3e4eeae?w=600",
        "https://images.unsplash.com/photo-1534710961216-75c97402943d?w=600"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                shape = RoundedCornerShape(16.dp)
            )
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Specimen Garden Imagery",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Log or upload up to 6 custom plant photos (${imageUrls.size}/6)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (imageUrls.size < 6) {
                Button(
                    onClick = { showAddDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add image", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Image", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (imageUrls.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(Color.White.copy(alpha = 0.4f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No custom photos logged.\nTap 'Add Image' to link or upload a photo.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                imageUrls.forEachIndexed { index, url ->
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                    ) {
                        AsyncImage(
                            model = url,
                            contentDescription = "Hosta photo ${index + 1}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.08f))
                        )
                        IconButton(
                            onClick = {
                                val updated = imageUrls.toMutableList().apply { removeAt(index) }
                                onImagesChanged(updated)
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(22.dp)
                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete image",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Log Specimen Photo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Configure direct internet image link or simulate local device camera capture below:",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Button(
                        onClick = {
                            val nextSimulated = simulatedUploadPhotos.filter { !imageUrls.contains(it) }.randomOrNull()
                                ?: simulatedUploadPhotos.random()
                            val updated = imageUrls.toMutableList().apply { add(nextSimulated) }
                            onImagesChanged(updated)
                            showAddDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Simulate Device Upload")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simulate Camera / Device Photo Upload")
                    }

                    OutlinedTextField(
                        value = currentUrlInput,
                        onValueChange = { currentUrlInput = it },
                        label = { Text("Or Paste Direct Image URL") },
                        placeholder = { Text("https://example.com/hosta_variety.jpg") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (currentUrlInput.isNotBlank()) {
                            val updated = imageUrls.toMutableList().apply { add(currentUrlInput) }
                            onImagesChanged(updated)
                            currentUrlInput = ""
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("Add Link")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}


// Dialog to Add a new Hosta
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHostaDialog(
    viewModel: HostaViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var size by remember { mutableStateOf("Medium") }
    var color by remember { mutableStateOf("Green") }
    var sunTolerance by remember { mutableStateOf("Part Shade") }
    var slugResistance by remember { mutableStateOf("Medium") }
    var fragrant by remember { mutableStateOf(false) }
    var leafTexture by remember { mutableStateOf("Smooth") }
    var growthRate by remember { mutableStateOf("Medium") }
    var sportOrSeedling by remember { mutableStateOf("Cultivar") }
    var parentCultivarName by remember { mutableStateOf("") }
    var dateAcquired by remember { mutableStateOf("2026") }
    var nursery by remember { mutableStateOf("") }
    var gardenLocation by remember { mutableStateOf("") }
    var locationComments by remember { mutableStateOf("") }
    var gpsLatitude by remember { mutableStateOf("") }
    var gpsLongitude by remember { mutableStateOf("") }
    var purchaseDate by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var pricePaid by remember { mutableStateOf("") }
    var hybridizer by remember { mutableStateOf("") }
    var isFavorite by remember { mutableStateOf(false) }
    var imageList by remember { mutableStateOf(emptyList<String>()) }

    val geminiUiState by viewModel.geminiState.collectAsStateWithLifecycle()

    // Monitor Gemini autofill result
    LaunchedEffect(geminiUiState) {
        when (val state = geminiUiState) {
            is GeminiUiState.Success -> {
                val profile = state.profile
                name = profile.cultivarName
                notes = profile.description
                size = profile.size
                color = profile.color
                sunTolerance = profile.sunTolerance
                slugResistance = profile.slugResistance
                fragrant = profile.fragrant
                leafTexture = profile.leafTexture
                hybridizer = profile.hybridizer
                growthRate = profile.growthRate
                sportOrSeedling = profile.sportOrSeedling
                parentCultivarName = profile.parentCultivarName
                Toast.makeText(context, "AI botanical specs successfully retrieved!", Toast.LENGTH_SHORT).show()
                viewModel.clearGeminiState()
            }
            is GeminiUiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                viewModel.clearGeminiState()
            }
            else -> {}
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .testTag("add_hosta_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Catalog New Hosta",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 10.dp))

                // Scrollable Form
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // AI Autofill Button
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "AI Collector Autocomplete",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (geminiUiState is GeminiUiState.Loading) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                }
                            }
                            Text(
                                "Type the cultivar name (e.g. 'June' or 'Halcyon') and let AI search the Hosta Library (https://www.hostalibrary.org/), MyHostas (https://myhostas.be/), and NH Hostas (https://nhhostas.com/) to autofill all horticultural details.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = {
                                        if (name.isBlank()) {
                                            Toast.makeText(context, "Please type a name in Cultivar Field first", Toast.LENGTH_SHORT).show()
                                        } else {
                                            viewModel.lookupHostaProfile(name)
                                        }
                                    },
                                    enabled = geminiUiState !is GeminiUiState.Loading,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("ai_autofill_button")
                                ) {
                                    Icon(Icons.Default.ThumbUp, contentDescription = "AI", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Lookup Botany (AI)")
                                }
                            }
                        }
                    }

                    // Fields
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Hosta Cultivar Name *") },
                        placeholder = { Text("e.g. Empress Wu") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DropdownSelector(
                            label = "Color Category",
                            options = listOf("Blue", "Emerald", "Yellow", "Green", "Variegated", "White-centered"),
                            selected = color,
                            onSelect = { color = it },
                            modifier = Modifier.weight(1f)
                        )

                        DropdownSelector(
                            label = "Mature Size",
                            options = listOf("Mini", "Small", "Medium", "Large", "Gigantic"),
                            selected = size,
                            onSelect = { size = it },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DropdownSelector(
                            label = "Sun Position",
                            options = listOf("Full Shade", "Part Shade", "Sun Tolerant", "Full Sun"),
                            selected = sunTolerance,
                            onSelect = { sunTolerance = it },
                            modifier = Modifier.weight(1f)
                        )

                        DropdownSelector(
                            label = "Slug Armor",
                            options = listOf("High", "Medium", "Low"),
                            selected = slugResistance,
                            onSelect = { slugResistance = it },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DropdownSelector(
                            label = "Foliage Texture",
                            options = listOf("Smooth", "Pebbled", "Corrugated", "Wavy"),
                            selected = leafTexture,
                            onSelect = { leafTexture = it },
                            modifier = Modifier.weight(1f)
                        )

                        DropdownSelector(
                            label = "Growth Speed",
                            options = listOf("Fast", "Medium", "Slow"),
                            selected = growthRate,
                            onSelect = { growthRate = it },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DropdownSelector(
                            label = "Descent Type",
                            options = listOf("Cultivar", "Sport", "Seedling"),
                            selected = sportOrSeedling,
                            onSelect = { sportOrSeedling = it },
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = parentCultivarName,
                            onValueChange = { parentCultivarName = it },
                            label = { Text("Parent Cultivar") },
                            placeholder = { Text("e.g. Halcyon") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = fragrant, onCheckedChange = { fragrant = it })
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Scented/Fragrant Flowers", style = MaterialTheme.typography.bodyMedium)
                    }

                    OutlinedTextField(
                        value = gardenLocation,
                        onValueChange = { gardenLocation = it },
                        label = { Text("Garden Planting Bed") },
                        placeholder = { Text("e.g. Woodland Corner Back") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = locationComments,
                        onValueChange = { locationComments = it },
                        label = { Text("Garden Location Comments") },
                        placeholder = { Text("e.g. Under the oak canopy, 2 feet from June") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = gpsLatitude,
                            onValueChange = { gpsLatitude = it },
                            label = { Text("GPS Latitude") },
                            placeholder = { Text("e.g. 44.9778") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = gpsLongitude,
                            onValueChange = { gpsLongitude = it },
                            label = { Text("GPS Longitude") },
                            placeholder = { Text("e.g. -93.2650") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = purchaseDate,
                            onValueChange = { purchaseDate = it },
                            label = { Text("Date Purchased") },
                            placeholder = { Text("e.g. May 2026") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = dateAcquired,
                            onValueChange = { dateAcquired = it },
                            label = { Text("Year Acquired") },
                            placeholder = { Text("e.g. 2026") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = nursery,
                            onValueChange = { nursery = it },
                            label = { Text("Nursery / Seller Source") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = pricePaid,
                            onValueChange = { pricePaid = it },
                            label = { Text("Price Paid ($)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    OutlinedTextField(
                        value = hybridizer,
                        onValueChange = { hybridizer = it },
                        label = { Text("Hybridizer / Introducer") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    MultiImagePicker(
                        imageUrls = imageList,
                        onImagesChanged = { imageList = it },
                        color = color
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Journal Notes & Observations") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = isFavorite, onCheckedChange = { isFavorite = it })
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add to Favorite Highlights", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Footer Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isBlank()) {
                                Toast.makeText(context, "Hosta name is mandatory.", Toast.LENGTH_SHORT).show()
                            } else {
                                val priceVal = pricePaid.toDoubleOrNull() ?: 0.0
                                val finalImages = if (imageList.isNotEmpty()) imageList.joinToString(";") else getSimulatedPhoto(color)
                                val initialHistory = "Planted in $gardenLocation (Created: ${getCurrentDate()})"
                                val h = Hosta(
                                    name = name,
                                    size = size,
                                    color = color,
                                    sunTolerance = sunTolerance,
                                    slugResistance = slugResistance,
                                    fragrant = fragrant,
                                    leafTexture = leafTexture,
                                    growthRate = growthRate,
                                    sportOrSeedling = sportOrSeedling,
                                    parentCultivarName = parentCultivarName,
                                    dateAcquired = dateAcquired,
                                    nursery = nursery,
                                    gardenLocation = gardenLocation,
                                    locationComments = locationComments,
                                    gpsLatitude = gpsLatitude,
                                    gpsLongitude = gpsLongitude,
                                    purchaseDate = purchaseDate,
                                    pricePaid = priceVal,
                                    hybridizer = hybridizer,
                                    imagesStr = finalImages,
                                    notes = notes,
                                    isFavorite = isFavorite,
                                    historyStr = initialHistory
                                )
                                viewModel.addHosta(h)
                                onDismiss()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("save_hosta_button")
                    ) {
                        Text("Plant in Garden")
                    }
                }
            }
        }
    }
}

// Dialog to Add Wishlist Item
@Composable
fun AddWishlistItemDialog(
    viewModel: HostaViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    var sourceUrl by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_wishlist_dialog"),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "Desire-List Hosta Nomination",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Cultivar Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                DropdownSelector(
                    label = "Aquisition Priority",
                    options = listOf("Low", "Medium", "High"),
                    selected = priority,
                    onSelect = { priority = it }
                )

                OutlinedTextField(
                    value = sourceUrl,
                    onValueChange = { sourceUrl = it },
                    label = { Text("Reference Website Link (Optional)") },
                    placeholder = { Text("https://www.hostalibrary.org") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Foliage Photo URL (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Nursery Scouting Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isBlank()) {
                                Toast.makeText(context, "Hosta name is mandatory.", Toast.LENGTH_SHORT).show()
                            } else {
                                val item = WishlistItem(
                                    name = name,
                                    priority = priority,
                                    sourceUrl = sourceUrl,
                                    imageUrl = imageUrl,
                                    notes = notes
                                )
                                viewModel.addWishlistItem(item)
                                onDismiss()
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Add to Wishlist")
                    }
                }
            }
        }
    }
}

// Master Hosta Detail Dialog with View, Timber Logging, and Edit Modes
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HostaDetailDialog(
    hosta: Hosta,
    viewModel: HostaViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val allHostas by viewModel.allHostas.collectAsStateWithLifecycle()

    val currentHosta = allHostas.find { it.id == hosta.id } ?: hosta

    var editMode by remember { mutableStateOf(false) }

    // Form inputs for editing
    var name by remember { mutableStateOf(currentHosta.name) }
    var size by remember { mutableStateOf(currentHosta.size) }
    var color by remember { mutableStateOf(currentHosta.color) }
    var sunTolerance by remember { mutableStateOf(currentHosta.sunTolerance) }
    var slugResistance by remember { mutableStateOf(currentHosta.slugResistance) }
    var fragrant by remember { mutableStateOf(currentHosta.fragrant) }
    var leafTexture by remember { mutableStateOf(currentHosta.leafTexture) }
    var growthRate by remember { mutableStateOf(currentHosta.growthRate) }
    var sportOrSeedling by remember { mutableStateOf(currentHosta.sportOrSeedling) }
    var parentHostaId by remember { mutableStateOf<Int?>(currentHosta.parentHostaId) }
    var parentCultivarName by remember { mutableStateOf(currentHosta.parentCultivarName) }
    var dateAcquired by remember { mutableStateOf(currentHosta.dateAcquired) }
    var nursery by remember { mutableStateOf(currentHosta.nursery) }
    var gardenLocation by remember { mutableStateOf(currentHosta.gardenLocation) }
    var locationComments by remember { mutableStateOf(currentHosta.locationComments) }
    var gpsLatitude by remember { mutableStateOf(currentHosta.gpsLatitude) }
    var gpsLongitude by remember { mutableStateOf(currentHosta.gpsLongitude) }
    var purchaseDate by remember { mutableStateOf(currentHosta.purchaseDate) }
    var notes by remember { mutableStateOf(currentHosta.notes) }
    var pricePaid by remember { mutableStateOf(currentHosta.pricePaid.toString()) }
    var hybridizer by remember { mutableStateOf(currentHosta.hybridizer) }
    var isFavorite by remember { mutableStateOf(currentHosta.isFavorite) }
    var status by remember { mutableStateOf(currentHosta.status) }
    var imageList by remember { mutableStateOf(currentHosta.getImages()) }

    // Sync state elements when database content or edit mode changes
    LaunchedEffect(currentHosta, editMode) {
        if (!editMode) {
            name = currentHosta.name
            size = currentHosta.size
            color = currentHosta.color
            sunTolerance = currentHosta.sunTolerance
            slugResistance = currentHosta.slugResistance
            fragrant = currentHosta.fragrant
            leafTexture = currentHosta.leafTexture
            growthRate = currentHosta.growthRate
            sportOrSeedling = currentHosta.sportOrSeedling
            parentHostaId = currentHosta.parentHostaId
            parentCultivarName = currentHosta.parentCultivarName
            dateAcquired = currentHosta.dateAcquired
            nursery = currentHosta.nursery
            gardenLocation = currentHosta.gardenLocation
            locationComments = currentHosta.locationComments
            gpsLatitude = currentHosta.gpsLatitude
            gpsLongitude = currentHosta.gpsLongitude
            purchaseDate = currentHosta.purchaseDate
            notes = currentHosta.notes
            pricePaid = currentHosta.pricePaid.toString()
            hybridizer = currentHosta.hybridizer
            isFavorite = currentHosta.isFavorite
            status = currentHosta.status
            imageList = currentHosta.getImages()
        }
    }

    var logInputText by remember { mutableStateOf("") }
    val geminiUiState by viewModel.geminiState.collectAsStateWithLifecycle()

    // Monitor Gemini autofill result
    LaunchedEffect(geminiUiState) {
        when (val state = geminiUiState) {
            is GeminiUiState.Success -> {
                val profile = state.profile
                name = profile.cultivarName
                notes = profile.description
                size = profile.size
                color = profile.color
                sunTolerance = profile.sunTolerance
                slugResistance = profile.slugResistance
                fragrant = profile.fragrant
                leafTexture = profile.leafTexture
                hybridizer = profile.hybridizer
                growthRate = profile.growthRate
                sportOrSeedling = profile.sportOrSeedling
                parentCultivarName = profile.parentCultivarName
                Toast.makeText(context, "AI botanical specs successfully refined!", Toast.LENGTH_SHORT).show()
                viewModel.clearGeminiState()
            }
            is GeminiUiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                viewModel.clearGeminiState()
            }
            else -> {}
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.95f)
                .testTag("hosta_detail_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (editMode) "Edit Cultivar Specifications" else hosta.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = {
                                if (hosta.isFavorite) {
                                    viewModel.updateHosta(hosta.copy(isFavorite = false))
                                    isFavorite = false
                                } else {
                                    viewModel.updateHosta(hosta.copy(isFavorite = true))
                                    isFavorite = true
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Favorite,
                                contentDescription = "Fav",
                                tint = if (isFavorite) Color.Red else Color.LightGray
                            )
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 10.dp))

                // Scrollable container
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!editMode) {
                        // --- VIEW MODE ---
                        // Images swipe gallery representation (Using modern layout)
                        val images = hosta.getImages()
                        val galleryPics = if (images.isNotEmpty()) images else listOf(getSimulatedPhoto(hosta.color))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            galleryPics.forEach { rawPic ->
                                AsyncImage(
                                    model = rawPic,
                                    contentDescription = hosta.name,
                                    modifier = Modifier
                                        .width(260.dp)
                                        .height(165.dp)
                                        .clip(RoundedCornerShape(16.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        // Attributes Grid chips
                        Text("Cultivar Botanical Specifications", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)

                        Row(modifier = Modifier.fillMaxWidth()) {
                            AttributeCell(modifier = Modifier.weight(1f), title = "成熟 Size", value = hosta.size)
                            AttributeCell(modifier = Modifier.weight(1f), title = "Foliage Shade", value = hosta.color)
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            AttributeCell(modifier = Modifier.weight(1f), title = "Sun Tolerance", value = hosta.sunTolerance)
                            AttributeCell(modifier = Modifier.weight(1f), title = "Slug Armor", value = hosta.slugResistance)
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            AttributeCell(modifier = Modifier.weight(1f), title = "Leaf Texture", value = hosta.leafTexture)
                            AttributeCell(modifier = Modifier.weight(1f), title = "Growth Speed", value = hosta.growthRate)
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            AttributeCell(modifier = Modifier.weight(1f), title = "Descent Type", value = hosta.sportOrSeedling)
                            AttributeCell(modifier = Modifier.weight(1f), title = "Fragrance Scent", value = if (hosta.fragrant) "Yes (Scented)" else "None")
                        }

                        // Text details
                        Text("Provenance & Planting Logs", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                DetailSpecRow(label = "Physical Location", value = hosta.gardenLocation.ifBlank { "Unassigned Bed" })
                                if (hosta.locationComments.isNotBlank()) {
                                    DetailSpecRow(label = "Location Comments", value = hosta.locationComments)
                                }
                                if (hosta.gpsLatitude.isNotBlank() || hosta.gpsLongitude.isNotBlank()) {
                                    DetailSpecRow(
                                        label = "GPS Coordinates",
                                        value = "Lat: ${hosta.gpsLatitude.ifBlank { "—" }}  |  Lng: ${hosta.gpsLongitude.ifBlank { "—" }}"
                                    )
                                }
                                if (hosta.purchaseDate.isNotBlank()) {
                                    DetailSpecRow(label = "Date Purchased", value = hosta.purchaseDate)
                                }
                                DetailSpecRow(label = "Calendar Acquired", value = hosta.dateAcquired)
                                DetailSpecRow(label = "Source Nursery", value = hosta.nursery.ifBlank { "Unknown Seller" })
                                DetailSpecRow(label = "Price Paid", value = if (hosta.pricePaid > 0.0) "$${hosta.pricePaid}" else "Free/Gift")
                                DetailSpecRow(label = "Introducer", value = hosta.hybridizer.ifBlank { "Not documented" })
                                if (hosta.parentCultivarName.isNotBlank()) {
                                    DetailSpecRow(label = "Parent Cultivar", value = hosta.parentCultivarName)
                                }
                                DetailSpecRow(label = "Journal Status", value = hosta.status)
                            }
                        }

                        if (hosta.notes.isNotBlank()) {
                            Text("Curator Notes & Insights", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                            Text(
                                hosta.notes,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            )
                        }

                        // --- Timber / History Logger ---
                        Text("Historical Timber & Location Changes", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            // Log adding row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = logInputText,
                                    onValueChange = { logInputText = it },
                                    label = { Text("Log division or loss occurrence...") },
                                    placeholder = { Text("e.g. Divided clump into 3 shoots") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        viewModel.addHistoryLog(hosta, logInputText)
                                        logInputText = ""
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Log")
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // List existing timeline logs
                            val historyLogs = hosta.getHistory().reversed()
                            if (historyLogs.isEmpty()) {
                                Text("No historic actions logged yet.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            } else {
                                historyLogs.forEach { log ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Log step", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(log, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }

                    } else {
                        // --- EDIT MODE ---
                        // AI RE-autofill spec
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        "AI Refining Search",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (geminiUiState is GeminiUiState.Loading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    }
                                }
                                Text(
                                    "Let Gemini retrieve and refine full taxonomic features under the current cultivar name directly from the Hosta Library (https://www.hostalibrary.org/), MyHostas (https://myhostas.be/), and NH Hostas (https://nhhostas.com/).",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = { viewModel.lookupHostaProfile(name) },
                                        enabled = geminiUiState !is GeminiUiState.Loading,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Re-Lookup Specs (AI)")
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Cultivar Name *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        // Status Tracker Dropdown
                        DropdownSelector(
                            label = "Hosta Status",
                            options = listOf("Active", "Lost", "Divided"),
                            selected = status,
                            onSelect = { status = it }
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DropdownSelector(
                                label = "Color Theme Category",
                                options = listOf("Blue", "Emerald", "Yellow", "Green", "Variegated", "White-centered"),
                                selected = color,
                                onSelect = { color = it },
                                modifier = Modifier.weight(1f)
                            )

                            DropdownSelector(
                                label = "Mature Dimension Size",
                                options = listOf("Mini", "Small", "Medium", "Large", "Gigantic"),
                                selected = size,
                                onSelect = { size = it },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DropdownSelector(
                                label = "Sun Preferential",
                                options = listOf("Full Shade", "Part Shade", "Sun Tolerant", "Full Sun"),
                                selected = sunTolerance,
                                onSelect = { sunTolerance = it },
                                modifier = Modifier.weight(1f)
                            )

                            DropdownSelector(
                                label = "Slug Defensibility",
                                options = listOf("High", "Medium", "Low"),
                                selected = slugResistance,
                                onSelect = { slugResistance = it },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DropdownSelector(
                                label = "Leaf Texture Profile",
                                options = listOf("Smooth", "Pebbled", "Corrugated", "Wavy"),
                                selected = leafTexture,
                                onSelect = { leafTexture = it },
                                modifier = Modifier.weight(1f)
                            )

                            DropdownSelector(
                                label = "Growth Rate",
                                options = listOf("Fast", "Medium", "Slow"),
                                selected = growthRate,
                                onSelect = { growthRate = it },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DropdownSelector(
                                label = "Genetic Ascent",
                                options = listOf("Cultivar", "Sport", "Seedling"),
                                selected = sportOrSeedling,
                                onSelect = { sportOrSeedling = it },
                                modifier = Modifier.weight(1f)
                            )

                            // Link actual Parent in Garden Hosta list
                            val parentOptions = allHostas.filter { it.id != hosta.id }
                            var showParentPicker by remember { mutableStateOf(false) }

                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = parentCultivarName,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Parent Pedigree") },
                                    trailingIcon = {
                                        IconButton(onClick = { showParentPicker = true }) {
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Pick")
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                DropdownMenu(
                                    expanded = showParentPicker,
                                    onDismissRequest = { showParentPicker = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("None") },
                                        onClick = {
                                            parentHostaId = null
                                            parentCultivarName = ""
                                            showParentPicker = false
                                        }
                                    )
                                    parentOptions.forEach { ph ->
                                        DropdownMenuItem(
                                            text = { Text(ph.name) },
                                            onClick = {
                                                parentHostaId = ph.id
                                                parentCultivarName = ph.name
                                                showParentPicker = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = fragrant, onCheckedChange = { fragrant = it })
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Scented/Fragrant Flowers", style = MaterialTheme.typography.bodyMedium)
                        }

                        OutlinedTextField(
                            value = gardenLocation,
                            onValueChange = { gardenLocation = it },
                            label = { Text("Garden Planting Bed") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = locationComments,
                            onValueChange = { locationComments = it },
                            label = { Text("Garden Location Comments") },
                            placeholder = { Text("e.g. Under the oak canopy, 2 feet from June") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = gpsLatitude,
                                onValueChange = { gpsLatitude = it },
                                label = { Text("GPS Latitude") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = gpsLongitude,
                                onValueChange = { gpsLongitude = it },
                                label = { Text("GPS Longitude") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = purchaseDate,
                                onValueChange = { purchaseDate = it },
                                label = { Text("Date Purchased") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = dateAcquired,
                                onValueChange = { dateAcquired = it },
                                label = { Text("Year Acquired") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = nursery,
                                onValueChange = { nursery = it },
                                label = { Text("Nursery / Seller Source") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = pricePaid,
                                onValueChange = { pricePaid = it },
                                label = { Text("Price Paid ($)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = hybridizer,
                            onValueChange = { hybridizer = it },
                            label = { Text("Hybridizer / Introducer") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        MultiImagePicker(
                            imageUrls = imageList,
                            onImagesChanged = { imageList = it },
                            color = color
                        )

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Observations & Notes") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!editMode) {
                        Button(
                            onClick = {
                                viewModel.deleteHosta(hosta)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }

                        Button(
                            onClick = { editMode = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("edit_hosta_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Specifications")
                        }
                    } else {
                        TextButton(onClick = { editMode = false }) {
                            Text("Revert Actions")
                        }

                        Button(
                            onClick = {
                                if (name.isBlank()) {
                                    Toast.makeText(context, "Hosta name is mandatory.", Toast.LENGTH_SHORT).show()
                                } else {
                                    val priceVal = pricePaid.toDoubleOrNull() ?: 0.0
                                    val updated = hosta.copy(
                                        name = name,
                                        size = size,
                                        color = color,
                                        sunTolerance = sunTolerance,
                                        slugResistance = slugResistance,
                                        fragrant = fragrant,
                                        leafTexture = leafTexture,
                                        growthRate = growthRate,
                                        sportOrSeedling = sportOrSeedling,
                                        parentHostaId = parentHostaId,
                                        parentCultivarName = parentCultivarName,
                                        dateAcquired = dateAcquired,
                                        nursery = nursery,
                                        gardenLocation = gardenLocation,
                                        locationComments = locationComments,
                                        gpsLatitude = gpsLatitude,
                                        gpsLongitude = gpsLongitude,
                                        purchaseDate = purchaseDate,
                                        pricePaid = priceVal,
                                        hybridizer = hybridizer,
                                        imagesStr = imageList.joinToString(";"),
                                        notes = notes,
                                        isFavorite = isFavorite,
                                        status = status
                                    )
                                    viewModel.updateHosta(updated)
                                    editMode = false
                                }
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Check")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Changes")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttributeCell(
    modifier: Modifier = Modifier,
    title: String,
    value: String
) {
    Card(
        modifier = modifier.padding(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontWeight = FontWeight.Light)
            Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun DetailSpecRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
    }
}

// Custom dropdown dialog helper for Compose compatibility and safety
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelector(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Expand")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun getCurrentDate(): String {
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
    return sdf.format(java.util.Date())
}

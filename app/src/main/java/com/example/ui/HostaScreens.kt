package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.Hosta
import com.example.data.WishlistItem
import com.example.api.HostaProfile
import java.util.Locale

// Beautiful leaf photo map grouped by hosta color to simulate taken pictures
val SimulatedPhotos = mapOf(
    "Blue" to "https://images.unsplash.com/photo-1596436889106-be35e843f974?w=450",
    "Yellow" to "https://images.unsplash.com/photo-1502082553048-f009c37129b9?w=450",
    "Variegated" to "https://images.unsplash.com/photo-1475018081219-0b15b0cdd533?w=450",
    "Green" to "https://images.unsplash.com/photo-1518531933037-91b2f5f229cc?w=450",
    "Emerald" to "https://images.unsplash.com/photo-1545167622-3a6ac756afa4?w=450",
    "White-centered" to "https://images.unsplash.com/photo-1520302630591-fd1c66edc19d?w=450"
)

fun getSimulatedPhoto(color: String): String {
    return SimulatedPhotos[color] ?: "https://images.unsplash.com/photo-1518531933037-91b2f5f229cc?w=450"
}

// --- Home Screen Dashboard ---
@Composable
fun DashboardScreen(
    viewModel: HostaViewModel,
    onNavigateToCollection: () -> Unit,
    onSelectHosta: (Hosta) -> Unit,
    onAddHostaClicked: () -> Unit
) {
    val hostas by viewModel.allHostas.collectAsStateWithLifecycle()
    val wishlist by viewModel.allWishlistItems.collectAsStateWithLifecycle()

    val totalCount = hostas.size
    val activeHostas = hostas.filter { it.status == "Active" }
    val dividedCount = hostas.filter { it.status == "Divided" }.size
    val lostCount = hostas.filter { it.status == "Lost" }.size
    val favoriteCount = hostas.filter { it.isFavorite }.size

    // Color distribution
    val colorsCount = hostas.groupBy { it.color }.mapValues { it.value.size }
    // Size distribution
    val sizesCount = hostas.groupBy { it.size }.mapValues { it.value.size }

    val recentHostas = hostas.sortedByDescending { it.dateAdded }.take(3)
    val favoriteHostas = hostas.filter { it.isFavorite }.take(4)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.08f),
                                radius = 240.dp.toPx(),
                                center = Offset(size.width * 0.9f, size.height * 0.2f)
                            )
                        }
                        .padding(24.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageIcons(filled = true).Eco,
                                contentDescription = "Leaf icon",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Hosta Garden Journal",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "An organic visual catalog and botanical sport lineage archive for serious hosta collectors.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = onAddHostaClicked,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("shortcut_add_hosta_dashboard")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add Hosta")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Catalog Hosta", fontSize = 12.sp)
                            }

                            if (totalCount == 0) {
                                Button(
                                    onClick = { viewModel.loadDemoContent() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("load_demo_button")
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Load")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Load Starter Garden", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Summary Statistics Widgets
        item {
            Text(
                "Garden Summary Overview",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Total Hosta Card
                Column(
                    modifier = Modifier
                        .width(115.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFD6E8C1))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "TOTAL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = Color(0xFF386B1D)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = totalCount.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = Color(0xFF111F07)
                    )
                    Text(
                        text = "${activeHostas.size} Active",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = Color(0xFF386B1D).copy(alpha = 0.8f)
                    )
                }

                // Blue Hosta Card
                val blueCount = hostas.count { it.color == "Blue" }
                Column(
                    modifier = Modifier
                        .width(115.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFE2E3D8))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "BLUE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = Color(0xFF44483D)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = blueCount.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = Color(0xFF1A1C18)
                    )
                    Text(
                        text = "Glaucous film",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = Color(0xFF44483D).copy(alpha = 0.8f)
                    )
                }

                // Wishlist Card
                Column(
                    modifier = Modifier
                        .width(115.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF1E0C4))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "WISHLIST",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = Color(0xFF765B0B)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = wishlist.size.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = Color(0xFF765B0B)
                    )
                    Text(
                        text = "Next season",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = Color(0xFF765B0B).copy(alpha = 0.8f)
                    )
                }

                // Favorites Card
                Column(
                    modifier = Modifier
                        .width(115.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFE2E3D8))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "FAVORITES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = Color(0xFF44483D)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = favoriteCount.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = Color(0xFF1A1C18)
                    )
                    Text(
                        text = "Starred gems",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = Color(0xFF44483D).copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Color & Size Density Chips
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "Garden Foliage Color Ratios",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (totalCount == 0) {
                        Text("No data available. Try loading the demo starter garden above.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        // Fractionally weighted compound color progress bar - extremely minimal and informative!
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        ) {
                            for ((colorKey, count) in colorsCount) {
                                val fraction = count.toFloat() / totalCount
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .weight(fraction)
                                        .background(getColorTagColor(colorKey))
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        // Small dense horizontal legend row
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for ((colorKey, count) in colorsCount) {
                                val pct = (count.toFloat() / totalCount * 100).toInt()
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(getColorTagColor(colorKey))
                                    )
                                    Text(
                                        text = "$colorKey: $count ($pct%)",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        "Mature Size Distributions",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (totalCount == 0) {
                        Text("No size data available.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for ((sizeKey, count) in sizesCount) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFE2E3D8), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${sizeKey.uppercase()}: $count",
                                        fontSize = 10.sp,
                                        color = Color(0xFF44483D),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Export Center Shortcut on main screen
        item {
            val context = LocalContext.current
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, Color(0xFFE2E3D8)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Export Collection",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Backup your catalog database to standard PDF or Excel formats.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = { exportHostaJournalToExcel(context, hostas) },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = "Export Excel Spreadsheet",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = { exportHostaJournalToPdf(context, hostas) },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer
                            ),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Export Printable PDF",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Favorites Highlight Carousel
        if (favoriteHostas.isNotEmpty()) {
            item {
                Text(
                    "Favorite Hostas ($favoriteCount)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    favoriteHostas.forEach { fh ->
                        Card(
                            modifier = Modifier
                                .width(220.dp)
                                .clickable { onSelectHosta(fh) },
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column {
                                val img = fh.getImages().firstOrNull() ?: getSimulatedPhoto(fh.color)
                                AsyncImage(
                                    model = img,
                                    contentDescription = fh.name,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        fh.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            "${fh.color} • ${fh.size}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Icon(
                                            Icons.Default.Favorite,
                                            contentDescription = "Fav",
                                            tint = Color.Red,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recently Added Timeline
        item {
            Text(
                "Recently Planted Entries",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (recentHostas.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = "Empty",
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Your garden journal is empty.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Tap the Collections tab or load demo content above to get started.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        } else {
            items(recentHostas) { hosta ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { onSelectHosta(hosta) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val img = hosta.getImages().firstOrNull() ?: getSimulatedPhoto(hosta.color)
                    AsyncImage(
                        model = img,
                        contentDescription = hosta.name,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1.0f)) {
                        Text(
                            hosta.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            "Bought from ${hosta.nursery} on ${hosta.dateAcquired}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        Icons.Default.KeyboardArrowRight,
                        contentDescription = "Details",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    backgroundColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                value,
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
        content = { content() }
    )
}

fun getColorTagColor(colorName: String): Color {
    return when (colorName) {
        "Blue" -> Color(0xFF6B8FB4)
        "Yellow" -> Color(0xFFE4C35E)
        "Green" -> Color(0xFF5D9B65)
        "Emerald" -> Color(0xFF147458)
        "Variegated" -> Color(0xFF8CAF7E)
        "White-centered" -> Color(0xFFECE6D5)
        else -> Color.Green
    }
}

// --- Icons Helper to support standard M3 Icons safely ---
class imageIcons(val filled: Boolean) {
    val Eco = Icons.Default.ThumbUp // Proxy for general Eco/Nature indicator
}

// --- Collection Grid Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionScreen(
    viewModel: HostaViewModel,
    onSelectHosta: (Hosta) -> Unit,
    onAddHostaClicked: () -> Unit
) {
    val filteredHostas by viewModel.filteredHostas.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()

    var showFilterSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Search bar & Filter Trigger Row
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = filterState.searchQuery,
                        onValueChange = { viewModel.updateFilters { copy(searchQuery = it) } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_field"),
                        placeholder = { Text("Search by hosta name/notes/location...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        trailingIcon = {
                            if (filterState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateFilters { copy(searchQuery = "") } }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { showFilterSheet = !showFilterSheet },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (showFilterSheet || isAnyFilterActive(filterState)) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                            }
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.List, // Filter proxy
                            contentDescription = "Advanced Filters",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Collapsible Advanced Filters Section
                AnimatedVisibility(visible = showFilterSheet) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Divider()
                        Text("Botanical Advanced Filters", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

                        // Status Filter Tab
                        FilterRowSelector(
                            label = "Plant Status",
                            options = listOf("All", "Active", "Lost", "Divided"),
                            selected = filterState.status,
                            onSelect = { viewModel.updateFilters { copy(status = it) } }
                        )

                        // Size Filter
                        FilterRowSelector(
                            label = "Hosta Size",
                            options = listOf("All", "Mini", "Small", "Medium", "Large", "Gigantic"),
                            selected = filterState.size,
                            onSelect = { viewModel.updateFilters { copy(size = it) } }
                        )

                        // Color Filter
                        FilterRowSelector(
                            label = "Color Category",
                            options = listOf("All", "Blue", "Emerald", "Yellow", "Green", "Variegated", "White-centered"),
                            selected = filterState.color,
                            onSelect = { viewModel.updateFilters { copy(color = it) } }
                        )

                        // Sun Tolerance
                        FilterRowSelector(
                            label = "Sun Tolerance",
                            options = listOf("All", "Full Shade", "Part Shade", "Sun Tolerant", "Full Sun"),
                            selected = filterState.sunTolerance,
                            onSelect = { viewModel.updateFilters { copy(sunTolerance = it) } }
                        )

                        // Slug Resistance
                        FilterRowSelector(
                            label = "Slug Resistance",
                            options = listOf("All", "High", "Medium", "Low"),
                            selected = filterState.slugResistance,
                            onSelect = { viewModel.updateFilters { copy(slugResistance = it) } }
                        )

                        // Fragrant
                        FilterRowSelector(
                            label = "Fragrance",
                            options = listOf("All", "Fragrant", "Non-Fragrant"),
                            selected = filterState.fragrant,
                            onSelect = { viewModel.updateFilters { copy(fragrant = it) } }
                        )

                        // Leaf Texture
                        FilterRowSelector(
                            label = "Leaf Texture",
                            options = listOf("All", "Smooth", "Pebbled", "Corrugated", "Wavy"),
                            selected = filterState.leafTexture,
                            onSelect = { viewModel.updateFilters { copy(leafTexture = it) } }
                        )

                        // Price Paid Category
                        FilterRowSelector(
                            label = "Purchase Price Paid",
                            options = listOf("All", "Low (<$15)", "Medium ($15-$35)", "High (>$35)"),
                            selected = filterState.priceRange,
                            onSelect = { viewModel.updateFilters { copy(priceRange = if (it.contains("Low")) "Low" else if (it.contains("Medium")) "Medium" else if (it.contains("High")) "High" else "All") } }
                        )

                        // Growth Rate
                        FilterRowSelector(
                            label = "Growth Rate speed",
                            options = listOf("All", "Fast", "Medium", "Slow"),
                            selected = filterState.growthRate,
                            onSelect = { viewModel.updateFilters { copy(growthRate = it) } }
                        )

                        // Sport/Seedling Status
                        FilterRowSelector(
                            label = "Genetic Descent Type",
                            options = listOf("All", "Cultivar", "Sport", "Seedling"),
                            selected = filterState.sportOrSeedling,
                            onSelect = { viewModel.updateFilters { copy(sportOrSeedling = it) } }
                        )

                        // Sorting
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Sort Database By", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterOptionChip(
                                    selected = filterState.sortBy == "Alphabetical (A-Z)",
                                    label = "Alphabetical",
                                    onClick = { viewModel.updateFilters { copy(sortBy = "Alphabetical (A-Z)") } }
                                )
                                FilterOptionChip(
                                    selected = filterState.sortBy == "Acquired Date (Newest)",
                                    label = "Acquired Date",
                                    onClick = { viewModel.updateFilters { copy(sortBy = "Acquired Date (Newest)") } }
                                )
                            }
                        }

                        // Reset
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { viewModel.resetFilters() }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reset")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Clear All Criteria")
                            }
                        }
                    }
                }
            }
        }

        // Search Metrics
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Displaying ${filteredHostas.size} hostas",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
            if (isAnyFilterActive(filterState)) {
                Text(
                    "Filters applied",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Plants grid
        if (filteredHostas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = "Empty Result",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "No hostas match this search criteria.",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Try clearing some advanced filters or typing a different search name.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                contentPadding = PaddingValues(bottom = 80.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredHostas) { hosta ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hosta_card_${hosta.name}")
                            .clickable { onSelectHosta(hosta) },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E3D8)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
                            val firstImage = hosta.getImages().firstOrNull() ?: getSimulatedPhoto(hosta.color)
                            AsyncImage(
                                model = firstImage,
                                contentDescription = hosta.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(),
                                contentScale = ContentScale.Crop
                            )

                            // High Density Badge Overlays: Top-Left Size Tag
                            Box(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .background(Color.Black.copy(alpha = 0.45f), shape = RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .align(Alignment.TopStart)
                            ) {
                                Text(
                                    text = hosta.size.uppercase(),
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Favorite Overlay or Status Badge: Top-Right
                            Row(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .align(Alignment.TopEnd),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (hosta.status != "Active") {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = if (hosta.status == "Lost") Color(0xFFC62828) else Color(0xFF386B1D),
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            hosta.status.uppercase(),
                                            color = Color.White,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                if (hosta.isFavorite) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color.White.copy(alpha = 0.85f), shape = CircleShape)
                                            .padding(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Favorite,
                                            contentDescription = "Favorite",
                                            tint = Color.Red,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.padding(10.dp)) {
                            // Perfect Italic high contrast Title
                            Text(
                                text = "'${hosta.name}'",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                    fontSize = 14.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            
                            Spacer(modifier = Modifier.height(6.dp))

                            // Custom High Density Pill badges
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFE2E3D8), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = hosta.color,
                                        fontSize = 9.sp,
                                        color = Color(0xFF44483D),
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFD6E8C1), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (hosta.sportOrSeedling != "Cultivar") hosta.sportOrSeedling else hosta.sunTolerance,
                                        fontSize = 9.sp,
                                        color = Color(0xFF386B1D),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (hosta.gardenLocation.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        contentDescription = "Garden location",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        hosta.gardenLocation,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun isAnyFilterActive(filter: HostaFilterState): Boolean {
    return filter.size != "All" || filter.color != "All" || filter.sunTolerance != "All" ||
            filter.slugResistance != "All" || filter.fragrant != "All" || filter.leafTexture != "All" ||
            filter.priceRange != "All" || filter.growthRate != "All" || filter.sportOrSeedling != "All" ||
            filter.status != "All"
}

@Composable
fun FilterRowSelector(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.secondary)
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { opt ->
                FilterOptionChip(
                    selected = selected.lowercase() == opt.lowercase(),
                    label = opt,
                    onClick = { onSelect(opt) }
                )
            }
        }
    }
}

@Composable
fun FilterOptionChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    val container = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val textCol = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(container)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, color = textCol)
    }
}


// --- Wishlist Screen ---
@Composable
fun WishlistScreen(
    viewModel: HostaViewModel,
    onAddWishlistItemClicked: () -> Unit
) {
    val wishlist by viewModel.allWishlistItems.collectAsStateWithLifecycle()
    var purchaseTargetItem by remember { mutableStateOf<WishlistItem?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Desire-List Catalog",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "Save cultivars for later acquisition",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Button(
                onClick = onAddWishlistItemClicked,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("add_wishlist_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Item")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (wishlist.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(
                        Icons.Default.ShoppingCart,
                        contentDescription = "Empty wishlist",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Wishlist is currently empty.",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Add items you want to search nurseries for, or click 'Load Demo' on the Dashboard to inject high quality defaults.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(wishlist) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp)) {
                            // Img representation
                            val img = if (item.imageUrl.isNotBlank()) item.imageUrl else "https://images.unsplash.com/photo-1545167622-3a6ac756afa4?w=200"
                            AsyncImage(
                                model = img,
                                contentDescription = item.name,
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        item.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )

                                    // Priority sticker
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = when (item.priority) {
                                                    "High" -> Color(0xFFC62828).copy(alpha = 0.1f)
                                                    "Medium" -> Color(0xFFB78D1E).copy(alpha = 0.1f)
                                                    else -> Color(0xFF2E6F40).copy(alpha = 0.1f)
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            "${item.priority} Priority",
                                            color = when (item.priority) {
                                                "High" -> Color(0xFFC62828)
                                                "Medium" -> Color(0xFFB78D1E)
                                                else -> Color(0xFF2E6F40)
                                            },
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                if (item.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        item.notes,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Shop Source link
                                    if (item.sourceUrl.isNotBlank()) {
                                        val context = LocalContext.current
                                        Text(
                                            "Source Nursery Website",
                                            modifier = Modifier
                                                .clickable {
                                                    try {
                                                        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(item.sourceUrl))
                                                        context.startActivity(intent)
                                                    } catch (e: Exception) {
                                                        Toast.makeText(context, "Mangled URL: ${item.sourceUrl}", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                                .background(
                                                    MaterialTheme.colorScheme.primaryContainer,
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.width(1.dp))
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        IconButton(
                                            onClick = { viewModel.deleteWishlistItem(item) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(18.dp))
                                        }

                                        // Purchase Buy Button Action
                                        Button(
                                            onClick = { purchaseTargetItem = item },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = "Add to garden icon", modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Acquire", fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal to quick-transform acquired wishlist item to active garden journal item
    if (purchaseTargetItem != null) {
        val item = purchaseTargetItem!!
        var pPrice by remember { mutableStateOf("") }
        var pNursery by remember { mutableStateOf("") }
        var pLocation by remember { mutableStateOf("") }
        var pLocationComments by remember { mutableStateOf("") }
        var pGpsLatitude by remember { mutableStateOf("") }
        var pGpsLongitude by remember { mutableStateOf("") }
        var pPurchaseDate by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { purchaseTargetItem = null }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Acquired Hosta '${item.name}'!",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Move this cultivar to your Active Garden catalog by tracking purchase and planting info.",
                        style = MaterialTheme.typography.bodySmall
                    )

                    OutlinedTextField(
                        value = pPrice,
                        onValueChange = { pPrice = it },
                        label = { Text("Price Paid ($)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = pNursery,
                        onValueChange = { pNursery = it },
                        label = { Text("Nursery / Seller Source") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = pLocation,
                        onValueChange = { pLocation = it },
                        label = { Text("Planting Location Bed") },
                        placeholder = { Text("e.g. Oak Shade Circle") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = pLocationComments,
                        onValueChange = { pLocationComments = it },
                        label = { Text("Garden Location Comments") },
                        placeholder = { Text("e.g. Near the brick path") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = pGpsLatitude,
                            onValueChange = { pGpsLatitude = it },
                            label = { Text("GPS Latitude") },
                            placeholder = { Text("e.g. 44.9778") },
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = pGpsLongitude,
                            onValueChange = { pGpsLongitude = it },
                            label = { Text("GPS Longitude") },
                            placeholder = { Text("e.g. -93.2650") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = pPurchaseDate,
                        onValueChange = { pPurchaseDate = it },
                        label = { Text("Date Purchased") },
                        placeholder = { Text("e.g. 2026-05-22") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { purchaseTargetItem = null }) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val priceVal = pPrice.toDoubleOrNull() ?: 0.0
                                viewModel.purchaseWishlistItem(
                                    item = item,
                                    pricePaid = priceVal,
                                    nursery = pNursery,
                                    gardenLocation = pLocation,
                                    locationComments = pLocationComments,
                                    gpsLatitude = pGpsLatitude,
                                    gpsLongitude = pGpsLongitude,
                                    purchaseDate = if (pPurchaseDate.isNotBlank()) pPurchaseDate else viewModel.getCurrentDateFormatted()
                                )
                                purchaseTargetItem = null
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Plant in Garden")
                        }
                    }
                }
            }
        }
    }
}


// --- Lineage Tree Screen ---
@Composable
fun LineageTreeScreen(
    viewModel: HostaViewModel,
    onSelectHosta: (Hosta) -> Unit
) {
    val hostas by viewModel.allHostas.collectAsStateWithLifecycle()
    var selectedHosta by remember { mutableStateOf<Hosta?>(null) }

    // On launch, select the first favorite or general hosta available
    LaunchedEffect(hostas) {
        if (selectedHosta == null && hostas.isNotEmpty()) {
            selectedHosta = hostas.find { it.isFavorite } ?: hostas.first()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            "Sport Lineage Trees",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "True collectors track genetic mutations (sports). Choose any hosta to view its family pedigree.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (hostas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Prepopulate hostas in the Dashboard tab first to view pedigree lineage diagrams.", textAlign = TextAlign.Center)
            }
            return
        }

        // Hosta Selector Dropdown row
        var expandDropdown by remember { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandDropdown = true },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        selectedHosta?.name ?: "Select Hosta...",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                }
            }

            DropdownMenu(
                expanded = expandDropdown,
                onDismissRequest = { expandDropdown = false },
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                hostas.forEach { h ->
                    DropdownMenuItem(
                        text = { Text(h.name) },
                        onClick = {
                            selectedHosta = h
                            expandDropdown = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Visual Lineage mapping
        if (selectedHosta != null) {
            val lineage = viewModel.findHostaLineage(selectedHosta!!)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Ancestral Lineage Chain
                Text(
                    "Ancestral Mutation Pedigree",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.align(Alignment.Start)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top level list of free text ancestors
                        val fullPath = lineage.ancestralPath + listOf(lineage.hosta.name)

                        fullPath.forEachIndexed { idx, s ->
                            val isTarget = s == lineage.hosta.name
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isTarget) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isTarget) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(vertical = 10.dp, horizontal = 20.dp)
                            ) {
                                Text(
                                    s,
                                    fontWeight = if (isTarget) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isTarget) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontSize = 15.sp
                                )
                            }

                            if (idx < fullPath.lastIndex) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Icon(
                                        Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Sport mutations connector",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text("sport of", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Light)
                                    Spacer(modifier = Modifier.height(4.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Offshoot Sports (children)
                Text(
                    "Decentered Garden Sports of ${selectedHosta!!.name}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.align(Alignment.Start)
                )

                if (lineage.physicalSportsAndSeedlings.isEmpty()) {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                            Text(
                                "No registered physical sports descending from is cultivar currently growing in your garden.",
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    lineage.physicalSportsAndSeedlings.forEach { kid ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable { selectedHosta = kid }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val img = kid.getImages().firstOrNull() ?: getSimulatedPhoto(kid.color)
                            AsyncImage(
                                model = img,
                                contentDescription = kid.name,
                                modifier = Modifier
                                    .size(45.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(kid.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text("${kid.color} • ${kid.size} • Sport Mutant", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            }
                            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Pedigree selection", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}


// --- Database Export Helpers ---
fun exportHostaJournalToExcel(context: android.content.Context, hostas: List<Hosta>) {
    try {
        val csvHeader = "ID,Name,Sport or Seedling,Sun Tolerance,Size,Color,Location,Location Comments,GPS Latitude,GPS Longitude,Nursery,Date Purchased,Date Acquired,Price Paid,Notes,Status,Is Favorite,Date Added\n"
        val csvRows = hostas.joinToString("\n") { hosta ->
            listOf(
                hosta.id.toString(),
                hosta.name.replace("\"", "\"\""),
                hosta.sportOrSeedling,
                hosta.sunTolerance,
                hosta.size,
                hosta.color,
                hosta.gardenLocation.replace("\"", "\"\""),
                hosta.locationComments.replace("\"", "\"\""),
                hosta.gpsLatitude,
                hosta.gpsLongitude,
                hosta.nursery.replace("\"", "\"\""),
                hosta.purchaseDate,
                hosta.dateAcquired,
                hosta.pricePaid.toString(),
                hosta.notes.replace("\n", " ").replace("\"", "\"\""),
                hosta.status,
                if (hosta.isFavorite) "Yes" else "No",
                hosta.dateAdded
            ).joinToString(",") { "\"$it\"" }
        }
        val csvContent = csvHeader + csvRows

        val cacheDir = context.cacheDir
        val file = java.io.File(cacheDir, "hosta_journal_export.csv")
        file.writeText(csvContent)

        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            putExtra(android.content.Intent.EXTRA_SUBJECT, "Hosta Journal Export (Spreadsheet)")
            putExtra(android.content.Intent.EXTRA_TEXT, "Here is the exported Hosta database spreadsheet.")
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(android.content.Intent.createChooser(intent, "Share Excel File (CSV)"))
    } catch (e: Exception) {
        Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

fun exportHostaJournalToPdf(context: android.content.Context, hostas: List<Hosta>) {
    try {
        val printManager = context.getSystemService(android.content.Context.PRINT_SERVICE) as? android.print.PrintManager
        if (printManager == null) {
            Toast.makeText(context, "Print service not available on this device", Toast.LENGTH_SHORT).show()
            return
        }

        val jobName = "Hosta Journal Document"
        val htmlBuilder = java.lang.StringBuilder()
        htmlBuilder.append("<html><head><style>")
        htmlBuilder.append("body { font-family: sans-serif; padding: 25px; color: #1A1C18; background-color: #FBFDF7; }")
        htmlBuilder.append("h1 { color: #386B1D; border-bottom: 2px solid #386B1D; padding-bottom: 10px; margin-bottom: 20px; font-size: 24px; }")
        htmlBuilder.append(".summary { background-color: #E2E3D8; padding: 12px; border-radius: 8px; margin-bottom: 25px; font-size: 14px; }")
        htmlBuilder.append(".hosta-card { border: 1px solid #74796D; padding: 18px; margin-bottom: 20px; border-radius: 8px; background-color: #FFFFFF; page-break-inside: avoid; }")
        htmlBuilder.append(".title { font-size: 18px; font-weight: bold; font-style: italic; color: #111F07; margin-bottom: 8px; }")
        htmlBuilder.append(".meta { font-size: 13px; color: #44483D; line-height: 1.6; }")
        htmlBuilder.append(".notes { font-size: 13px; color: #1A1C18; margin-top: 12px; font-style: italic; background-color: #FBFDF7; padding: 8px; border-left: 3px solid #386B1D; }")
        htmlBuilder.append(".gps { font-family: monospace; font-size: 11px; background: #E2E3D8; padding: 3px 6px; border-radius: 4px; }")
        htmlBuilder.append("</style></head><body>")
        htmlBuilder.append("<h1>Hosta Journal &mdash; Botanical Collection</h1>")
        
        val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
        htmlBuilder.append("<div class='summary'>")
        htmlBuilder.append("<strong>Report Generated:</strong> ${dateFormat.format(java.util.Date())}<br/>")
        htmlBuilder.append("<strong>Total Botanical Logged:</strong> ${hostas.size} plants")
        htmlBuilder.append("</div>")
        
        for (hosta in hostas) {
            htmlBuilder.append("<div class='hosta-card'>")
            htmlBuilder.append("<div class='title'>'${hosta.name}'</div>")
            htmlBuilder.append("<div class='meta'>")
            htmlBuilder.append("<strong>Lineage Sport Type:</strong> ${hosta.sportOrSeedling}<br/>")
            htmlBuilder.append("<strong>Size Category:</strong> ${hosta.size} | ")
            htmlBuilder.append("<strong>Foliage Pattern/Color:</strong> ${hosta.color} | ")
            htmlBuilder.append("<strong>Sun Tolerance:</strong> ${hosta.sunTolerance}<br/>")
            htmlBuilder.append("<strong>Garden Bed Location:</strong> ${hosta.gardenLocation.ifBlank { "Unassigned Bed" }}<br/>")
            if (hosta.locationComments.isNotBlank()) {
                htmlBuilder.append("<strong>Garden Location Comments:</strong> ${hosta.locationComments}<br/>")
            }
            if (hosta.gpsLatitude.isNotBlank() || hosta.gpsLongitude.isNotBlank()) {
                htmlBuilder.append("<strong>GPS Coordinates:</strong> <span class='gps'>Latitude: ${hosta.gpsLatitude.ifBlank { "—" }} &nbsp;|&nbsp; Longitude: ${hosta.gpsLongitude.ifBlank { "—" }}</span><br/>")
            }
            if (hosta.purchaseDate.isNotBlank()) {
                htmlBuilder.append("<strong>Date Purchased:</strong> ${hosta.purchaseDate} | ")
            }
            htmlBuilder.append("<strong>Year Logged:</strong> ${hosta.dateAcquired} | ")
            htmlBuilder.append("<strong>Nursery Origin:</strong> ${hosta.nursery.ifBlank { "Unknown Supplier" }} | ")
            htmlBuilder.append("<strong>Price:</strong> ${if (hosta.pricePaid > 0.0) "$${hosta.pricePaid}" else "Free/Gift/Division"}")
            htmlBuilder.append("</div>")
            if (hosta.notes.isNotBlank()) {
                htmlBuilder.append("<div class='notes'>&ldquo;${hosta.notes}&rdquo;</div>")
            }
            htmlBuilder.append("</div>")
        }
        
        htmlBuilder.append("</body></html>")

        val webView = android.webkit.WebView(context)
        webView.webViewClient = object : android.webkit.WebViewClient() {
            override fun onPageFinished(view: android.webkit.WebView?, url: String?) {
                val printAdapter = webView.createPrintDocumentAdapter(jobName)
                printManager.print(jobName, printAdapter, android.print.PrintAttributes.Builder().build())
            }
        }
        webView.loadDataWithBaseURL(null, htmlBuilder.toString(), "text/html", "UTF-8", null)
    } catch (e: Exception) {
        Toast.makeText(context, "PDF compilation failed: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

// --- Interactive Fullscreen Zoom Lightbox Dialog ---
@Composable
fun FullscreenZoomDialog(
    imageUrls: List<String>,
    title: String,
    initialIndex: Int = 0,
    onDismiss: () -> Unit
) {
    var currentIndex by remember { mutableStateOf(initialIndex.coerceIn(0, imageUrls.size - 1)) }
    val imageUrl = imageUrls.getOrNull(currentIndex) ?: ""

    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    // Reset scale and offset when image slides/switches
    LaunchedEffect(currentIndex) {
        scale = 1f
        offset = Offset.Zero
    }

    Dialog(
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        ),
        onDismissRequest = onDismiss
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            // Main Zoomable Area
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { centroid, pan, zoom, rotation ->
                            scale = (scale * zoom).coerceIn(1f, 5f)
                            if (scale > 1f) {
                                offset += pan
                            } else {
                                offset = Offset.Zero
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = title,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y
                        ),
                    contentScale = ContentScale.Fit
                )
            }

            // Top HUD Control Overlay
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "Foliage Shot ${currentIndex + 1} of ${imageUrls.size} • Use pinch or slider to zoom",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Zoom View",
                        tint = Color.White
                    )
                }
            }

            // Navigational arrows if multiple pictures exist
            if (imageUrls.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { if (currentIndex > 0) currentIndex-- },
                        enabled = currentIndex > 0,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.Black.copy(alpha = 0.45f),
                            disabledContainerColor = Color.Transparent
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Prev Specimen Shot",
                            tint = if (currentIndex > 0) Color.White else Color.Transparent,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    IconButton(
                        onClick = { if (currentIndex < imageUrls.size - 1) currentIndex++ },
                        enabled = currentIndex < imageUrls.size - 1,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.Black.copy(alpha = 0.45f),
                            disabledContainerColor = Color.Transparent
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Next Specimen Shot",
                            tint = if (currentIndex < imageUrls.size - 1) Color.White else Color.Transparent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // Bottom Controller Overlay for manual zoom sliders on Web Streaming Emulators
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Scale",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Slider(
                        value = scale,
                        onValueChange = { scale = it },
                        valueRange = 1f..5f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primaryContainer,
                            inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                        )
                    )
                    Text(
                        text = "%.1fx".format(scale),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pinch or slide to zoom. Pan to view details.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                    TextButton(
                        onClick = {
                            scale = 1f
                            offset = Offset.Zero
                        }
                    ) {
                        Text("Reset Zoom", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


// --- Simple Gallery View Screen ---
@Composable
fun GalleryScreen(
    viewModel: HostaViewModel,
    onSelectHosta: (Hosta) -> Unit
) {
    val hostas by viewModel.allHostas.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Zoom Lightbox states
    var zoomImagesList by remember { mutableStateOf<List<String>?>(null) }
    var zoomTitle by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Botanical Gallery",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Tap on any plant photo to inspect and zoom",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                    onClick = { exportHostaJournalToExcel(context, hostas) },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = "Export Excel Spreadsheet",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = { exportHostaJournalToPdf(context, hostas) },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Export Printable PDF",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (hostas.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "No plants registered to display in gallery.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { viewModel.loadDemoContent() },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Install Demo Database")
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("botanical_gallery_grid")
            ) {
                items(hostas) { hosta ->
                    val imagesList = hosta.getImages()
                    val galleryPics = if (imagesList.isNotEmpty()) imagesList else listOf(getSimulatedPhoto(hosta.color))
                    val primaryPhoto = galleryPics.first()

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.0f) // Maximized picture of plant shown, completely frame-less
                            .clickable {
                                zoomImagesList = galleryPics
                                zoomTitle = hosta.name
                            }
                            .testTag("gallery_card_${hosta.name}"),
                        shape = RoundedCornerShape(12.dp),
                        border = null, // No extra frame border
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // Completely frame-less
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AsyncImage(
                                model = primaryPhoto,
                                contentDescription = hosta.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            
                            // Visual overlay for plant name text readability, without showing sizes or varieties labels
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                                        )
                                    )
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "'${hosta.name}'",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                        fontSize = 13.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Interactive Zoom light-box modal triggers
    if (zoomImagesList != null) {
        FullscreenZoomDialog(
            imageUrls = zoomImagesList!!,
            title = zoomTitle,
            onDismiss = { zoomImagesList = null }
        )
    }
}

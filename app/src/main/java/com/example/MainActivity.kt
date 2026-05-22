package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Hosta
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainHostaContainer()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HighDensityTopBar(
    onSearchClicked: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // High density brand green circular icon container matching the theme leaf icon
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder, // High contrast botanical leaf representation
                            contentDescription = "Hosta Leaf Logo",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column {
                    Text(
                        text = "Hosta Journal",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            letterSpacing = 0.2.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "High-Density Botanical Database",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                    )
                }
            }

            IconButton(
                onClick = onSearchClicked,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ),
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Quick Search",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainHostaContainer() {
    val viewModel: HostaViewModel = viewModel()
    var currentTab by remember { mutableIntStateOf(0) }

    // Dialog trigger states
    var selectedHostaDetail by remember { mutableStateOf<Hosta?>(null) }
    var showAddHostaDialog by remember { mutableStateOf(false) }
    var showAddWishlistDialog by remember { mutableStateOf(false) }

    // Synchronize selectedHostaDetail if it gets updated in DB
    val dbHostas by viewModel.allHostas.collectAsStateWithLifecycle()
    val synchronizedDetail = selectedHostaDetail?.let { detail ->
        dbHostas.find { it.id == detail.id }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            HighDensityTopBar(
                onSearchClicked = { currentTab = 1 }
            )
        },
        bottomBar = {
            val darkerColors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF0E1A09),
                selectedTextColor = Color(0xFF0E1A09),
                indicatorColor = Color(0xFFCDD9C3),
                unselectedIconColor = Color(0xFF2A3D22),
                unselectedTextColor = Color(0xFF2A3D22)
            )
            NavigationBar(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("app_navigation_bar"),
                tonalElevation = 8.dp,
                containerColor = Color(0xFFEDF1E7) // Soft organic sage clay specified in the High Density spec
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)) },
                    colors = darkerColors,
                    modifier = Modifier.testTag("nav_tab_home")
                )

                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.List, contentDescription = "Collection") },
                    label = { Text("Garden", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)) },
                    colors = darkerColors,
                    modifier = Modifier.testTag("nav_tab_collection")
                )

                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Wishlist") },
                    label = { Text("Wishlist", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)) },
                    colors = darkerColors,
                    modifier = Modifier.testTag("nav_tab_wishlist")
                )

                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { currentTab = 3 },
                    icon = { Icon(Icons.Default.Share, contentDescription = "Lineage") }, // Lineage share icon proxy
                    label = { Text("Genealogy", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)) },
                    colors = darkerColors,
                    modifier = Modifier.testTag("nav_tab_lineage")
                )

                NavigationBarItem(
                    selected = currentTab == 4,
                    onClick = { currentTab = 4 },
                    icon = { Icon(Icons.Default.Star, contentDescription = "Gallery") },
                    label = { Text("Gallery", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)) },
                    colors = darkerColors,
                    modifier = Modifier.testTag("nav_tab_gallery")
                )
            }
        },
        floatingActionButton = {
            // Show FAB in Collection / Wishlist tabs to add entries quickly
            if (currentTab == 1) {
                FloatingActionButton(
                    onClick = { showAddHostaDialog = true },
                    modifier = Modifier
                        .padding(bottom = 60.dp)
                        .testTag("fab_add_hosta"),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Hosta to Garden")
                }
            } else if (currentTab == 2) {
                FloatingActionButton(
                    onClick = { showAddWishlistDialog = true },
                    modifier = Modifier
                        .padding(bottom = 60.dp)
                        .testTag("fab_add_wishlist"),
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Item to Wishlist")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                0 -> DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToCollection = { currentTab = 1 },
                    onSelectHosta = { selectedHostaDetail = it },
                    onAddHostaClicked = { showAddHostaDialog = true }
                )
                1 -> CollectionScreen(
                    viewModel = viewModel,
                    onSelectHosta = { selectedHostaDetail = it },
                    onAddHostaClicked = { showAddHostaDialog = true }
                )
                2 -> WishlistScreen(
                    viewModel = viewModel,
                    onAddWishlistItemClicked = { showAddWishlistDialog = true }
                )
                3 -> LineageTreeScreen(
                    viewModel = viewModel,
                    onSelectHosta = { selectedHostaDetail = it }
                )
                4 -> GalleryScreen(
                    viewModel = viewModel,
                    onSelectHosta = { selectedHostaDetail = it }
                )
            }
        }
    }

    // Modal forms activations
    if (showAddHostaDialog) {
        AddHostaDialog(
            viewModel = viewModel,
            onDismiss = { showAddHostaDialog = false }
        )
    }

    if (showAddWishlistDialog) {
        AddWishlistItemDialog(
            viewModel = viewModel,
            onDismiss = { showAddWishlistDialog = false }
        )
    }

    if (synchronizedDetail != null) {
        HostaDetailDialog(
            hosta = synchronizedDetail,
            viewModel = viewModel,
            onDismiss = { selectedHostaDetail = null }
        )
    }
}

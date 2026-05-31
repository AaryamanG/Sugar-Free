package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.api.GeminiSugarAnalyzer
import com.example.api.SugarScanResult
import com.example.data.ScanEntity
import com.example.ui.ScanUiState
import com.example.ui.SugarViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// Dictionary of hidden sugars with simple explanations for education card
val SUGAR_DICTIONARY = mapOf(
    "sucrose" to "Refined table sugar, spikes blood sugar extremely fast.",
    "glucose" to "Simple sugar, used by food companies to increase sweetness.",
    "fructose" to "Fruit sugar, metabolized in liver; excess is converted to liver fat.",
    "dextrose" to "Chemically identical to glucose, high glycemic index.",
    "maltose" to "Malt sugar, commonly found in beer and processed cereals.",
    "corn syrup" to "Liquid sweetener composed of glucose, highly refined.",
    "high fructose corn syrup" to "Highly sweet syrup linked to diabetes and obesity.",
    "invert sugar" to "Mixture of glucose/fructose syrup, keeps baked goods moist.",
    "honey" to "Natural sugar, but contains high calories; metabolizes similarly to table sugar.",
    "molasses" to "By-product of sugar refining, dark syrup with trace minerals.",
    "jaggery" to "Unrefined cane sugar, natural but still raises glucose levels.",
    "brown sugar" to "White sugar with molasses added back; behaves like normal sugar.",
    "cane sugar" to "Sugar extracted directly from sugarcane stalks.",
    "fruit juice concentrate" to "Concentrated fruit sugars without the healthy fiber.",
    "malt syrup" to "Sweetener made from barley starch, highly processed.",
    "agave syrup" to "Highly concentrated in fructose, marketed as healthy but highly refined."
)

// List of educational tips for the carousel card
val HEALTH_TIPS = listOf(
    "Sugar has 60+ aliases! Look out for words ending in '-ose' like maltose, dextrose, and sucrose in the ingredients list.",
    "The daily limit for added sugars recommended by the American Heart Association is 25g (6 teaspoons) for women and 36g (9 teaspoons) for men.",
    "A product is considered 'High Sugar' if it has more than 12g of sugar per serving. Always check the serving size first!",
    "Fruit juice concentrates are sugar bombs! While they sound natural, they lack dietary fiber and hit your bloodstream just like a soda.",
    "Low-fat foods often cram in extra hidden sugars to compensate for lost flavor. Always read the back of the package!",
    "Dessert items spike insulin instantly. Pairing a sweet occasionally with dietary fiber or protein can help slow glucose absorption."
)

// =========================================================================================
// 1. SPLASH SCREEN
// =========================================================================================
@Composable
fun SplashScreen(onNavigateNext: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1800) // Beautiful splash hold delay
        onNavigateNext()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(PrimaryColor, BackgroundDark)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Elegant Canvas-drawn SugarScan Logo representation
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .drawBehind {
                        drawCircle(
                            color = AccentColor,
                            radius = size.minDimension / 2,
                            style = Stroke(
                                width = 4.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(
                                    floatArrayOf(15f, 15f), 0f
                                )
                            )
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = "SugarScan AI Logo",
                    tint = OnSurfaceDark,
                    modifier = Modifier.size(54.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "SugarScan AI",
                color = OnSurfaceDark,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Expose hidden sugars. Eat smarter.",
                color = OnSurfaceDark.copy(alpha = 0.7f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(48.dp))

            CircularProgressIndicator(
                color = AccentColor,
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp)
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "POWERED BY GEMINI AI",
                color = OnSurfaceDark.copy(alpha = 0.4f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
        }
    }
}

// =========================================================================================
// 2. ONBOARDING SCREEN
// =========================================================================================
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun OnboardingScreen(onGetStarted: () -> Unit) {
    var currentPage by remember { mutableStateOf(0) }
    val pageCount = 3

    val titles = listOf(
        "Hidden Sugar Aliases",
        "Open & Cooked Food Scan",
        "Empower Your Diet"
    )

    val descriptions = listOf(
        "Sweets contain sucrose, glucose, and syrup lists masqueraded under complex names. SugarScan parses ingredients instantly, revealing them so you know exactly what is hidden.",
        "Scan real sweets, bakery pastries, dessert milkshakes, or homemade dishes. Gemini AI recognizes the food, estimates their portion sizes, and scores the sweetness quotient.",
        "Maintain a personal history logs book, review overall food grades (Healthy, Moderate, Unhealthy), and gain actionable health tips to manage glucose, weight, or diabetes."
    )

    val icons = listOf(
        Icons.Default.Search,
        Icons.Default.CameraAlt,
        Icons.Default.Favorite
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onGetStarted,
                    modifier = Modifier.testTag("skip_onboarding_button")
                ) {
                    Text(
                        text = "Skip",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Carousel Illustration
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icons[currentPage],
                        contentDescription = "Step Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(72.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                AnimatedContent(
                    targetState = currentPage,
                    transitionSpec = {
                        slideInHorizontally { width -> width } + fadeIn() with
                                slideOutHorizontally { width -> -width } + fadeOut()
                    },
                    label = "text_carousel"
                ) { targetPage ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = titles[targetPage],
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = descriptions[targetPage],
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp),
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            // Bottom Navigation Indicators & Controls
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Indicators Dot row
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pageCount) { index ->
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(if (currentPage == index) 12.dp else 8.dp)
                                .background(
                                    color = if (currentPage == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(
                                        alpha = 0.3f
                                    ),
                                    shape = CircleShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // CTA Button
                Button(
                    onClick = {
                        if (currentPage < pageCount - 1) {
                            currentPage++
                        } else {
                            onGetStarted()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("onboarding_next_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = if (currentPage == pageCount - 1) "Expose Sugars Now" else "Continue",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// =========================================================================================
// 3. MAIN DASHBOARD HOME SCREEN
// =========================================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: SugarViewModel,
    onNavigateToScanBarcode: () -> Unit,
    onNavigateToScanOCR: () -> Unit,
    onNavigateToScanCamera: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onViewResult: (Int) -> Unit
) {
    val history by viewModel.scanHistory.collectAsState()
    val isDemoMock by viewModel.forceMock.collectAsState()
    var showScanBottomSheet by remember { mutableStateOf(false) }
    var currentTipIndex by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        // Randomize tips on launches
        currentTipIndex = (0 until HEALTH_TIPS.size).random()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan Logo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SugarScan AI",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings, modifier = Modifier.testTag("settings_top_button")) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = { /* Stay on Home */ },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToHistory,
                    icon = { Icon(Icons.Default.History, contentDescription = "History") },
                    label = { Text("History") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToSettings,
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showScanBottomSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .size(64.dp)
                    .testTag("scanner_fab_button")
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Scan Food",
                    modifier = Modifier.size(32.dp)
                )
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Status Bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                color = if (isDemoMock) AccentColor else HealthyColor,
                                shape = CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isDemoMock) "Demo Mode Active (Visual Mocks)" else "Gemini AI Engine Active (Real Analysis)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                    )
                }
            }

            // Quick Actions: Scan Packaged Food vs Scan Real Food
            Text(
                text = "Sugar Intelligence Scan",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Packaged Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(160.dp)
                        .clickable { showScanBottomSheet = true }
                        .testTag("packaged_scan_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    color = PrimaryColor.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Packaged Food",
                                tint = PrimaryColor
                            )
                        }

                        Column {
                            Text(
                                text = "Packaged Foods",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Barcodes & Nutrition facts OCR",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Open/Real Food Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(160.dp)
                        .clickable { onNavigateToScanCamera() }
                        .testTag("real_scan_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    color = AccentColor.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Sweets & Plates",
                                tint = AccentColor
                            )
                        }

                        Column {
                            Text(
                                text = "Real & Open Foods",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Sweets, dishes, drinks recognition",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Educational Hidden Sugar tip carousel
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Tip",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(24.dp)
                            .padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hidden Sugar Awareness",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = HEALTH_TIPS[currentTipIndex],
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            lineHeight = 18.sp
                        )
                    }
                    IconButton(
                        onClick = {
                            currentTipIndex = (currentTipIndex + 1) % HEALTH_TIPS.size
                        },
                        modifier = Modifier.size(24.dp).align(Alignment.CenterVertically)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Next Tip",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Recent Scans Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Scans",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (history.isNotEmpty()) {
                    TextButton(onClick = onNavigateToHistory) {
                        Text(
                            text = "See All (${history.size})",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (history.isEmpty()) {
                // Friendly Empty State Placeholder for Recent Scans
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "No scan history",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No recent scans",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap the camera scan button below to analyze your food.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Show up to 4 recent scans on the home dashboard
                history.take(4).forEach { scan ->
                    RecentScanRowCard(scan = scan, onClick = { onViewResult(scan.id) })
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }

        // Beautiful bottom sheet selector for detailed options
        if (showScanBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showScanBottomSheet = false },
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 16.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 32.dp, start = 24.dp, end = 24.dp)
                ) {
                    Text(
                        text = "Select Packaged Scan Mode",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    ListItem(
                        headlineContent = { Text("Barcode Scanner", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("Search product indexes for exact sugar data") },
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(PrimaryColor.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.QrCode, contentDescription = "Barcode", tint = PrimaryColor)
                            }
                        },
                        modifier = Modifier
                            .clickable {
                                showScanBottomSheet = false
                                onNavigateToScanBarcode()
                            }
                            .testTag("bottom_sheet_barcode_option")
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    ListItem(
                        headlineContent = { Text("OCR Nutrition Facts", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("Scan nutrition label tables for exact values") },
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(PrimaryColor.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.MenuBook, contentDescription = "OCR Label", tint = PrimaryColor)
                            }
                        },
                        modifier = Modifier
                            .clickable {
                                showScanBottomSheet = false
                                onNavigateToScanOCR()
                            }
                            .testTag("bottom_sheet_ocr_option")
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    ListItem(
                        headlineContent = { Text("OCR Ingredient List", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("Extract ingredients and spot hidden sugar aliases") },
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(AccentColor.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "OCR Ingredients", tint = AccentColor)
                            }
                        },
                        modifier = Modifier
                            .clickable {
                                showScanBottomSheet = false
                                onNavigateToScanOCR() // Or reuse OCR scanner
                            }
                    )
                }
            }
        }
    }
}

// =========================================================================================
// RECENT SCAN CARD COMPONENT
// =========================================================================================
@Composable
fun RecentScanRowCard(scan: ScanEntity, onClick: () -> Unit) {
    val levelColor = getSugarLevelColor(scan.sugarLevel)
    val verdictLabel = scan.healthRating.uppercase()
    val verdictColor = getHealthRatingColor(scan.healthRating)

    val simpleDate = remember(scan.timestamp) {
        val sdf = SimpleDateFormat("MMM dd, yyyy h:mm a", Locale.getDefault())
        sdf.format(Date(scan.timestamp))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Bullet icon depicting category
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = levelColor.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (scan.scanType) {
                        "BARCODE" -> Icons.Default.QrCode
                        "CAMERA" -> Icons.Default.CameraAlt
                        "INGREDIENTS" -> Icons.Default.Search
                        else -> Icons.Default.MenuBook
                    },
                    contentDescription = scan.scanType,
                    tint = levelColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = scan.foodName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${scan.portionSize}  •  ${simpleDate}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Health badge
            Box(
                modifier = Modifier
                    .background(
                        color = verdictColor.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = verdictLabel,
                    color = verdictColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// =========================================================================================
// 4. BARCODE SCANNER SCREEN
// =========================================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarcodeScannerScreen(
    viewModel: SugarViewModel,
    onBack: () -> Unit,
    onNavigateToResults: () -> Unit
) {
    val uiState by viewModel.scanUiState.collectAsState()
    var barcodeInput by remember { mutableStateOf("") }
    val isDemoMock by viewModel.forceMock.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is ScanUiState.Success) {
            onNavigateToResults()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Barcode Scanner", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("barcode_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Viewfinder Mock (Large scanner target area)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Center the product barcode in the box",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(180.dp)
                        .background(Color.Black.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                        .border(
                            2.dp, Brushes.viewfinderScanner(), RoundedCornerShape(24.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = "Barcode",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Laser flashing simulation line
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(2.dp)
                                .background(AccentColor)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Barcode quick pick labels for demo testing
                Text(
                    text = "Demo Testing Barcodes (Tap to Simulate)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { barcodeInput = "8901234567890" },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Choco Bar", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 1)
                    }
                    Button(
                        onClick = { barcodeInput = "0380123456789" },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Oat Biscuits", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 1)
                    }
                }
            }

            // Input fields for actual digits or submit action
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = barcodeInput,
                    onValueChange = { barcodeInput = it },
                    label = { Text("Or Type Barcode Number") },
                    placeholder = { Text("E.g., 8901030737409") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("barcode_input_text_field"),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (barcodeInput.isNotBlank()) {
                            viewModel.performScan("BARCODE", barcodeInput)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("barcode_scan_submit"),
                    shape = RoundedCornerShape(16.dp),
                    enabled = barcodeInput.isNotBlank() && uiState !is ScanUiState.Loading
                ) {
                    if (uiState is ScanUiState.Loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(
                            text = if (isDemoMock) "Simulate Barcode Lookup" else "Query Gemini Database",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================================
// 5. OCR SCANNER SCREEN (NUTRITION DETAILS / INGREDIENT LIST)
// =========================================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OcrScannerScreen(
    viewModel: SugarViewModel,
    onBack: () -> Unit,
    onNavigateToResults: () -> Unit
) {
    val uiState by viewModel.scanUiState.collectAsState()
    val isDemoMock by viewModel.forceMock.collectAsState()
    val context = LocalContext.current
    var hasPhotoSelected by remember { mutableStateOf(false) }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var textInputIngredients by remember { mutableStateOf("") }
    var ocrMode by remember { mutableStateOf("NUTRITION_LABEL") } // "NUTRITION_LABEL" or "INGREDIENTS"

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
            hasPhotoSelected = true
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                selectedBitmap = BitmapFactory.decodeStream(inputStream)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is ScanUiState.Success) {
            onNavigateToResults()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("OCR Photo Scanner", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ocr_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mode Select Toggle
            TabRow(
                selectedTabIndex = if (ocrMode == "NUTRITION_LABEL") 0 else 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Tab(
                    selected = ocrMode == "NUTRITION_LABEL",
                    onClick = { ocrMode = "NUTRITION_LABEL" },
                    text = { Text("Nutrition Label", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = ocrMode == "INGREDIENTS",
                    onClick = { ocrMode = "INGREDIENTS" },
                    text = { Text("Ingredient List", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Selector Upload Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { photoPickerLauncher.launch("image/*") }
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (hasPhotoSelected && selectedPhotoUri != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AsyncImage(
                            model = selectedPhotoUri,
                            contentDescription = "Uploaded label crop",
                            modifier = Modifier
                                .fillMaxHeight(0.8f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap block to change photo",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Upload camera label picture",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Upload Nutrition label photo",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Take a picture of the back panel of any product packaging",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (ocrMode == "INGREDIENTS") {
                // Text manual ingredients fallback parameter
                OutlinedTextField(
                    value = textInputIngredients,
                    onValueChange = { textInputIngredients = it },
                    label = { Text("Manual Ingredient text entry (Optional)") },
                    placeholder = { Text("E.g., Wheat flour, sugar, invert sugar, salt, dextrose...") },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    shape = RoundedCornerShape(16.dp),
                    maxLines = 4
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Execute Analyzer Action
            Button(
                onClick = {
                    viewModel.performScan(
                        scanType = ocrMode,
                        inputText = textInputIngredients.ifBlank { null },
                        bitmap = selectedBitmap
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("ocr_scan_submit"),
                shape = RoundedCornerShape(16.dp),
                enabled = (selectedBitmap != null || textInputIngredients.isNotBlank()) && uiState !is ScanUiState.Loading
            ) {
                if (uiState is ScanUiState.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = if (isDemoMock) {
                            "Analyze Label (Simulated)"
                        } else {
                            if (selectedBitmap != null) "Scan with Gemini OCR" else "Spot Sugars with AI"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Security reminder: Any secrets configured in your settings are never leaked and run safely under Google AI Studio project limits.",
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
            )
        }
    }
}

// =========================================================================================
// 6. FOOD CAMERA SCAN SCREEN (OPEN / REAL FOOD SCANNER)
// =========================================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodCameraScanScreen(
    viewModel: SugarViewModel,
    onBack: () -> Unit,
    onNavigateToResults: () -> Unit
) {
    val uiState by viewModel.scanUiState.collectAsState()
    val isDemoMock by viewModel.forceMock.collectAsState()
    val context = LocalContext.current
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var customFoodName by remember { mutableStateOf("") }
    var selectedPortion by remember { mutableStateOf("1 standard piece") }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                selectedBitmap = BitmapFactory.decodeStream(inputStream)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is ScanUiState.Success) {
            onNavigateToResults()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Food Recognition Camera", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("camera_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Scan Homemade Sweets, Desserts, Shakes, Bakery or Cooked Plates",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // High contrast view finder mockup camera
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(Color.Black, RoundedCornerShape(24.dp))
                    .clickable { pickerLauncher.launch("image/*") }
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (selectedUri != null) {
                    AsyncImage(
                        model = selectedUri,
                        contentDescription = "Target Sweet Dish",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Crop
                    )

                    // Bounding Box graphic overlay on image
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.65f)
                            .border(2.dp, AccentColor, RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            text = "SWEETS SCALE: ALIGN TARGET",
                            color = AccentColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .background(Color.Black)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Launch photo feed",
                            tint = Color.White,
                            modifier = Modifier.size(60.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Capture Plate or Tap to Upload Picture",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Supports: Gulab Jamun, Jalebi, Cake, Donuts, Laddoo, Fruits, Shakes, Desserts...",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Text entry for specific dish override (Smart feature for flexibility)
            OutlinedTextField(
                value = customFoodName,
                onValueChange = { customFoodName = it },
                label = { Text("What food brand or item is this?") },
                placeholder = { Text("E.g., Homemade Gulab Jamun, Apple pie, Oreo shake") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("camera_input_food_name"),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Portion selection helper (Smart behavior requirement: confirm portion size)
            Text(
                text = "Confirm serving portion size",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            val portions = listOf("1 piece", "2 pieces", "1 bowl (150g)", "1 glass (250ml)", "1 plate")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                portions.forEach { option ->
                    val isSelected = selectedPortion == option
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedPortion = option }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = option,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Submit Button
            Button(
                onClick = {
                    if (customFoodName.isNotBlank() || selectedBitmap != null) {
                        viewModel.performScan(
                            scanType = "CAMERA",
                            inputText = customFoodName.ifBlank { "Unrecognized Sweet" } + " (Portion: $selectedPortion)",
                            bitmap = selectedBitmap
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("camera_scan_submit"),
                shape = RoundedCornerShape(16.dp),
                enabled = (customFoodName.isNotBlank() || selectedBitmap != null) && uiState !is ScanUiState.Loading
            ) {
                if (uiState is ScanUiState.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = if (isDemoMock) "Recognize Food (Simulated)" else "Recognize & Estimate with Gemini",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

// =========================================================================================
// 7. RESULTS SCREEN (AND HISTORIC FOOD DETAIL SCREEN)
// =========================================================================================
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    viewModel: SugarViewModel,
    onBackToHome: () -> Unit,
    showAsHistoryDetailId: Int? = null
) {
    val history by viewModel.scanHistory.collectAsState()
    val uiState by viewModel.scanUiState.collectAsState()

    // Determine current scan result to fetch
    val scanResult: SugarScanResult? = remember(uiState, history, showAsHistoryDetailId) {
        if (showAsHistoryDetailId != null) {
            val entity = history.find { it.id == showAsHistoryDetailId }
            if (entity != null) {
                SugarScanResult(
                    foodName = entity.foodName,
                    portionSize = entity.portionSize,
                    totalSugarGrams = entity.sugarGrams,
                    addedSugarGrams = entity.addedSugarGrams,
                    sugarLevel = entity.sugarLevel,
                    healthRating = entity.healthRating,
                    confidenceScore = entity.confidenceScore,
                    hiddenSugarsFound = if (entity.hiddenSugarsFound.isBlank()) emptyList() else entity.hiddenSugarsFound.split(","),
                    explanation = entity.explanation
                )
            } else {
                null
            }
        } else if (uiState is ScanUiState.Success) {
            (uiState as ScanUiState.Success).result
        } else {
            null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SugarScan Analysis", fontWeight = FontWeight.Bold, color = Color(0xFF1E293B)) },
                navigationIcon = {
                    IconButton(onClick = onBackToHome, modifier = Modifier.testTag("results_back_button")) {
                        Icon(imageVector = Icons.Default.Home, contentDescription = "Go Home", tint = PrimaryColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF8FAFC),
                    titleContentColor = Color(0xFF1E293B)
                )
            )
        }
    ) { innerPadding ->
        if (scanResult == null) {
            // Error safety state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8FAFC))
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No result loaded.", color = Color(0xFF64748B))
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onBackToHome,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
                    ) {
                        Text("Return to Dashboard")
                    }
                }
            }
        } else {
            val levelLabel = scanResult.sugarLevel.replace("_", " ").uppercase()
            val ratingLabel = scanResult.healthRating.uppercase()

            // Determine modern minimalist alert-shaded palettes from HTML design matching categories
            val ratingsColorInfo = when(scanResult.healthRating.uppercase()) {
                "HEALTHY" -> Triple(Color(0xFFECFDF5), Color(0xFFD1FAE5), Color(0xFF047857)) // background, border, text
                "UNHEALTHY" -> Triple(Color(0xFFFEF2F2), Color(0xFFFEE2E2), Color(0xFFB91C1C))
                else -> Triple(Color(0xFFFFFBEB), Color(0xFFFEF3C7), Color(0xFFB45309)) // Moderate / Caution
            }

            val sugarLevelColorInfo = when(scanResult.sugarLevel.uppercase()) {
                "LOW" -> Triple(Color(0xFFECFDF5), Color(0xFFD1FAE5), Color(0xFF047857))
                "MEDIUM" -> Triple(Color(0xFFFFFBEB), Color(0xFFFEF3C7), Color(0xFFB45309))
                "HIGH" -> Triple(Color(0xFFFEF2F2), Color(0xFFFEE2E2), Color(0xFFB91C1C))
                "VERY_HIGH" -> Triple(Color(0xFFFEF2F2), Color(0xFFFEE2E2), Color(0xFF991B1B))
                else -> Triple(Color(0xFFFFFBEB), Color(0xFFFEF3C7), Color(0xFFB45309))
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8FAFC))
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // 1. Food Visual Card (Clean, modern banner mimicking Hero photo matching HTML)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                            )
                        )
                ) {
                    // Dark theme gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(modifier = Modifier.align(Alignment.BottomStart)) {
                            Text(
                                text = "DETECTED FOOD",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = scanResult.foodName,
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Top-Right Confidence scale badge
                    if (scanResult.confidenceScore != null) {
                        val pct = (scanResult.confidenceScore * 100).toInt()
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(14.dp)
                                .background(Color.White.copy(alpha = 0.9f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "CONFIDENCE ",
                                    color = Color(0xFF64748B),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$pct%",
                                    color = Color(0xFFF59E0B),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                // 2. Double Verdict / Level Grid Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Verdict Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(color = ratingsColorInfo.first, shape = RoundedCornerShape(24.dp))
                            .border(BorderStroke(1.dp, ratingsColorInfo.second), shape = RoundedCornerShape(24.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                text = "VERDICT",
                                color = ratingsColorInfo.third.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = ratingLabel,
                                color = ratingsColorInfo.third,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Sugar Level Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(color = sugarLevelColorInfo.first, shape = RoundedCornerShape(24.dp))
                            .border(BorderStroke(1.dp, sugarLevelColorInfo.second), shape = RoundedCornerShape(24.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                text = "SUGAR LEVEL",
                                color = sugarLevelColorInfo.third.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = levelLabel,
                                color = sugarLevelColorInfo.third,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 3. Main Detail Content Block (Clean border and solid white card with shadow-sm)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("result_card_main"),
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // Estimated Sugar row with fine division
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .drawBehind {
                                    drawLine(
                                        color = Color(0xFFF1F5F9),
                                        start = Offset(0f, size.height),
                                        end = Offset(size.width, size.height),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "Estimated Sugar",
                                    fontSize = 13.sp,
                                    color = Color(0xFF64748B)
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = if (scanResult.totalSugarGrams == null) "N/A" else "${scanResult.totalSugarGrams}g",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )
                                    Text(
                                        text = " / serving",
                                        fontSize = 13.sp,
                                        color = Color(0xFF94A3B8),
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "PORTION SIZE",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF94A3B8),
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = scanResult.portionSize,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                            }
                        }

                        // Hidden Sugar Aliases found (subtle badges mimicking Tailwind design)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "HIDDEN SUGAR NAMES DETECTED (${scanResult.hiddenSugarsFound.size})",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                letterSpacing = 1.5.sp
                            )

                            if (scanResult.hiddenSugarsFound.isEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Healthy",
                                        tint = HealthyColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "No hidden sugar chemical aliases found. Perfect!",
                                        fontSize = 13.sp,
                                        color = Color(0xFF475569)
                                    )
                                }
                            } else {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    scanResult.hiddenSugarsFound.forEach { alias ->
                                        val formatted = alias.trim().lowercase()
                                        val containsDef = SUGAR_DICTIONARY.containsKey(formatted)
                                        Box(
                                            modifier = Modifier
                                                .background(color = Color(0xFFF1F5F9), shape = RoundedCornerShape(16.dp))
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = alias,
                                                    color = Color(0xFF334155),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                if (containsDef) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Icon(
                                                        imageVector = Icons.Default.Info,
                                                        contentDescription = "Has Definition",
                                                        tint = Color(0xFF94A3B8),
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Dictionary alias guide
                        if (scanResult.hiddenSugarsFound.any { SUGAR_DICTIONARY.containsKey(it.trim().lowercase()) }) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF8FAFC), RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Sugar Alias Glossary Info",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF64748B),
                                    letterSpacing = 1.sp
                                )
                                scanResult.hiddenSugarsFound.forEach { alias ->
                                    val formatted = alias.trim().lowercase()
                                    val definition = SUGAR_DICTIONARY[formatted]
                                    if (definition != null) {
                                        Row(verticalAlignment = Alignment.Top) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 5.dp)
                                                    .size(4.dp)
                                                    .background(ratingsColorInfo.third, CircleShape)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "$alias: $definition",
                                                fontSize = 11.sp,
                                                color = Color(0xFF475569),
                                                lineHeight = 15.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Refined Added Sugars slider progress context
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val totalSugars = scanResult.totalSugarGrams ?: 0.0
                            val addedSugars = scanResult.addedSugarGrams ?: 0.0
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Daily Sugar Intake Context",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF64748B),
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Added Refined: ${addedSugars}g",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ratingsColorInfo.third
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .background(Color(0xFFE2E8F0), CircleShape)
                            ) {
                                val ratio = (totalSugars / 40.0).coerceIn(0.0, 1.0).toFloat()
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .fillMaxHeight()
                                        .background(color = ratingsColorInfo.third, shape = CircleShape)
                                )
                            }
                            Text(
                                text = "AHA Daily Limit: Active Women 25g max  •  Active Men 36g max",
                                fontSize = 10.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }

                        // Elegant Explanation Row container with dynamic left-accent band
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .background(color = Color(0xFFF8FAFC), shape = RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .fillMaxHeight()
                                    .background(ratingsColorInfo.third)
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "Explanation:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = scanResult.explanation,
                                    fontSize = 12.sp,
                                    color = Color(0xFF475569),
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 4. Return CTA Button
                Button(
                    onClick = onBackToHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("results_back_to_home_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
                ) {
                    Text("Return to Dashboard", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// =========================================================================================
// 8. SCAN HISTORY SCREEN
// =========================================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanHistoryScreen(
    viewModel: SugarViewModel,
    onBack: () -> Unit,
    onViewDetailResult: (Int) -> Unit
) {
    val history by viewModel.scanHistory.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sugar Logs Book", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("history_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (history.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.clearHistory() },
                            modifier = Modifier.testTag("history_clear_button")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Clear All History", tint = UnhealthyColor)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (history.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "Empty History",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Logs Book is empty",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Scanned food results will appear here automatically for you to revisit anytime.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 16.dp)
                ) {
                    items(history) { scan ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .clickable { onViewDetailResult(scan.id) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(getSugarLevelColor(scan.sugarLevel).copy(alpha = 0.12f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Circle,
                                        contentDescription = null,
                                        tint = getSugarLevelColor(scan.sugarLevel),
                                        modifier = Modifier.size(8.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = scan.foodName,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Portion: ${scan.portionSize}  •  Sugar: ${scan.sugarGrams ?: "N/A"}g",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                IconButton(
                                    onClick = { viewModel.deleteScan(scan.id) },
                                    modifier = Modifier.testTag("delete_scan_item_${scan.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete item",
                                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                        modifier = Modifier.size(20.dp)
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

// =========================================================================================
// 9. SETTINGS SCREEN
// =========================================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SugarViewModel,
    onBack: () -> Unit
) {
    val forceMock by viewModel.forceMock.collectAsState()
    val isKeyConfigured = remember { GeminiSugarAnalyzer.isApiKeyConfigured() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Keys", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Section 1: Security Warning
            Text(
                text = "Developer Keys Security Notice",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = UnhealthyColor.copy(alpha = 0.05f)),
                border = BorderStroke(0.5.dp, UnhealthyColor.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Security Warning",
                        color = UnhealthyColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "I have included your API keys in the generated APK file for this prototype. Please be aware that Android APKs can be easily decompiled, and these keys can be extracted by anyone who has access to the file. Do not share this APK file publicly or with unauthorized individuals to prevent potential misuse.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        lineHeight = 16.sp
                    )
                }
            }

            // Section 2: Gemini Integration Status & Configs
            Text(
                text = "Gemini AI Core Config",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Gemini API Key Keyring Status", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isKeyConfigured) HealthyColor.copy(alpha = 0.12f) else AccentColor.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isKeyConfigured) "CONNECTED" else "MOCK FALLBACK ACTIVE",
                                color = if (isKeyConfigured) HealthyColor else AccentColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isKeyConfigured) {
                            "Status: A secure key has been read via your AI Studio Secrets Panel! Calls will route directly to Google servers."
                        } else {
                            "Status: No custom API key exists. The application has loaded high-fidelity mock tables matching sugar rules."
                        },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider()

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Force Demo Mock Mode", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Overriding to use beautiful prompt mocks even if an API key is connected",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                        Switch(
                            checked = forceMock,
                            onCheckedChange = { viewModel.setForceMock(it) },
                            modifier = Modifier.testTag("force_mock_switch")
                        )
                    }
                }
            }

            // Section 3: Reset database
            Text(
                text = "Database Operations",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Button(
                onClick = { viewModel.clearHistory() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("clear_history_settings_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UnhealthyColor.copy(alpha = 0.1f),
                    contentColor = UnhealthyColor
                ),
                border = BorderStroke(1.dp, UnhealthyColor.copy(alpha = 0.2f))
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Purge logs", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Purge Sugar Logs", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "SugarScan AI v1.0.0",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// =========================================================================================
// THEME COLORS RETRIEVER HELPERS
// =========================================================================================
fun getSugarLevelColor(level: String): Color {
    return when (level.uppercase()) {
        "LOW" -> HealthyColor
        "MEDIUM" -> ModerateColor
        "HIGH" -> UnhealthyColor
        "VERY_HIGH" -> Color(0xFF991B1B) // Deep red/Crimson
        else -> ModerateColor
    }
}

fun getHealthRatingColor(rating: String): Color {
    return when (rating.uppercase()) {
        "HEALTHY" -> HealthyColor
        "MODERATE" -> ModerateColor
        "UNHEALTHY" -> UnhealthyColor
        else -> ModerateColor
    }
}

// Helper Object for custom gradients / lines
object Brushes {
    @Composable
    fun viewfinderScanner(): Brush {
        return Brush.linearGradient(
            colors = listOf(PrimaryColor, AccentColor)
        )
    }
}

package com.example.ui

import android.app.DatePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Attendance
import com.example.data.Occupation
import com.example.data.Route
import com.example.data.Worker
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.ReportRow
import com.example.viewmodel.WorkerWithDetails
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

enum class AppScreen {
    HOME,
    ADD_WORKER,
    ADD_ROUTE,
    ADD_OCCUPATION,
    TAKE_ATTENDANCE,
    CREATE_REPORT,
    BACKUP,
    RESET_APP
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShuttleApp(viewModel: MainViewModel) {
    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentScreen) {
                            AppScreen.HOME -> "Gedik Damızlık Servisi"
                            AppScreen.ADD_WORKER -> "İşçi Ekleme"
                            AppScreen.ADD_ROUTE -> "Güzergah Ekleme"
                            AppScreen.ADD_OCCUPATION -> "Meslek Ekleme"
                            AppScreen.TAKE_ATTENDANCE -> "Yoklama Al"
                            AppScreen.CREATE_REPORT -> "Rapor Oluştur"
                            AppScreen.BACKUP -> "Yedek Al"
                            AppScreen.RESET_APP -> "Uygulama Sıfırla"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (currentScreen != AppScreen.HOME) {
                        IconButton(onClick = { currentScreen = AppScreen.HOME }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Geri Dön"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentScreen) {
                AppScreen.HOME -> HomeScreen(
                    onNavigate = { currentScreen = it }
                )
                AppScreen.ADD_WORKER -> AddWorkerScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = AppScreen.HOME }
                )
                AppScreen.ADD_ROUTE -> AddRouteScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = AppScreen.HOME }
                )
                AppScreen.ADD_OCCUPATION -> AddOccupationScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = AppScreen.HOME }
                )
                AppScreen.TAKE_ATTENDANCE -> TakeAttendanceScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = AppScreen.HOME }
                )
                AppScreen.CREATE_REPORT -> CreateReportScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = AppScreen.HOME }
                )
                AppScreen.BACKUP -> BackupScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = AppScreen.HOME }
                )
                AppScreen.RESET_APP -> ResetAppScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = AppScreen.HOME }
                )
            }
        }
    }
}

// --- Home Screen ---
@Composable
fun HomeScreen(
    onNavigate: (AppScreen) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Custom drawn minibus illustration vector
            MinibusIllustration(
                modifier = Modifier
                    .size(240.dp, 140.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .testTag("minibus_illustration")
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Gedik Damızlık Servisi",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Text(
                text = "Mobil İşçi Servisi Yoklama Sistemi",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.outline
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            // Grid / list of 7 buttons as styled cards
            val menuItems = listOf(
                Triple("İşçi Ekleme", Icons.Default.PersonAdd, AppScreen.ADD_WORKER),
                Triple("Güzergah Ekleme", Icons.Default.DirectionsBus, AppScreen.ADD_ROUTE),
                Triple("Meslek Ekleme", Icons.Default.Work, AppScreen.ADD_OCCUPATION),
                Triple("Yoklama Al", Icons.Default.AssignmentTurnedIn, AppScreen.TAKE_ATTENDANCE),
                Triple("Rapor Oluştur", Icons.Default.Assessment, AppScreen.CREATE_REPORT),
                Triple("Yedek Al", Icons.Default.Backup, AppScreen.BACKUP),
                Triple("Uygulama Sıfırla", Icons.Default.DeleteForever, AppScreen.RESET_APP)
            )

            menuItems.forEach { (title, icon, screen) ->
                val isReset = screen == AppScreen.RESET_APP
                Card(
                    onClick = { onNavigate(screen) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .testTag("menu_btn_${title.lowercase().replace(" ", "_")}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isReset) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = if (isReset) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            modifier = Modifier.size(28.dp),
                            tint = if (isReset) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Stylish & eccentric footer
        FertYazilimFooter()
    }
}

// --- Custom Minibus Canvas Composable ---
@Composable
fun MinibusIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Background sky-blue decorative card
        drawRoundRect(
            color = Color(0xFFE3F2FD),
            size = Size(w, h),
            cornerRadius = CornerRadius(48f, 48f)
        )

        val busLeft = w * 0.15f
        val busTop = h * 0.22f
        val busWidth = w * 0.7f
        val busHeight = h * 0.45f

        // 1. Minibus main chassis body (Golden Yellow)
        drawRoundRect(
            color = Color(0xFFFFC107),
            topLeft = Offset(busLeft, busTop),
            size = Size(busWidth, busHeight),
            cornerRadius = CornerRadius(30f, 30f)
        )

        // 2. Minibus luxury white roof line
        drawRoundRect(
            color = Color(0xFFFFFFFF),
            topLeft = Offset(busLeft, busTop),
            size = Size(busWidth, busHeight * 0.28f),
            cornerRadius = CornerRadius(30f, 30f)
        )
        // Redraw a rectangle to mask the bottom roundings of white roof
        drawRect(
            color = Color(0xFFFFC107),
            topLeft = Offset(busLeft, busTop + busHeight * 0.18f),
            size = Size(busWidth, busHeight * 0.12f)
        )

        // 3. Side Windows (Glossy Dark Tinted)
        val winY = busTop + busHeight * 0.12f
        val winH = busHeight * 0.35f
        val winW = busWidth * 0.15f
        val winGap = busWidth * 0.04f

        for (i in 0 until 4) {
            val winX = busLeft + busWidth * 0.08f + i * (winW + winGap)
            if (winX + winW < busLeft + busWidth) {
                drawRoundRect(
                    color = Color(0xFF263238),
                    topLeft = Offset(winX, winY),
                    size = Size(winW, winH),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                // Add window highlight (reflection glass)
                drawRoundRect(
                    color = Color(0x60B0BEC5),
                    topLeft = Offset(winX + 4f, winY + 4f),
                    size = Size(winW * 0.5f, winH * 0.4f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }

        // 4. Shiny head lights (right-side direction focus)
        drawCircle(
            color = Color(0xFFFFF59D),
            radius = busHeight * 0.07f,
            center = Offset(busLeft + busWidth - 8f, busTop + busHeight * 0.65f)
        )
        // Back red light
        drawRoundRect(
            color = Color(0xFFE53935),
            topLeft = Offset(busLeft - 2f, busTop + busHeight * 0.62f),
            size = Size(10f, busHeight * 0.12f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // 5. Silver Bumper bars
        drawRoundRect(
            color = Color(0xFFB0BEC5),
            topLeft = Offset(busLeft + busWidth - 10f, busTop + busHeight * 0.82f),
            size = Size(18f, busHeight * 0.12f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = Color(0xFFB0BEC5),
            topLeft = Offset(busLeft - 8f, busTop + busHeight * 0.82f),
            size = Size(18f, busHeight * 0.12f),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // 6. Wheels (Deep rubber grey with shiny steel rim)
        val wheelRadius = busHeight * 0.18f
        val wheelY = busTop + busHeight
        
        // Front Wheel
        drawCircle(
            color = Color(0xFF1C1C1C),
            radius = wheelRadius,
            center = Offset(busLeft + busWidth * 0.22f, wheelY)
        )
        drawCircle(
            color = Color(0xFFCFD8DC),
            radius = wheelRadius * 0.45f,
            center = Offset(busLeft + busWidth * 0.22f, wheelY)
        )

        // Rear Wheel
        drawCircle(
            color = Color(0xFF1C1C1C),
            radius = wheelRadius,
            center = Offset(busLeft + busWidth * 0.78f, wheelY)
        )
        drawCircle(
            color = Color(0xFFCFD8DC),
            radius = wheelRadius * 0.45f,
            center = Offset(busLeft + busWidth * 0.78f, wheelY)
        )
    }
}

// --- Fert Yazılım Footer Composable ---
@Composable
fun FertYazilimFooter() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val gradient = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFF8F00), // Amber Gold
                Color(0xFFE91E63), // Pink Accent
                Color(0xFF9C27B0)  // Purple Royal
            )
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "✨",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "Fert Yazılım",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 5.sp,
                    brush = gradient
                )
            )
            Text(
                text = "✨",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        Text(
            text = "Elegance & Power in Software",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.outline,
                letterSpacing = 2.sp
            ),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

// --- Sub Screen: Add Worker ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWorkerScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedRouteId by remember { mutableStateOf<Int?>(null) }
    var selectedOccId by remember { mutableStateOf<Int?>(null) }

    var routeExpanded by remember { mutableStateOf(false) }
    var occExpanded by remember { mutableStateOf(false) }

    val routes by viewModel.routes.collectAsStateWithLifecycle()
    val occupations by viewModel.occupations.collectAsStateWithLifecycle()
    val workersWithDetails by viewModel.workersWithDetails.collectAsStateWithLifecycle()

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Form Area
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Yeni İşçi Bilgileri",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Adı Soyadı") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("worker_name_input"),
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Telefonu") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("worker_phone_input"),
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) }
                )

                // Route Dropdown
                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    val currentRouteName = routes.find { it.id == selectedRouteId }?.guzergahBilgisi ?: "Güzergah Seçiniz"
                    ExposedDropdownMenuBox(
                        expanded = routeExpanded,
                        onExpandedChange = { routeExpanded = !routeExpanded }
                    ) {
                        OutlinedTextField(
                            value = currentRouteName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Güzergah") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = routeExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor().testTag("worker_route_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = routeExpanded,
                            onDismissRequest = { routeExpanded = false }
                        ) {
                            if (routes.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Kayıtlı güzergah yok! Önce ekleyin.") },
                                    onClick = {}
                                )
                            } else {
                                routes.forEach { route ->
                                    DropdownMenuItem(
                                        text = { Text(route.guzergahBilgisi) },
                                        onClick = {
                                            selectedRouteId = route.id
                                            routeExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Occupation Dropdown
                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    val currentOccName = occupations.find { it.id == selectedOccId }?.meslekAdi ?: "Meslek Seçiniz"
                    ExposedDropdownMenuBox(
                        expanded = occExpanded,
                        onExpandedChange = { occExpanded = !occExpanded }
                    ) {
                        OutlinedTextField(
                            value = currentOccName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Meslek") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = occExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor().testTag("worker_occ_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = occExpanded,
                            onDismissRequest = { occExpanded = false }
                        ) {
                            if (occupations.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Kayıtlı meslek yok! Önce ekleyin.") },
                                    onClick = {}
                                )
                            } else {
                                occupations.forEach { occ ->
                                    DropdownMenuItem(
                                        text = { Text(occ.meslekAdi) },
                                        onClick = {
                                            selectedOccId = occ.id
                                            occExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (name.isBlank() || phone.isBlank()) {
                            Toast.makeText(context, "Lütfen adı soyadı ve telefon alanlarını doldurun!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.addWorker(name, phone, selectedRouteId, selectedOccId) {
                            Toast.makeText(context, "İşçi başarıyla kaydedildi!", Toast.LENGTH_SHORT).show()
                            name = ""
                            phone = ""
                            selectedRouteId = null
                            selectedOccId = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("worker_save_btn")
                ) {
                    Text("Kaydet")
                }
            }
        }

        Divider()
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Kayıtlı İşçiler (${workersWithDetails.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // List of registered workers
        if (workersWithDetails.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Henüz kayıtlı işçi yok.",
                    color = MaterialTheme.colorScheme.outline,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                items(workersWithDetails) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.worker.adiSoyadi,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "📞 ${item.worker.telefonu}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "🗺️ Güzergah: ${item.route?.guzergahBilgisi ?: "Belirtilmemiş"}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "💼 Meslek: ${item.occupation?.meslekAdi ?: "Belirtilmemiş"}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            IconButton(
                                onClick = {
                                    viewModel.deleteWorker(item.worker) {
                                        Toast.makeText(context, "İşçi silindi", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Sub Screen: Add Route ---
@Composable
fun AddRouteScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    var routeInfo by remember { mutableStateOf("") }
    var driverName by remember { mutableStateOf("") }
    var driverPhone by remember { mutableStateOf("") }
    var plate by remember { mutableStateOf("") }

    val routes by viewModel.routes.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Yeni Güzergah Bilgileri",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = routeInfo,
                    onValueChange = { routeInfo = it },
                    label = { Text("Güzergah Bilgisi (Örn: Gedik Mah.)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("route_info_input")
                )

                OutlinedTextField(
                    value = driverName,
                    onValueChange = { driverName = it },
                    label = { Text("Şoför Adı Soyadı") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("route_driver_input")
                )

                OutlinedTextField(
                    value = driverPhone,
                    onValueChange = { driverPhone = it },
                    label = { Text("Şoför Telefonu") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("route_phone_input")
                )

                OutlinedTextField(
                    value = plate,
                    onValueChange = { plate = it },
                    label = { Text("Araç Plakası") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("route_plate_input")
                )

                Button(
                    onClick = {
                        if (routeInfo.isBlank() || driverName.isBlank() || driverPhone.isBlank() || plate.isBlank()) {
                            Toast.makeText(context, "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.addRoute(routeInfo, driverName, driverPhone, plate) {
                            Toast.makeText(context, "Güzergah kaydedildi!", Toast.LENGTH_SHORT).show()
                            routeInfo = ""
                            driverName = ""
                            driverPhone = ""
                            plate = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("route_save_btn")
                ) {
                    Text("Kaydet")
                }
            }
        }

        Divider()
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Kayıtlı Güzergahlar (${routes.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (routes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Henüz kayıtlı güzergah yok.",
                    color = MaterialTheme.colorScheme.outline
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                items(routes) { route ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = route.guzergahBilgisi,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "👤 Şoför: ${route.soforAdiSoyadi} (📞 ${route.soforTelefonu})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "🚗 Plaka: ${route.aracPlakasi}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            IconButton(
                                onClick = {
                                    viewModel.deleteRoute(route) {
                                        Toast.makeText(context, "Güzergah silindi", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Sub Screen: Add Occupation ---
@Composable
fun AddOccupationScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    val occupations by viewModel.occupations.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Yeni Meslek Ekle",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Meslek Adı (Örn: Veteriner)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("occupation_name_input")
                )

                Button(
                    onClick = {
                        if (name.isBlank()) {
                            Toast.makeText(context, "Lütfen meslek adını doldurun!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.addOccupation(name) {
                            Toast.makeText(context, "Meslek kaydedildi!", Toast.LENGTH_SHORT).show()
                            name = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("occupation_save_btn")
                ) {
                    Text("Kaydet")
                }
            }
        }

        Divider()
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Kayıtlı Meslekler (${occupations.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (occupations.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Henüz kayıtlı meslek yok.",
                    color = MaterialTheme.colorScheme.outline
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                items(occupations) { occ ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = occ.meslekAdi,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    viewModel.deleteOccupation(occ) {
                                        Toast.makeText(context, "Meslek silindi", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Sub Screen: Take Attendance ---
@Composable
fun TakeAttendanceScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val selectedDate by viewModel.selectedAttendanceDate.collectAsStateWithLifecycle()
    val workersWithDetails by viewModel.workersWithDetails.collectAsStateWithLifecycle()
    val attendanceState = viewModel.attendanceEditState
    val context = LocalContext.current

    val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy - EEEE", Locale("tr", "TR"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Date Selector & Navigation Row
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {
                    viewModel.selectedAttendanceDate.value = selectedDate.minusDays(1)
                }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Önceki Gün", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }

                // Main date selection click triggers native date picker
                Row(
                    modifier = Modifier
                        .clickable {
                            val picker = DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    viewModel.selectedAttendanceDate.value = LocalDate.of(year, month + 1, dayOfMonth)
                                },
                                selectedDate.year,
                                selectedDate.monthValue - 1,
                                selectedDate.dayOfMonth
                            )
                            picker.show()
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = "Tarih Seç",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = selectedDate.format(dateFormatter),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center
                    )
                }

                IconButton(onClick = {
                    viewModel.selectedAttendanceDate.value = selectedDate.plusDays(1)
                }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Sonraki Gün", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }

        // Fast Action Buttons: Tümü Geldi & Tümü İzinli
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    viewModel.setAllWorkersPresent()
                    Toast.makeText(context, "Tüm işçiler 'Geldi' olarak ayarlandı.", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                modifier = Modifier.weight(1f).testTag("all_present_btn")
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tümü Geldi", style = androidx.compose.ui.text.TextStyle(fontSize = 13.sp))
            }

            Button(
                onClick = {
                    viewModel.setAllWorkersOnLeave()
                    Toast.makeText(context, "Tüm işçiler 'İzinli' olarak ayarlandı.", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                modifier = Modifier.weight(1f).testTag("all_leave_btn")
            ) {
                Icon(Icons.Default.EventBusy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tümü İzinli", style = androidx.compose.ui.text.TextStyle(fontSize = 13.sp))
            }
        }

        Divider()
        Spacer(modifier = Modifier.height(8.dp))

        // Worker Attendance List
        if (workersWithDetails.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Lütfen önce İşçi Ekleme bölümünden işçi ekleyin.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                items(workersWithDetails) { item ->
                    val workerId = item.worker.id
                    val attendance = attendanceState[workerId] ?: Attendance(isciId = workerId, tarih = selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Text(
                                text = item.worker.adiSoyadi,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "🗺️ ${item.route?.guzergahBilgisi ?: "Güzergah Yok"} | 💼 ${item.occupation?.meslekAdi ?: "Meslek Yok"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            // Horizontal scroll or wrap for 5 options checkboxes
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AttendanceCheckboxOption("Geldi", attendance.geldi) {
                                    viewModel.updateAttendanceOption(workerId, "geldi", it)
                                }
                                AttendanceCheckboxOption("İzinli", attendance.izinli) {
                                    viewModel.updateAttendanceOption(workerId, "izinli", it)
                                }
                                AttendanceCheckboxOption("K.Gitti", attendance.kendisiGitti) {
                                    viewModel.updateAttendanceOption(workerId, "kendisiGitti", it)
                                }
                                AttendanceCheckboxOption("K.Geldi", attendance.kendisiGeldi) {
                                    viewModel.updateAttendanceOption(workerId, "kendisiGeldi", it)
                                }
                                AttendanceCheckboxOption("K.GittiGeldi", attendance.kendisiGittiGeldi) {
                                    viewModel.updateAttendanceOption(workerId, "kendisiGittiGeldi", it)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                viewModel.saveCurrentAttendance {
                    Toast.makeText(context, "Yoklama kaydedildi!", Toast.LENGTH_SHORT).show()
                    onBack()
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("save_attendance_btn")
        ) {
            Icon(Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Yoklamayı Kaydet")
        }
    }
}

@Composable
fun AttendanceCheckboxOption(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.size(32.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// --- Sub Screen: Create Report ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReportScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val startDate by viewModel.reportStartDate.collectAsStateWithLifecycle()
    val endDate by viewModel.reportEndDate.collectAsStateWithLifecycle()
    val selectedRouteId by viewModel.reportSelectedRouteId.collectAsStateWithLifecycle()
    val selectedOptions by viewModel.reportSelectedOptions.collectAsStateWithLifecycle()
    val generatedReport by viewModel.generatedReport.collectAsStateWithLifecycle()

    val routes by viewModel.routes.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var routeExpanded by remember { mutableStateOf(false) }

    val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("tr", "TR"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Filter Form
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = "Rapor Parametreleri",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Date Picker Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Start Date Button
                    OutlinedButton(
                        onClick = {
                            val picker = DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    viewModel.reportStartDate.value = LocalDate.of(year, month + 1, dayOfMonth)
                                },
                                startDate.year,
                                startDate.monthValue - 1,
                                startDate.dayOfMonth
                            )
                            picker.show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("İlk Tarih", style = MaterialTheme.typography.labelSmall)
                            Text(startDate.format(dateFormatter), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    // End Date Button
                    OutlinedButton(
                        onClick = {
                            val picker = DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    viewModel.reportEndDate.value = LocalDate.of(year, month + 1, dayOfMonth)
                                },
                                endDate.year,
                                endDate.monthValue - 1,
                                endDate.dayOfMonth
                            )
                            picker.show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Son Tarih", style = MaterialTheme.typography.labelSmall)
                            Text(endDate.format(dateFormatter), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Route Select Dropdown
                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    val currentRouteName = routes.find { it.id == selectedRouteId }?.guzergahBilgisi ?: "Tüm Güzergahlar"
                    ExposedDropdownMenuBox(
                        expanded = routeExpanded,
                        onExpandedChange = { routeExpanded = !routeExpanded }
                    ) {
                        OutlinedTextField(
                            value = currentRouteName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Güzergah Seçimi") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = routeExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = routeExpanded,
                            onDismissRequest = { routeExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Tüm Güzergahlar") },
                                onClick = {
                                    viewModel.reportSelectedRouteId.value = null
                                    routeExpanded = false
                                }
                            )
                            routes.forEach { route ->
                                DropdownMenuItem(
                                    text = { Text(route.guzergahBilgisi) },
                                    onClick = {
                                        viewModel.reportSelectedRouteId.value = route.id
                                        routeExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Options multi-select checklist
                Text(
                    text = "Seçenek Filtreleri (Çoklu Seçilebilir)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    selectedOptions.keys.forEach { option ->
                        val isChecked = selectedOptions[option] ?: false
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { viewModel.toggleReportOption(option) }
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { viewModel.toggleReportOption(option) },
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = if (option == "Kendisi Gitti Geldi") "K.GittiGeldi" else if (option == "Kendisi Gitti") "K.Gitti" else if (option == "Kendisi Geldi") "K.Geldi" else option,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { viewModel.generateReport() },
                    modifier = Modifier.fillMaxWidth().testTag("generate_report_btn")
                ) {
                    Icon(Icons.Default.Assessment, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Rapor Oluştur")
                }
            }
        }

        Divider()
        Spacer(modifier = Modifier.height(8.dp))

        // Live Preview & Action Buttons (PDF & Print)
        if (generatedReport.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Lütfen parametreleri seçip Rapor Oluştur butonuna basınız.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        } else {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            val html = buildReportHtml(generatedReport, routes.find { it.id == selectedRouteId }?.guzergahBilgisi ?: "Tüm Güzergahlar", startDate, endDate)
                            printHtml(context, html, "Gedik_Damizlik_Servisi_Raporu")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.weight(1f).testTag("save_pdf_btn")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("PDF Olarak Kaydet")
                    }

                    Button(
                        onClick = {
                            val html = buildReportHtml(generatedReport, routes.find { it.id == selectedRouteId }?.guzergahBilgisi ?: "Tüm Güzergahlar", startDate, endDate)
                            printHtml(context, html, "Gedik_Damizlik_Servisi_Raporu")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                        modifier = Modifier.weight(1f).testTag("print_btn")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Yazdır")
                    }
                }

                // Elegant A4 Paper Style Preview
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        item {
                            Text(
                                text = "Gedik Damızlık Servisi".uppercase(),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                            )
                            Text(
                                text = "İşçi Servis Raporu".uppercase(),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            )
                        }

                        generatedReport.forEach { (date, rows) ->
                            item {
                                Spacer(modifier = Modifier.height(12.dp))
                                // UPPERCASE MONTH HEADER IF CHANGING MONTH
                                val monthStr = date.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("tr", "TR"))).uppercase(Locale("tr", "TR"))
                                Text(
                                    text = monthStr,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF1976D2)
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )

                                Text(
                                    text = date.format(DateTimeFormatter.ofPattern("d - EEEE", Locale("tr", "TR"))),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    ),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }

                            items(rows) { row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = row.workerName,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.DarkGray
                                        )
                                    )
                                    Text(
                                        text = row.statusText,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black
                                        )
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

// Helper to construct HTML print design
fun buildReportHtml(report: Map<LocalDate, List<ReportRow>>, routeName: String, startDate: LocalDate, endDate: LocalDate): String {
    val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("tr", "TR"))
    val sb = StringBuilder()

    sb.append("""
        <!DOCTYPE html>
        <html>
        <head>
        <meta charset="utf-8">
        <style>
          @page {
            size: A4 portrait;
            margin: 20mm;
          }
          body {
            font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
            color: #111;
            line-height: 1.4;
            margin: 0;
            padding: 0;
          }
          .header {
            text-align: center;
            margin-bottom: 25px;
            border-bottom: 2px solid #222;
            padding-bottom: 8px;
          }
          .header h1 {
            font-size: 22px;
            margin: 0;
            text-transform: uppercase;
            letter-spacing: 1.5px;
            color: #0d47a1;
          }
          .header h2 {
            font-size: 13px;
            margin: 6px 0 0 0;
            color: #555;
            letter-spacing: 1px;
          }
          .month-header {
            font-size: 16px;
            font-weight: bold;
            text-align: center;
            margin-top: 25px;
            margin-bottom: 12px;
            text-transform: uppercase;
            letter-spacing: 2px;
            color: #1565c0;
            border-bottom: 1px solid #1565c0;
            padding-bottom: 3px;
          }
          .day-section {
            margin-bottom: 20px;
            page-break-inside: avoid;
          }
          .day-title {
            font-size: 14px;
            font-weight: bold;
            border-bottom: 1px solid #bbb;
            padding-bottom: 3px;
            margin-bottom: 8px;
            color: #000;
          }
          .row {
            display: flex;
            justify-content: space-between;
            padding: 4px 0;
            font-size: 13px;
            border-bottom: 1px dashed #ddd;
          }
          .row:last-child {
            border-bottom: none;
          }
          .worker-name {
            font-weight: 600;
            color: #333;
          }
          .worker-status {
            font-weight: bold;
            color: #000;
          }
          .footer {
            position: fixed;
            bottom: 0;
            left: 0;
            right: 0;
            text-align: center;
            font-size: 9px;
            color: #777;
            border-top: 1px solid #eee;
            padding-top: 5px;
          }
        </style>
        </head>
        <body>
          <div class="header">
            <h1>Gedik Damızlık Servisi</h1>
            <h2>İŞÇİ YOKLAMA VE GÜZERGAH RAPORU</h2>
            <div style="font-size: 11px; color: #666; margin-top: 4px;">
              Tarih Aralığı: ${startDate.format(dateFormatter)} - ${endDate.format(dateFormatter)} | Güzergah: $routeName
            </div>
          </div>
    """.trimIndent())

    var currentMonthYear = ""

    report.forEach { (date, rows) ->
        val monthStr = date.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("tr", "TR"))).uppercase(Locale("tr", "TR"))
        if (monthStr != currentMonthYear) {
            currentMonthYear = monthStr
            sb.append("<div class=\"month-header\">$currentMonthYear</div>")
        }

        sb.append("<div class=\"day-section\">")
        sb.append("<div class=\"day-title\">${date.format(DateTimeFormatter.ofPattern("d - EEEE", Locale("tr", "TR")))}</div>")

        rows.forEach { row ->
            sb.append("""
                <div class="row">
                  <div class="worker-name">${row.workerName}</div>
                  <div class="worker-status">${row.statusText}</div>
                </div>
            """.trimIndent())
        }

        sb.append("</div>")
    }

    sb.append("""
          <div class="footer">
            Gedik Damızlık Servisi Yoklama Sistemi | Fert Yazılım tarafından asortik ve süslü dizayn edilmiştir.
          </div>
        </body>
        </html>
    """.trimIndent())

    return sb.toString()
}

// Print Utility
fun printHtml(context: Context, htmlContent: String, jobName: String) {
    val webView = WebView(context)
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
            val printAdapter = webView.createPrintDocumentAdapter(jobName)
            printManager.print(jobName, printAdapter, PrintAttributes.Builder().build())
        }
    }
    webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
}

// --- Sub Screen: Backup & Restore ---
@Composable
fun BackupScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    var backupCode by remember { mutableStateOf("") }
    var restoreCode by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Yedek Al (Dışa Aktar)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "Uygulamadaki tüm kayıtları (işçi, güzergah, meslek, yoklamalar) yedek kodu halinde kopyalayıp güvenli bir yerde saklayabilirsiniz.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Button(
                    onClick = {
                        viewModel.exportData { json ->
                            if (json != null) {
                                backupCode = json
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Gedik Servis Yedek", json)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Yedek kodu panoya kopyalandı!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Yedek oluşturulamadı!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("backup_generate_btn")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Yedek Kodu Al ve Kopyala")
                }

                if (backupCode.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = backupCode,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Oluşturulan Yedek Kodu") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    )
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Yedek Geri Yükle (İçe Aktar)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "Daha önce aldığınız yedek kodunu aşağıdaki alana yapıştırıp verilerinizi geri yükleyebilirsiniz. DİKKAT: Mevcut tüm verileriniz silinecek ve yedekteki veriler yazılacaktır!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = restoreCode,
                    onValueChange = { restoreCode = it },
                    label = { Text("Yedek Kodunu Buraya Yapıştırın") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .padding(bottom = 12.dp)
                        .testTag("backup_paste_input")
                )

                Button(
                    onClick = {
                        if (restoreCode.isBlank()) {
                            Toast.makeText(context, "Lütfen geçerli bir yedek kodu yapıştırın!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.importData(restoreCode) { success ->
                            if (success) {
                                Toast.makeText(context, "Yedek başarıyla geri yüklendi!", Toast.LENGTH_LONG).show()
                                restoreCode = ""
                                onBack()
                            } else {
                                Toast.makeText(context, "Yedek geri yüklenirken hata oluştu! Kodu kontrol edin.", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().testTag("backup_restore_btn")
                ) {
                    Icon(Icons.Default.CloudDownload, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Yedeği Geri Yükle")
                }
            }
        }
    }
}

// --- Sub Screen: Reset App ---
@Composable
fun ResetAppScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.error
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "UYGULAMAYI SIFIRLA",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Bu işlem uygulamadaki tüm verileri (İşçiler, Güzergahlar, Meslekler ve Yoklama Kayıtları) KALICI OLARAK silecektir. Bu işlem geri alınamaz!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        viewModel.resetApp {
                            Toast.makeText(context, "Uygulama başarıyla sıfırlandı!", Toast.LENGTH_SHORT).show()
                            onBack()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().testTag("confirm_reset_btn")
                ) {
                    Text("Tüm Verileri Kalıcı Olarak Sil")
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onBack,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onErrorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Vazgeç")
                }
            }
        }
    }
}

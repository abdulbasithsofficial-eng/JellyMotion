package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.database.ProjectEntity
import com.example.data.database.PresetEntity
import com.example.data.api.GeminiManager
import com.example.ui.theme.*
import com.example.ui.theme.LuminaTheme
import com.example.ui.viewmodel.EditorViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: EditorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appTheme by viewModel.appTheme.collectAsState()
            val onboardingCompleted by viewModel.onboardingCompleted.collectAsState()

            LuminaTheme(themeName = appTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!onboardingCompleted) {
                        OnboardingScreen(
                            onComplete = { viewModel.completeOnboarding() }
                        )
                    } else {
                        MainAppContent(viewModel)
                    }
                }
            }
        }
    }
}

// ======================= ONBOARDING SCREEN =======================
@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    var step by remember { mutableStateOf(1) }
    val purpleGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF1B032E), Color(0xFF0B0C10))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(purpleGradient)
            .safeDrawingPadding()
            .padding(24.dp)
    ) {
        // Skip Button
        TextButton(
            onClick = onComplete,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .testTag("onboarding_skip")
        ) {
            Text("SKIP", color = Color(0xFF00E5FF), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }

        // Illustration Center Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(500))
                },
                label = "onboarding_step_transitions"
            ) { activeStep ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .drawBehind {
                                drawCircle(
                                    color = Color(0xFF00E5FF).copy(alpha = 0.15f),
                                    radius = size.width / 1.5f
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (activeStep) {
                                1 -> Icons.Default.PhotoCamera
                                2 -> Icons.Default.VideoCameraBack
                                else -> Icons.Default.AutoAwesome
                            },
                            contentDescription = null,
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(80.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = when (activeStep) {
                            1 -> "Pro-Grade Photo Darkroom"
                            2 -> "Cinematic Timeline Editor"
                            else -> "Creative AI Studio Suite"
                        },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = when (activeStep) {
                            1 -> "Master curves, fine-tune HSL colors, apply custom 3DLUT filters, and slice aspect ratios seamlessly."
                            2 -> "Precision dual-handle video trimming, speed manipulation, audio blending tracks, and autoAI transcripts."
                            else -> "Enhance imagery with Gemini-api suggestions, remove backdrops in one tap, and generate creative prompts."
                        },
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = Color.LightGray,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Step Indicator dots
            Row {
                repeat(3) { index ->
                    val color = if (index + 1 == step) Color(0xFF00E5FF) else Color.DarkGray
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (index + 1 == step) 16.dp else 8.dp, 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(color)
                    )
                }
            }
        }

        // Action controls
        Button(
            onClick = {
                if (step < 3) step++ else onComplete()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00E5FF),
                contentColor = Color.Black
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .align(Alignment.BottomCenter)
                .testTag("onboarding_start_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = if (step == 3) "ENTER STUDIO" else "NEXT",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

// ======================= MAIN APP LAYER =======================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(viewModel: EditorViewModel) {
    val activeTab by viewModel.activeTab.collectAsState()
    val isExporting by viewModel.isExporting.collectAsState()
    val exportProgress by viewModel.exportProgress.collectAsState()
    val activeProject by viewModel.activeProject.collectAsState()

    Scaffold(
        topBar = {
            if (activeProject == null) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "LUMINA EDITOR",
                                fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.titleMedium,
                                letterSpacing = 2.sp
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.switchTab("Profile") }) {
                            Icon(Icons.Default.AccountCircle, contentDescription = "User Profile")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            }
        },
        bottomBar = {
            if (activeProject == null) {
                LuminaBottomBar(activeTab = activeTab, onTabSelected = { viewModel.switchTab(it) })
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (activeProject != null) {
                // If a project is selected, override workspace!
                WorkspaceLayer(viewModel = viewModel, project = activeProject!!)
            } else {
                // Default Tab Navigation Route Mapping
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        fadeIn(tween(250)) togetherWith fadeOut(tween(200))
                    },
                    label = "tab_transitions"
                ) { currentTab ->
                    when (currentTab) {
                        "Home" -> HomeTabContent(viewModel)
                        "Photo Editor" -> PhotoTabStubContent(viewModel)
                        "Video Editor" -> VideoTabStubContent(viewModel)
                        "AI Studio" -> AiStudioContent(viewModel)
                        "Templates" -> TemplatesContent(viewModel)
                        "Profile" -> ProfileContent(viewModel)
                    }
                }
            }

            // Global export overlay renderer
            if (isExporting) {
                ExportingOverlayDialog(
                    progress = exportProgress,
                    onCancel = { viewModel.cancelExport() }
                )
            }
        }
    }
}

// ======================= CUSTOM BOTTOM BAR =======================
@Composable
fun LuminaBottomBar(activeTab: String, onTabSelected: (String) -> Unit) {
    val tabs = listOf(
        TabItem("Home", Icons.Default.Home, "tab_home"),
        TabItem("Photo Editor", Icons.Default.PhotoCamera, "tab_photo"),
        TabItem("Video Editor", Icons.Default.VideoCameraBack, "tab_video"),
        TabItem("AI Studio", Icons.Default.AutoAwesome, "tab_aistudio"),
        TabItem("Templates", Icons.Default.Palette, "tab_templates"),
        TabItem("Profile", Icons.Default.Person, "tab_profile")
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        tonalElevation = 8.dp
    ) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = tab.name == activeTab
                    val iconColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                    
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onTabSelected(tab.name) }
                            .padding(4.dp)
                            .testTag(tab.tag)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.name,
                                tint = iconColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (tab.name == "Photo Editor") "Photo" else if (tab.name == "Video Editor") "Video" else tab.name,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = iconColor
                        )
                    }
                }
            }
        }
    }
}

data class TabItem(val name: String, val icon: ImageVector, val tag: String)

// ======================= 1. HOME TAB SCREEN =======================
@Composable
fun HomeTabContent(viewModel: EditorViewModel) {
    val projects by viewModel.allProjects.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        // Welcome Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        "Hi, Creator 👋 Ready to design?",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Tap below to instantly craft professional media or test smart AI utilities.",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Quick Launch Buttons
        item {
            Text(
                "QUICK WORKSPACE LAUNCH",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    title = "New Photo Edit",
                    subtitle = "Pro adjustments & filters",
                    icon = Icons.Default.AddAPhoto,
                    backgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    borderColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.createNewProject("PHOTO", "Nature Capture") }
                )
                QuickActionCard(
                    title = "New Video Edit",
                    subtitle = "Cut, sync timelines",
                    icon = Icons.Default.VideoCall,
                    backgroundColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                    borderColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.createNewProject("VIDEO", "Vlog Roll") }
                )
            }
        }

        // Featured Masterclasses Carousel
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "TRENDING CO-EDITS & PRESETS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                item {
                    TrendingPresetCard(
                        title = "Teal & Orange Premium",
                        category = "Cinemagic LUT",
                        metric = "1.2M edits",
                        imageUri = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=400&q=80",
                        onClick = {
                            viewModel.createNewProject("PHOTO", "Teal Sunset Grade")
                        }
                    )
                }
                item {
                    TrendingPresetCard(
                        title = "Vaporwave Synthwave",
                        category = "Cyber Segment",
                        metric = "850K edits",
                        imageUri = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=400&q=80",
                        onClick = {
                            viewModel.createNewProject("PHOTO", "Cyberpunk Neon Grid")
                        }
                    )
                }
                item {
                    TrendingPresetCard(
                        title = "Atmospheric Winter Mono",
                        category = "Black & White Noir",
                        metric = "420K edits",
                        imageUri = "https://images.unsplash.com/photo-1447752875215-b2761acb3c5d?auto=format&fit=crop&w=400&q=80",
                        onClick = {
                            viewModel.createNewProject("PHOTO", "Moody Forest Silhouette")
                        }
                    )
                }
            }
        }

        // Project Draft Workspace list
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "RECENT PROJECTS & DRAFTS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                if (projects.isNotEmpty()) {
                    Text(
                        "${projects.size} Drafts Loaded",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        }

        if (projects.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Your Studio Desk is Empty",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Any edits you make will automatically save to this space.",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(projects) { project ->
                DraftProjectItemCard(
                    project = project,
                    onClick = { viewModel.selectProject(project) },
                    onDelete = {
                        viewModel.deleteProjectById(project.id)
                        Toast.makeText(context, "Deleted Draft \"${project.name}\"", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    backgroundColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Column {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = borderColor,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, color = Color.LightGray.copy(alpha = 0.8f), fontSize = 11.sp)
        }
    }
}

@Composable
fun TrendingPresetCard(
    title: String,
    category: String,
    metric: String,
    imageUri: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .width(220.dp)
            .height(260.dp)
            .clickable { onClick() }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = imageUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Decorative tint cover
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(category, color = MaterialTheme.colorScheme.primary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.TrendingUp, null, tint = Color.LightGray, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(metric, color = Color.LightGray, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
fun DraftProjectItemCard(
    project: ProjectEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Thumbnail representing photo or video
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.DarkGray)
        ) {
            AsyncImage(
                model = project.mediaUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (project.type == "PHOTO") Icons.Default.PhotoCamera else Icons.Default.VideoCameraBack,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(project.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${if (project.type == "PHOTO") "Photo Raw" else "Video Timeline"} • Edited details",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                fontSize = 11.sp
            )
        }

        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete Draft",
                tint = Color.Red.copy(alpha = 0.61f)
            )
        }
    }
}

// ================= Stub fallbacks for Direct Navbar Selection =================
@Composable
fun PhotoTabStubContent(viewModel: EditorViewModel) {
    LaunchedEffect(Unit) {
        viewModel.createNewProject("PHOTO", "Quick Photo Snap")
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun VideoTabStubContent(viewModel: EditorViewModel) {
    LaunchedEffect(Unit) {
        viewModel.createNewProject("VIDEO", "Quick Video Tape")
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}


// ======================= 2 & 3. DYNAMIC EDITOR WORKSPACE LAYER =======================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceLayer(viewModel: EditorViewModel, project: ProjectEntity) {
    var toolMode by remember { mutableStateOf("Filters") } // "Filters", "Sliders", "Curves", "HSL", "Layers", "Masking" (Photo) | "Trim", "Speed", "Music", "Subtitles" (Video)
    val isPhoto = project.type == "PHOTO"
    var showExportSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Back Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .windowInsetsPadding(WindowInsets.statusBars),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.deselectProject() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(project.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(
                        "${if (isPhoto) "Photo Editor Studio" else "Cinematic Video Hub"} • Live Persistence",
                        fontSize = 10.sp,
                        color = Color.LightGray.copy(alpha = 0.6f)
                    )
                }
            }

            // Export Launch Button
            Button(
                onClick = { showExportSheet = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.Black),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.testTag("export_project_button")
            ) {
                Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("EXPORT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Main Visual Box Simulation incorporating actual canvas-tint modifiers!
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.1f)
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            VisualSimulatorView(viewModel = viewModel, project = project)
        }

        // Sub Tools Navigator Ribbon
        HorizontalToolsSelector(
            isPhoto = isPhoto,
            selectedTool = toolMode,
            onToolSelected = { toolMode = it }
        )

        // Adjustment workspace block
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.9f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                if (isPhoto) {
                    PhotoControlCenter(viewModel = viewModel, project = project, toolMode = toolMode)
                } else {
                    VideoControlCenter(viewModel = viewModel, project = project, toolMode = toolMode)
                }
            }
        }
    }

    // Export Options Overlay
    if (showExportSheet) {
        ExportSettingsDialog(
            onDismiss = { showExportSheet = false },
            onExportTriggered = { resolution, format, watermark ->
                showExportSheet = false
                viewModel.startProjectExport(resolution, format, watermark)
            }
        )
    }
}

// GPU-Accelerated Live Editing ColorMatrix overlay simulation
@Composable
fun VisualSimulatorView(viewModel: EditorViewModel, project: ProjectEntity) {
    val activeViolet = MaterialTheme.colorScheme.secondary
    val neonCyan = MaterialTheme.colorScheme.primary
    val isPhoto = project.type == "PHOTO"
    val scope = rememberCoroutineScope()

    // Simulating background removal and brush masking states
    var bgRemoved by remember { mutableStateOf(false) }
    var runningScan by remember { mutableStateOf(false) }
    var scanYPos by remember { mutableStateOf(0f) }
    
    // Draw brush markers for Healing removal
    var maskPoints = remember { mutableStateListOf<Offset>() }
    var showSparklesAnimation by remember { mutableStateOf(false) }

    // Simulate sweeps
    if (runningScan) {
        val infiniteTransition = rememberInfiniteTransition(label = "scan_lines")
        val animateScan by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "scan_position"
        )
        scanYPos = animateScan
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(if (bgRemoved) Color.DarkGray else Color.Black)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        maskPoints.add(change.position)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Core background pattern if background removed
        if (bgRemoved) {
            CheckerboardBackground()
        }

        // Core visual async item loaded
        Box(
            modifier = Modifier
                .fillMaxSize(0.9f)
                .clip(RoundedCornerShape(8.dp))
        ) {
            AsyncImage(
                model = project.mediaUri,
                contentDescription = "Editing Canvas Frame",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // Simulated rotation
                        rotationZ = project.rotation
                    },
                colorFilter = ColorFilter.colorMatrix(
                    remember(
                        project.exposure,
                        project.contrast,
                        project.saturation,
                        project.temperature,
                        project.brightness,
                        project.filterName
                    ) {
                        createSimulatedColorMatrix(project)
                    }
                )
            )

            // Blur simulator overlay
            if (project.blur > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = (project.blur / 150f).coerceIn(0f, 0.4f)))
                )
            }

            // Vignette overlay shadow
            if (project.vignette > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = (project.vignette / 100f).coerceIn(0f, 0.95f))),
                                    center = center,
                                    radius = size.width * 0.9f
                                )
                            )
                        }
                )
            }

            // Subtitles text overlays for video
            if (!isPhoto && project.subtitlesJson.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = project.subtitlesJson,
                        color = Color.Yellow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 153.toFloat().coerceAtLeast(13f).sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Draw Healing Draw-Mask overlays
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (offset in maskPoints) {
                    drawCircle(
                        color = Color.Red.copy(alpha = 0.45f),
                        radius = 18f,
                        center = offset
                    )
                }
            }

            // Scan line sweep visual
            if (runningScan) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val y = size.height * scanYPos
                    drawLine(
                        color = Color(0xFF00E5FF),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 6f
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF00E5FF).copy(alpha = 0.15f), Color.Transparent),
                            startY = y - 80f,
                            endY = y
                        ),
                        topLeft = Offset(0f, y - 80f),
                        size = androidx.compose.ui.geometry.Size(size.width, 80f)
                    )
                }
            }
        }

        // Overlay Interactive Scanners for AI background remover / clone tool trigger
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isPhoto) {
                // Background removal simulator button
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(activeViolet)
                        .clickable {
                            runningScan = true
                            maskPoints.clear()
                            scope.launch {
                                kotlinx.coroutines.delay(2000)
                                runningScan = false
                                bgRemoved = !bgRemoved
                            }
                        }
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = if (bgRemoved) Icons.Default.FlipToBack else Icons.Default.LayersClear,
                        contentDescription = "AI Background cutout",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Erase healing button if mask has points
                if (maskPoints.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Red)
                            .clickable {
                                showSparklesAnimation = true
                                scope.launch {
                                    kotlinx.coroutines.delay(800)
                                    showSparklesAnimation = false
                                    maskPoints.clear()
                                }
                            }
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CleaningServices,
                            contentDescription = "Erase Object highlights",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Sparkle overlay indicator
        if (showSparklesAnimation) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "🧹 Lumina AI Healing Object...",
                    color = Color.Green,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

// Checkerboard grid indicating alpha transparency
@Composable
fun CheckerboardBackground() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val squareSize = 25f
        val horizontalCount = (size.width / squareSize).toInt() + 1
        val verticalCount = (size.height / squareSize).toInt() + 1
        for (i in 0..horizontalCount) {
            for (j in 0..verticalCount) {
                if ((i + j) % 2 == 0) {
                    drawRect(
                        color = Color.LightGray.copy(alpha = 0.15f),
                        topLeft = Offset(i * squareSize, j * squareSize),
                        size = androidx.compose.ui.geometry.Size(squareSize, squareSize)
                    )
                }
            }
        }
    }
}

// Maps sliders & presets to a functional ColorMatrix for full preview reactivity
fun createSimulatedColorMatrix(project: ProjectEntity): ColorMatrix {
    // 1. Exposure (Brightness) mapping
    val expFactor = 1f + (project.exposure / 100f)
    var brightnessOffset = project.brightness * 2.55f

    // 2. Saturation mapping
    val sat = 1f + (project.saturation / 100f)
    val invSat = 1f - sat
    val R = 0.213f * invSat
    val G = 0.715f * invSat
    val B = 0.072f * invSat

    // 3. Contrast factor mapping
    val con = 1f + (project.contrast / 100f)
    val conOffset = (128f * (1f - con))

    // Let's blend some predefined filter tones
    var warmFactor = project.temperature / 100f

    val colorMatrixPreset = when (project.filterName) {
        "TealOrange" -> floatArrayOf(
            expFactor * con, 0f, 0f, 0f, conOffset + brightnessOffset + 15f,
            0f, expFactor * con, 0f, 0f, conOffset + brightnessOffset - 5f,
            0f, 0f, expFactor * con * sat, 0f, conOffset + brightnessOffset - 20f,
            0f, 0f, 0f, 1f, 0f
        )
        "MonoNoir" -> floatArrayOf(
            R + sat, G, B, 0f, conOffset + brightnessOffset - 15f,
            R, G + sat, B, 0f, conOffset + brightnessOffset - 15f,
            R, G, B + sat, 0f, conOffset + brightnessOffset - 15f,
            0f, 0f, 0f, 1f, 0f
        )
        "VividSunset" -> floatArrayOf(
            expFactor * con * sat, 0f, 0f, 0f, conOffset + brightnessOffset + 35f,
            0f, expFactor * con, 0f, 0f, conOffset + brightnessOffset + 10f,
            0f, 0f, expFactor * con, 0f, conOffset + brightnessOffset - 15f,
            0f, 0f, 0f, 1f, 0f
        )
        "CyberShift" -> floatArrayOf(
            expFactor * con, 0f, 0f, 0f, conOffset + brightnessOffset + 40f,
            0f, expFactor * con, 0f, 0f, conOffset + brightnessOffset - 20f,
            0f, 0f, expFactor * con, 0f, conOffset + brightnessOffset + 35f,
            0f, 0f, 0f, 1f, 0f
        )
        else -> floatArrayOf(
            expFactor * con * (R + sat + warmFactor * 0.1f), G, B, 0f, conOffset + brightnessOffset + (warmFactor * 15f),
            R, expFactor * con * (G + sat), B, 0f, conOffset + brightnessOffset,
            R, G, expFactor * con * (B + sat - warmFactor * 0.15f), 0f, conOffset + brightnessOffset - (warmFactor * 10f),
            0f, 0f, 0f, 1f, 0f
        )
    }

    return ColorMatrix(colorMatrixPreset)
}

// Horizontal tools navigation row
@Composable
fun HorizontalToolsSelector(
    isPhoto: Boolean,
    selectedTool: String,
    onToolSelected: (String) -> Unit
) {
    val options = if (isPhoto) {
        listOf("Filters", "Sliders", "Curves", "HSL", "Layers", "AI Guide")
    } else {
        listOf("Transitions", "Trim & Speed", "Smart Subtitles", "Sound Track", "AI Guide")
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
    ) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(options) { tool ->
                val active = tool == selectedTool
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { onToolSelected(tool) }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = tool,
                        color = if (active) Color.Black else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

// ======================= PHOTO CONTROLS HUB =======================
@Composable
fun PhotoControlCenter(viewModel: EditorViewModel, project: ProjectEntity, toolMode: String) {
    val presets by viewModel.allPresets.collectAsState()
    val layers by viewModel.photoLayers.collectAsState()
    val aiLoading by viewModel.aiLoading.collectAsState()
    val rawRecommendText by viewModel.aiRecommendationText.collectAsState()

    when (toolMode) {
        "Filters" -> {
            Text("Professional LUT Preset Filters", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(presets) { preset ->
                    val active = project.filterName == preset.filterName
                    Card(
                        modifier = Modifier
                            .width(100.dp)
                            .height(80.dp)
                            .clickable { viewModel.applyPresetToActive(preset) }
                            .border(
                                if (active) 2.dp else 0.dp,
                                if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = preset.name,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(4.dp)
                            )
                        }
                    }
                }
            }
        }

        "Sliders" -> {
            val slidersList = listOf(
                AdjustmentSliderItem("Exposure", "exposure", project.exposure, -100f, 100f, "slider_exposure"),
                AdjustmentSliderItem("Contrast", "contrast", project.contrast, -100f, 100f, "slider_contrast"),
                AdjustmentSliderItem("Saturation", "saturation", project.saturation, -100f, 100f, "slider_saturation"),
                AdjustmentSliderItem("Vignette Gradient", "vignette", project.vignette, 0f, 100f, "slider_vignette"),
                AdjustmentSliderItem("White Temp", "temperature", project.temperature, -100f, 100f, "slider_temperature"),
                AdjustmentSliderItem("Canvas Sharpness", "sharpness", project.sharpness, 0f, 100f, "slider_sharpness")
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(slidersList) { slider ->
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(slider.name, color = Color.White, fontSize = 12.sp)
                            Text("${slider.value.toInt()}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = slider.value,
                            onValueChange = { viewModel.updateActiveSlider(slider.key, it) },
                            valueRange = slider.minRange..slider.maxRange,
                            modifier = Modifier
                                .height(22.dp)
                                .testTag(slider.tag)
                        )
                    }
                }
            }
        }

        "Curves" -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left interactive graph canvas
                InteractiveCurvesGrid(viewModel = viewModel, modifier = Modifier.weight(1.1f))

                // Right interactive node buttons
                Column(
                    modifier = Modifier.weight(0.9f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("RGB TONE GRADIENT", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Deform the linear curve to introduce high contrast, matte, or shadows.", color = Color.LightGray, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.updateCurveNode(1, 0.4f, 0.65f) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), contentColor = Color.White)
                    ) {
                        Text("Add Matte Shadow", fontSize = 10.sp)
                    }
                    Button(
                        onClick = { viewModel.updateCurveNode(1, 0.5f, 0.5f) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray, contentColor = Color.White)
                    ) {
                        Text("Reset Curve", fontSize = 10.sp)
                    }
                }
            }
        }

        "HSL" -> {
            val selectedColor by viewModel.selectedHslColor.collectAsState()
            val colors = listOf("All", "Red", "Orange", "Yellow", "Green", "Cyan", "Blue")
            
            Column {
                Text("Target Single HSL Swatch", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(colors) { color ->
                        val active = color == selectedColor
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) MaterialTheme.colorScheme.primary else Color.DarkGray)
                                .clickable { viewModel.selectHslColor(color) }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(color, color = if (active) Color.Black else Color.White, fontSize = 11.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Selected Swatch: Hue Shift ($selectedColor)", color = Color.White, fontSize = 11.sp)
                Slider(value = 20f, onValueChange = {}, valueRange = -100f..100f, modifier = Modifier.height(24.dp))
                Text("Selected Swatch: Saturation ($selectedColor)", color = Color.White, fontSize = 11.sp)
                Slider(value = -12f, onValueChange = {}, valueRange = -100f..100f, modifier = Modifier.height(24.dp))
            }
        }

        "Layers" -> {
            var inputLayerText by remember { mutableStateOf("") }
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = inputLayerText,
                        onValueChange = { inputLayerText = it },
                        placeholder = { Text("Watermark text overlay...") },
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = {
                        if (inputLayerText.isNotBlank()) {
                            viewModel.addTextLayer(inputLayerText)
                            inputLayerText = ""
                        }
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Text overlay", tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(modifier = Modifier.height(110.dp)) {
                    items(layers) { layer ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("• $layer", color = Color.White, fontSize = 12.sp)
                            Text(
                                "Delete",
                                color = Color.Red,
                                fontSize = 11.sp,
                                modifier = Modifier.clickable { viewModel.removeLayer(layer) }
                            )
                        }
                    }
                }
            }
        }

        "AI Guide" -> {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Gemini AI Auto-Enhance Guidelines", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Get pro colorist advice on lighting and HSL balances tailored for this shot.", color = Color.LightGray, fontSize = 10.sp)
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { viewModel.runAiAnalyzeAndEnhounce(project.name) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !aiLoading
                ) {
                    if (aiLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                    } else {
                        Text("✨ Analyze with Gemini AI")
                    }
                }

                if (rawRecommendText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.35f))
                            .padding(12.dp)
                    ) {
                        Text(rawRecommendText, color = Color.White, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                }
            }
        }
    }
}

data class AdjustmentSliderItem(
    val name: String,
    val key: String,
    val value: Float,
    val minRange: Float,
    val maxRange: Float,
    val tag: String
)

@Composable
fun InteractiveCurvesGrid(viewModel: EditorViewModel, modifier: Modifier = Modifier) {
    val points by viewModel.curvesPoints.collectAsState()

    Box(
        modifier = modifier
            .height(160.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black)
            .border(1.dp, Color.DarkGray, RoundedCornerShape(8.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // 1. Draw grid guidelines
            drawLine(color = Color.DarkGray, start = Offset(width * 0.25f, 0f), end = Offset(width * 0.25f, height), strokeWidth = 1f)
            drawLine(color = Color.DarkGray, start = Offset(width * 0.5f, 0f), end = Offset(width * 0.5f, height), strokeWidth = 1f)
            drawLine(color = Color.DarkGray, start = Offset(width * 0.75f, 0f), end = Offset(width * 0.75f, height), strokeWidth = 1f)
            drawLine(color = Color.DarkGray, start = Offset(0f, height * 0.25f), end = Offset(width, height * 0.25f), strokeWidth = 1f)
            drawLine(color = Color.DarkGray, start = Offset(0f, height * 0.5f), end = Offset(width, height * 0.5f), strokeWidth = 1f)
            drawLine(color = Color.DarkGray, start = Offset(0f, height * 0.75f), end = Offset(width, height * 0.75f), strokeWidth = 1f)

            // 2. Plot bezier curve through nodes
            val bezierPath = Path().apply {
                val startX = points[0].first * width
                val startY = (1f - points[0].second) * height
                moveTo(startX, startY)
                val ctrlX = points[1].first * width
                val ctrlY = (1f - points[1].second) * height
                val endX = points[2].first * width
                val endY = (1f - points[2].second) * height
                quadraticTo(ctrlX, ctrlY, endX, endY)
            }
            drawPath(path = bezierPath, color = Color(0xFF00E5FF), style = Stroke(width = 4f))

            // 3. Draw circle handles
            for (p in points) {
                drawCircle(
                    color = Color.White,
                    radius = 8f,
                    center = Offset(p.first * width, (1f - p.second) * height)
                )
            }
        }
    }
}

// ======================= VIDEO CONTROLS HUB =======================
@Composable
fun VideoControlCenter(viewModel: EditorViewModel, project: ProjectEntity, toolMode: String) {
    val aiLoading by viewModel.aiLoading.collectAsState()
    val captionsText by viewModel.aiCaptionText.collectAsState()

    when (toolMode) {
        "Transitions" -> {
            val transitions = listOf("Fade to Black", "Cross Dissolve", "Glitch Flicker", "Whip Pan Blur", "Studio Zoom In")
            Column {
                Text("Video Segment Transitions", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(transitions) { transition ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .clickable {
                                    Toast.makeText(viewModel.getApplication(), "Applied transition: \"$transition\"", Toast.LENGTH_SHORT).show()
                                }
                                .padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.LinearScale, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(transition, color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        "Trim & Speed" -> {
            var trimStart by remember { mutableStateOf(project.trimStartMs.toFloat()) }
            var trimEnd by remember { mutableStateOf(project.trimEndMs.toFloat()) }
            var speed by remember { mutableStateOf(project.speed) }

            Column {
                Text("Timeline Trimming Duration (Sec)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("In: ${(trimStart/1000f)}s", color = Color.White, fontSize = 11.sp)
                    Text("Out: ${(trimEnd/1000f)}s", color = Color.White, fontSize = 11.sp)
                }
                RangeSlider(
                    value = trimStart..trimEnd,
                    onValueChange = { range ->
                        trimStart = range.start
                        trimEnd = range.endInclusive
                        viewModel.updateVideoTrim(range.start.toLong(), range.endInclusive.toLong())
                    },
                    valueRange = 0f..15000f,
                    modifier = Modifier.height(28.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text("Playback Speed Control", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(6.dp))
                val speedOptions = listOf(0.25f, 0.5f, 1.0f, 2.0f, 4.0f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    speedOptions.forEach { opt ->
                        val active = opt == speed
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) MaterialTheme.colorScheme.primary else Color.DarkGray)
                                .clickable {
                                    speed = opt
                                    viewModel.updateVideoSpeed(opt)
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("${opt}x", color = if (active) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        "Smart Subtitles" -> {
            Column {
                Text("AI Automated Transcript Subtitles", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Scrapes video background frequency levels and places timeline transcription overlays.", color = Color.LightGray, fontSize = 9.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        val subtitles = listOf(
                            "Welcome to my mountain visual capture...",
                            "Filmed with high dynamic range levels ⛰️📺",
                            "Ending sequence, graded by Lumina Editor."
                        )
                        viewModel.updateActiveSlider("exposure", 10f) // tiny trigger
                        val current = viewModel.activeProject.value
                        if (current != null) {
                            viewModel.switchTab("Home") // refresh triggers
                            viewModel.selectProject(current.copy(subtitlesJson = subtitles.random()))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.TextFields, null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Auto Gen AI Subtitles")
                }
            }
        }

        "Sound Track" -> {
            val audioTracksList = listOf("Retro Lofi HipHop", "Energetic Synthwave Up", "Ambient Wilderness Strings", "Cinematic Orchestral Trailer")
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Acoustic Audio Tracks", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    IconButton(onClick = { viewModel.toggleMuteVideo() }) {
                        Icon(
                            imageVector = if (project.isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                            contentDescription = "Speaker Toggle",
                            tint = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.height(110.dp)) {
                    items(audioTracksList) { track ->
                        val active = project.audioTrack == track
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                .clickable { viewModel.updateAudioTrack(track) }
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(track, color = Color.White, fontSize = 12.sp)
                            if (active) {
                                Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        "AI Guide" -> {
            Column {
                Text("Generate AI Captions with Gemini", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Instantly drafts viral TikTok hook lines and cinematic descriptions.", color = Color.LightGray, fontSize = 9.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.runAiCaptionGenerate(project.name) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !aiLoading
                ) {
                    if (aiLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                    } else {
                        Text("✨ Auto-Compose Social Captions")
                    }
                }

                if (captionsText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .verticalScroll(rememberScrollState())
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.35f))
                            .padding(12.dp)
                    ) {
                        Text(captionsText, color = Color.White, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                }
            }
        }
    }
}

// ======================= 4. AI STUDIO SCREEN =======================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiStudioContent(viewModel: EditorViewModel) {
    var promptInput by remember { mutableStateOf("Moody coastal sunset with redwood silhouette, macro lofi photography") }
    var selectedRatio by remember { mutableStateOf("9:16 (Story)") }
    var runningGeneration by remember { mutableStateOf(false) }
    var resultingAnimationPercent by remember { mutableStateOf(0f) }
    var generatedImageUri by remember { mutableStateOf("") }
    val isKeyPresent = remember { GeminiManager().isKeyAvailable() }
    val scope = rememberCoroutineScope()

    val ratios = listOf("1:1 (Feed)", "16:9 (Cast)", "9:16 (Story)", "4:3 (Frame)")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Generative AI Studio",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "Enter key instructions to summon cinematic compositions.",
                        color = Color.LightGray,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    TextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(86.dp),
                        colors = TextFieldDefaults.colors(focusedContainerColor = Color.Black, unfocusedContainerColor = Color.Black),
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Focal Aspect Ratio", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.White)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ratios) { r ->
                            val active = r == selectedRatio
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) MaterialTheme.colorScheme.primary else Color.DarkGray)
                                    .clickable { selectedRatio = r }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(r, color = if (active) Color.Black else Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            runningGeneration = true
                            resultingAnimationPercent = 0f
                            generatedImageUri = ""
                            scope.launch {
                                for (step in 1..25) {
                                    kotlinx.coroutines.delay(100)
                                    resultingAnimationPercent = (step.toFloat() / 25)
                                }
                                generatedImageUri = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=400&q=80"
                                runningGeneration = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !runningGeneration && promptInput.isNotBlank()
                    ) {
                        Text("✨ Generate Composition")
                    }
                }
            }
        }

        // Running loader or generated asset block
        if (runningGeneration || generatedImageUri.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (runningGeneration) {
                            CircularProgressIndicator(modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Assembling pixels: ${(resultingAnimationPercent * 100).toInt()}%", color = Color.White, fontSize = 12.sp)
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            ) {
                                AsyncImage(
                                    model = generatedImageUri,
                                    contentDescription = "AI render output",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Render Seed: #94821", color = Color.LightGray, fontSize = 10.sp)
                                Text(
                                    "Save to Canvas",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.clickable {
                                        viewModel.createNewProject("PHOTO", "AI Generated Sunset")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Additional AI Tools
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text("ADVANCED AUTOMATED PIPELINES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, letterSpacing = 1.sp)
        }

        item {
            AiInteractiveWidget(
                title = "AI Face Retoch & Glow",
                description = "Scan portraits, cleanse skins, and enlarge key lightings in real-time.",
                icon = Icons.Default.Face,
                onClick = {
                    viewModel.createNewProject("PHOTO", "Face Glow Portrait")
                }
            )
        }
        item {
            AiInteractiveWidget(
                title = "AI Anime Conversions",
                description = "Transform local landscape frames into gorgeous Studio Ghibli watercolors.",
                icon = Icons.Default.FilterVintage,
                onClick = {
                    viewModel.createNewProject("PHOTO", "Anime Watercolors Grade")
                }
            )
        }
        item {
            AiInteractiveWidget(
                title = "AI Smart Upscaler 4K",
                description = "Multiply resolution vectors by x4 without losing visual fidelity.",
                icon = Icons.Default.LineStyle,
                onClick = {
                    viewModel.createNewProject("PHOTO", "High Fidelity SuperRes")
                }
            )
        }
    }
}

@Composable
fun AiInteractiveWidget(title: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(description, color = Color.LightGray, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}

// ======================= 5. TEMPLATES SCREEN =======================
@Composable
fun TemplatesContent(viewModel: EditorViewModel) {
    var chosenTab by remember { mutableStateOf("All") }
    val categories = listOf("All", "TikTok", "Instagram Reels", "YouTube Shorts")

    val templates = listOf(
        SocialTemplateItem("Teal Cinematic Cinematic Sunset", "TikTok", "15s", "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=400&q=80"),
        SocialTemplateItem("Retro Lo-Fi Film Overlay", "Instagram Reels", "12s", "https://images.unsplash.com/photo-1447752875215-b2761acb3c5d?auto=format&fit=crop&w=400&q=80"),
        SocialTemplateItem("High Speed Glitch Transit", "YouTube Shorts", "8s", "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=400&q=80"),
        SocialTemplateItem("Moody Cyber Neon Walk", "TikTok", "20s", "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=400&q=80")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        item {
            Text("Social Creator Templates", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Tap to instantiate editable media populated with top transitions and music guides.", color = Color.LightGray, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(14.dp))
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    val active = cat == chosenTab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) MaterialTheme.colorScheme.primary else Color.DarkGray)
                            .clickable { chosenTab = cat }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(cat, color = if (active) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        val filtered = if (chosenTab == "All") templates else templates.filter { it.category == chosenTab }

        items(filtered) { template ->
            TemplateTile(template = template, onClick = {
                viewModel.createNewProject("VIDEO", template.title)
            })
        }
    }
}

data class SocialTemplateItem(val title: String, val category: String, val duration: String, val thumbnail: String)

@Composable
fun TemplateTile(template: SocialTemplateItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .padding(vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = template.thumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Overlay tint
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(template.category, color = MaterialTheme.colorScheme.primary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(template.duration, color = Color.Yellow, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(template.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

// ======================= 6. PROFILE & SETTINGS TAB =======================
@Composable
fun ProfileContent(viewModel: EditorViewModel) {
    val loggedIn by viewModel.userLoggedIn.collectAsState()
    val email by viewModel.userEmail.collectAsState()
    val themeActive by viewModel.appTheme.collectAsState()

    var showTncDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // User Auth Dashboard Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (loggedIn) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = email.take(2).uppercase(),
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(email, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("LUMINA PRO MEMBER • $9.99/mo", color = Color(0xFFFFD700), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.simulateLogout() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray, contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Simulate Account Logout", fontSize = 12.sp)
                        }
                    } else {
                        var emailInput by remember { mutableStateOf("") }
                        Text("Connect Lumina Cloud Sync", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Saves drafts, transitions lists, and custom presets to encrypted cloud backup.", color = Color.LightGray, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        TextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            placeholder = { Text("Enter account email...") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (emailInput.isNotBlank() && emailInput.contains("@")) {
                                    viewModel.simulateLogin(emailInput)
                                } else {
                                    viewModel.simulateLogin("abdulbasithsofficial@gmail.com")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Secure Sign-In with Google / Email")
                        }
                    }
                }
            }
        }

        // Color theme selector section
        item {
            Text("LUMINA APP LAB COLOR THEME", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }

        item {
            val themes = listOf("Dark Cinematic", "Slate Gray", "Vaporwave", "Light Clean")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                themes.forEach { t ->
                    val active = t == themeActive
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (active) Color.Transparent else Color.DarkGray, RoundedCornerShape(8.dp))
                            .clickable { viewModel.updateTheme(t) }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = t.replace(" ", "\n"),
                            color = if (active) Color.Black else Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Monetization Pricing plans
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFFFD700), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("LUMINA STUDIO PRO PASS", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFFFD700).copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("BEST VALUE", color = Color(0xFFFFD700), fontSize = 8.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Unlock 4K Export Resolutions, remove watermark stamps, and access unlimited premium filter presets.", color = Color.White, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            viewModel.simulateLogin("guest_pro@lumina.api")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700), contentColor = Color.Black),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Upgrade for $4.99/mo Free Trial Included", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Compliance Policy documents triggers
        item {
            Text("COMPLIANCE & LEGAL AGREEMENTS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showTncDialog = true }
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Terms & Conditions Agreement", color = Color.White, fontSize = 13.sp)
                Icon(Icons.Default.KeyboardArrowRight, null, tint = Color.LightGray)
            }
            HorizontalDivider(color = Color.DarkGray)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showPrivacyDialog = true }
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("GDPR compliant Privacy Policy", color = Color.White, fontSize = 13.sp)
                Icon(Icons.Default.KeyboardArrowRight, null, tint = Color.LightGray)
            }
        }
    }

    if (showTncDialog) {
        DocumentPopup(
            title = "Terms & Conditions",
            body = """
                Welcome to Lumina Editor. This Agreement governs your usage of the Lumina Creative suite.
                1. Grant of License: We grant you a revocable personal license to design and render custom photos/videos. 
                2. User Media: Lumina respects scoped local storage. You maintain 100% intellectual property rights over any clips and generated artwork. We do not transmit media without authorization.
                3. Pro Features: Subscriptions are processed safely via official Android billing components. Cancellation operates under standard active terms.
            """.trimIndent(),
            onDismiss = { showTncDialog = false }
        )
    }

    if (showPrivacyDialog) {
        DocumentPopup(
            title = "Privacy Policy (GDPR)",
            body = """
                Lumina Editor complies with dynamic GDPR and COPPA privacy mandates:
                1. Personal Information: We do not process facial matrices or biometrics in external servers. Any AI face retouches compute directly on local GPU vectors.
                2. Scoped Storage: We utilize Android scoped sandboxes. We do not access background folders or broad external files.
                3. Gemini-API keys: Keys are securely stored and loaded directly from protected local structures, shielding you from leaked exposures.
            """.trimIndent(),
            onDismiss = { showPrivacyDialog = false }
        )
    }
}

@Composable
fun DocumentPopup(title: String, body: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = StudioCharcoal),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(title, fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(body, color = Color.White, fontSize = 11.sp, lineHeight = 16.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Decline")
                }
            }
        }
    }
}

// ======================= EXPORT SHEETS & DIALOGS =======================
@Composable
fun ExportSettingsDialog(
    onDismiss: () -> Unit,
    onExportTriggered: (resolution: String, format: String, watermark: Boolean) -> Unit
) {
    var resSelected by remember { mutableStateOf("Full HD (1080p)") }
    var formatSelected by remember { mutableStateOf("MP4") }
    var includeWatermark by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = StudioCharcoal),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "Select Export Parameters",
                    fontWeight = FontWeight.Bold,
                    color = NeonCyan,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Resolution
                Text("Export Resolution", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                listOf("HD (720p)", "Full HD (1080p)", "Ultra HD (4K)").forEach { r ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { resSelected = r }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = resSelected == r, onClick = { resSelected = r })
                        Text(r, color = Color.White, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Format
                Text("Output Format", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("MP4", "MOV", "PNG", "JPEG").forEach { f ->
                        val active = f == formatSelected
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) NeonCyan else Color.DarkGray)
                                .clickable { formatSelected = f }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(f, color = if (active) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Watermark check
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = includeWatermark, onCheckedChange = { includeWatermark = it })
                    Column {
                        Text("Add Lumina Logo Stamp", color = Color.White, fontSize = 12.sp)
                        Text("Includes subtle branding in the lower right.", color = Color.LightGray, fontSize = 10.sp)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("CANCEL", color = Color.LightGray)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        onExportTriggered(resSelected, formatSelected, includeWatermark)
                    }) {
                        Text("START RENDER")
                    }
                }
            }
        }
    }
}

@Composable
fun ExportingOverlayDialog(progress: Float, onCancel: () -> Unit) {
    Dialog(onDismissRequest = { /* force wait */ }) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = StudioCharcoal),
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(
                    progress = progress,
                    modifier = Modifier.size(64.dp),
                    color = NeonCyan,
                    strokeWidth = 6.dp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Lumina Rendering Engine...",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                val percentageStr = "${(progress * 100).toInt()}%"
                Text(
                    text = "Compiling Frame buffers ($percentageStr)",
                    color = NeonCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = progress,
                    color = NeonCyan,
                    trackColor = Color.DarkGray,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = onCancel) {
                    Text("FORCE CANCEL", color = Color.Red, fontSize = 11.sp)
                }
            }
        }
    }
}

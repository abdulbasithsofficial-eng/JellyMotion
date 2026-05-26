package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiManager
import com.example.data.database.EditorDatabase
import com.example.data.database.ProjectEntity
import com.example.data.database.PresetEntity
import com.example.data.repository.EditorRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class EditorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EditorRepository
    private val geminiManager = GeminiManager()

    // Database states
    val allProjects: StateFlow<List<ProjectEntity>>
    val allPresets: StateFlow<List<PresetEntity>>

    // UI state flows
    private val _activeTab = MutableStateFlow("Home")
    val activeTab: StateFlow<String> = _activeTab.asStateFlow()

    private val _onboardingCompleted = MutableStateFlow(false)
    val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

    private val _activeProject = MutableStateFlow<ProjectEntity?>(null)
    val activeProject: StateFlow<ProjectEntity?> = _activeProject.asStateFlow()

    // For keeping track of HSL Color selections
    private val _selectedHslColor = MutableStateFlow("All") // "All", "Red", "Orange", "Yellow", "Green", "Cyan", "Blue", "Magenta"
    val selectedHslColor: StateFlow<String> = _selectedHslColor.asStateFlow()

    // For keeping track of Curves Nodes
    private val _curvesPoints = MutableStateFlow(listOf(0f to 0f, 0.5f to 0.5f, 1f to 1f))
    val curvesPoints: StateFlow<List<Pair<Float, Float>>> = _curvesPoints.asStateFlow()

    // Active AI Studio state
    private val _aiRecommendationText = MutableStateFlow("")
    val aiRecommendationText: StateFlow<String> = _aiRecommendationText.asStateFlow()

    private val _aiCaptionText = MutableStateFlow("")
    val aiCaptionText: StateFlow<String> = _aiCaptionText.asStateFlow()

    private val _aiAnimeRecipeText = MutableStateFlow("")
    val aiAnimeRecipeText: StateFlow<String> = _aiAnimeRecipeText.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    // Export engine states
    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _exportProgress = MutableStateFlow(0f)
    val exportProgress: StateFlow<Float> = _exportProgress.asStateFlow()

    private val _exportFormat = MutableStateFlow("MP4") // "MP4", "MOV", "PNG", "JPEG"
    val exportFormat: StateFlow<String> = _exportFormat.asStateFlow()

    private val _exportResolution = MutableStateFlow("Full HD (1080p)") // "HD (720p)", "Full HD (1080p)", "Ultra HD (4K)"
    val exportResolution: StateFlow<String> = _exportResolution.asStateFlow()

    private val _includeWatermark = MutableStateFlow(false)
    val includeWatermark: StateFlow<Boolean> = _includeWatermark.asStateFlow()

    // User Profile Authentication Simulation
    private val _userLoggedIn = MutableStateFlow(false)
    val userLoggedIn: StateFlow<Boolean> = _userLoggedIn.asStateFlow()

    private val _userEmail = MutableStateFlow("")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _appTheme = MutableStateFlow("Dark Cinematic") // "Dark Cinematic", "Slate Gray", "Vaporwave", "Light Clean"
    val appTheme: StateFlow<String> = _appTheme.asStateFlow()

    // Active project layers
    private val _photoLayers = MutableStateFlow(listOf("Base Image", "Teal Filter Overlay"))
    val photoLayers: StateFlow<List<String>> = _photoLayers.asStateFlow()

    init {
        val database = EditorDatabase.getDatabase(application)
        repository = EditorRepository(database.editorDao())

        allProjects = repository.allProjects.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allPresets = repository.allPresets.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        viewModelScope.launch {
            repository.seedDefaultPresetsIfEmpty()
        }
    }

    // Toggle navigation tab
    fun switchTab(tab: String) {
        _activeTab.value = tab
    }

    // Finish Onboarding
    fun completeOnboarding() {
        _onboardingCompleted.value = true
    }

    // Selects / Opens a project for edit
    fun selectProject(project: ProjectEntity) {
        _activeProject.value = project
        // Load custom active parameters for Curves from mock representation or reset
        _curvesPoints.value = listOf(0f to 0f, 0.5f to 0.5f, 1f to 1f)
        _activeTab.value = if (project.type == "PHOTO") "Photo Editor" else "Video Editor"
    }

    fun deselectProject() {
        _activeProject.value = null
        _activeTab.value = "Home"
    }

    // Creates new photo / video editing project
    fun createNewProject(type: String, concept: String = "Untitled") {
        viewModelScope.launch {
            val sampleUris = if (type == "PHOTO") {
                listOf(
                    "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=800&q=80",
                    "https://images.unsplash.com/photo-1447752875215-b2761acb3c5d?auto=format&fit=crop&w=800&q=80",
                    "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=800&q=80"
                )
            } else {
                listOf(
                    "https://assets.mixkit.co/videos/preview/mixkit-cold-stream-in-the-snow-animated-preview.mp4",
                    "https://assets.mixkit.co/videos/preview/mixkit-forest-stream-in-the-sunlight-animated-preview.mp4",
                    "https://assets.mixkit.co/videos/preview/mixkit-waves-crashing-on-rocks-under-a-gloomy-sky-animated-preview.mp4"
                )
            }
            val uri = sampleUris.random()

            val newProject = ProjectEntity(
                name = "Draft ${System.currentTimeMillis().toString().takeLast(4)} - $concept",
                type = type,
                mediaUri = uri,
                trimEndMs = 12000 // 12s default
            )
            val dbId = repository.insertProject(newProject)
            _activeProject.value = newProject.copy(id = dbId.toInt())
            _activeTab.value = if (type == "PHOTO") "Photo Editor" else "Video Editor"
        }
    }

    // Sliders: Updates active project settings in state and persistence (Debounced DB insert)
    fun updateActiveSlider(sliderType: String, value: Float) {
        val current = _activeProject.value ?: return
        val updated = when (sliderType) {
            "exposure" -> current.copy(exposure = value)
            "contrast" -> current.copy(contrast = value)
            "saturation" -> current.copy(saturation = value)
            "temperature" -> current.copy(temperature = value)
            "brightness" -> current.copy(brightness = value)
            "shadows" -> current.copy(shadows = value)
            "highlights" -> current.copy(highlights = value)
            "sharpness" -> current.copy(sharpness = value)
            "blur" -> current.copy(blur = value)
            "vignette" -> current.copy(vignette = value)
            "rotation" -> current.copy(rotation = value)
            "speed" -> current.copy(speed = value)
            else -> current
        }
        _activeProject.value = updated
        saveProjectDraft(updated)
    }

    // Apply LUT Filters directly
    fun applyFilterToActive(filterName: String) {
        val current = _activeProject.value ?: return
        val updated = current.copy(filterName = filterName)
        _activeProject.value = updated
        saveProjectDraft(updated)
    }

    // Apply custom preset values directly loaded from preset (Teal/Vivid/Warm etc)
    fun applyPresetToActive(preset: PresetEntity) {
        val current = _activeProject.value ?: return
        val updated = current.copy(
            filterName = preset.filterName,
            exposure = preset.exposure,
            contrast = preset.contrast,
            saturation = preset.saturation,
            temperature = preset.temperature,
            sharpness = preset.sharpness
        )
        _activeProject.value = updated
        saveProjectDraft(updated)
    }

    // Update Crop Ratio
    fun updateCropRatio(ratio: String) {
        val current = _activeProject.value ?: return
        val updated = current.copy(cropRatio = ratio)
        _activeProject.value = updated
        saveProjectDraft(updated)
    }

    // Update Video Trim Limits
    fun updateVideoTrim(startMs: Long, endMs: Long) {
        val current = _activeProject.value ?: return
        val updated = current.copy(trimStartMs = startMs, trimEndMs = endMs)
        _activeProject.value = updated
        saveProjectDraft(updated)
    }

    fun updateVideoSpeed(speed: Float) {
        val current = _activeProject.value ?: return
        val updated = current.copy(speed = speed)
        _activeProject.value = updated
        saveProjectDraft(updated)
    }

    fun updateAudioTrack(track: String) {
        val current = _activeProject.value ?: return
        val updated = current.copy(audioTrack = track)
        _activeProject.value = updated
        saveProjectDraft(updated)
    }

    // Toggle mute
    fun toggleMuteVideo() {
        val current = _activeProject.value ?: return
        val updated = current.copy(isMuted = !current.isMuted)
        _activeProject.value = updated
        saveProjectDraft(updated)
    }

    // Interactive curves node dragging simulator
    fun updateCurveNode(index: Int, x: Float, y: Float) {
        val currentList = _curvesPoints.value.toMutableList()
        if (index in currentList.indices) {
            currentList[index] = x.coerceIn(0f, 1f) to y.coerceIn(0f, 1f)
            _curvesPoints.value = currentList
        }
    }

    // HSL Colors
    fun selectHslColor(colorName: String) {
        _selectedHslColor.value = colorName
    }

    // Layers modification
    fun addTextLayer(text: String) {
        _photoLayers.value = _photoLayers.value + "Text: \"$text\""
    }

    fun removeLayer(name: String) {
        _photoLayers.value = _photoLayers.value.filter { it != name }
    }

    // Save project draft directly
    private fun saveProjectDraft(project: ProjectEntity) {
        viewModelScope.launch {
            repository.insertProject(project.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteProjectById(id: Int) {
        viewModelScope.launch {
            repository.deleteProjectById(id)
            if (_activeProject.value?.id == id) {
                _activeProject.value = null
            }
        }
    }

    // Save custom preset
    fun saveActiveAsCustomPreset(name: String) {
        val active = _activeProject.value ?: return
        viewModelScope.launch {
            val preset = PresetEntity(
                name = name,
                filterName = active.filterName,
                exposure = active.exposure,
                contrast = active.contrast,
                saturation = active.saturation,
                temperature = active.temperature,
                sharpness = active.sharpness,
                isDefault = false
            )
            repository.insertPreset(preset)
        }
    }

    // Trigger AI Recommend
    fun runAiAnalyzeAndEnhounce(concept: String) {
        val type = _activeProject.value?.type ?: "PHOTO"
        _aiLoading.value = true
        _aiRecommendationText.value = ""
        viewModelScope.launch {
            val text = geminiManager.getAiEnhanceSuggestions(type, concept)
            _aiRecommendationText.value = text
            _aiLoading.value = false
        }
    }

    // Trigger Caption generator
    fun runAiCaptionGenerate(concept: String) {
        _aiLoading.value = true
        _aiCaptionText.value = ""
        viewModelScope.launch {
            val text = geminiManager.generateCaptionsForMedia(concept)
            _aiCaptionText.value = text
            _aiLoading.value = false
        }
    }

    // Trigger Anime prompt generator
    fun runAiAnimePrompt(concept: String) {
        _aiLoading.value = true
        _aiAnimeRecipeText.value = ""
        viewModelScope.launch {
            val text = geminiManager.generateAnimePrompt(concept)
            _aiAnimeRecipeText.value = text
            _aiLoading.value = false
        }
    }

    // Simulating Live Render Export Progress (HD / 1080p / 4K)
    fun startProjectExport(resolution: String, format: String, watermark: Boolean) {
        _exportResolution.value = resolution
        _exportFormat.value = format
        _includeWatermark.value = watermark
        
        _isExporting.value = true
        _exportProgress.value = 0f
        
        viewModelScope.launch {
            val duration = if (resolution.contains("4K")) 40 else 20
            for (step in 1..duration) {
                kotlinx.coroutines.delay(100)
                _exportProgress.value = (step.toFloat() / duration)
            }
            _isExporting.value = false
        }
    }

    fun cancelExport() {
        _isExporting.value = false
        _exportProgress.value = 0f
    }

    // Login simulation
    fun simulateLogin(email: String) {
        _userEmail.value = email
        _userLoggedIn.value = true
    }

    fun simulateLogout() {
        _userEmail.value = ""
        _userLoggedIn.value = false
    }

    fun updateTheme(themeName: String) {
        _appTheme.value = themeName
    }
}

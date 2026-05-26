package com.example.data.repository

import com.example.data.database.EditorDao
import com.example.data.database.ProjectEntity
import com.example.data.database.PresetEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class EditorRepository(private val editorDao: EditorDao) {

    val allProjects: Flow<List<ProjectEntity>> = editorDao.getAllProjects()
    val allPresets: Flow<List<PresetEntity>> = editorDao.getAllPresets()

    fun getProjectsByType(type: String): Flow<List<ProjectEntity>> = editorDao.getProjectsByType(type)

    suspend fun getProjectById(id: Int): ProjectEntity? = editorDao.getProjectById(id)

    suspend fun insertProject(project: ProjectEntity): Long {
        return editorDao.insertProject(project)
    }

    suspend fun deleteProject(project: ProjectEntity) {
        editorDao.deleteProject(project)
    }

    suspend fun deleteProjectById(id: Int) {
        editorDao.deleteProjectById(id)
    }

    suspend fun insertPreset(preset: PresetEntity): Long {
        return editorDao.insertPreset(preset)
    }

    suspend fun deletePreset(preset: PresetEntity) {
        editorDao.deletePreset(preset)
    }

    // Seeds default cinematic LUT presets if no presets are found in DB
    suspend fun seedDefaultPresetsIfEmpty() {
        val currentPresets = allPresets.first()
        if (currentPresets.isEmpty()) {
            val defaults = listOf(
                PresetEntity(name = "Teal & Orange", filterName = "TealOrange", exposure = 10f, contrast = 15f, saturation = 20f, temperature = -5f, isDefault = true),
                PresetEntity(name = "Monochrome Noir", filterName = "MonoNoir", exposure = -5f, contrast = 35f, saturation = -100f, temperature = 0f, isDefault = true),
                PresetEntity(name = "Vivid Sunset", filterName = "VividSunset", exposure = 5f, contrast = 12f, saturation = 30f, temperature = 25f, isDefault = true),
                PresetEntity(name = "Warm Retro Film", filterName = "WarmRetro", exposure = -10f, contrast = -5f, saturation = 10f, temperature = 18f, isDefault = true),
                PresetEntity(name = "Cyber Shift", filterName = "CyberShift", exposure = 15f, contrast = 18f, saturation = 40f, temperature = -25f, isDefault = true),
                PresetEntity(name = "Cold Cinematic", filterName = "ColdCinema", exposure = 0f, contrast = 10f, saturation = -15f, temperature = -15f, isDefault = true),
                PresetEntity(name = "Creamy Matte", filterName = "CreamyMatte", exposure = 5f, contrast = -15f, saturation = 5f, temperature = 10f, isDefault = true)
            )
            for (preset in defaults) {
                editorDao.insertPreset(preset)
            }
        }
    }
}

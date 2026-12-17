package com.example.data.repository

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.data.local.CraftDao
import com.example.data.local.CutHistoryEntity
import com.example.data.local.DesignEntity
import com.example.data.local.StudioPreferences
import com.example.data.local.TutorialProgressEntity
import com.example.data.local.UserPreferencesDataStore
import com.example.data.model.Tutorial
import com.example.svg.BitmapVectorizer
import com.example.svg.BuiltInSvgLibrary
import com.example.svg.SvgParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.UUID

class CraftRepository(
    private val context: Context,
    private val dao: CraftDao,
    private val prefs: UserPreferencesDataStore
) {
    val allDesigns: Flow<List<DesignEntity>> = dao.observeAllDesigns()
    val cutHistory: Flow<List<CutHistoryEntity>> = dao.observeCutHistory()
    val preferences: Flow<StudioPreferences> = prefs.preferencesFlow
    val tutorials: List<Tutorial> = TutorialCatalog.all

    val tutorialProgressMap: Flow<Map<String, TutorialProgressEntity>> =
        dao.observeTutorialProgress().map { list -> list.associateBy { it.tutorialId } }

    suspend fun ensureBuiltInLibrarySeeded() = withContext(Dispatchers.IO) {
        if (dao.countBuiltInDesigns() < BuiltInSvgLibrary.all.size) {
            dao.insertDesigns(BuiltInSvgLibrary.all)
        }
    }

    suspend fun getDesignById(id: String): DesignEntity? = withContext(Dispatchers.IO) {
        dao.getDesignById(id)
    }

    suspend fun toggleFavorite(id: String, currentFavorite: Boolean) {
        dao.updateFavorite(id, !currentFavorite)
    }

    suspend fun deleteImportedDesign(id: String) {
        dao.deleteImportedDesign(id)
    }

    enum class ImportFileKind {
        SVG,
        PNG_IMAGE,
        UNSUPPORTED
    }

    suspend fun detectFileKind(uri: Uri): ImportFileKind = withContext(Dispatchers.IO) {
        val mime = context.contentResolver.getType(uri)?.lowercase().orEmpty()
        val name = resolveRawDisplayName(uri)?.lowercase().orEmpty()
        if (mime == "image/svg+xml" || name.endsWith(".svg")) return@withContext ImportFileKind.SVG
        if (mime == "image/png" || mime.startsWith("image/") || name.endsWith(".png")) {
            return@withContext ImportFileKind.PNG_IMAGE
        }
        // Inspect magic bytes / XML header when MIME type is generic
        val headerBytes = ByteArray(128)
        val bytesRead = runCatching {
            context.contentResolver.openInputStream(uri)?.use { it.read(headerBytes) } ?: 0
        }.getOrDefault(0)
        if (bytesRead >= 4 &&
            headerBytes[0] == 0x89.toByte() &&
            headerBytes[1] == 0x50.toByte() &&
            headerBytes[2] == 0x4E.toByte() &&
            headerBytes[3] == 0x47.toByte()
        ) {
            return@withContext ImportFileKind.PNG_IMAGE
        }
        if (bytesRead > 0) {
            val headText = String(headerBytes, 0, bytesRead, Charsets.UTF_8).lowercase()
            if (headText.contains("<svg") || headText.contains("<?xml")) {
                return@withContext ImportFileKind.SVG
            }
        }
        ImportFileKind.UNSUPPORTED
    }

    suspend fun resolveCleanTitle(uri: Uri): String = withContext(Dispatchers.IO) {
        resolveFileName(uri) ?: "Custom Design"
    }

    suspend fun importSvgFromUri(uri: Uri, customTitle: String? = null): Result<DesignEntity> =
        withContext(Dispatchers.IO) {
            runCatching {
                val rawSvg = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BufferedReader(InputStreamReader(stream)).readText()
                } ?: error("Unable to read selected file.")

                importSvgMarkup(
                    rawSvg = rawSvg,
                    title = customTitle ?: resolveFileName(uri) ?: "Imported SVG"
                ).getOrThrow()
            }
        }

    suspend fun importSvgMarkup(
        rawSvg: String,
        title: String,
        category: String = "Imported",
        description: String = "Custom imported vector design ready for sizing and cutting."
    ): Result<DesignEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val parsed = SvgParser.parse(rawSvg).getOrThrow()
            val aspect = (parsed.viewBoxWidth / parsed.viewBoxHeight.coerceAtLeast(1f)).coerceIn(0.25f, 4f)
            val widthIn = 4.5f
            val heightIn = (widthIn / aspect).coerceIn(1.0f, 10.5f)
            val entity = DesignEntity(
                id = "imp_${UUID.randomUUID().toString().take(8)}",
                title = title.ifBlank { "Custom Vector" }.take(40),
                category = category,
                description = description,
                svgContent = rawSvg.trim(),
                tags = "custom,imported,svg",
                defaultWidthIn = widthIn,
                defaultHeightIn = heightIn,
                recommendedMaterial = "Premium Vinyl",
                isBuiltIn = false,
                isFavorite = false
            )
            dao.insertDesign(entity)
            entity
        }
    }

    suspend fun traceImageToSvg(
        uri: Uri,
        threshold: Int,
        invert: Boolean
    ): Result<BitmapVectorizer.TraceResult> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: error("Could not decode the selected image.")
            BitmapVectorizer.traceToSvg(bitmap, threshold = threshold, invert = invert)
        }
    }

    suspend fun recordCutHistory(entry: CutHistoryEntity) {
        dao.insertCutHistory(entry)
    }

    suspend fun toggleTutorialStep(tutorialId: String, stepNumber: Int) {
        val current = dao.getTutorialProgress(tutorialId)
        val completed = current?.completedStepsCsv
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.toMutableSet()
            ?: mutableSetOf()
        if (!completed.add(stepNumber)) {
            completed.remove(stepNumber)
        }
        dao.upsertTutorialProgress(
            TutorialProgressEntity(
                tutorialId = tutorialId,
                completedStepsCsv = completed.sorted().joinToString(","),
                isBookmarked = current?.isBookmarked ?: false,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleTutorialBookmark(tutorialId: String) {
        val current = dao.getTutorialProgress(tutorialId)
        dao.upsertTutorialProgress(
            TutorialProgressEntity(
                tutorialId = tutorialId,
                completedStepsCsv = current?.completedStepsCsv ?: "",
                isBookmarked = !(current?.isBookmarked ?: false),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun setUseMetricUnits(useMetric: Boolean) = prefs.setUseMetricUnits(useMetric)
    suspend fun setSnapToGrid(snap: Boolean) = prefs.setSnapToGrid(snap)
    suspend fun saveLastMachine(name: String, address: String) = prefs.setLastMachine(name, address)

    private fun resolveRawDisplayName(uri: Uri): String? {
        val cursor = context.contentResolver.query(uri, null, null, null, null) ?: return null
        cursor.use {
            if (it.moveToFirst()) {
                val idx = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return it.getString(idx)
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')
    }

    private fun resolveFileName(uri: Uri): String? {
        val raw = resolveRawDisplayName(uri) ?: return null
        return raw
            .replace(Regex("\\.(svg|png|jpg|jpeg)$", RegexOption.IGNORE_CASE), "")
            .replace('_', ' ')
            .replace('-', ' ')
            .trim()
            .takeIf { it.isNotBlank() }
    }
}

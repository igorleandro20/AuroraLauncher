package com.aurora.launcher.data

import android.content.Context
import android.database.Cursor
import android.net.Uri
import androidx.tvprovider.media.tv.TvContractCompat
import com.aurora.launcher.domain.MediaItem

class RecommendationsRepository(private val context: Context) {
    fun load(): List<MediaItem> {
        val watchNext = runCatching {
            readPrograms(TvContractCompat.WatchNextPrograms.CONTENT_URI, "Continuar assistindo")
        }.getOrDefault(emptyList())
        val previews = runCatching {
            readPrograms(TvContractCompat.PreviewPrograms.CONTENT_URI, "Destaques")
        }.getOrDefault(emptyList())
        val channels = if (previews.isEmpty()) {
            runCatching { readPreviewChannels() }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        val systemItems = watchNext + previews + channels
        if (systemItems.isEmpty()) return fallbackItems

        val availableCategories = systemItems.mapTo(mutableSetOf()) { it.category }
        return systemItems + fallbackItems.filterNot { it.category in availableCategories }
    }

    private fun readPrograms(uri: Uri, category: String): List<MediaItem> {
        val columns = TvContractCompat.PreviewPrograms
        val projection = arrayOf(
            columns.COLUMN_TITLE,
            columns.COLUMN_SHORT_DESCRIPTION,
            columns.COLUMN_LONG_DESCRIPTION,
            columns.COLUMN_POSTER_ART_URI,
            columns.COLUMN_THUMBNAIL_URI,
            columns.COLUMN_LAST_PLAYBACK_POSITION_MILLIS,
            columns.COLUMN_DURATION_MILLIS
        )
        val cursor = context.contentResolver.query(uri, projection, null, null, null) ?: return emptyList()
        return cursor.use { result ->
            val titleColumn = result.getColumnIndex(columns.COLUMN_TITLE)
            val shortDescriptionColumn = result.getColumnIndex(columns.COLUMN_SHORT_DESCRIPTION)
            val longDescriptionColumn = result.getColumnIndex(columns.COLUMN_LONG_DESCRIPTION)
            val posterColumn = result.getColumnIndex(columns.COLUMN_POSTER_ART_URI)
            val thumbnailColumn = result.getColumnIndex(columns.COLUMN_THUMBNAIL_URI)
            val positionColumn = result.getColumnIndex(columns.COLUMN_LAST_PLAYBACK_POSITION_MILLIS)
            val durationColumn = result.getColumnIndex(columns.COLUMN_DURATION_MILLIS)

            buildList {
                while (result.moveToNext()) {
                    val title = result.stringAt(titleColumn).orEmpty()
                    if (title.isBlank()) continue

                    val shortDescription = result.stringAt(shortDescriptionColumn).orEmpty()
                    val longDescription = result.stringAt(longDescriptionColumn).orEmpty()
                    val position = result.longAt(positionColumn)
                    val duration = result.longAt(durationColumn)
                    val progress = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
                    val artworkUri = result.stringAt(posterColumn).orEmpty()
                        .ifBlank { result.stringAt(thumbnailColumn).orEmpty() }

                    add(
                        MediaItem(
                            title = title,
                            subtitle = shortDescription.ifBlank { longDescription.ifBlank { "Recomendado na sua TV" } },
                            category = category,
                            progress = progress,
                            artworkUri = artworkUri.takeIf(String::isNotBlank)
                        )
                    )
                }
            }
        }
    }

    private fun readPreviewChannels(): List<MediaItem> {
        val result = mutableListOf<MediaItem>()
        val projection = arrayOf(
            TvContractCompat.Channels.COLUMN_DISPLAY_NAME,
            TvContractCompat.Channels.COLUMN_DESCRIPTION
        )
        val cursor: Cursor = context.contentResolver.query(
            TvContractCompat.Channels.CONTENT_URI,
            projection,
            null,
            null,
            null
        ) ?: return result

        cursor.use {
            val titleColumn = it.getColumnIndex(TvContractCompat.Channels.COLUMN_DISPLAY_NAME)
            val descriptionColumn = it.getColumnIndex(TvContractCompat.Channels.COLUMN_DESCRIPTION)
            while (it.moveToNext()) {
                val title = if (titleColumn >= 0) it.getString(titleColumn).orEmpty() else ""
                if (title.isNotBlank()) {
                    val description = if (descriptionColumn >= 0) it.getString(descriptionColumn).orEmpty() else ""
                    result += MediaItem(title, description.ifBlank { "Recomendado na sua TV" }, "Destaques")
                }
            }
        }
        return result
    }

    private val fallbackItems = listOf(
        MediaItem("Continue de onde parou", "Sua próxima sessão", "Continuar assistindo", 0.62f),
        MediaItem("Novidades para você", "Seleção Aurora", "Destaques"),
        MediaItem("Noite de cinema", "Filmes e séries", "Entretenimento"),
        MediaItem("Hora de jogar", "Seus jogos favoritos", "Jogos"),
        MediaItem("Mais para descobrir", "Recomendações", "Destaques"),
        MediaItem("Sua biblioteca", "Continue assistindo", "Continuar assistindo", 0.28f)
    )

    private fun Cursor.stringAt(columnIndex: Int): String? =
        if (columnIndex >= 0 && !isNull(columnIndex)) getString(columnIndex) else null

    private fun Cursor.longAt(columnIndex: Int): Long =
        if (columnIndex >= 0 && !isNull(columnIndex)) getLong(columnIndex) else 0L
}

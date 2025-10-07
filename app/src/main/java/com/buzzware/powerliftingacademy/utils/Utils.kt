package com.buzzware.powerliftingacademy.utils

import android.media.MediaMetadataRetriever
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun getVideoDuration(downloadUrl: String): Long {
    return withContext(Dispatchers.IO) {
        try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(downloadUrl, HashMap())
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            retriever.release()

            durationStr?.toLong() ?: 0L
        } catch (e: Exception) {
            Log.e("VideoDuration", "Error: ${e.message}")
            0L
        }
    }
}
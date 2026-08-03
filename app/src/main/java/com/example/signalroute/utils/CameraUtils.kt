package com.example.signalroute.utils

import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CameraUtils {
    fun createImageUri(context: Context): Uri {
        val directory = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Pictures")
        if (!directory.exists()) {
            directory.mkdirs()
        }

        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFile = File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            directory
        )

        val authority = "${context.packageName}.fileprovider"
        return FileProvider.getUriForFile(context, authority, imageFile)
    }
}
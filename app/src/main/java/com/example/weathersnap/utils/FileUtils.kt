package com.example.weathersnap.utils

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

fun File.toFileProviderUri(context: Context): Uri {
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        this
    )
}

fun String.toFileProviderUri(context: Context): Uri {
    return File(this).toFileProviderUri(context)
}
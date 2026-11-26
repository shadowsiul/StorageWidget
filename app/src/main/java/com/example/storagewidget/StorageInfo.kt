package com.example.storagewidget

import android.os.Environment
import android.os.StatFs
import java.util.Locale

data class StorageInfo(
    val usedBytes: Long,
    val totalBytes: Long
) {
    val freeBytes: Long get() = totalBytes - usedBytes
    val usedPercent: Int
        get() = if (totalBytes == 0L) 0 else ((usedBytes * 100) / totalBytes).toInt()

    companion object {
        fun load(): StorageInfo {
            val stats = StatFs(Environment.getDataDirectory().absolutePath)
            val total = stats.totalBytes
            val free = stats.availableBytes
            return StorageInfo(usedBytes = total - free, totalBytes = total)
        }

        fun formatBytes(bytes: Long): String {
            val gb = bytes / (1024.0 * 1024.0 * 1024.0)
            return String.format(Locale.US, "%.1f GB", gb)
        }
    }
}

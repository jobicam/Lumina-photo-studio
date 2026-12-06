package com.example.model

data class UpdateManifest(
    val versionCode: Long = 0L,
    val versionName: String = "",
    val releaseNotes: String = "",
    val downloadUrl: String = "",
    val isMandatory: Boolean = false
)

/**
 * Scheduled Beta 2 release target metadata (11/12/2026 -> December 11, 2026).
 */
object BetaReleaseSchedule {
    const val NEXT_VERSION_NAME = "3.0.0-beta.2"
    const val NEXT_VERSION_CODE = 25L
    const val TARGET_DATE_ISO = "2026-12-11"
    const val TARGET_YEAR = 2026
    const val TARGET_MONTH = 12
    const val TARGET_DAY = 11

    fun isScheduledAheadOf(
        currentVersionCode: Long,
        currentVersionName: String,
        compareSemVer: (candidate: String, current: String) -> Int
    ): Boolean {
        if (currentVersionName.isNotBlank()) {
            return compareSemVer(NEXT_VERSION_NAME, currentVersionName) > 0
        }
        return currentVersionCode in 1L until NEXT_VERSION_CODE
    }

    fun daysUntilTarget(nowMillis: Long = System.currentTimeMillis()): Long {
        val tz = java.util.TimeZone.getDefault()
        val calNow = java.util.Calendar.getInstance(tz).apply {
            timeInMillis = nowMillis
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val calTarget = java.util.Calendar.getInstance(tz).apply {
            set(TARGET_YEAR, TARGET_MONTH - 1, TARGET_DAY, 0, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val diffMs = calTarget.timeInMillis - calNow.timeInMillis
        return kotlin.math.round(diffMs / 86_400_000.0).toLong()
    }
}

sealed class UpdateStatus {
    data object Idle : UpdateStatus()
    data object Checking : UpdateStatus()

    data class UpToDate(
        val currentVersionName: String,
        val currentVersionCode: Long,
        val checkedAtMillis: Long,
        val sourceLabel: String
    ) : UpdateStatus()

    data class UpdateAvailable(
        val currentVersionName: String,
        val currentVersionCode: Long,
        val latestVersionName: String,
        val latestVersionCode: Long,
        val releaseNotes: String,
        val downloadUrl: String,
        val isMandatory: Boolean,
        val checkedAtMillis: Long
    ) : UpdateStatus()

    data class Error(
        val message: String,
        val checkedAtMillis: Long
    ) : UpdateStatus()
}

sealed class ApkDownloadState {
    data object Idle : ApkDownloadState()

    data class Downloading(
        val bytesDownloaded: Long,
        val totalBytes: Long,
        val progress: Float?
    ) : ApkDownloadState()

    data class ReadyToInstall(
        val apkFilePath: String,
        val fileSizeBytes: Long
    ) : ApkDownloadState()

    data class Failed(
        val message: String
    ) : ApkDownloadState()
}

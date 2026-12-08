package com.example.model

data class UpdateManifest(
    val versionCode: Long = 0L,
    val versionName: String = "",
    val releaseNotes: String = "",
    val downloadUrl: String = "",
    val isMandatory: Boolean = false
)

/**
 * Represents a scheduled pre-release milestone with SemVer metadata and target calendar date.
 */
data class BetaMilestone(
    val id: String,
    val versionName: String,
    val versionCode: Long,
    val targetDateIso: String,
    val targetYear: Int,
    val targetMonth: Int,
    val targetDay: Int
)

/**
 * Scheduled Beta 2 (11/12/2026) & Beta 3 (26/12/2026) release roadmap metadata.
 */
object BetaReleaseSchedule {
    const val NEXT_VERSION_NAME = "3.0.0-beta.2"
    const val NEXT_VERSION_CODE = 25L
    const val TARGET_DATE_ISO = "2026-12-11"
    const val TARGET_YEAR = 2026
    const val TARGET_MONTH = 12
    const val TARGET_DAY = 11

    val BETA_2 = BetaMilestone(
        id = "beta2",
        versionName = "3.0.0-beta.2",
        versionCode = 25L,
        targetDateIso = "2026-12-11",
        targetYear = 2026,
        targetMonth = 12,
        targetDay = 11
    )

    val BETA_3 = BetaMilestone(
        id = "beta3",
        versionName = "3.0.0-beta.3",
        versionCode = 26L,
        targetDateIso = "2026-12-26",
        targetYear = 2026,
        targetMonth = 12,
        targetDay = 26
    )

    val MILESTONES: List<BetaMilestone> = listOf(BETA_2, BETA_3)

    fun isMilestoneAheadOf(
        milestone: BetaMilestone,
        currentVersionCode: Long,
        currentVersionName: String,
        compareSemVer: (candidate: String, current: String) -> Int
    ): Boolean {
        if (currentVersionName.isNotBlank()) {
            return compareSemVer(milestone.versionName, currentVersionName) > 0
        }
        return currentVersionCode in 1L until milestone.versionCode
    }

    fun upcomingMilestones(
        currentVersionCode: Long,
        currentVersionName: String,
        compareSemVer: (candidate: String, current: String) -> Int
    ): List<BetaMilestone> = MILESTONES.filter { milestone ->
        isMilestoneAheadOf(milestone, currentVersionCode, currentVersionName, compareSemVer)
    }

    fun isScheduledAheadOf(
        currentVersionCode: Long,
        currentVersionName: String,
        compareSemVer: (candidate: String, current: String) -> Int
    ): Boolean = isMilestoneAheadOf(BETA_2, currentVersionCode, currentVersionName, compareSemVer)

    fun daysUntil(
        milestone: BetaMilestone,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val tz = java.util.TimeZone.getDefault()
        val calNow = java.util.Calendar.getInstance(tz).apply {
            timeInMillis = nowMillis
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val calTarget = java.util.Calendar.getInstance(tz).apply {
            set(milestone.targetYear, milestone.targetMonth - 1, milestone.targetDay, 0, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val diffMs = calTarget.timeInMillis - calNow.timeInMillis
        return kotlin.math.round(diffMs / 86_400_000.0).toLong()
    }

    fun daysUntilTarget(nowMillis: Long = System.currentTimeMillis()): Long =
        daysUntil(BETA_2, nowMillis)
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

package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.StatFs
import com.example.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object EnterpriseSystemMonitor {

    private const val BACKUP_FILE_NAME = "cinespark_local_backup.json"

    fun captureDeviceHealth(context: Context): DeviceHealthSnapshot {
        val runtime = Runtime.getRuntime()
        val heapUsedMb = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)
        val heapMaxMb = runtime.maxMemory() / (1024 * 1024)

        var ramAvailMb = 0L
        var ramTotalMb = 0L
        runCatching {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            if (am != null) {
                val memInfo = ActivityManager.MemoryInfo()
                am.getMemoryInfo(memInfo)
                ramAvailMb = memInfo.availMem / (1024 * 1024)
                ramTotalMb = memInfo.totalMem / (1024 * 1024)
            }
        }

        var storageFreeMb = 0L
        var storageTotalMb = 0L
        runCatching {
            val stat = StatFs(context.filesDir.absolutePath)
            storageFreeMb = stat.availableBytes / (1024 * 1024)
            storageTotalMb = stat.totalBytes / (1024 * 1024)
        }

        var isConnected = false
        var transport = "Offline"
        runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val network = cm?.activeNetwork
            val caps = cm?.getNetworkCapabilities(network)
            if (caps != null) {
                isConnected = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                transport = when {
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                    else -> if (isConnected) "Active Network" else "Offline"
                }
            }
        }

        val now = SimpleDateFormat("MMM dd, yyyy • hh:mm:ss a", Locale.getDefault()).format(Date())
        return DeviceHealthSnapshot(
            deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            appVersion = "${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE})",
            heapUsedMb = heapUsedMb,
            heapMaxMb = heapMaxMb,
            systemRamAvailMb = ramAvailMb,
            systemRamTotalMb = ramTotalMb,
            storageFreeMb = storageFreeMb,
            storageTotalMb = storageTotalMb,
            isNetworkConnected = isConnected,
            networkTransport = transport,
            capturedAt = now
        )
    }

    fun writeBackupToFilesDir(
        context: Context,
        creations: List<CreationItem>,
        characters: List<CharacterModel>,
        language: AppLanguage,
        currency: AppCurrency
    ): BackupSnapshotInfo {
        val root = JSONObject().apply {
            put("schemaVersion", 1)
            put("exportedAt", System.currentTimeMillis())
            put("language", language.code)
            put("currency", currency.code)
            put("creations", JSONArray().apply {
                creations.forEach { item ->
                    put(JSONObject().apply {
                        put("id", item.id)
                        put("title", item.title)
                        put("type", item.type.name)
                        put("resolution", item.resolution)
                        put("duration", item.duration)
                        put("thumbnailUrl", item.thumbnailUrl)
                        put("prompt", item.prompt)
                        put("createdAt", item.createdAt)
                        put("isLiked", item.isLiked)
                        put("folder", item.folder)
                        put("version", item.version)
                        put("isSamplePreview", item.isSamplePreview)
                    })
                }
            })
            put("characters", JSONArray().apply {
                characters.forEach { ch ->
                    put(JSONObject().apply {
                        put("id", ch.id)
                        put("name", ch.name)
                        put("description", ch.description)
                        put("imageUrl", ch.imageUrl)
                        put("rigType", ch.rigType)
                        put("voiceStyle", ch.voiceStyle)
                        put("version", ch.version)
                        put("consentVerified", ch.consentVerified)
                    })
                }
            })
        }

        val target = File(context.filesDir, BACKUP_FILE_NAME)
        target.writeText(root.toString(2))
        val verifiedSize = if (target.exists()) target.length() else 0L
        val timestamp = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(Date())

        return BackupSnapshotInfo(
            fileName = target.name,
            lastBackupAt = timestamp,
            sizeBytes = verifiedSize,
            projectsCount = creations.size,
            charactersCount = characters.size,
            status = if (verifiedSize > 0L) "Verified Local Snapshot" else "Write Failed"
        )
    }

    data class RestoredBackupPayload(
        val creations: List<CreationItem>,
        val characters: List<CharacterModel>,
        val languageCode: String,
        val currencyCode: String,
        val sizeBytes: Long
    )

    fun readBackupFromFilesDir(context: Context): RestoredBackupPayload? {
        val target = File(context.filesDir, BACKUP_FILE_NAME)
        if (!target.exists() || target.length() == 0L) return null

        val root = JSONObject(target.readText())
        val creationsArr = root.optJSONArray("creations") ?: JSONArray()
        val restoredCreations = buildList {
            for (i in 0 until creationsArr.length()) {
                val obj = creationsArr.getJSONObject(i)
                val type = runCatching { CreationType.valueOf(obj.optString("type")) }.getOrDefault(CreationType.AI_PHOTO)
                add(
                    CreationItem(
                        id = obj.optString("id"),
                        title = obj.optString("title"),
                        type = type,
                        resolution = obj.optString("resolution"),
                        duration = obj.optString("duration"),
                        thumbnailUrl = obj.optString("thumbnailUrl"),
                        prompt = obj.optString("prompt"),
                        createdAt = obj.optString("createdAt"),
                        isLiked = obj.optBoolean("isLiked", false),
                        folder = obj.optString("folder", "All Projects"),
                        version = obj.optInt("version", 1),
                        isSamplePreview = obj.optBoolean("isSamplePreview", false)
                    )
                )
            }
        }

        val charsArr = root.optJSONArray("characters") ?: JSONArray()
        val restoredChars = buildList {
            for (i in 0 until charsArr.length()) {
                val obj = charsArr.getJSONObject(i)
                add(
                    CharacterModel(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        description = obj.optString("description"),
                        imageUrl = obj.optString("imageUrl"),
                        rigType = obj.optString("rigType"),
                        voiceStyle = obj.optString("voiceStyle", "Cinematic Neutral"),
                        version = obj.optInt("version", 1),
                        consentVerified = obj.optBoolean("consentVerified", true)
                    )
                )
            }
        }

        return RestoredBackupPayload(
            creations = restoredCreations,
            characters = restoredChars,
            languageCode = root.optString("language", "en"),
            currencyCode = root.optString("currency", "INR"),
            sizeBytes = target.length()
        )
    }

    fun inspectExistingBackup(context: Context): BackupSnapshotInfo? {
        val target = File(context.filesDir, BACKUP_FILE_NAME)
        if (!target.exists() || target.length() == 0L) return null
        return runCatching {
            val payload = readBackupFromFilesDir(context) ?: return null
            val ts = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(Date(target.lastModified()))
            BackupSnapshotInfo(
                fileName = target.name,
                lastBackupAt = ts,
                sizeBytes = target.length(),
                projectsCount = payload.creations.size,
                charactersCount = payload.characters.size,
                status = "Verified Local Snapshot"
            )
        }.getOrNull()
    }

    fun formatAmountFromInr(inrAmount: Int, currency: AppCurrency): String {
        if (inrAmount <= 0) return "${currency.symbol}0"
        val converted = inrAmount * currency.multiplierFromInr
        val nf = NumberFormat.getNumberInstance(
            if (currency == AppCurrency.INR) Locale("en", "IN") else Locale.US
        ).apply {
            maximumFractionDigits = if (currency == AppCurrency.INR) 0 else 2
            minimumFractionDigits = if (currency == AppCurrency.INR) 0 else 2
        }
        return "${currency.symbol}${nf.format(converted)}"
    }
}

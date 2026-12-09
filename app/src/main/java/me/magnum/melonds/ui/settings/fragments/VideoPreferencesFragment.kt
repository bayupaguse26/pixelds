package me.magnum.melonds.ui.settings.fragments

import android.app.ActivityManager
import android.os.Bundle
import androidx.core.content.getSystemService
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.SwitchPreference
import dagger.hilt.android.AndroidEntryPoint
import me.magnum.melonds.R
import me.magnum.melonds.common.DirectoryAccessValidator
import me.magnum.melonds.common.UriPermissionManager
import me.magnum.melonds.domain.model.VideoRenderer
import me.magnum.melonds.domain.model.camera.DSiCameraSourceType
import me.magnum.melonds.domain.repositories.LayoutsRepository
import me.magnum.melonds.domain.repositories.SettingsRepository
import me.magnum.melonds.ui.settings.PreferenceFragmentHelper
import me.magnum.melonds.ui.settings.PreferenceFragmentTitleProvider
import me.magnum.melonds.ui.settings.preferences.StoragePickerPreference
import me.magnum.melonds.utils.enumValueOfIgnoreCase
import javax.inject.Inject

@AndroidEntryPoint
class VideoPreferencesFragment : BasePreferenceFragment(), PreferenceFragmentTitleProvider {

    private companion object {
        const val GLES_3_2 = 0x30002
    }

    private val helper by lazy { PreferenceFragmentHelper(this, uriPermissionManager, directoryAccessValidator) }
    @Inject lateinit var uriPermissionManager: UriPermissionManager
    @Inject lateinit var directoryAccessValidator: DirectoryAccessValidator
    @Inject lateinit var layoutsRepository: LayoutsRepository
    @Inject lateinit var settingsRepository: SettingsRepository

    private val softwareRendererPreferences = mutableListOf<Preference>()
    private val openGlRendererPreferences = mutableListOf<Preference>()
    private val computeRendererPreferences = mutableListOf<Preference>()

    // PixelDs: Mode Kentang — preset sekali ketuk untuk HP kentang.
    // Hanya menulis key preferensi yang sudah ada (tidak ada setting baru di core).
    // Nilai lama dibackup ke key potato_mode_backup_* dan dikembalikan saat dimatikan.
    // Yang disentuh preset ini:
    //  - video_renderer -> opengl (paling cepat untuk game 3D; CPU sudah sibuk dengan
    //    interpreter di 32-bit, jadi render 3D dilempar ke GPU; compute JANGAN dipakai)
    //  - video_internal_resolution -> 1 (resolusi native, paling ringan)
    //  - video_filtering -> none (filter seperti hq4x/xbr2 mahal)
    //  - enable_threaded_rendering -> true (membantu kalau renderer diganti ke software)
    //  - audio_interpolation -> none, audio_bitrate -> bit10, audio_latency -> high
    //    (pemrosesan audio paling murah; "high" = buffer besar = lebih jarang ngadat)
    //  - enable_rewind -> false (rewind menyimpan state berkala, makan CPU dan RAM)
    // TIDAK disentuh (dengan alasan):
    //  - frame skip: tidak ada di core melonDS maupun di aplikasi ini
    //  - FPS cap: tidak ada settingnya (yang ada hanya tampilan FPS counter dan
    //    pengali fast-forward)
    //  - sound_enabled: sengaja tetap nyala — Mode Kentang tetap harus enak dimainkan
    //  - enable_jit: di 32-bit sudah otomatis mati (cek SUPPORTED_64_BIT_ABIS); di
    //    64-bit JIT justru lebih cepat, jadi jangan dimatikan
    //  - front-buffer rendering: butuh API 33+, tidak relevan untuk HP kentang
    private val potatoModeStringSettings = mapOf(
        "video_renderer" to "opengl",
        "video_internal_resolution" to "1",
        "video_filtering" to "none",
        "audio_interpolation" to "none",
        "audio_bitrate" to "bit10",
        "audio_latency" to "high",
    )
    private val potatoModeStringDefaults = mapOf(
        "video_renderer" to "software",
        "video_internal_resolution" to "1",
        "video_filtering" to "none",
        "audio_interpolation" to "none",
        "audio_bitrate" to "auto",
        "audio_latency" to "medium",
    )
    private val potatoModeBooleanSettings = mapOf(
        "enable_threaded_rendering" to true,
        "enable_rewind" to false,
    )
    private val potatoModeBooleanDefaults = mapOf(
        "enable_threaded_rendering" to true,
        "enable_rewind" to false,
    )

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.pref_video, rootKey)

        val potatoModePreference = findPreference<SwitchPreference>("potato_mode")!!
        potatoModePreference.setOnPreferenceChangeListener { _, newValue ->
            onPotatoModeChanged(newValue as Boolean)
            true
        }

        softwareRendererPreferences.apply {
            add(findPreference("enable_threaded_rendering")!!)
        }

        openGlRendererPreferences.apply {
            add(findPreference("video_internal_resolution")!!)
        }

        computeRendererPreferences.apply {
            add(findPreference("video_internal_resolution")!!)
        }

        val rendererPreference = findPreference<ListPreference>("video_renderer")!!
        val dsiCameraSourcePreference = findPreference<ListPreference>("dsi_camera_source")!!
        val dsiCameraImagePreference = findPreference<StoragePickerPreference>("dsi_camera_static_image")!!

        val activityManager = requireContext().getSystemService<ActivityManager>()

        rendererPreference.apply {
            val deviceGlesVersion = activityManager?.deviceConfigurationInfo?.reqGlEsVersion ?: 0
            if (deviceGlesVersion >= GLES_3_2) {
                setOnPreferenceChangeListener { _, newValue ->
                    onRendererPreferenceChanged(newValue as String)
                    true
                }
            } else {
                // GLES 3.2 is not supported. Remove the preference
                isVisible = false
            }
        }

        dsiCameraSourcePreference.setOnPreferenceChangeListener { _, newValue ->
            updateDsiCameraImagePreference(dsiCameraImagePreference, newValue as String)
            true
        }

        helper.setupStoragePickerPreference(dsiCameraImagePreference)

        onRendererPreferenceChanged(rendererPreference.value)
        updateDsiCameraImagePreference(dsiCameraImagePreference, dsiCameraSourcePreference.value)
    }

    private fun onRendererPreferenceChanged(rendererValue: String) {
        val newRenderer = enumValueOfIgnoreCase<VideoRenderer>(rendererValue)
        when (newRenderer) {
            VideoRenderer.SOFTWARE -> {
                computeRendererPreferences.forEach { it.isVisible = false }
                openGlRendererPreferences.forEach { it.isVisible = false }
                softwareRendererPreferences.forEach { it.isVisible = true }
            }
            VideoRenderer.OPENGL -> {
                softwareRendererPreferences.forEach { it.isVisible = false }
                computeRendererPreferences.forEach { it.isVisible = false }
                openGlRendererPreferences.forEach { it.isVisible = true }
            }
            VideoRenderer.COMPUTE -> {
                softwareRendererPreferences.forEach { it.isVisible = false }
                openGlRendererPreferences.forEach { it.isVisible = false }
                computeRendererPreferences.forEach { it.isVisible = true }
            }
        }
    }

    private fun onPotatoModeChanged(enabled: Boolean) {
        val sharedPreferences = preferenceManager.sharedPreferences ?: return
        if (enabled) {
            // Backup dulu nilai sekarang, baru timpa dengan preset
            val editor = sharedPreferences.edit()
            potatoModeStringDefaults.forEach { (key, defaultValue) ->
                editor.putString("potato_mode_backup_$key", sharedPreferences.getString(key, defaultValue))
            }
            potatoModeBooleanDefaults.forEach { (key, defaultValue) ->
                editor.putBoolean("potato_mode_backup_$key", sharedPreferences.getBoolean(key, defaultValue))
            }
            potatoModeStringSettings.forEach { (key, value) -> editor.putString(key, value) }
            potatoModeBooleanSettings.forEach { (key, value) -> editor.putBoolean(key, value) }
            editor.apply()
            refreshVideoPreferencesUI(potatoModeStringSettings["video_renderer"]!!)
        } else {
            // Kembalikan nilai dari backup (kalau ada), lalu hapus backupnya
            val editor = sharedPreferences.edit()
            potatoModeStringDefaults.keys.forEach { key ->
                val backupKey = "potato_mode_backup_$key"
                if (sharedPreferences.contains(backupKey)) {
                    editor.putString(key, sharedPreferences.getString(backupKey, potatoModeStringDefaults[key]))
                    editor.remove(backupKey)
                }
            }
            potatoModeBooleanDefaults.keys.forEach { key ->
                val backupKey = "potato_mode_backup_$key"
                if (sharedPreferences.contains(backupKey)) {
                    editor.putBoolean(key, sharedPreferences.getBoolean(backupKey, potatoModeBooleanDefaults[key] == true))
                    editor.remove(backupKey)
                }
            }
            editor.apply()
            val restoredRenderer = sharedPreferences.getString("video_renderer", "software") ?: "software"
            refreshVideoPreferencesUI(restoredRenderer)
        }
    }

    private fun refreshVideoPreferencesUI(rendererValue: String) {
        val sharedPreferences = preferenceManager.sharedPreferences
        findPreference<ListPreference>("video_renderer")?.value = rendererValue
        findPreference<ListPreference>("video_internal_resolution")?.value =
            sharedPreferences?.getString("video_internal_resolution", "1") ?: "1"
        findPreference<ListPreference>("video_filtering")?.value =
            sharedPreferences?.getString("video_filtering", "none") ?: "none"
        findPreference<SwitchPreference>("enable_threaded_rendering")?.isChecked =
            sharedPreferences?.getBoolean("enable_threaded_rendering", true) ?: true
        onRendererPreferenceChanged(rendererValue)
    }

    private fun updateDsiCameraImagePreference(preference: StoragePickerPreference, dsiCameraSourceValue: String) {
        val newSource = enumValueOfIgnoreCase<DSiCameraSourceType>(dsiCameraSourceValue)
        preference.isEnabled = newSource == DSiCameraSourceType.STATIC_IMAGE
    }

    override fun getTitle(): String {
        return getString(R.string.category_video)
    }
}
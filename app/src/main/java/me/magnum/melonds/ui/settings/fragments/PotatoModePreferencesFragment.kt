package me.magnum.melonds.ui.settings.fragments

import android.os.Bundle
import androidx.preference.SwitchPreference
import dagger.hilt.android.AndroidEntryPoint
import me.magnum.melonds.R
import me.magnum.melonds.ui.settings.PreferenceFragmentTitleProvider

// PixelDs 1.03: Mode Kentang punya layar sendiri di daftar Settings utama
// (dulu toggle di dalam layar Video). Key preferensi tetap "potato_mode"
// supaya setting pengguna yang sudah nyala tidak hilang.
@AndroidEntryPoint
class PotatoModePreferencesFragment : BasePreferenceFragment(), PreferenceFragmentTitleProvider {

    // Mode Kentang — preset sekali ketuk untuk HP kentang.
    // Hanya menulis key preferensi yang sudah ada (tidak ada setting baru di core).
    // Nilai lama dibackup ke key potato_mode_backup_* dan dikembalikan saat dimatikan.
    // Yang disentuh preset ini:
    //  - video_renderer -> opengl (paling cepat untuk game 3D; CPU sudah sibuk dengan
    //    interpreter di 32-bit, jadi render 3D dilempar ke GPU; renderer ketiga
    //    JANGAN dipakai — sudah tidak ditawarkan di UI sejak 1.03)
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
        setPreferencesFromResource(R.xml.pref_potato_mode, rootKey)

        val potatoModePreference = findPreference<SwitchPreference>("potato_mode")!!
        potatoModePreference.setOnPreferenceChangeListener { _, newValue ->
            onPotatoModeChanged(newValue as Boolean)
            true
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
        }
        // Layar Video membaca ulang nilai dari SharedPreferences saat dibuka,
        // jadi tidak ada UI yang perlu di-refresh dari sini.
    }

    override fun getTitle(): String {
        return getString(R.string.potato_mode)
    }
}

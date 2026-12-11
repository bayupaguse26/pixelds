# PixelDs (fork of melonDS Android port)

> PixelDs adalah rebrand dari [melonDS Android](https://github.com/rafaelvcaetano/melonDS-android) (port Android dari [melonDS](https://melonds.kuribo64.net/), emulator DS dan DSi). Kode asli tetap milik penulis upstream dan dilisensikan GPL-3.0 (lihat `LICENSE`). Perubahan di fork ini: nama aplikasi dan applicationId (`com.pixelnusa.pixelds`), ikon burung hantu bermahkota, fitur analog kanan gamepad sebagai kamera (drag layar sentuh, bisa dimatikan di Pengaturan > Input), minSdk 24 (Android 7.0 — API 23 tidak bisa karena renderer melonDS memakai fungsi OpenGL ES 3.2 seperti glFramebufferTexture, glColorMaski dan glTexBuffer, yang simbolnya baru ada di libGLESv3.so mulai API 24), semua 4 ABI (armeabi-v7a, arm64-v8a, x86, x86_64) dalam satu APK, dan "Mode Kentang" (entri sendiri di daftar Pengaturan; sekali ketuk: resolusi 1x, renderer OpenGL, tanpa filter, audio paling ringan, rewind mati; mematikan Mode Kentang mengembalikan pengaturan sebelumnya). Catatan jujur: di perangkat 32-bit tidak ada JIT — emulator jalan dengan interpreter, jadi game 3D akan lambat dan banyak yang tidak playable; game 2D berpeluang mencapai ~30fps dengan Mode Kentang. Renderer tetap butuh OpenGL ES 3.2.

## Versi 1.03 — toggle kelihatan, Compute dihapus, Mode Kentang sendiri (2026-12-11)

- `versionName` 1.03, `versionCode` 43. Update menimpa 1.02 tanpa uninstall (keystore persisten sama).
- **Bug toggle diperbaiki**: di layar System, switch "Enable JIT" / "Sync RTC on resume" (dan semua toggle SwitchPreference lain) tidak pernah berubah visual antara ON/OFF — thumb putih tetap di kiri, track tetap gelap; satu-satunya penanda ON adalah ripple kartu yang kebetulan masih terlihat. Akar masalah: gaya `Preference.Switch.Settings` parent-nya `Preference.SwitchPreferenceCompat`, sehingga widget yang ter-inflate adalah SwitchCompat — tapi `SwitchPreference` hanya men-sync `android.widget.Switch` (cek `instanceof Switch`), jadi switch tidak pernah di-sync. Sekarang parent-nya gaya framework `Preference.SwitchPreference`, plus gaya switch eksplisit (`switchStyle` + `android:switchStyle` di `AppTheme.Settings`, tint `res/color/switch_thumb_tint.xml` + `switch_track_tint.xml`): ON = thumb di kanan + track lime, OFF = thumb di kiri + track abu-abu. Berlaku untuk semua toggle di Settings.
- **Compute dihapus dari UI**: pilihan Renderer tinggal Software dan OpenGL (dihapus dari `video_renderer_options`/`video_renderer_values` di values + 4 locale). Kode native ComputeRenderer dan enum `VideoRenderer.COMPUTE` tetap ada. Pengguna lama yang menyimpan "compute" dimigrasikan ke OpenGL — permanen saat layar Video dibuka (`VideoPreferencesFragment`), dan jalur baca emulator dimigrasikan di `SharedPreferencesSettingsRepository.getVideoRenderer()` sebagai pengaman.
- **Mode Kentang pindah ke layar sendiri**: entri "Mode Kentang" di daftar Settings utama (sejajar Video), membuka layar sendiri berisi toggle + penjelasan. Key tetap `potato_mode` (setting lama tidak hilang), logika backup/restore pindah utuh ke `PotatoModePreferencesFragment`; toggle dihapus dari layar Video.

## Versi 1.02 — update APK tanpa uninstall (2026-12-11)

- `versionName` 1.02, `versionCode` 42.
- Build debug GitHub Actions sekarang memakai **satu keystore debug persisten yang di-commit di repo**: `app/debug.keystore` (alias `androiddebugkey`, password standar debug `android`). Sebelumnya tiap build memakai debug keystore ephemeral milik runner GitHub Actions (beda tiap build), jadi signature APK berubah dan Android memaksa uninstall dulu sebelum install build baru. Mulai build ini signature selalu sama — **update APK berikutnya bisa install menimpa APK lama tanpa uninstall**.
- **Tidak ada langkah tambahan untuk Roger**: keystore sudah ada di repo dan Gradle sudah dikonfigurasi (`signingConfigs.debug` di `app/build.gradle.kts`); workflow tidak berubah (tetap `./gradlew :app:assembleGitHubNightlyDebug`).
- Catatan jujur: ini keystore **DEBUG saja, bukan untuk Play Store release**. Kalau nanti mau rilis ke Play Store, butuh keystore release terpisah (jangan pakai keystore ini).

## Bug OpenGL + restyle Midnight Lime penuh (2026-12-11)

- **Bug OpenGL diperbaiki** (`app/src/main/cpp/MelonInstance.cpp`, fungsi `updateRenderer()`): `GLRenderer::New()` mengompilasi 11 shader sekaligus saat dibuat — satu saja gagal, ia return `nullptr`, dan kode lama diam-diam memasang Software renderer sementara setting tetap tertulis OpenGL (plus dua `static_cast<GLRenderer&>` di atas objek `SoftRenderer` = undefined behavior). `ComputeRenderer::New()` tidak mengompilasi shader saat dibuat, makanya Compute work dan OpenGL tidak. Sekarang hasil `New()` ditampung dulu; kalau null, renderer lama yang masih jalan dipertahankan dan error dicatat ke logcat (`Failed to create requested 3D renderer (renderer=1)...`). Kalau OpenGL tetap tidak jalan di HP tertentu, cek logcat: `adb logcat | grep -i "Failed to create requested\|failed to compile"` — baris `failed to compile ... shader` menyebut shader + pesan error driver yang gagal.
- **Bukan bug (hasil penyelidikan)**: label OpenGL/Compute tidak tertukar (array label cocok dengan values di semua locale, enum Kotlin dan C++ sama: Software=0, OpenGL=1, Compute=2, JNI tanpa remap); preset Mode Kentang tersimpan dan terbaca core dengan benar (berlaku live dari pause menu maupun saat game berikutnya dibuka); resolusi maks 8x, "10x" tidak ada di aplikasi — dropdown tetap menampilkan semua pilihan sampai 8x, yang dipakai adalah nilai yang terpilih (1x saat Mode Kentang ON).
- **Restyle penuh Midnight Lime** (navy #0A0F16 + lime #A3E635, tampil beda dari melonDS asli): header daftar ROM yang tadinya merah kini navy dengan garis aksen lime (penyebab merah: palet Compose di `ui/theme/Colors.kt` masih hardcode merah `#F44336`, tidak membaca `colors.xml` — sudah diganti ke Midnight Lime, termasuk tema gelap); layar Settings + Video kini selalu navy gelap + kartu preferensi + dialog navy/lime (tema baru `AppTheme.Settings` hanya untuk `SettingsActivity`, daftar ROM & emulator tetap ikut pengaturan tema aplikasi); divider dan ikon gear daftar ROM ikut tema. Kontras teks dihitung di atas standar WCAG AA. Catatan: layar Settings sengaja selalu gelap walau tema aplikasi Light — kalau mau ikut terang/gelap lagi, hapus satu baris `android:theme` di manifest untuk `SettingsActivity`.

## Multiplayer Online — STATUS: RENCANA, BELUM DIIMPLEMENTASIKAN (per 2026-12-11)

> Rencana fitur (bukan yang sudah jadi): Host/Join dari Pengaturan > Multiplayer. Jalur utama hotspot + IP LAN; online via IP publik + port-forward 7064; discovery LAN otomatis (port discovery 7063, port LAN 7064). Kode JNI/bridge, UI, dan entri Pengaturan untuk fitur ini **belum ada** di source ini — verifikasi 2026-12-11 menemukan file `MultiplayerManager.kt`, `MultiplayerPreferencesFragment.kt`, dan `pref_multiplayer.xml` belum dibuat, dan belum ada fungsi `multiplayer*` di `MelonEmulator.kt`/`MelonDSAndroidJNI.cpp`.

Cara tes (2 HP, kalau fitur sudah jadi dan sudah di-build):
1. HP 1 (Host): buka game yang sama di kedua HP, nyalakan hotspot di HP 1, HP 2 sambung ke hotspot itu; di HP 1 buka Pengaturan > Multiplayer > Host.
2. HP 2 (Join): Pengaturan > Multiplayer > Join — pilih sesi yang muncul otomatis (discovery LAN), atau isi IP HP 1 secara manual.
3. Main bersama; kalau tidak ketemu, cek kedua HP satu jaringan, matikan VPN, dan pastikan port 7064 tidak diblokir. Untuk online beda jaringan: Host pakai IP publik + port-forward 7064 di router.

Keterbatasan jujur: koneksi 2 HP **belum pernah dites di sini** (butuh 2 HP + jaringan yang sama — tugas Roger); build APK **tidak bisa dilakukan di sini** (tanpa Android SDK; Roger build lewat GitHub Actions seperti biasa).

# melonDS Android port
Android port of [melonDS](https://melonds.kuribo64.net/), a DS and DSi emulator.

[<img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" alt="Get it on Google Play" height="80">](https://play.google.com/store/apps/details?id=me.magnum.melonds&pcampaignid=pcampaignidMKT-Other-global-all-co-prtnr-py-PartBadge-Mar2515-1)[<img src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" alt="Get it on GitHub" height="80">](https://github.com/rafaelvcaetano/melonDS-android/releases/latest)

|Rom List|Dark Theme|Pocket Physics|Layout Editor|
|---|---|---|---|
|![Screenshot 1](./.github/images/screenshot_mobile0.png)|![Screenshot 2](./.github/images/screenshot_mobile1.png)|![Screenshot 3](./.github/images/screenshot_mobile2.png)|![Screenshot 4](./.github/images/screenshot_mobile3.png)|

# Missing Features
*  Local Multiplayer
*  DSi SD card support
*  Customizable button skins
*  More display filters

# Performance
Performance is solid on 64 bit devices with thread rendering and JIT enabled, and should run at full speed on flagship devices. Performance on older devices, specially
32 bit devices, is very poor due to the lack of JIT support.

# Integration with third-party frontends
It's possible to launch melonDS from third part frontends. For that, you will need to have the ROMs you want to launch already scanned by melonDS. Then, you can configure your
third-party frontend with the following configuration:
*  Package name: `me.magnum.melonds`
*  Activity name: `me.magnum.melonds.ui.emulator.EmulatorActivity`
*  Parameters (choose one):
    * Intent data (preferred) - a URI of the NDS ROM (ZIP and 7z files are supported). Ensure [read permission is granted](https://developer.android.com/reference/android/content/Intent#FLAG_GRANT_READ_URI_PERMISSION)
    * `uri` (deprecated) - a string with the [SAF](https://developer.android.com/guide/topics/providers/create-document-provider) URI of the NDS ROM (ZIP and 7z files are supported)
    * `PATH` (deprecated) - a string with the absolute path to the NDS ROM (ZIP and 7z files are supported)

### Pegasus metadata files
* [melonds.metadata.txt](./.github/pegasus/melonds.metadata.txt) 
* [melonds-nightly.metadata.txt](./.github/pegasus/melonds-nightly.metadata.txt) 

### Info regarding save files
When launching ROMs from third-party frontends, if melonDS hasn't scanned that particular ROM previously, it won't be able to create the save file next to the ROM file if the
option "Save next to ROM file" is enabled in the settings or the save file directory is not set. Instead, melonDS will create a save file in
`Android/data/me.magnum.melonds/files/saves`

# Nightly Builds

To have access to the latest changes, you can install nightly builds that you can find [here](https://github.com/rafaelvcaetano/melonDS-android/releases/tag/nightly-release).

Be aware that these builds can contain more bugs than usual and you may need to clear your app data to get it to work properly after updates.

# Building
To build the project you will need Android SDK, NDK and CMake.

## Build steps:
1.  Clone the project, including submodules with:
    
    `git clone --recurse-submodules https://github.com/rafaelvcaetano/melonDS-android.git`
2.  Install the Android SDK, NDK and CMake
3.  Build with:
    1.  Unix: `./gradlew :app:assembleGitHubProdDebug`
    2.  Windows: `gradlew.bat :app:assembleGitHubProdDebug`
4.  The generated APK can be found at `app/gitHubProd/debug`

If you want to create a release build, you will need to modify your `local.properties` file to include the following fields:  
*  `MELONDS_KEYSTORE=<path_to_your_keystore>`
*  `MELONDS_KEYSTORE_PASSWORD=<keystore_password>`
*  `MELONDS_KEY_ALIAS=<name_of_your_key_alias>`
*  `MELONDS_KEY_PASSWORD=<key_alias_password>`

object AppConfig {
    const val compileSdkVersion = 37
    const val targetSdkVersion = compileSdkVersion
    // PixelDs: minSdk 23 (Android 6.0) — ini batas terendah yang jujur untuk proyek ini.
    // Android 5.0 (API 21) TIDAK bisa: library AndroidX yang dipakai di katalog ini
    // (core-ktx 1.19.0, appcompat 1.8.0, room 2.8.4, work 2.11.2, lifecycle 2.11.0,
    // material 1.14.0, camera 1.6.1, compose ui 1.10.0, activity/fragment/window, dll.)
    // mendeklarasikan minSdk 23 di manifest mereka (dicek langsung dari AAR di Maven).
    // minSdk 21 akan gagal di manifest merger. Supaya bisa API 21, semua library itu
    // harus di-downgrade ke versi lama (2024 ke bawah) — restrukturisasi besar, bukan
    // sekadar ubah angka. AGP 9.3 sendiri tidak memaksakan batas minSdk; batasnya
    // datang dari library. NDK 28 sendiri masih mendukung API 21, jadi sisi native
    // bukan masalah.
    const val minSdkVersion = 23
    const val ndkVersion = "28.0.13004108"

    const val versionCode = 41
    const val versionName = "2.0.1"
}
object AppConfig {
    const val compileSdkVersion = 37
    const val targetSdkVersion = compileSdkVersion
    // PixelDs: minSdk 24 (Android 7.0). Dulu 23 (Android 6.0), tapi build gagal
    // di linker: GPU_OpenGL.cpp / GPU3D_OpenGL.cpp / GPU3D_Compute.cpp memakai
    // glFramebufferTexture, glColorMaski dan glTexBuffer — itu fungsi OpenGL ES 3.2,
    // yang simbolnya baru ada di libGLESv3.so mulai API 24 (Android N). Di API 23
    // linker menolak: "undefined symbol". Ini bukan bug kode, melainkan batas
    // platform: renderer melonDS butuh GLES 3.2. Upstream melonDS Android juga
    // minSdk 24 karena alasan yang sama. Android 6.0 tidak bisa tanpa menulis
    // ulang renderer (ganti glColorMaski→glColorMask, glFramebufferTexture→
    // glFramebufferTexture2D, dan hapus compute renderer yang butuh glTexBuffer).
    const val minSdkVersion = 24
    const val ndkVersion = "28.0.13004108"

    const val versionCode = 41
    const val versionName = "2.0.1"
}
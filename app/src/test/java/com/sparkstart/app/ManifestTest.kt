package com.sparkstart.app

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guards the app's privacy promises: offline, no permissions, no backup copies of its data. */
class ManifestTest {
    private val manifest: String by lazy {
        val f = listOf("src/main/AndroidManifest.xml", "app/src/main/AndroidManifest.xml")
            .map(::File).first { it.exists() }
        f.readText()
    }

    @Test
    fun backupIsOff() {
        assertTrue(manifest.contains("android:allowBackup=\"false\""))
        assertFalse(manifest.contains("android:allowBackup=\"true\""))
    }

    @Test
    fun noPermissionsRequested() {
        assertFalse(manifest.contains("<uses-permission"))
        assertFalse(manifest.contains("android.permission.INTERNET"))
    }

    @Test
    fun noUpdaterOrInstallerHooks() {
        assertFalse(manifest.contains("REQUEST_INSTALL_PACKAGES"))
        assertFalse(manifest.contains("<receiver"))
        assertFalse(manifest.contains("<service"))
    }
}

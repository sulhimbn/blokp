package com.example.iurankomplek.export

import android.content.Context
import com.example.iurankomplek.R
import com.example.iurankomplek.model.DataItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SecurityConfigurationTest {

    private val context: Context
        get() = RuntimeEnvironment.getApplication()

    @Test
    fun csvExportNeutralizesSpreadsheetFormulas() {
        val item = DataItem(
            first_name = "@evil",
            last_name = "User",
            email = "+SUM(1+1)",
            alamat = "Jl. Contoh",
            iuran_perwarga = 100000,
            total_iuran_rekap = 1200000,
            jumlah_iuran_bulanan = 100000,
            total_iuran_individu = 100000,
            pengeluaran_iuran_warga = 25000,
            pemanfaatan_iuran = "=cmd|' calc'!A0",
            avatar = "https://example.com/avatar.jpg"
        )

        val result = ReportExporter(context).exportFinancialReport(
            dataItems = listOf(item),
            summaryItems = emptyList(),
            format = ExportFormat.CSV
        )

        assertTrue("CSV export should succeed", result.isSuccess)
        val file = result.getOrNull()?.file ?: return
        val content = file.readText()
        assertTrue("Formula in pemanfaatan should be neutralized", content.contains("'=cmd|' calc'!A0"))
        assertTrue("Formula in email should be neutralized", content.contains("'+SUM(1+1)"))
        assertTrue("Formula in name should be neutralized", content.contains("'@evil User"))
    }

    @Test
    fun pdfExportProducesValidPdf() {
        val item = DataItem(
            first_name = "John",
            last_name = "Doe",
            email = "john@example.com",
            alamat = "Jl. Contoh",
            iuran_perwarga = 100000,
            total_iuran_rekap = 1200000,
            jumlah_iuran_bulanan = 100000,
            total_iuran_individu = 100000,
            pengeluaran_iuran_warga = 25000,
            pemanfaatan_iuran = "Maintenance",
            avatar = "https://example.com/avatar.jpg"
        )

        val result = ReportExporter(context).exportFinancialReport(
            dataItems = listOf(item),
            summaryItems = emptyList(),
            format = ExportFormat.PDF
        )

        assertTrue("PDF export should succeed", result.isSuccess)
        val file = result.getOrNull()?.file ?: return
        assertTrue("PDF should not be empty", file.length() > 0)
        assertTrue("PDF should start with the PDF header", file.readText().startsWith("%PDF"))
    }

    @Test
    fun fileProviderDoesNotExposeWholeCache() {
        val xml = context.resources
            .openRawResource(R.xml.file_provider_paths)
            .bufferedReader()
            .use { it.readText() }

        assertFalse("Cache path must not be exposed", xml.contains("<cache-path"))
        assertTrue("Documents path must remain exposed for reports", xml.contains("Documents/"))
    }

    @Test
    fun networkSecurityConfigHasNoDebugCleartextOrUserCaOverrides() {
        val xml = context.resources
            .openRawResource(R.xml.network_security_config)
            .bufferedReader()
            .use { it.readText() }

        assertFalse("Debug overrides must be removed", xml.contains("<debug-overrides"))
        assertFalse("User-installed CAs must not be trusted", xml.contains("src=\"user\""))
        assertFalse("No placeholder pins", xml.contains("PLACEHOLDER"))

        val productionBlock = xml.substringBefore("</domain-config>")
        assertTrue(productionBlock.contains("api.apispreadsheets.com"))
        assertTrue(productionBlock.contains("cleartextTrafficPermitted=\"false\""))
        assertFalse(productionBlock.contains("cleartextTrafficPermitted=\"true\""))
        assertTrue(productionBlock.contains("sha256/"))
    }

    @Test
    fun manifestHardensExportedComponentsAndBackup() {
        val manifestFile = listOf(
            File("src/main/AndroidManifest.xml"),
            File("app/src/main/AndroidManifest.xml"),
            File("../src/main/AndroidManifest.xml")
        ).first { it.isFile }

        val xml = manifestFile.readText()

        assertTrue("Backup must be disabled", xml.contains("android:allowBackup=\"false\""))
        assertTrue("Cleartext must be disabled in the manifest", xml.contains("android:usesCleartextTraffic=\"false\""))
        assertTrue("Dashboard is the exported launcher", exportedTrue(xml, ".DashboardActivity"))
        assertFalse("MainActivity must not be exported", exportedTrue(xml, ".MainActivity"))
        assertFalse("LaporanActivity must not be exported", exportedTrue(xml, ".LaporanActivity"))
        assertFalse("FileProvider must not be exported", exportedTrue(xml, "androidx.core.content.FileProvider"))
    }

    private fun exportedTrue(xml: String, component: String): Boolean {
        val start = xml.indexOf("android:name=\"$component\"")
        if (start < 0) return false
        val block = xml.substring(start, minOf(xml.length, start + 2000))
        val exported = Regex("android:exported=\"(true|false)\"").find(block)
        return exported?.groupValues?.get(1) == "true"
    }
    @Test
    fun webhookBuildConfigHasNoPlaceholderFallback() {
        val gradle = File("build.gradle").readText()
        assertTrue("BuildConfig.WEBHOOK_SECRET must be configured", gradle.contains("WEBHOOK_SECRET"))
        assertFalse("No placeholder webhook secret in build config", gradle.contains("whsec_placeholder"))

        val constants = File("src/main/java/com/example/iurankomplek/utils/Constants.kt").readText()
        assertFalse("Unused webhook placeholder constant must be removed", constants.contains("WEBHOOK_SECRET_KEY"))

        val util = File("src/main/java/com/example/iurankomplek/utils/WebhookSecurityUtil.kt").readText()
        assertFalse("No hardcoded webhook secret fallback", util.contains("whsec_placeholder_replace_in_production"))
    }

    @Test
    fun certificatePinSetHasNoDuplicateEntries() {
        val xml = context.resources
            .openRawResource(R.xml.network_security_config)
            .bufferedReader()
            .use { it.readText() }
        val productionBlock = xml.substringBefore("</domain-config>")
        assertEquals("Expected exactly one certificate pin", 1, productionBlock.split("<pin ").size - 1)
    }

    @Test
    fun releaseProguardStripsLineNumberMetadata() {
        val proguard = File("proguard-rules.pro").readText()
        assertFalse("Line numbers should not be retained in release", proguard.contains("LineNumberTable"))
        assertFalse("Source file renaming should be removed", proguard.contains("-renamesourcefileattribute"))
    }

}
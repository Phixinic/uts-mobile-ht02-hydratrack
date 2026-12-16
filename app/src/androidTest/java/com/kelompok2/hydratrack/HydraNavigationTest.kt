
package com.kelompok2.hydratrack

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HydraNavigationTest {

    @get:Rule
    val composeTestRule = createEmptyComposeRule()

    private lateinit var scenario: ActivityScenario<MainActivity>

    // Menjalankan Activity setelah test rule aktif
    @Before
    fun setUp() {

        scenario = ActivityScenario.launch(
            MainActivity::class.java
        )

        assertEquals(
            "MainActivity belum berada dalam kondisi aktif",
            Lifecycle.State.RESUMED,
            scenario.state
        )

        composeTestRule.waitForIdle()

        // Menunggu halaman Welcome atau Dashboard
        composeTestRule.waitUntil(timeoutMillis = 15000) {

            val welcomeTersedia = composeTestRule
                .onAllNodesWithText("Lanjutkan sebagai tamu")
                .fetchSemanticsNodes()
                .isNotEmpty()

            val dashboardTersedia = composeTestRule
                .onAllNodesWithContentDescription(
                    "Tambah catatan minum"
                )
                .fetchSemanticsNodes()
                .isNotEmpty()

            welcomeTersedia || dashboardTersedia
        }

        // Masuk sebagai tamu jika halaman Welcome muncul
        val tombolGuest = composeTestRule
            .onAllNodesWithText("Lanjutkan sebagai tamu")
            .fetchSemanticsNodes()

        if (tombolGuest.isNotEmpty()) {

            composeTestRule
                .onNodeWithText("Lanjutkan sebagai tamu")
                .performClick()
        }

        // Memastikan Dashboard siap sebelum pengujian
        composeTestRule.waitUntil(timeoutMillis = 15000) {

            composeTestRule
                .onAllNodesWithContentDescription(
                    "Tambah catatan minum"
                )
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule.waitForIdle()
    }

    // Menutup Activity setelah setiap pengujian
    @After
    fun tearDown() {

        if (::scenario.isInitialized) {
            scenario.close()
        }
    }

    // TC UI-01: Dashboard berhasil dibuka
    @Test
    fun dashboardBerhasilDibuka() {

        composeTestRule
            .onNodeWithText("Pantau hidrasi harianmu")
            .assertIsDisplayed()
    }

    // TC UI-02: Navigasi menuju Records
    @Test
    fun navigasiKeRecords() {

        composeTestRule
            .onNodeWithText("Records")
            .performClick()

        composeTestRule
            .onNodeWithText("Riwayat konsumsi minumanmu")
            .assertIsDisplayed()
    }

    // TC UI-03: Navigasi menuju Analytics
    @Test
    fun navigasiKeAnalytics() {

        composeTestRule
            .onNodeWithText("Analytics")
            .performClick()

        composeTestRule
            .onNodeWithText("Statistik konsumsi minumanmu")
            .assertIsDisplayed()
    }

    // TC UI-04: Navigasi menuju Profile
    @Test
    fun navigasiKeProfile() {

        composeTestRule
            .onNodeWithText("Profile")
            .performClick()

        composeTestRule
            .onNodeWithText("Pengaturan aplikasi HydraTrack")
            .assertIsDisplayed()
    }

    // TC UI-05: Tombol tambah membuka form
    @Test
    fun tombolTambahMembukaForm() {

        composeTestRule
            .onNodeWithContentDescription(
                "Tambah catatan minum"
            )
            .performClick()

        composeTestRule
            .onNodeWithText("Tambah Catatan")
            .assertIsDisplayed()
    }

    // TC UI-06: Kembali dari form ke Dashboard
    @Test
    fun kembaliDariFormKeDashboard() {

        composeTestRule
            .onNodeWithContentDescription(
                "Tambah catatan minum"
            )
            .performClick()

        composeTestRule
            .onNodeWithText("‹ Kembali")
            .performClick()

        composeTestRule
            .onNodeWithText("Pantau hidrasi harianmu")
            .assertIsDisplayed()
    }
}

package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.category.CategoryPagesCatalog
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalDecidelyStrings
import com.example.i18n.stringsFor
import com.example.model.AppLanguage
import com.example.model.ThemeMode
import com.example.ui.screens.GuidesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.DecidelyTheme
import androidx.compose.runtime.CompositionLocalProvider
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppStartupSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `main activity launches and drawable launcher icons resolve`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        assertNotNull(context.getDrawable(R.mipmap.ic_launcher))
        assertNotNull(context.getDrawable(R.mipmap.ic_launcher_round))

        val controller = Robolectric.buildActivity(MainActivity::class.java).create().start().resume()
        val activity = controller.get()
        assertNotNull(activity)
        controller.pause().stop().destroy()
    }

    @Test
    fun `home screen renders cleanly`() {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalAppLanguage provides AppLanguage.EN,
                LocalDecidelyStrings provides stringsFor(AppLanguage.EN)
            ) {
                DecidelyTheme(themeMode = ThemeMode.LIGHT) {
                    HomeScreen(
                        historyEntries = emptyList(),
                        themeMode = ThemeMode.LIGHT,
                        onSelectLanguage = {},
                        onToggleTheme = {},
                        onOpenComparison = {},
                        onOpenCalculator = {},
                        onOpenGuides = { _, _ -> },
                        onAskAi = {},
                        onOpenHistory = {},
                        onExploreAllCompare = {},
                        onExploreAllCalculators = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `education guides screen renders cleanly`() {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalAppLanguage provides AppLanguage.EN,
                LocalDecidelyStrings provides stringsFor(AppLanguage.EN)
            ) {
                DecidelyTheme(themeMode = ThemeMode.LIGHT) {
                    GuidesScreen(
                        selectedCategoryId = "education",
                        initialSearchQuery = "",
                        aiStates = emptyMap(),
                        onSelectCategory = {},
                        onSearchQueryConsumed = {},
                        onOpenCalculator = {},
                        onOpenComparison = {},
                        onAiLanguageModeChange = { _, _ -> },
                        onAiSendMessage = { _, _, _, _ -> },
                        onAiClearChat = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        assertNotNull(CategoryPagesCatalog.byId("education"))
    }
}

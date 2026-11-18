package com.example.joltap

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.compose.ui.graphics.asAndroidBitmap
import android.graphics.Bitmap
import java.io.File
import androidx.test.espresso.Espresso
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JolTapJourneyTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Before fun bringActivityToForeground() {
        // Emulator snapshots may restore the launcher over the activity under test.
        val automation = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().uiAutomation
        automation.executeShellCommand("am start -W --activity-reorder-to-front -n com.example.joltap/.MainActivity").use { descriptor ->
            java.io.FileInputStream(descriptor.fileDescriptor).use { it.readBytes() }
        }
        compose.waitUntil(10_000) { compose.activity.hasWindowFocus() }
    }

    @Test fun registrationValidatesEmailAndPasswordAndKeepsProfileWhenGoingBack() {
        chooseLanguage("ru")
        compose.onNodeWithText("Зарегистрироваться").performScrollTo().performClick()
        compose.onNodeWithText("ДД.ММ.ГГГГ").performScrollTo().performClick()
        compose.onNodeWithTag("calendar_mode").assertIsDisplayed()
        compose.waitUntil(5_000) { !compose.activity.hasWindowFocus() }
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
        compose.waitUntil(5_000) { compose.onAllNodesWithTag("calendar_mode").fetchSemanticsNodes().isEmpty() }
        compose.waitForIdle()
        compose.onNodeWithText("Далее").performScrollTo().performClick()
        compose.onNodeWithText("Введи корректный email").assertExists()
        compose.onNodeWithContentDescription("Email").performTextInput("demo@example.com")
        compose.onNodeWithText("Далее").performScrollTo().performClick()
        compose.onNodeWithText("Шаг 2 из 3").assertExists()
        compose.onNodeWithText("Загрузить фото").performScrollTo().performClick()
        val automation = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().uiAutomation
        automation.waitForIdle(500, 5000)
        automation.executeShellCommand("input keyevent 4").use { descriptor ->
            java.io.FileInputStream(descriptor.fileDescriptor).use { it.readBytes() }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Шаг 2 из 3").assertExists()
        compose.onNodeWithText("Пропустить").performScrollTo().performClick()
        compose.onNodeWithText("Создать аккаунт").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Пароль").performTextInput("DemoPass123!")
        compose.onNodeWithContentDescription("Повтори пароль").performTextInput("Different!")
        compose.onNodeWithText("Создать аккаунт").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Повтори пароль").performTextClearance()
        compose.onNodeWithContentDescription("Повтори пароль").performTextInput("DemoPass123!")
        compose.onNodeWithText("Создать аккаунт").assertIsEnabled()
        compose.onNodeWithText("‹").performScrollTo().performClick()
        compose.onNodeWithText("‹").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Email").assertTextContains("demo@example.com")
        compose.onNodeWithText("Далее").performScrollTo().performClick()
        compose.onNodeWithText("Пропустить").performScrollTo().performClick()
        compose.onNodeWithText("Создать аккаунт").performScrollTo().performClick()
        compose.onNodeWithText("Форма заполнена").assertExists()
        compose.onNodeWithText("Ко входу").performClick()
        compose.onNodeWithTag("sign_in").assertExists()
    }

    @Test fun launchShowsLoginAndCatalogRemainsInSettings() {
        compose.onNodeWithTag("sign_in").assertExists()
        compose.onNodeWithTag("group_0").assertDoesNotExist()
        chooseLanguage("en")
        compose.onNodeWithTag("sign_in").performScrollTo().performClick()
        compose.onNodeWithText("Enter a valid email and a password").assertExists()
        compose.onNodeWithContentDescription("Email").performTextInput("demo@example.com")
        compose.onNodeWithContentDescription("Password").performTextInput("DemoPass123!")
        compose.onNodeWithTag("sign_in").performScrollTo().performClick()
        compose.onNodeWithText("This feature will be available after connecting authentication.").assertExists()
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithText("Forgot password?").performScrollTo().performClick()
        compose.onNodeWithText("This feature will be available after connecting authentication.").assertExists()
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithTag("settings").performScrollTo().performClick()
        compose.onNodeWithTag("open_catalog").performScrollTo().performClick()
        compose.onNodeWithTag("group_0").assertExists()
        Espresso.pressBack()
        compose.waitForIdle()
        compose.onNodeWithTag("open_catalog").assertExists()
        Espresso.pressBack()
        compose.waitForIdle()
        compose.onNodeWithTag("sign_in").assertExists()
    }

    private fun openGroup(index: Int) {
        chooseLanguage("en")
        compose.onNodeWithTag("settings").performScrollTo().performClick()
        compose.onNodeWithTag("open_catalog").performScrollTo().performClick()
        compose.onNodeWithTag("group_$index").performScrollTo().performClick()
    }

    @Test fun dialogsValidateAndDismissAndSheetActionsWork() {
        openGroup(11)
        compose.onNodeWithText("Delete route").performScrollTo().performClick()
        compose.onNodeWithText("Delete route?").assertExists()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Delete route?").assertDoesNotExist()
        compose.onNodeWithText("Delete route").performScrollTo().performClick()
        compose.onNodeWithText("Delete", useUnmergedTree = true).performClick()
        compose.onNodeWithText("Demo route deleted").assertExists()
        compose.onNodeWithText("New route").performScrollTo().performClick()
        compose.onNodeWithText("Create").performClick()
        compose.onNodeWithText("Enter a name").assertExists()
        compose.onNodeWithContentDescription("Route name").performTextInput("Weekend walk")
        compose.onNodeWithText("Create").performClick()
        compose.onNodeWithText("Draft: Weekend walk · demo").assertExists()
        compose.onNodeWithText("Actions").performScrollTo().performClick()
        compose.onNodeWithText("Save").performClick()
        compose.onNodeWithText("Save · demo").assertExists()
    }

    @Test fun routeCanExpandSaveFollowRateAndCommentLocally() {
        openGroup(16)
        compose.onNodeWithText("Show all 7 stops").performScrollTo().performClick()
        compose.onNodeWithText("Collapse").assertExists()
        compose.onNodeWithText("Follow route").performScrollTo().performClick()
        compose.onNodeWithText("✓ Following").assertExists()
        compose.onNodeWithText("Save route").performScrollTo().performClick()
        compose.onNodeWithText("✓ Saved").assertExists()
        compose.onAllNodesWithText("☆")[4].performScrollTo().performClick()
        compose.onNodeWithText("Your rating · 5").assertExists()
        compose.onNodeWithContentDescription("Write a comment").performScrollTo().performTextInput("Route test comment")
        compose.onNodeWithText("Add").performScrollTo().performClick()
        compose.onNodeWithText("Route test comment").assertExists()
        compose.onNodeWithText("Add").assertIsNotEnabled()
    }

    @Test fun postCanSaveLikeAndCommentLocally() {
        openGroup(15)
        compose.onAllNodesWithText("Save")[0].performScrollTo().performClick()
        compose.onNodeWithText("✓ Saved").assertExists()
        compose.onNodeWithText("♡ 128").performScrollTo().performClick()
        compose.onNodeWithText("♥ 129").assertExists()
        compose.onAllNodesWithText("Comments")[0].performScrollTo().performClick()
        compose.onNodeWithText("Add").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Comment").performScrollTo().performTextInput("Post test comment")
        compose.onNodeWithText("Add").performScrollTo().performClick()
        compose.onNodeWithText("Post test comment").assertExists()
        compose.onNodeWithText("Add").assertIsNotEnabled()
    }

    private fun chooseLanguage(code: String) {
        compose.onNodeWithTag("settings").performScrollTo().performClick()
        compose.onNodeWithTag("language_" + code).performScrollTo().performClick()
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    @Test fun everyComponentGroupOpensInEveryLanguageAndTheme() {
        listOf("ru", "kk", "en").forEach { language ->
            chooseLanguage(language)
            listOf("light", "dark").forEach { theme ->
                compose.onNodeWithTag("settings").performScrollTo().performClick()
                compose.onNodeWithTag("theme_" + theme).performScrollTo().performClick()
                compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
                compose.waitForIdle()
                compose.onNodeWithTag("settings").performScrollTo().performClick()
                compose.onNodeWithTag("open_catalog").performScrollTo().performClick()
                val image = compose.onRoot().captureToImage().asAndroidBitmap()
                File(compose.activity.getExternalFilesDir(null), "catalog_${language}_${theme}.png").outputStream().use {
                    image.compress(Bitmap.CompressFormat.PNG, 100, it)
                }
                repeat(24) { index ->
                    compose.onNodeWithTag("group_" + index).performScrollTo().performClick()
                    if (index >= 17 || index == 3) {
                        val shot = compose.onRoot().captureToImage().asAndroidBitmap()
                        File(compose.activity.getExternalFilesDir(null), "group_${index}_${language}_${theme}.png").outputStream().use {
                            shot.compress(Bitmap.CompressFormat.PNG, 100, it)
                        }
                    }
                    compose.onNodeWithTag("catalog_back").assertExists().performScrollTo().performClick()
                }
                Espresso.pressBack()
                compose.waitForIdle()
                Espresso.pressBack()
                compose.waitForIdle()
            }
        }
    }


    @Test fun composerPublishesOnlyWithContentAndClearsDraft() {
        openGroup(18)
        compose.onNodeWithTag("composer_expand").performScrollTo().performClick()
        compose.onNodeWithTag("composer_publish").assertIsNotEnabled()
        compose.onNodeWithTag("composer_text").performTextInput("Weekend route")
        compose.onNodeWithTag("composer_publish").performScrollTo().performClick()
        compose.onNodeWithTag("composer_success").assertExists()
        compose.onNodeWithTag("composer_expand").performScrollTo().performClick()
        compose.onNodeWithTag("composer_text").assertTextContains("")
        compose.onNodeWithTag("composer_publish").assertIsNotEnabled()
    }

    @Test fun ranksUseCurrentTierAndHandleNoRank() {
        openGroup(20)
        compose.onNodeWithTag("rank_summary").assertTextEquals("320 points · 28% of current tier")
        compose.onNodeWithText("+200").performScrollTo().performClick()
        compose.onNodeWithTag("rank_summary").assertTextEquals("520 points · 4% of current tier")
        compose.onNodeWithText("No rank").performScrollTo().performClick()
        compose.onNodeWithTag("rank_summary").assertTextEquals("Publish your first route to start")
        compose.onNodeWithText("Reset").performScrollTo().performClick()
        compose.onNodeWithTag("rank_summary").assertTextEquals("320 points · 28% of current tier")
    }

    @Test fun bottomNavigationClosesCreationMenuAndSelectsProfile() {
        openGroup(17)
        compose.onNodeWithTag("nav_create").performScrollTo().performClick()
        compose.onNodeWithText("Create route").assertExists()
        Espresso.pressBack()
        compose.onNodeWithText("Create route").assertDoesNotExist()
        compose.onNodeWithTag("nav_4").performClick().assertIsSelected()
        compose.onNodeWithText("3").assertDoesNotExist()
        compose.onNodeWithTag("nav_create").performClick()
        compose.onNodeWithText("Post").performClick()
        compose.onNodeWithText("Selected: Post").assertExists()
    }

    @Test fun recommendationsAndFiltersToggle() {
        openGroup(19)
        compose.onNodeWithTag("user_follow_0").performScrollTo().performClick()
        compose.onNodeWithText("✓ Following").assertExists()
        compose.onNodeWithText("24 routes · 1240 followers · 129 following").assertExists()
        compose.onNodeWithTag("catalog_back").performScrollTo().performClick()
        compose.onNodeWithTag("group_22").performScrollTo().performClick()
        compose.onNodeWithTag("feed_filter_2").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithTag("filter_result").assertTextEquals("Selected: Friends")
    }


    @Test fun archetypeSelectionActivationRemovalAndEmptyState() {
        openGroup(23)
        compose.onNodeWithTag("archetype_1").performScrollTo().performClick().assertIsSelected()
        // Normalize persisted demo state before verifying selection versus activation.
        val active = androidx.compose.ui.test.SemanticsMatcher.expectValue(
            androidx.compose.ui.semantics.SemanticsProperties.StateDescription, "Active in profile")
        if(compose.onAllNodes(hasTestTag("archetype_1") and active).fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithTag("archetype_apply").performScrollTo().performClick()
        }
        compose.onNodeWithTag("archetype_apply").performScrollTo().performClick()
        compose.onNodeWithTag("archetype_1").assert(active)
        compose.onNodeWithTag("archetype_2").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithTag("archetype_1").assert(active)
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("archetype_1").assert(active)
        compose.onNodeWithTag("archetype_apply").performScrollTo().performClick()
        compose.onNodeWithTag("archetype_2").assert(active)
        compose.onNodeWithTag("archetype_apply").performClick()
        compose.onNodeWithTag("archetype_message").assertTextEquals("Archetype removed from profile")
        compose.onNodeWithTag("archetype_0").performScrollTo().performTouchInput { swipeLeft() }
        compose.onNodeWithTag("archetype_swipe_action").performScrollTo().performClick()
        compose.onNodeWithTag("archetype_0").assert(active)
        compose.onNodeWithTag("archetype_empty_toggle").performScrollTo().performClick()
        compose.onNodeWithText("No archetypes unlocked yet").assertExists()
        compose.onNodeWithText("Find travellers").performScrollTo().performClick()
        compose.onNodeWithTag("user_follow_0").assertExists()
        Espresso.pressBack()
        compose.onNodeWithText("No archetypes unlocked yet").assertExists()
    }

    @Test fun undoNoticeRestoresAndQueueIsBounded() {
        openGroup(10)
        compose.onNodeWithText("Route removed").performScrollTo().performClick()
        compose.onNodeWithText("Undo").performScrollTo().performClick()
        compose.onNodeWithText("Route restored").assertExists()
        repeat(4) { compose.onAllNodesWithText("Something went wrong")[0].performScrollTo().performClick() }
        compose.onAllNodesWithContentDescription("Close").assertCountEquals(3)
        compose.onAllNodesWithContentDescription("Close")[0].performScrollTo().performClick()
        compose.onAllNodesWithContentDescription("Close").assertCountEquals(2)
    }

    @Test fun calendarSelectsYearDateAndClears() {
        openGroup(1)
        compose.onNodeWithText("DD.MM.YYYY").performScrollTo().performClick()
        compose.onNodeWithTag("calendar_mode").performClick()
        val year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) - 20
        compose.onNodeWithText(year.toString()).performClick()
        compose.onNodeWithText("14", useUnmergedTree=true).performClick()
        compose.onNodeWithTag("calendar_done").performClick()
        val month = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1
        val expected = String.format(java.util.Locale.ROOT, "14.%02d.%04d", month, year)
        compose.onNodeWithText(expected).assertExists().performClick()
        compose.onNodeWithText("Clear").performClick()
        compose.onNodeWithText("DD.MM.YYYY").assertExists()
    }

    @Test fun unicodeInputAndDraftSurviveRecreation() {
        openGroup(11)
        val route = "Прогулка — Алматы, Ә Ғ Қ Ң Ө Ұ Ү Һ І"
        compose.onNodeWithText("New route").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Route name").performTextInput(route)
        compose.onNodeWithContentDescription("Description").performTextInput("Русский текст и қазақша мәтін")
        compose.activityRule.scenario.recreate()
        compose.onNodeWithContentDescription("Route name").assertTextContains(route)
        compose.onNodeWithContentDescription("Description").assertTextContains("Русский текст и қазақша мәтін")
        compose.onNodeWithText("Create").performClick()
        compose.onNodeWithText("Draft: $route · demo").assertExists()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Draft: $route · demo").assertExists()
        compose.onNodeWithText("New route").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Route name").assertTextContains(route)
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithTag("catalog_back").performScrollTo().performClick()
        compose.onNodeWithTag("group_18").performScrollTo().performClick()
        compose.onNodeWithTag("composer_expand").performScrollTo().performClick()
        compose.onNodeWithTag("composer_text").performTextInput("Путешествие в Алматы. Қазақша мәтін!")
        compose.onNodeWithTag("composer_text").assertTextContains("Путешествие в Алматы. Қазақша мәтін!")
        compose.onNodeWithTag("composer_publish").performScrollTo().performClick()
        compose.onNodeWithTag("composer_success").assertExists()
    }

    @Test fun settingsSurviveActivityRecreation() {
        chooseLanguage("en")
        compose.onNodeWithTag("settings").performScrollTo().performClick()
        compose.onNodeWithTag("theme_dark").performScrollTo().performClick()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("language_en").assertIsSelected()
        compose.onNodeWithTag("theme_dark").assertIsSelected()
    }
}

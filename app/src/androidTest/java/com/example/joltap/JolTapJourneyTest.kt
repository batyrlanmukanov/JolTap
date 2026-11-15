package com.example.joltap

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.compose.ui.graphics.asAndroidBitmap
import android.graphics.Bitmap
import java.io.File
import androidx.test.espresso.Espresso
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JolTapJourneyTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun registrationValidatesEmailAndPasswordAndKeepsProfileWhenGoingBack() {
        chooseLanguage("ru")
        compose.onNodeWithText("Зарегистрироваться").performScrollTo().performClick()
        compose.onNodeWithText("ДД.ММ.ГГГГ").performScrollTo().performClick()
        Espresso.pressBack()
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
                repeat(17) { index ->
                    compose.onNodeWithTag("group_" + index).performScrollTo().performClick()
                    compose.onNodeWithTag("catalog_back").assertExists().performScrollTo().performClick()
                }
                Espresso.pressBack()
                compose.waitForIdle()
                Espresso.pressBack()
                compose.waitForIdle()
            }
        }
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

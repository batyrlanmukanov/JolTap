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

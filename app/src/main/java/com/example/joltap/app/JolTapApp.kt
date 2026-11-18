package com.example.joltap.app
import android.content.Context
import android.view.ContextThemeWrapper
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Modifier
import com.example.joltap.R
import com.example.joltap.core.i18n.*
import com.example.joltap.core.settings.*
import com.example.joltap.core.design.JolTapPalette
import com.example.joltap.core.ui.Page
import com.example.joltap.feature.auth.*
import com.example.joltap.feature.catalog.ComponentCatalog
import com.example.joltap.feature.catalog.ArchetypesPanel
import java.util.Locale
@Composable fun JolTapApp() {
 val context = LocalContext.current
 val configuration = LocalConfiguration.current
 val store = remember { context.getSharedPreferences("joltap_preferences", Context.MODE_PRIVATE) }
 var language by remember { mutableStateOf(store.getString("language", configuration.locales[0].language.takeIf { it in listOf("ru", "kk", "en") } ?: "en")!!) }
 var theme by remember { mutableStateOf(store.getString("theme", "system")!!) }
 val prefs = AppPreferences(language, theme, { language = it; store.edit().putString("language", it).apply() }, { theme = it; store.edit().putString("theme", it).apply() })
 val dark = when(theme) { "dark" -> true; "light" -> false; else -> isSystemInDarkTheme() }
 val localized = remember(context, configuration, language) { ContextThemeWrapper(context, R.style.Theme_JolTap).apply { applyOverrideConfiguration(Configuration(configuration).apply { setLocale(Locale.forLanguageTag(language)) }) } }
 val strings = remember(localized) { UiStrings(localized.resources) }
 var screen by rememberSaveable { mutableStateOf("login") }
 var settingsOrigin by rememberSaveable { mutableStateOf("login") }
 BackHandler(screen != "login") { screen = when(screen) { "settings" -> settingsOrigin; "catalog", "archetypes" -> "settings"; else -> "login" } }
 CompositionLocalProvider(LocalContext provides localized, LocalConfiguration provides localized.resources.configuration, LocalUiStrings provides strings, LocalPreferences provides prefs) {
  SideEffect {
   (context as? androidx.activity.ComponentActivity)?.let { activity ->
    androidx.core.view.WindowCompat.getInsetsController(activity.window, activity.window.decorView).apply {
     isAppearanceLightStatusBars = !dark
     isAppearanceLightNavigationBars = !dark
    }
   }
  }
  JolTapPalette(dark) {
   when(screen) {
    "settings" -> Page {
     TextButton({ screen = settingsOrigin }) { Text(strings[R.string.back_action]) }
     Text(strings[R.string.settings], style = MaterialTheme.typography.headlineMedium)
     LanguageSelector()
     Text(strings[R.string.theme])
     listOf("system" to R.string.system_theme, "light" to R.string.light_theme, "dark" to R.string.dark_theme).forEach { (id, label) ->
      FilterChip(theme == id, { prefs.setTheme(id) }, label = { Text(strings[label]) }, modifier = Modifier.testTag("theme_" + id))
     }
     HorizontalDivider()
     Text(strings[R.string.design_preview], style = MaterialTheme.typography.titleMedium)
     Text(strings[R.string.catalog_note])
     OutlinedButton({ screen = "archetypes" }, Modifier.testTag("open_archetypes")) { Text(strings[R.string.archetypes]) }
     OutlinedButton({ screen = "catalog" }, Modifier.testTag("open_catalog")) { Text(strings[R.string.components]) }
    }
    "login" -> LoginScreen(onRegister = { screen = "register" }, onSettings = { settingsOrigin = "login"; screen = "settings" })
    "archetypes" -> Page { TextButton({ screen = "settings" }) { Text(strings[R.string.back_action]) }; ArchetypesPanel() }
    "register" -> RegistrationScreen { screen = "login" }
    else -> ComponentCatalog({ settingsOrigin = "login"; screen = "settings" }, { screen = "login" }, { prefs.setTheme(if(dark) "light" else "dark") })
   }
  }
 }
}

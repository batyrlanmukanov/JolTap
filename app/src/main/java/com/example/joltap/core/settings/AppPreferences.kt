package com.example.joltap.core.settings
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.joltap.R
import com.example.joltap.core.i18n.LocalUiStrings
class AppPreferences(val language: String, val theme: String, val setLanguage: (String) -> Unit, val setTheme: (String) -> Unit)
val LocalPreferences = staticCompositionLocalOf<AppPreferences> { error("Preferences provider is missing") }
@Composable fun LanguageSelector() {
 val prefs = LocalPreferences.current
 val strings = LocalUiStrings.current
 Column {
  Text(strings[R.string.language])
  listOf("ru" to R.string.language_ru, "kk" to R.string.language_kk, "en" to R.string.language_en).forEach { (code, label) ->
   FilterChip(prefs.language == code, { prefs.setLanguage(code) }, label = { Text(strings[label]) }, modifier = Modifier.testTag("language_" + code))
  }
  if (prefs.language == "kk") Text(strings[R.string.kk_pending])
 }
}

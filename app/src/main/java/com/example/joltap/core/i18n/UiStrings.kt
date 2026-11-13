package com.example.joltap.core.i18n
import android.content.res.Resources
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale
class UiStrings(private val resources: Resources) {
    val locale: Locale get() = resources.configuration.locales[0]
    operator fun get(id: Int): String = resources.getString(id)
    fun format(id: Int, vararg args: Any): String = resources.getString(id, *args)
}
val LocalUiStrings = staticCompositionLocalOf<UiStrings> { error("UiStrings provider is missing") }

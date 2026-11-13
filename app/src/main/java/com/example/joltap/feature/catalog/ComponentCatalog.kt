package com.example.joltap.feature.catalog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.joltap.R
import com.example.joltap.core.ui.*
import com.example.joltap.core.i18n.*
@Composable fun ComponentCatalog(onSettings: () -> Unit, onAuth: () -> Unit, toggleTheme: () -> Unit) {
 val strings = LocalUiStrings.current
 var selected by rememberSaveable { mutableIntStateOf(-1) }
 val groups = groupLabels(strings)
 BackHandler(selected >= 0) { selected = -1 }
 Page(selected) {
  Row {
   if(selected >= 0) TextButton({ selected = -1 }, Modifier.testTag("catalog_back")) { Text(strings[R.string.back_action]) }
   Text(strings[R.string.joltap], Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
   TextButton(onSettings, Modifier.testTag("settings")) { Text(strings[R.string.settings]) }
  }
  Text(if(selected < 0) strings[R.string.components] else groups[selected], style = MaterialTheme.typography.headlineMedium)
  if(selected < 0) {
   Text(strings[R.string.catalog_note])
   groups.forEachIndexed { index, label ->
    OutlinedButton({ selected = index }, Modifier.fillMaxWidth().testTag("group_" + index)) { Text(label) }
   }
   TextButton(onAuth, Modifier.testTag("auth_demo")) { Text(strings[R.string.auth_demo]) }
  } else key(selected, strings.locale.language) {
   when(selected) {
    0 -> HeaderDemo(toggleTheme)
    1 -> { var date by rememberSaveable { mutableStateOf("") }; BirthdayField(date) { date = it } }
    2 -> ButtonsDemo()
    3 -> InputsDemo()
    4 -> SelectDemo()
    5 -> ControlsDemo()
    6 -> ChipsDemo()
    7 -> AvatarsDemo()
    8 -> BadgesDemo()
    9 -> TabsDemo()
    10 -> NoticesDemo()
    11 -> ModalsDemo()
    12 -> EmptyDemo()
    13 -> SkeletonDemo()
    14 -> TooltipsDemo()
    15 -> { PostCard(false); PostCard(true) }
    16 -> RouteCard()
   }
  }
 }
}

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
   Text(strings[R.string.joltap], Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
   TextButton(onSettings, Modifier.testTag("settings")) { Text(strings[R.string.settings]) }
  }
  if(selected >= 0) TextButton({ selected = -1 }, Modifier.testTag("catalog_back")) { Text(strings[R.string.back_action]) }
  if(selected != 23) Text(if(selected < 0) strings[R.string.components] else groups[selected], style = MaterialTheme.typography.headlineMedium)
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
    2 -> ButtonsSpecDemo()
    3 -> InputsSpecDemo()
    4 -> SelectDemo()
    5 -> ControlsDemo()
    6 -> ChipsDemo()
    7 -> AvatarsDemo()
    8 -> BadgesSpecDemo()
    9 -> TabsSpecDemo()
    10 -> NoticesSpecDemo()
    11 -> ModalsDemo()
    12 -> EmptyDemo()
    13 -> SkeletonSpecDemo()
    14 -> TooltipsDemo()
    15 -> { PostCard(false); PostCard(true) }
    16 -> RouteCard()
    17 -> BottomNavigationDemo()
    18 -> ComposerDemo()
    19 -> UserCardsDemo()
    20 -> RankProgressDemo()
    21 -> CollectionsDemo()
    22 -> SectionFiltersDemo()
    23 -> ArchetypesPanel()
   }
  }
 }
}

package com.example.joltap.feature.catalog

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.example.joltap.R
import com.example.joltap.core.i18n.LocalUiStrings
import com.example.joltap.core.ui.*

@OptIn(ExperimentalLayoutApi::class)
@Composable fun ArchetypesPanel() {
 val s=LocalUiStrings.current
 val context=LocalContext.current
 val store=remember { context.getSharedPreferences("joltap_demo",Context.MODE_PRIVATE) }
 var active by rememberSaveable {mutableIntStateOf(store.getInt("archetype",0).coerceIn(-1,3))}
 var selected by rememberSaveable {mutableIntStateOf(active.coerceAtLeast(0))}
 var revealed by rememberSaveable {mutableIntStateOf(-1)}
 var empty by rememberSaveable {mutableStateOf(false)}
 var message by rememberSaveable {mutableStateOf("")}
 var destination by rememberSaveable {mutableStateOf("")}
 val names=listOf(R.string.archetype_pioneer,R.string.archetype_wolf,R.string.archetype_food,R.string.archetype_photo)
 val bodies=listOf(R.string.archetype_pioneer_body,R.string.archetype_wolf_body,R.string.archetype_food_body,R.string.archetype_photo_body)
 val glyphs=listOf(JolGlyph.Compass,JolGlyph.Mountain,JolGlyph.Food,JolGlyph.Camera)
 val threshold=with(LocalDensity.current){48.dp.toPx()}
 fun apply(index:Int) {
  active=if(active==index) -1 else index
  store.edit().putInt("archetype",active).apply()
  message=if(active<0)s[R.string.archetype_removed] else s.format(R.string.archetype_changed,s[names[active]])
  revealed=-1
 }
 BackHandler(destination.isNotEmpty() || revealed>=0) {if(destination.isNotEmpty())destination="" else revealed=-1}
 Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
  if(destination.isNotEmpty()) {
   TextButton({destination=""}) {Text(s[R.string.back_action])}
   if(destination=="routes") RouteCard() else UserCardsDemo()
  } else {
   FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalArrangement=Arrangement.spacedBy(8.dp)) {
    Text(s[R.string.archetypes],style=MaterialTheme.typography.titleLarge)
    if(!empty) OutlinedButton({apply(selected)},Modifier.testTag("archetype_apply")) {
     JolIcon(if(active==selected)JolGlyph.Close else JolGlyph.Check,Modifier.size(18.dp));Spacer(Modifier.width(4.dp))
     Text(s[if(active==selected)R.string.archetype_remove else R.string.archetype_change])
    }
   }
   Text(s.format(R.string.archetype_explored,if(empty)0 else 4))
   if(empty) {
    Box(Modifier.fillMaxWidth().height(120.dp),contentAlignment=Alignment.Center) {JolIcon(JolGlyph.Compass,Modifier.size(80.dp),MaterialTheme.colorScheme.primary)}
    Text(s[R.string.archetype_empty],style=MaterialTheme.typography.headlineSmall)
    Text(s[R.string.archetype_empty_body])
    MainButton(s[R.string.archetype_view_routes]) {destination="routes"}
    OutlinedButton({destination="people"},Modifier.fillMaxWidth()) {Text(s[R.string.archetype_find_people])}
    Text(s[R.string.archetype_how],style=MaterialTheme.typography.titleSmall)
    listOf(R.string.archetype_publish,R.string.archetype_travel,R.string.archetype_visit).forEach {Text("• "+s[it])}
   } else {
    Text(s[R.string.archetype_hint],style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    names.forEachIndexed {index,name ->
     Column {
      Surface(shape=RoundedCornerShape(12.dp),color=if(selected==index) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
       tonalElevation=0.dp,shadowElevation=if(selected==index) 3.dp else 1.dp,
       modifier=Modifier.fillMaxWidth().border(if(selected==index)2.dp else 1.dp,if(selected==index)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,RoundedCornerShape(12.dp))
        .pointerInput(index,threshold) {var distance=0f;detectHorizontalDragGestures(onDragStart={distance=0f},onDragEnd={if(distance < -threshold){selected=index;revealed=index}else if(distance>threshold)revealed=-1}) {change,amount->change.consume();distance+=amount}}
        .selectable(selected==index,role=Role.RadioButton){selected=index;revealed=-1}
        .semantics{stateDescription=s[if(active==index)R.string.archetype_active else R.string.archetype_discovered]}.testTag("archetype_$index")) {
       Row(Modifier.padding(16.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(48.dp).background(MaterialTheme.colorScheme.primary,CircleShape),contentAlignment=Alignment.Center) {
         JolIcon(glyphs[index],color=MaterialTheme.colorScheme.onPrimary)
         if(active==index) Box(Modifier.align(Alignment.BottomEnd).size(18.dp).background(MaterialTheme.colorScheme.surface,CircleShape),contentAlignment=Alignment.Center) {JolIcon(JolGlyph.Check,Modifier.size(12.dp),MaterialTheme.colorScheme.primary)}
        }
        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(6.dp)) {
         Text(s[name],style=MaterialTheme.typography.titleSmall)
         Text(s[bodies[index]],style=MaterialTheme.typography.bodyMedium)
        }
       }
      }
      if(revealed==index) TextButton({apply(index)},Modifier.align(Alignment.End).testTag("archetype_swipe_action")) {Text(s[if(active==index)R.string.archetype_remove else R.string.archetype_change])}
     }
    }
   }
   if(message.isNotEmpty()) Text(message,Modifier.semantics{liveRegion=LiveRegionMode.Polite}.testTag("archetype_message"),color=MaterialTheme.colorScheme.primary)
   TextButton({empty=!empty;message=""},Modifier.testTag("archetype_empty_toggle")) {Text(s[if(empty)R.string.sample_restore else R.string.sample_empty])}
  }
 }
}

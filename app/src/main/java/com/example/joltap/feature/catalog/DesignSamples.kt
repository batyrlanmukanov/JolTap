package com.example.joltap.feature.catalog

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.example.joltap.R
import com.example.joltap.core.i18n.LocalUiStrings
import com.example.joltap.core.ui.*
import kotlinx.coroutines.delay

enum class SampleState { Normal, Hover, Pressed, Focus, Disabled, Loading }

@Composable fun JolButton(label:String,modifier:Modifier=Modifier,variant:Int=0,state:SampleState=SampleState.Normal,height:Int=44,onClick:()->Unit) {
 val p=MaterialTheme.colorScheme
 val interaction=remember{MutableInteractionSource()}
 val down by interaction.collectIsPressedAsState()
 val hover by interaction.collectIsHoveredAsState()
 val focus by interaction.collectIsFocusedAsState()
 val pressed=down || state==SampleState.Pressed
 val focused=focus || state==SampleState.Focus
 val hovering=hover || state==SampleState.Hover
 val loading=state==SampleState.Loading
 val enabled=state!=SampleState.Disabled && !loading
 val base=when(variant){1,4->Color.Transparent;2->p.secondaryContainer;3->Color(0xFFF6B448);5->p.error;else->p.primary}
 val ink=when(variant){1,4->p.primary;2->p.onSecondaryContainer;3->Color(0xFF1C1A26);5->p.onError;else->p.onPrimary}
 val fill=if(pressed || hovering) ink.copy(alpha=if(pressed).16f else .08f).compositeOver(base) else base
 val scale by animateFloatAsState(if(pressed).97f else 1f,tween(200),label="button-press")
 val shape=CircleShape
 val outer=if(focused) modifier.border(2.dp,p.primary,shape).padding(4.dp) else modifier.padding(4.dp)
 Button(onClick,outer.heightIn(min=height.dp).scale(scale),enabled=enabled,shape=shape,interactionSource=interaction,
  border=if(variant==1) BorderStroke(1.dp,p.outline) else null,
  colors=ButtonDefaults.buttonColors(containerColor=fill,contentColor=ink,
   disabledContainerColor=if(loading)base else p.onSurface.copy(alpha=.10f),disabledContentColor=if(loading)ink else p.onSurface.copy(alpha=.38f)),
  contentPadding=PaddingValues(horizontal=20.dp,vertical=8.dp)) {
   if(loading) CircularProgressIndicator(Modifier.size(20.dp).semantics{contentDescription=label},color=ink,strokeWidth=2.dp) else Text(label)
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable fun ButtonsSpecDemo() {
 val s=LocalUiStrings.current
 var confirm by remember{mutableStateOf(false)}
 var message by remember{mutableStateOf("")}
 val names=listOf(R.string.sign_in,R.string.cancel,R.string.follow,R.string.new_route_d6c09b,R.string.learn_more,R.string.delete)
 val states=listOf(R.string.default_state,R.string.hover_state,R.string.pressed_state,R.string.focus_state,R.string.disabled,R.string.loading)
 names.forEachIndexed {variant,id -> DemoSection(s[id]) {
  Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
   SampleState.entries.forEachIndexed {index,state-> Column(Modifier.widthIn(min=140.dp)) {
    Text(s[states[index]],style=MaterialTheme.typography.labelMedium)
    JolButton(s[id],variant=variant,state=state) {if(variant==5)confirm=true else message=s.format(R.string.pressed,s[id])}
   }}
  }
 }}
 FlowRow {listOf(52,44,36).forEach {height->JolButton("$height",height=height){message="$height dp"}}}
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
  IconButton({message=s[R.string.saved]}) {JolIcon(JolGlyph.Flag)}
  IconButton({message=""}) {JolIcon(JolGlyph.Close)}
  FloatingActionButton({message=s[R.string.new_route]},Modifier.size(56.dp),containerColor=Color(0xFFF6B448),shape=CircleShape) {JolIcon(JolGlyph.Plus,color=Color(0xFF1C1A26))}
 }
 Text(message,Modifier.semantics{liveRegion=LiveRegionMode.Polite})
 if(confirm) AlertDialog({confirm=false},title={Text(s[R.string.delete_route_e907de])},text={Text(s[R.string.the_route_two_days_in_charyn_and_its_14_photos_will_disappear_for])},
  confirmButton={TextButton({confirm=false;message=s[R.string.demo_route_deleted]}){Text(s[R.string.delete])}},dismissButton={TextButton({confirm=false}){Text(s[R.string.cancel])}})
}

@Composable fun InputsSpecDemo() {
 val s=LocalUiStrings.current
 var value by rememberSaveable {mutableStateOf("")}
 var filled by rememberSaveable {mutableStateOf(s[R.string.aknur])}
 var nickname by rememberSaveable {mutableStateOf("aknur.travels")}
 var email by rememberSaveable {mutableStateOf("aknur@mail")}
 var password by rememberSaveable {mutableStateOf("")}
 var about by rememberSaveable {mutableStateOf(s[R.string.i_love_mountains_and_long_hiking_trails])}
 var search by rememberSaveable {mutableStateOf(s[R.string.kolsai])}
 Text(s[R.string.default_state]); FormField(s[R.string.first_name],value,{value=it},s[R.string.aknur])
 Text(s[R.string.filled_state]); FormField(s[R.string.first_name],filled,{filled=it})
 Text(s[R.string.focus_state]); FormField(s[R.string.nickname],nickname,{nickname=it},supportingText=s[R.string.text2_to_64_characters],prefix="@",forceFocus=true)
 FormField(s[R.string.email],email,{email=it},error=!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches(),supportingText=s[R.string.email_format_validation])
 Text(s[R.string.success_state]); FormField(s[R.string.nickname],nickname,{nickname=it},success=true,supportingText=s[R.string.nickname_available])
 FormField(s[R.string.city],"",{},s[R.string.choose_a_country_first],enabled=false)
 FormField(s[R.string.password],password,{password=it},password=true)
 FormField(s[R.string.about_you],about,{about=it.take(1000)},multiline=true,supportingText="${about.length} / 1000")
 TextField(search,{search=it},Modifier.fillMaxWidth().heightIn(min=44.dp),singleLine=true,shape=CircleShape,
  placeholder={Text(s[R.string.search])},leadingIcon={JolIcon(JolGlyph.Search)},trailingIcon={if(search.isNotEmpty())IconButton({search=""},Modifier.semantics{contentDescription=s[R.string.clear_search]}){JolIcon(JolGlyph.Close)}},
  colors=TextFieldDefaults.colors(focusedContainerColor=MaterialTheme.colorScheme.surfaceVariant,unfocusedContainerColor=MaterialTheme.colorScheme.surfaceVariant,focusedIndicatorColor=Color.Transparent,unfocusedIndicatorColor=Color.Transparent))
}

private data class Notice(val id:Int,val kind:Int)
@Composable fun NoticesSpecDemo() {
 val s=LocalUiStrings.current
 val notices=remember{mutableStateListOf<Notice>()}
 var next by remember{mutableIntStateOf(0)}
 var restored by remember{mutableStateOf(false)}
 val titleIds=listOf(R.string.notice_success,R.string.notice_error,R.string.notice_info,R.string.notice_deleted)
 val bodyIds=listOf(R.string.route_saved,R.string.could_not_load_the_photo,R.string.only_you_can_see_these_changes,R.string.notice_deleted)
 titleIds.forEachIndexed {kind,id -> OutlinedButton({if(notices.size==3)notices.removeAt(0);notices.add(Notice(next++,kind));restored=false},Modifier.fillMaxWidth()) {Text(s[id])} }
 notices.toList().forEach {notice -> key(notice.id) {
  var remaining by remember{mutableFloatStateOf(1f)}
  LaunchedEffect(notice.id) {if(notice.kind==0 || notice.kind==2) {repeat(40){delay(100);remaining=(39-it)/40f};notices.remove(notice)}}
  val background=when(notice.kind){1->MaterialTheme.colorScheme.errorContainer;2->MaterialTheme.colorScheme.surfaceVariant;else->MaterialTheme.colorScheme.secondaryContainer}
  val ink=when(notice.kind){1->MaterialTheme.colorScheme.onErrorContainer;2->MaterialTheme.colorScheme.onSurfaceVariant;else->MaterialTheme.colorScheme.onSecondaryContainer}
  Surface(color=background,contentColor=ink,shape=RoundedCornerShape(12.dp),modifier=Modifier.fillMaxWidth().testTag("notice_${notice.id}").semantics{liveRegion=LiveRegionMode.Polite}) {
   Column(Modifier.padding(12.dp)) {
    Row(verticalAlignment=Alignment.CenterVertically) {
     if(notice.kind==0) JolIcon(JolGlyph.Check,color=ink) else Text(if(notice.kind==1)"!" else "i",style=MaterialTheme.typography.titleLarge)
     Column(Modifier.weight(1f).padding(horizontal=12.dp)) {Text(s[titleIds[notice.kind]],style=MaterialTheme.typography.titleSmall);Text(s[bodyIds[notice.kind]],style=MaterialTheme.typography.bodySmall)}
     IconButton({notices.remove(notice)},Modifier.semantics{contentDescription=s[R.string.close]}){JolIcon(JolGlyph.Close,color=ink)}
    }
    if(notice.kind==3) TextButton({restored=true;notices.remove(notice)}){Text(s[R.string.undo_action])}
    if(notice.kind==0 || notice.kind==2) LinearProgressIndicator(progress={remaining},modifier=Modifier.fillMaxWidth(),color=ink)
   }
  }
 }}
 if(restored) Text(s[R.string.notice_restored])
}

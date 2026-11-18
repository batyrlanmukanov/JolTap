package com.example.joltap.feature.catalog

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.joltap.R
import com.example.joltap.core.ui.*
import com.example.joltap.core.i18n.LocalUiStrings

@Composable fun BottomNavigationDemo() {
 val s=LocalUiStrings.current
 var selected by rememberSaveable { mutableIntStateOf(0) }
 var menu by rememberSaveable { mutableStateOf(false) }
 var unread by rememberSaveable { mutableStateOf(true) }
 var result by rememberSaveable { mutableStateOf("") }
 BackHandler(menu) { menu=false }
 val labels=listOf(s[R.string.nav_home],s[R.string.map],s[R.string.create],s[R.string.ranking],s[R.string.nav_profile])
 if(menu) Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center) {
  listOf(s[R.string.create_route],s[R.string.new_post]).forEach { label -> TextButton({result=label;menu=false}) {Text(label)} }
 }
 BoxWithConstraints {
 val compact = maxWidth.value / LocalDensity.current.fontScale < 300
 NavigationBar(Modifier.fillMaxWidth(), containerColor=MaterialTheme.colorScheme.surface, windowInsets=WindowInsets(0,0,0,0)) {
  labels.forEachIndexed { index,label ->
   if(index==2) FloatingActionButton({menu=!menu},Modifier.padding(horizontal=4.dp).size(56.dp).testTag("nav_create"),shape=CircleShape,containerColor=MaterialTheme.colorScheme.primary) { JolIcon(if(menu) JolGlyph.Close else JolGlyph.Plus,color=MaterialTheme.colorScheme.onPrimary) }
   else NavigationBarItem(selected==index,{selected=index;menu=false;if(index==4) unread=false},icon={
    BadgedBox(badge={if(index==4 && unread) Badge {Text("3")} }) {JolIcon(listOf(JolGlyph.Home,JolGlyph.Map,JolGlyph.Plus,JolGlyph.Trophy,JolGlyph.Person)[index],color=if(selected==index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)}
   },label=if(compact) null else {{Text(label,style=MaterialTheme.typography.labelSmall)}},colors=NavigationBarItemDefaults.colors(indicatorColor=MaterialTheme.colorScheme.secondaryContainer),modifier=Modifier.testTag("nav_$index").semantics{contentDescription=label})
  }
 }
 }
 Text(labels[selected],style=MaterialTheme.typography.bodyMedium)
 if(result.isNotEmpty()) Text(s.format(R.string.demo_selected,result))
}

@Composable fun ComposerDemo() {
 val s=LocalUiStrings.current
 var expanded by rememberSaveable { mutableStateOf(false) }
 var text by rememberSaveable { mutableStateOf("") }
 var attachments by rememberSaveable { mutableStateOf(listOf<Int>()) }
 var published by rememberSaveable { mutableStateOf(false) }
 if(!expanded) OutlinedButton({expanded=true},Modifier.fillMaxWidth().heightIn(min=48.dp).testTag("composer_expand")) {Text(s[R.string.share_prompt])}
 else {
  OutlinedTextField(text,{text=it;published=false},Modifier.fillMaxWidth().testTag("composer_text"),placeholder={Text(s[R.string.share_prompt])},minLines=3)
  Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
   listOf(R.string.create_route,R.string.photo,R.string.attachment_place).forEach { id ->
    FilterChip(id in attachments,{attachments=if(id in attachments) attachments-id else attachments+id;published=false},label={Text(s[id])})
   }
  }
  attachments.forEach { id -> InputChip(true,{attachments=attachments-id},label={Text(s[id])},trailingIcon={Text("×")}) }
  Button({published=true;text="";attachments=emptyList();expanded=false},enabled=text.isNotBlank()||attachments.isNotEmpty(),modifier=Modifier.fillMaxWidth().testTag("composer_publish")) {Text(s[R.string.publish_demo])}
 }
 if(published) Text(s[R.string.demo_published],Modifier.testTag("composer_success"))
}

@Composable fun UserCardsDemo() {
 val s=LocalUiStrings.current
 var follows by rememberSaveable { mutableStateOf(listOf<Int>()) }
 var profile by rememberSaveable { mutableStateOf(false) }
 DemoSection("Aigerim Nazarova") {
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) { Avatar("AN",56,true); Text("@aigerim.travels") }
  Text(s[R.string.rank_explorer]); LinearProgressIndicator(progress={.28f},modifier=Modifier.fillMaxWidth())
  Text(s.format(R.string.remaining_rank,320,500,180))
  Text(s.format(R.string.profile_stats,1240,128+follows.size))
  OutlinedButton({profile=!profile}) {Text(s[R.string.my_profile])}
  if(profile) Text(s.format(R.string.demo_selected,"@aigerim.travels"))
 }
 listOf("Daniyar S.","Madina K.","Timur B.").forEachIndexed { index,name ->
  DemoSection(name) {
   Avatar(listOf("DS","MK","TB")[index],40,index==0)
   Text(s[listOf(R.string.rank_legend,R.string.rank_explorer,R.string.rank_beginner)[index]])
   OutlinedButton({follows=if(index in follows) follows-index else follows+index},Modifier.testTag("user_follow_$index")) {Text(s[if(index in follows) R.string.following else R.string.follow])}
  }
 }
}

@Composable fun RankProgressDemo() {
 val s=LocalUiStrings.current
 var points by rememberSaveable { mutableIntStateOf(320) }
 val thresholds=listOf(0,100,250,500,1000)
 val tier=thresholds.indexOfLast { points>=it }.coerceAtLeast(0)
 val progress=if(points<0) 0f else if(tier==4) 1f else (points-thresholds[tier]).toFloat()/(thresholds[tier+1]-thresholds[tier])
 val ranks=listOf(R.string.rank_beginner,R.string.rank_traveler,R.string.rank_explorer,R.string.rank_guide,R.string.rank_legend)
 Text(s[if(points<0) R.string.no_rank else ranks[tier]],style=MaterialTheme.typography.titleLarge)
 LinearProgressIndicator(progress={progress},modifier=Modifier.fillMaxWidth().testTag("rank_progress"))
 Text(if(points<0) s[R.string.first_route_hint] else s.format(R.string.rank_points,points,(progress*100).toInt()),Modifier.testTag("rank_summary"))
 Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
  listOf(50,200).forEach { amount -> OutlinedButton({points=points.coerceAtLeast(0)+amount}) {Text("+$amount")} }
 }
 TextButton({points=-1}) {Text(s[R.string.no_rank])}
 TextButton({points=320}) {Text(s[R.string.reset_demo])}
 Text(s[R.string.sample_count],style=MaterialTheme.typography.titleMedium)
 listOf(10,150,320,700,1200).forEachIndexed {i,sample ->
  DemoSection(s[ranks[i]]) {
   val fraction=if(i==4)1f else (sample-thresholds[i]).toFloat()/(thresholds[i+1]-thresholds[i])
   LinearProgressIndicator(progress={fraction},modifier=Modifier.fillMaxWidth().height(8.dp))
   Text(if(i==4)s[R.string.maximum_rank] else s.format(R.string.remaining_rank,sample,thresholds[i+1],thresholds[i+1]-sample))
  }
 }

}

@Composable private fun Landscape(index: Int) {
 val forest=MaterialTheme.colorScheme.primary
 Canvas(Modifier.fillMaxWidth().height(120.dp)) {
  drawRect(Color(0xFFFFF1D7)); drawCircle(Color(0xFFF5B343),size.width*.1f,Offset(size.width*.76f,size.height*.25f))
  if(index%2==1) {
   repeat(5) { tree -> val x=size.width*(.1f+tree*.2f); drawLine(Color(0xFF2C483D),Offset(x,size.height*.45f),Offset(x,size.height),8f); drawOval(forest,Offset(x-20f,size.height*.15f+(tree%2)*15f),androidx.compose.ui.geometry.Size(40f,size.height*.65f)) }
  } else {
  drawPath(Path().apply {moveTo(0f,size.height);lineTo(size.width*.35f,size.height*.18f);lineTo(size.width*.8f,size.height);close()},Color(0xFF292141))
  drawPath(Path().apply {moveTo(size.width*.2f,size.height);lineTo(size.width*.72f,size.height*(.4f+(index%2)*.1f));lineTo(size.width,size.height);close()},forest)
  }
 }
}

@Composable fun CollectionsDemo() {
 val s=LocalUiStrings.current
 var selected by rememberSaveable { mutableIntStateOf(-1) }
 val titles=listOf(R.string.collection_mountains,R.string.collection_nearby,R.string.collection_week,R.string.collection_lakes,R.string.collection_steppe)
 Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
  titles.forEachIndexed { index,id ->
   Card({selected=index},Modifier.width(160.dp).heightIn(min=200.dp).testTag("collection_$index"),shape=RoundedCornerShape(12.dp)) {
    Landscape(index)
    Column(Modifier.padding(12.dp)) {Text(s[id],style=MaterialTheme.typography.titleSmall);Text(s.format(R.string.collection_count,listOf(12,8,20,9,6)[index]),style=MaterialTheme.typography.bodySmall)}
   }
  }
 }
 if(selected>=0) Text(s.format(R.string.demo_selected,s[titles[selected]]))
}

@Composable fun SectionFiltersDemo() {
 val s=LocalUiStrings.current
 var filter by rememberSaveable { mutableIntStateOf(0) }
 var all by rememberSaveable { mutableStateOf(false) }
 Row(verticalAlignment=Alignment.CenterVertically) {
  Text(s[R.string.collections],Modifier.weight(1f),style=MaterialTheme.typography.titleLarge)
  TextButton({all=!all},Modifier.heightIn(min=44.dp)) {Text(s[R.string.view_all]+" →")}
 }
 if(all) CollectionsDemo()
 Text(s[R.string.popular_nearby],style=MaterialTheme.typography.titleLarge)
 Text(s[R.string.nearby_summary],style=MaterialTheme.typography.bodyMedium)
 val labels=listOf(R.string.filter_you,R.string.collection_nearby,R.string.filter_friends,R.string.filter_mountains,R.string.filter_cities)
 Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
  labels.forEachIndexed { index,id -> FilterChip(filter==index,{filter=index},label={Text(s[id])},leadingIcon=if(filter==index) {{Text("✓")}} else null,modifier=Modifier.heightIn(min=44.dp).testTag("feed_filter_$index")) }
 }
 Text(s.format(R.string.demo_selected,s[labels[filter]]),Modifier.testTag("filter_result"))
}

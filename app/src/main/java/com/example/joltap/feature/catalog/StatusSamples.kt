package com.example.joltap.feature.catalog

import android.provider.Settings
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.example.joltap.R
import com.example.joltap.core.i18n.LocalUiStrings
import com.example.joltap.core.ui.*

@OptIn(ExperimentalLayoutApi::class)
@Composable fun BadgesSpecDemo() {
    val s=LocalUiStrings.current
    val palette=MaterialTheme.colorScheme
    var count by rememberSaveable {mutableIntStateOf(7)}
    Row(verticalAlignment=Alignment.CenterVertically) {
        TextButton({count=0}) {Text(s[R.string.notifications]); if(count>0) Badge {Text(if(count>99) "99+" else "$count")} }
        TextButton({count++}) {Text("+1")}
        TextButton({count+=10}) {Text("+10")}
    }
    DemoSection(s[R.string.status]) {
        FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            listOf(R.string.published,R.string.in_review,R.string.draft,R.string.publishing_failed,R.string.hidden).forEachIndexed {i,id ->
                val fill=when(i) {0->palette.secondaryContainer;1->Color(0xFFFFE6B4);3->palette.errorContainer;else->palette.surfaceVariant}
                val ink=when(i) {0->palette.onSecondaryContainer;1->Color(0xFF684500);3->palette.onErrorContainer;else->palette.onSurfaceVariant}
                Surface(color=fill,contentColor=ink,shape=CircleShape) {Text(s[id],Modifier.padding(horizontal=10.dp,vertical=6.dp),style=MaterialTheme.typography.labelMedium)}
            }
        }
    }
    DemoSection(s[R.string.rank]) {
        listOf(R.string.beginner,R.string.traveler,R.string.explorer,R.string.guide,R.string.legend).forEachIndexed {i,id ->
            Surface(shape=CircleShape,color=palette.secondaryContainer) {
                Row(Modifier.padding(horizontal=12.dp,vertical=8.dp),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically) {
                    JolIcon(if(i==4) JolGlyph.Trophy else JolGlyph.Mountain,Modifier.size(16.dp),palette.primary)
                    Text(s[id],style=MaterialTheme.typography.labelMedium)
                    Text("${i+1}/5",style=MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
    var selected by rememberSaveable {mutableIntStateOf(-1)}
    val awards=listOf(R.string.first_route,R.string.text10_places,R.string.mountain_hiker,R.string.text100_likes,R.string.night_guide,R.string.legend)
    FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        awards.forEachIndexed {i,id ->
            OutlinedButton({selected=i}) {
                JolIcon(if(i==2)JolGlyph.Mountain else JolGlyph.Trophy,Modifier.size(20.dp),if(i>=4)palette.outline else palette.primary)
                Spacer(Modifier.width(6.dp)); Text(s[id])
            }
        }
    }
    if(selected>=0) AlertDialog({selected=-1},title={Text(s[awards[selected]])},text={Text(if(selected>=4)s[R.string.award_locked] else s.format(R.string.award_sample,s[awards[selected]]))},confirmButton={TextButton({selected=-1}){Text(s[R.string.close])}})
}

@Composable fun SkeletonSpecDemo() {
    val s=LocalUiStrings.current
    var loaded by rememberSaveable {mutableStateOf(false)}
    Row {TextButton({loaded=false}){Text(s[R.string.reload])};TextButton({loaded=true}){Text(s[R.string.show_loaded_content])}}
    if(loaded) {PostCard(false);return}
    val reducedMotion=Settings.Global.getFloat(LocalContext.current.contentResolver,Settings.Global.ANIMATOR_DURATION_SCALE,1f)==0f
    val phase=if(reducedMotion) .5f else {
        val transition=rememberInfiniteTransition(label="skeleton")
        val value by transition.animateFloat(0f,1f,infiniteRepeatable(tween(1500,easing=LinearEasing)),label="shimmer")
        value
    }
    val base=MaterialTheme.colorScheme.outlineVariant
    val brush=Brush.linearGradient(listOf(base.copy(alpha=.5f),base.copy(alpha=.9f),base.copy(alpha=.5f)),start=Offset(phase*900f-400f,0f),end=Offset(phase*900f,400f))
    @Composable fun bar(width:Float=1f,height:Int=16) {Box(Modifier.fillMaxWidth(width).height(height.dp).background(brush,RoundedCornerShape(8.dp)))}
    @Composable fun person() {
        Row(horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(brush,CircleShape))
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)) {bar(.6f);bar(.4f,12)}
        }
    }
    listOf(R.string.post_card,R.string.route_card,R.string.list_rows,R.string.avatar_with_text).forEachIndexed {i,id ->
        DemoSection(s[id]) {
            Column(Modifier.clearAndSetSemantics {contentDescription=s[R.string.loading]},verticalArrangement=Arrangement.spacedBy(12.dp)) {
                when(i) {
                    0 -> {person();bar();bar(.8f);bar(1f,140);bar(.6f,24)}
                    1 -> {bar(1f,140);bar(.7f,24);bar(.5f);bar();bar(1f,44)}
                    2 -> repeat(3) {person();HorizontalDivider()}
                    else -> person()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun TabsSpecDemo() {
    val s=LocalUiStrings.current
    var selected by rememberSaveable {mutableIntStateOf(0)}
    val names=listOf(s[R.string.routes],s[R.string.places],s[R.string.reviews])
    ScrollableTabRow(selected,edgePadding=0.dp) {
        names.forEachIndexed {i,name -> Tab(selected==i,{selected=i},modifier=Modifier.heightIn(min=48.dp),text={Text(name+" "+listOf(12,8,24)[i])})}
        Tab(false,{},enabled=false,text={Text(s[R.string.disabled])})
    }
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        names.forEachIndexed {i,name -> SegmentedButton(selected==i,{selected=i},shape=SegmentedButtonDefaults.itemShape(i,names.size),modifier=Modifier.heightIn(min=44.dp)) {Text(name)} }
    }
    Text(names[selected],Modifier.semantics{liveRegion=LiveRegionMode.Polite})
}

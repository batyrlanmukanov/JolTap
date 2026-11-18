package com.example.joltap.feature.catalog

import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.joltap.R
import com.example.joltap.core.ui.*
import com.example.joltap.core.i18n.*
import com.example.joltap.data.demo.demoCities

internal fun groupLabels(strings: UiStrings) = listOf(strings[R.string.header], strings[R.string.date_picker], strings[R.string.buttons], strings[R.string.inputs], strings[R.string.select],
    strings[R.string.checkbox_radio_switch], strings[R.string.chips_and_tags], strings[R.string.avatar], strings[R.string.badges], strings[R.string.tabs], strings[R.string.notifications],
    strings[R.string.dialogs_and_bottom_sheets], strings[R.string.empty_states], strings[R.string.loading_skeletons], strings[R.string.tooltips],
    strings[R.string.post_card], strings[R.string.route_card],
    strings[R.string.bottom_navigation], strings[R.string.composer], strings[R.string.user_cards],
    strings[R.string.rank_progress], strings[R.string.collections], strings[R.string.section_filters], strings[R.string.archetypes])

@Composable
fun DemoSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    val strings = LocalUiStrings.current
    Surface(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, fontSize = 18.sp)
            content()
        }
    }
}

@Composable
fun HeaderDemo(toggleTheme: () -> Unit) {
    val strings = LocalUiStrings.current
    var query by rememberSaveable { mutableStateOf("") }
    val preferences = com.example.joltap.core.settings.LocalPreferences.current
    var ranked by rememberSaveable { mutableStateOf(true) }
    var page by rememberSaveable { mutableStateOf(strings[R.string.feed]) }
    var notice by remember { mutableStateOf("") }
    DemoSection(strings[R.string.joltap]) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(strings[R.string.an], 44)
            Column(Modifier.weight(1f).padding(8.dp)) { Text(strings[R.string.aknur_tolymbek]); if (ranked) Text(strings[R.string.explorer], fontSize = 12.sp) }
            TextButton(toggleTheme) { Text("☾ / ☀") }
        }
        FormField(strings[R.string.search], query, { query = it }, strings[R.string.routes_places_people])
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            listOf(strings[R.string.feed], strings[R.string.routes], strings[R.string.friends], strings[R.string.ranking]).forEach {
                FilterChip(page == it, { page = it }, label = { Text(it) })
            }
        }
        com.example.joltap.core.settings.LanguageSelector()
        Row(verticalAlignment = Alignment.CenterVertically) { Switch(ranked, { ranked = it }); Text(strings[R.string.show_rank]) }
        Button({ notice = strings[R.string.new_route_form] }) { Text(strings[R.string.new_route]) }
        Text(strings.format(R.string.selected_section, page))
        if (query.isNotBlank()) Text(strings.format(R.string.search_demo, query))
        if (notice.isNotBlank()) Text(notice)
    }
    ModalsDemo()
}

@Composable
fun ButtonsDemo() { ButtonsSpecDemo() }

@Composable
fun InputsDemo() { InputsSpecDemo() }

@Composable
fun SelectDemo() {
    val strings = LocalUiStrings.current
    val cities = demoCities(strings)
    var country by rememberSaveable { mutableStateOf(strings[R.string.kazakhstan]) }
    var city by rememberSaveable { mutableStateOf(strings[R.string.almaty]) }
    var sort by rememberSaveable { mutableStateOf(strings[R.string.newest_first]) }
    ChoiceField(strings[R.string.country], country, cities.keys.toList()) { country = it; city = "" }
    ChoiceField(strings[R.string.city], city, cities[country].orEmpty()) { city = it }
    ChoiceField(strings[R.string.sort_by], sort, listOf(strings[R.string.newest_first], strings[R.string.popular], strings[R.string.near_me], strings[R.string.top_rated])) { sort = it }
    ChoiceField(strings[R.string.disabled_field], strings[R.string.choose_a_country_first], emptyList()) {}
}

@Composable
fun ControlsDemo() {
    val strings = LocalUiStrings.current
    val checked = remember { mutableStateListOf(true, false, true) }
    var radio by rememberSaveable { mutableStateOf(strings[R.string.followers_only]) }
    var consent by rememberSaveable { mutableStateOf(false) }
    var attempted by remember { mutableStateOf(false) }
    val parentState = when {
        checked.all { it } -> ToggleableState.On
        checked.none { it } -> ToggleableState.Off
        else -> ToggleableState.Indeterminate
    }
    Row(Modifier.fillMaxWidth().triStateToggleable(parentState, role=Role.Checkbox) {
        val value = !checked.all { it }; checked.indices.forEach { checked[it] = value }
    }, verticalAlignment=Alignment.CenterVertically) {
        TriStateCheckbox(parentState, null)
        Text(strings[R.string.select_all])
    }
    listOf(strings[R.string.my_routes], strings[R.string.saved_places], strings[R.string.reviews]).forEachIndexed { i, title ->
        Row(Modifier.fillMaxWidth().toggleable(checked[i], role = Role.Checkbox, onValueChange = { checked[i] = it }), verticalAlignment = Alignment.CenterVertically) { Checkbox(checked[i], null); Text(title) }
    }
    Row(Modifier.fillMaxWidth().toggleable(consent, role = Role.Checkbox, onValueChange = { consent = it }), verticalAlignment = Alignment.CenterVertically) { Checkbox(consent, null); Text(strings[R.string.i_accept_the_terms_of_use]) }
    Button({ attempted = true }) { Text(strings[R.string.action_continue]) }
    if (attempted) Text(if (consent) strings[R.string.selection_accepted] else strings[R.string.accept_the_terms_to_continue],
        color = if (consent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
    Text(strings[R.string.who_can_see_this_route])
    listOf(strings[R.string.all], strings[R.string.followers_only], strings[R.string.only_me]).forEach {
        Row(Modifier.fillMaxWidth().selectable(radio == it, role = Role.RadioButton, onClick = { radio = it }), verticalAlignment = Alignment.CenterVertically) { RadioButton(radio == it, null); Text(it) }
    }
    listOf(strings[R.string.location_in_routes], strings[R.string.show_maps_in_the_feed], strings[R.string.offline_maps_soon]).forEachIndexed { i, title ->
        var value by rememberSaveable { mutableStateOf(i == 0) }
        Row(Modifier.fillMaxWidth().toggleable(value, enabled = i != 2, role = Role.Switch, onValueChange = { value = it }), verticalAlignment = Alignment.CenterVertically) { Switch(value, null, enabled = i != 2, thumbContent = if(value) {{ JolIcon(JolGlyph.Check,Modifier.size(14.dp),MaterialTheme.colorScheme.primary) }} else null); Text(title) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChipsDemo() {
    val strings = LocalUiStrings.current
    val selected = remember { mutableStateListOf<String>() }
    val places = remember { mutableStateListOf(strings[R.string.almaty], strings[R.string.charyn], strings[R.string.kolsai], strings[R.string.bishkek], strings[R.string.almtau]) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(strings[R.string.all], strings[R.string.mountains], strings[R.string.sea], strings[R.string.cities], strings[R.string.food], strings[R.string.hiking], strings[R.string.beach]).forEach { label ->
            FilterChip(if (label == strings[R.string.all]) selected.isEmpty() else label in selected, {
                if (label == strings[R.string.all]) selected.clear()
                else if (label in selected) selected.remove(label) else selected.add(label)
            }, label = { Text(label) }, modifier=Modifier.heightIn(min=44.dp), leadingIcon=if(label in selected || (label==strings[R.string.all] && selected.isEmpty())) {{ JolIcon(JolGlyph.Check,Modifier.size(16.dp)) }} else null, enabled = label != strings[R.string.beach])
        }
    }
    Text(strings.format(R.string.selected_filters, selected.size))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        places.toList().forEach { place -> InputChip(true, { places.remove(place) }, modifier=Modifier.heightIn(min=44.dp).semantics{contentDescription=strings.format(R.string.remove_named,place)}, label = { Text(place) }, trailingIcon={JolIcon(JolGlyph.Close,Modifier.size(16.dp))}, border=if(place==strings[R.string.almtau]) BorderStroke(1.dp,MaterialTheme.colorScheme.error) else null) }
    }
    TextButton({ places.clear(); places.addAll(listOf(strings[R.string.almaty], strings[R.string.charyn], strings[R.string.kolsai], strings[R.string.bishkek], strings[R.string.almtau])) }) { Text(strings[R.string.restore_places]) }
    DemoSection(strings[R.string.charyn_canyon]) {
        Text(strings[R.string.almaty_region_3_hours_from_the_city])
        FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) { listOf(strings[R.string.mountains],strings[R.string.free],"4.8",strings[R.string.sample_duration]).forEach { tag -> Surface(shape=RoundedCornerShape(8.dp),color=MaterialTheme.colorScheme.surfaceVariant) {Text(tag,Modifier.padding(horizontal=8.dp,vertical=4.dp),style=MaterialTheme.typography.labelMedium)} } }
    }
}

@Composable
fun Avatar(initials: String, size: Int, online: Boolean? = null) {
    val strings = LocalUiStrings.current
    Box {
        Box(Modifier.size(size.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center) { if(initials.isBlank()) JolIcon(JolGlyph.Person,Modifier.size((size/2).dp)) else Text(initials, fontSize = (size / 3).sp) }
        if (online != null) Box(Modifier.align(Alignment.BottomEnd).size((size / 4).dp)
            .background(if (online) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface, CircleShape)
            .border(2.dp, if(online) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.outline, CircleShape)
            .semantics { contentDescription = if (online) strings[R.string.online] else strings[R.string.offline] })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AvatarsDemo() {
    val strings = LocalUiStrings.current
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(24, 32, 40, 56, 80, 112).forEach { size ->
            Column { Avatar(strings[R.string.an], size); Text("$size dp", fontSize = 12.sp) }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) { Avatar(strings[R.string.ds], 56, true); Avatar(strings[R.string.mk], 56, false) }
    var profileOpen by remember { mutableStateOf(false) }
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
        Box(Modifier.sizeIn(minWidth=44.dp,minHeight=44.dp).clickable {profileOpen=true}.semantics{contentDescription=strings[R.string.avatar_open]},contentAlignment=Alignment.Center) {Avatar("",40)}
        Text(strings[R.string.avatar_missing])
    }
    if(profileOpen) AlertDialog({profileOpen=false},title={Text(strings[R.string.nav_profile])},text={Text("@aknur.travels")},confirmButton={TextButton({profileOpen=false}){Text(strings[R.string.close])}})
    var expanded by rememberSaveable { mutableStateOf(false) }
    Text(strings[R.string.trip_participants])
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(strings[R.string.an], strings[R.string.ds], strings[R.string.mk], strings[R.string.tb], strings[R.string.la], strings[R.string.ak]).take(if (expanded) 6 else 3).forEach { Avatar(it, 44) }
    }
    TextButton({ expanded = !expanded }) { Text(if (expanded) strings[R.string.collapse] else strings[R.string.text3_participants]) }
}

@Composable
fun BadgesDemo() { BadgesSpecDemo() }

@Composable
fun TabsDemo() { TabsSpecDemo() }

@Composable
fun NoticesDemo() { NoticesSpecDemo() }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalsDemo() {
    val strings = LocalUiStrings.current
    var modal by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var result by rememberSaveable { mutableStateOf("") }
    MainButton(strings[R.string.delete_route]) { modal = "delete" }
    MainButton(strings[R.string.new_route_d6c09b]) { modal = "new" }
    MainButton(strings[R.string.actions]) { modal = "sheet" }
    Text(result)
    when (modal) {
        "delete" -> AlertDialog(onDismissRequest = { modal = "" },
            title = { Text(strings[R.string.delete_route_e907de]) }, text = { Text(strings[R.string.the_route_two_days_in_charyn_and_its_14_photos_will_disappear_for]) },
            dismissButton = { TextButton({ modal = "" }) { Text(strings[R.string.cancel]) } },
            confirmButton = { TextButton({ result = strings[R.string.demo_route_deleted]; modal = "" }) { Text(strings[R.string.delete], color = MaterialTheme.colorScheme.error) } })
        "new" -> AlertDialog(onDismissRequest = { modal = "" }, title = { Text(strings[R.string.new_route_d6c09b]) },
            text = { Column(Modifier.verticalScroll(rememberScrollState())) { FormField(strings[R.string.route_name], name, { name = it; error = false }, error = error)
                if (error) Text(strings[R.string.enter_a_name], color = MaterialTheme.colorScheme.error)
                FormField(strings[R.string.description], description, { description = it }, multiline = true) } },
            dismissButton = { TextButton({ modal = "" }) { Text(strings[R.string.cancel]) } },
            confirmButton = { TextButton({ error = name.isBlank(); if (!error) { result = strings.format(R.string.draft_demo, name); modal = "" } }) { Text(strings[R.string.create]) } })
        "sheet" -> ModalBottomSheet(onDismissRequest = { modal = "" }) {
            Column(Modifier.padding(24.dp)) {
                Text(strings[R.string.actions], fontSize = 24.sp)
                listOf(strings[R.string.share], strings[R.string.save], strings[R.string.edit], strings[R.string.delete]).forEach { action ->
                    TextButton({ if (action == strings[R.string.delete]) modal = "delete" else { result = strings.format(R.string.demo, action); modal = "" } }) { Text(action) }
                }
            }
        }
    }
}

@Composable
fun EmptyDemo() {
    val strings = LocalUiStrings.current
    var result by remember { mutableStateOf("") }
    listOf(
        Triple(strings[R.string.no_routes_yet], strings[R.string.describe_your_first_trip_with_places_photos_and_a_few_tips_for_fe], strings[R.string.create_route]),
        Triple(strings[R.string.nothing_found], strings[R.string.no_results_for_kolsai_in_winter_check_the_spelling_or_remove_some], strings[R.string.reset_filters]),
        Triple(strings[R.string.no_connection], strings[R.string.the_feed_could_not_load_check_wi_fi_or_mobile_data_and_try_again], strings[R.string.retry])
    ).forEachIndexed { index, (title, body, action) ->
        DemoSection(title) { if(index==0) Landscape(Modifier.fillMaxWidth().height(140.dp)) else Box(Modifier.fillMaxWidth().height(140.dp),contentAlignment=Alignment.Center) {JolIcon(if(index==1) JolGlyph.Search else JolGlyph.Cloud,Modifier.size(80.dp),MaterialTheme.colorScheme.primary)}; Text(body); MainButton(action) { result = strings.format(R.string.demo, action) } }
    }
    Text(result)
}

@Composable
fun SkeletonDemo() { SkeletonSpecDemo() }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TooltipsDemo() {
    val strings = LocalUiStrings.current
    listOf(strings[R.string.map], strings[R.string.share], strings[R.string.hidden_92c541], strings[R.string.save], strings[R.string.create]).forEach { label ->
        TooltipBox(positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
            tooltip = { PlainTooltip { Text(label) } }, state = rememberTooltipState()) {
            OutlinedButton({}, enabled = true) { Text(label) }
        }
    }
    Text(strings[R.string.press_and_hold_a_button_to_show_its_tooltip], fontSize = 14.sp)
}

@Composable
fun Landscape(modifier: Modifier = Modifier, route: Boolean = false) {
    val strings = LocalUiStrings.current
    Canvas(modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFFFFF2D8))) {
        val w = size.width
        val h = size.height
        drawCircle(Color(0xFFF6B448), h * .13f, Offset(w * .77f, h * .2f))
        drawPath(Path().apply { moveTo(0f, h * .8f); lineTo(w * .28f, h * .22f); lineTo(w * .65f, h * .85f); close() }, Color(0xFF2B2348))
        drawPath(Path().apply { moveTo(w * .3f, h); lineTo(w * .7f, h * .37f); lineTo(w, h * .8f); lineTo(w, h); close() }, Color(0xFF416657))
        drawOval(Color(0xFF92B5A3), Offset(w * .25f, h * .76f), Size(w, h * .5f))
        drawOval(Color(0xFF2C483D), Offset(-w * .3f, h * .82f), Size(w * 1.2f, h * .5f))
        if (route) {
            val path = Path().apply { moveTo(w * .12f, h * .91f); cubicTo(w * .3f, h * .65f, w * .6f, h * .95f, w * .82f, h * .65f) }
            drawPath(path, Color(0xFFF6B448), style = Stroke(4.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))))
            drawCircle(Color.White, 8.dp.toPx(), Offset(w * .82f, h * .65f))
            drawCircle(Color(0xFF6D302F), 5.dp.toPx(), Offset(w * .82f, h * .65f))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostCard(second: Boolean) {
    val strings = LocalUiStrings.current
    val context = LocalContext.current
    var liked by rememberSaveable { mutableStateOf(second) }
    var saved by rememberSaveable { mutableStateOf(false) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var comment by rememberSaveable { mutableStateOf("") }
    val comments = remember { mutableStateListOf<String>() }
    var showComments by rememberSaveable { mutableStateOf(false) }
    DemoSection(if (second) strings[R.string.daniyar_s] else strings[R.string.aigerim_n]) {
        Text(if (second) strings[R.string.guide_yesterday] else strings[R.string.explorer_2_hours_ago], fontSize = 12.sp)
        Landscape(Modifier.fillMaxWidth().height(210.dp))
        Text(if (second) strings[R.string.three_lakes_in_one_weekend_the_upper_lake_is_the_most_beautiful] else
            if (expanded) strings[R.string.two_days_in_charyn_camping_by_the_river_sunset_in_the_valley_of_c]
            else strings[R.string.two_days_in_charyn_camping_by_the_river_sunset_in_the_valley_of_c_b8d986])
        if (!second) TextButton({ expanded = !expanded }) { Text(if (expanded) strings[R.string.collapse] else strings[R.string.more]) }
        Text(if (second) strings[R.string.kolsai_lakes] else strings[R.string.charyn_canyon])
        FlowRow(Modifier.fillMaxWidth()) {
            TextButton({ liked = !liked }) { Text("${if (liked) "♥" else "♡"} ${(if (second) 45 else 128) + if (liked) 1 else 0}") }
            TextButton({ showComments = !showComments }) { Text(strings[R.string.comments]) }
            TextButton({ saved = !saved }) { Text(if (saved) strings[R.string.saved] else strings[R.string.save]) }
        }
        TextButton({ context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, if (second) strings[R.string.kolsai_lakes_joltap] else strings[R.string.charyn_canyon_joltap]) }, strings[R.string.share])) }) { Text(strings[R.string.share]) }
        if (showComments) {
            FormField(strings[R.string.comment], comment, { comment = it })
            Button({ comments.add(comment.trim()); comment = "" }, enabled = comment.isNotBlank()) { Text(strings[R.string.add]) }
            comments.forEach { Text(it) }
        }
    }
}

@Composable
fun RouteCard() {
    val strings = LocalUiStrings.current
    val context = LocalContext.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    var following by rememberSaveable { mutableStateOf(false) }
    var saved by rememberSaveable { mutableStateOf(false) }
    var rating by rememberSaveable { mutableIntStateOf(0) }
    var comment by rememberSaveable { mutableStateOf("") }
    val comments = remember { mutableStateListOf(strings[R.string.daniyar_there_is_already_snow_on_the_pass_the_descent_is_slippery], strings[R.string.madina_thanks_for_the_viewpoint], strings[R.string.timur_the_trail_to_the_lake_is_very_comfortable]) }
    DemoSection(strings[R.string.aigerim_nurlanova]) {
        val average = if (rating == 0) 4.6 else (4.6 * 86 + rating) / 87
        Text(strings[R.string.explorer_2_hours_ago_282c54] + String.format(strings.locale, "%.1f", average))
        Landscape(Modifier.fillMaxWidth().height(230.dp), route = true)
        Text(strings[R.string.big_almaty_lake_and_the_observatory], fontSize = 24.sp)
        Text(strings[R.string.a_classic_day_trip_from_almaty_from_hpp_2_through_a_pine_forest_t])
        Text(strings[R.string.text16_4_km_6_h_30_min_7_stops_moderate])
        Text(strings[R.string.mountains_lake_day_trip_ile_alatau_photo_spots])
        Text(strings[R.string.route_stops], fontSize = 20.sp)
        listOf(strings[R.string.hpp_2_parking_0_km], strings[R.string.riverside_pine_forest_3_2_km], strings[R.string.gorge_viewpoint_5_8_km],
            strings[R.string.big_almaty_lake], strings[R.string.observatory], strings[R.string.mountain_trail], strings[R.string.zhusaly_kezen_pass_16_4_km])
            .take(if (expanded) 7 else 3).forEachIndexed { i, point -> Text("${i + 1}  $point") }
        TextButton({ expanded = !expanded }) { Text(if (expanded) strings[R.string.collapse] else strings[R.string.show_all_7_stops]) }
        Text(strings.format(R.string.followed_saved, 1240 + if (following) 1 else 0, 386 + if (saved) 1 else 0))
        MainButton(if (following) strings[R.string.following] else strings[R.string.follow_route]) { following = !following }
        OutlinedButton({ saved = !saved }, Modifier.fillMaxWidth()) { Text(if (saved) strings[R.string.saved] else strings[R.string.save_route]) }
        TextButton({ context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, strings[R.string.big_almaty_lake_and_the_observatory_16_4_km_joltap]) }, strings[R.string.share_route])) }) { Text(strings[R.string.share_route]) }
        Text(strings[R.string.rate_this_route])
        Row { (1..5).forEach { value -> IconButton({ rating = value }) { Text(if (value <= rating) "★" else "☆", color = Color(0xFFF6B448), fontSize = 28.sp) } } }
        if (rating > 0) Text(strings.format(R.string.your_rating, rating))
        Text(strings[R.string.comments], fontSize = 20.sp)
        FormField(strings[R.string.write_a_comment], comment, { comment = it }, multiline = true)
        Button({ comments.add(comment.trim()); comment = "" }, enabled = comment.isNotBlank()) { Text(strings[R.string.add]) }
        comments.forEach { Text(it) }
    }
}




package com.example.joltap.feature.auth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.app.DatePickerDialog
import android.content.Intent
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import com.example.joltap.R
import com.example.joltap.core.ui.*
import com.example.joltap.core.i18n.*
import com.example.joltap.data.demo.demoCities
@Composable
fun LoginScreen(onRegister: () -> Unit = {}, onSettings: () -> Unit = {}) {
    val strings = LocalUiStrings.current
    val keyboard = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    val palette = MaterialTheme.colorScheme
    val background = palette.background
    val field = palette.surface
    val ink = palette.onBackground
    val muted = palette.onSurfaceVariant
    val green = palette.primary
    val red = palette.error
    val errorBackground = palette.errorContainer
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<String?>(null) }

    run {
        Surface(color = background, contentColor = ink, modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(
                modifier = Modifier.safeDrawingPadding().imePadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                val availableHeight = maxHeight
                Column(
                    modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = availableHeight)
                        .padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Text(strings[R.string.joltap], fontSize = 20.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f)); TextButton(onClick = { focus.clearFocus(); keyboard?.hide(); onSettings() }, modifier = Modifier.testTag("settings")) { Text(strings[R.string.settings]) } }
                    Spacer(Modifier.height(36.dp))
                    Text(strings[R.string.welcome_back], fontSize = 36.sp, lineHeight = 42.sp,
                        letterSpacing = (-1).sp)
                    Spacer(Modifier.height(8.dp))
                    if (error) {
                        Surface(color = errorBackground, shape = RoundedCornerShape(12.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text(strings[R.string.login_check_fields], color = red, fontSize = 14.sp)
                                Text(strings[R.string.check_your_details_and_try_again], color = muted, fontSize = 14.sp)
                            }
                        }
                    } else {
                        Text(strings[R.string.sign_in_to_see_your_friends_routes_and_share_your_own],
                            color = muted, fontSize = 16.sp, lineHeight = 24.sp)
                    }
                    Spacer(Modifier.height(if (error) 36.dp else 60.dp))
                    val colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = field, unfocusedContainerColor = field,
                        errorContainerColor = field, focusedTextColor = ink,
                        unfocusedTextColor = ink, errorTextColor = ink
                    )
                    val shape = RoundedCornerShape(8.dp)
                    Text(strings[R.string.email], fontSize = 14.sp)
                    OutlinedTextField(
                        value = email, onValueChange = { email = it; error = false },
                        modifier = Modifier.fillMaxWidth().semantics { contentDescription = strings[R.string.email] },
                        placeholder = { Text(strings[R.string.you_example_com], color = muted) },
                        singleLine = true, isError = error, shape = shape, colors = colors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(strings[R.string.password], fontSize = 14.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = { pendingAction = strings[R.string.password_recovery] }, modifier = Modifier.weight(1.4f)) {
                            Text(strings[R.string.forgot_password])
                        }
                    }
                    OutlinedTextField(
                        value = password, onValueChange = { password = it; error = false },
                        modifier = Modifier.fillMaxWidth().semantics { contentDescription = strings[R.string.password] },
                        placeholder = { Text(strings[R.string.enter_password], color = muted) },
                        singleLine = true, isError = error, shape = shape, colors = colors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = if (visible) VisualTransformation.None
                            else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { visible = !visible }) {
                                val label = if (visible) strings[R.string.hide_password] else strings[R.string.show_password]
                                Canvas(Modifier.size(20.dp).semantics { contentDescription = label }) {
                                    drawOval(muted, topLeft = androidx.compose.ui.geometry.Offset(0f, size.height * .2f),
                                        size = androidx.compose.ui.geometry.Size(size.width, size.height * .6f),
                                        style = Stroke(1.4.dp.toPx()))
                                    drawCircle(muted, radius = size.width * .14f)
                                }
                            }
                        }
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = {
                            focus.clearFocus()
                            keyboard?.hide()
                            error = !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() || password.isBlank()
                            if (!error) pendingAction = strings[R.string.sign_in]
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("sign_in"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = green, contentColor = palette.onPrimary
                        )
                    ) { Text(strings[R.string.sign_in]) }
                    Spacer(Modifier.weight(1f).heightIn(min = 24.dp))
                    Row(
                        Modifier.align(Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings[R.string.no_account_yet], color = muted, fontSize = 14.sp)
                        TextButton(onClick = onRegister) {
                            Text(strings[R.string.register])
                        }
                    }
                }
            }
            pendingAction?.let { title ->
                AlertDialog(
                    onDismissRequest = { pendingAction = null },
                    title = { Text(title) },
                    text = { Text(strings[R.string.this_feature_will_be_available_after_connecting_authentication]) },
                    confirmButton = {
                        TextButton(onClick = { pendingAction = null }) { Text(strings[R.string.close]) }
                    }
                )
            }
        }
    }
}

@Composable
fun RegistrationScreen(onBack: () -> Unit) {
    val strings = LocalUiStrings.current
    val cities = demoCities(strings)
    var step by rememberSaveable { mutableIntStateOf(1) }
    var nickname by rememberSaveable { mutableStateOf("") }
    var first by rememberSaveable { mutableStateOf("") }
    var last by rememberSaveable { mutableStateOf("") }
    var birthday by rememberSaveable { mutableStateOf("") }
    var country by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var emailError by remember { mutableStateOf(false) }
    var photo by rememberSaveable { mutableStateOf<String?>(null) }
    var password by remember { mutableStateOf("") }
    var repeat by remember { mutableStateOf("") }
    var finished by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var photoLoading by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            photoLoading = true
            photoError = null
            val decoded = withContext(Dispatchers.IO) {
                runCatching {
                    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                    require(options.outWidth > 0 && options.outHeight > 0)
                    options.inSampleSize = (maxOf(options.outWidth, options.outHeight) / 512).coerceAtLeast(1)
                    options.inJustDecodeBounds = false
                    val preview = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                    requireNotNull(preview).recycle()
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }.isSuccess
            }
            if (decoded) photo = uri.toString() else photoError = strings[R.string.could_not_open_this_photo_choose_another_image]
            photoLoading = false
        }
    }
    val back: () -> Unit = { if (step > 1) step-- else onBack() }
    BackHandler { back() }
    val rules = listOf(password.length in 8..72,
        password.any { it.isLowerCase() } && password.any { it.isUpperCase() },
        password.any { it.isDigit() },
        password.any { !it.isLetterOrDigit() && !it.isWhitespace() })
    Page(step) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(back) { Text("‹", fontSize = 28.sp) }
            Column(Modifier.weight(1f)) {
                Text(strings.format(R.string.step_of_3, step), fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) { index ->
                        Box(Modifier.weight(1f).height(4.dp).background(
                            if (index < step) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            CircleShape))
                    }
                }
            }
            Text(listOf(strings[R.string.about_you], strings[R.string.photo], strings[R.string.password])[step - 1], fontSize = 12.sp)
        }
        Text(listOf(strings[R.string.tell_us_about_yourself], strings[R.string.add_a_photo], strings[R.string.choose_a_password])[step - 1], fontSize = 30.sp)
        Text(listOf(strings[R.string.only_email_is_required_you_can_add_everything_else_to_your_profil],
            strings[R.string.help_friends_recognize_you_in_the_feed_and_on_routes_you_can_skip],
            strings[R.string.one_last_step_to_finish_your_account])[step - 1], fontSize = 14.sp)
        when (step) {
            1 -> {
                FormField(strings[R.string.nickname], nickname, { nickname = it }, strings[R.string.aknur_travels])
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.weight(1f)) { FormField(strings[R.string.first_name], first, { first = it }, strings[R.string.aknur]) }
                    Box(Modifier.weight(1f)) { FormField(strings[R.string.last_name], last, { last = it }, strings[R.string.tolymbek]) }
                }
                BirthdayField(birthday) { birthday = it }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.weight(1f)) { ChoiceField(strings[R.string.country], country, cities.keys.toList()) { country = it; city = "" } }
                    Box(Modifier.weight(1f)) { ChoiceField(strings[R.string.city], city, cities[country].orEmpty()) { city = it } }
                }
                FormField(strings[R.string.email], email, { email = it; emailError = false }, strings[R.string.you_example_com], error = emailError)
                if (emailError) Text(strings[R.string.enter_a_valid_email], color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.weight(1f).heightIn(min = 32.dp))
                MainButton(strings[R.string.next]) {
                    emailError = !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
                    if (!emailError) step = 2
                }
                TextButton(onBack, Modifier.align(Alignment.CenterHorizontally)) { Text(strings[R.string.already_have_an_account_sign_in]) }
            }
            2 -> {
                Spacer(Modifier.weight(1f).heightIn(min = 50.dp))
                Box(Modifier.align(Alignment.CenterHorizontally).size(180.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface).clickable { picker.launch(arrayOf("image/jpeg", "image/png", "image/heic", "image/heif")) },
                    contentAlignment = Alignment.Center) {
                    if (photo == null) Text(strings[R.string.nchoose_photo]) else AvatarPhoto(photo!!)
                }
                if (photoLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
                photoError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Text(if (photo == null) strings[R.string.jpg_png_or_heic_square_photos_work_best] else strings[R.string.photo_added],
                    Modifier.align(Alignment.CenterHorizontally), fontSize = 13.sp)
                Spacer(Modifier.weight(1f).heightIn(min = 50.dp))
                MainButton(if (photo == null) strings[R.string.upload_photo] else strings[R.string.next], enabled = !photoLoading) {
                    if (photo == null) picker.launch(arrayOf("image/jpeg", "image/png", "image/heic", "image/heif")) else step = 3
                }
                TextButton({ if (photo == null) step = 3 else picker.launch(arrayOf("image/jpeg", "image/png", "image/heic", "image/heif")) },
                    Modifier.align(Alignment.CenterHorizontally)) { Text(if (photo == null) strings[R.string.skip] else strings[R.string.choose_another_photo]) }
            }
            3 -> {
                FormField(strings[R.string.password], password, { password = it }, strings[R.string.choose_a_password], password = true)
                Surface(shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(strings[R.string.text8_to_72_characters], strings[R.string.lowercase_and_uppercase_letters], strings[R.string.at_least_one_digit], strings[R.string.a_special_character_such_as])
                            .forEachIndexed { index, label -> Text((if (rules[index]) "✓  " else "○  ") + label,
                                color = if (rules[index]) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp) }
                    }
                }
                FormField(strings[R.string.repeat_password], repeat, { repeat = it }, strings[R.string.enter_the_same_password_again], password = true)
                Spacer(Modifier.weight(1f).heightIn(min = 32.dp))
                MainButton(strings[R.string.create_account], rules.all { it } && password == repeat) { finished = true }
                Text(strings[R.string.the_button_becomes_available_when_your_password_meets_the_rules_a], fontSize = 12.sp)
            }
        }
    }
    if (finished) AlertDialog(onDismissRequest = { finished = false },
        title = { Text(strings[R.string.form_completed]) },
        text = { Text(strings[R.string.this_is_a_registration_demo_account_creation_will_be_available_af]) },
        confirmButton = { TextButton({ finished = false; onBack() }) { Text(strings[R.string.back_to_sign_in]) } })
}

@Composable
fun AvatarPhoto(uri: String) {
    val strings = LocalUiStrings.current
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(null, uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(Uri.parse(uri))?.use { BitmapFactory.decodeStream(it, null, options) }
                options.inSampleSize = (maxOf(options.outWidth, options.outHeight) / 512).coerceAtLeast(1)
                options.inJustDecodeBounds = false
                context.contentResolver.openInputStream(Uri.parse(uri))?.use { BitmapFactory.decodeStream(it, null, options)?.asImageBitmap() }
            }.getOrNull()
        }
    }
    bitmap?.let { Image(it, strings[R.string.selected_photo], Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
        ?: Text(strings[R.string.photo])
}





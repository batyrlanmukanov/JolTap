package com.example.joltap.core.ui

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
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import com.example.joltap.R
import com.example.joltap.core.ui.*
import com.example.joltap.core.i18n.*
import com.example.joltap.data.demo.demoCities

@Composable
fun Page(scrollKey: Any? = Unit, content: @Composable ColumnScope.() -> Unit) {
    val strings = LocalUiStrings.current
    val scrollState = key(scrollKey) { rememberScrollState() }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(Modifier.safeDrawingPadding().imePadding(), contentAlignment = Alignment.TopCenter) {
            val height = maxHeight
            Column(
                Modifier.widthIn(max = 720.dp).fillMaxWidth().verticalScroll(scrollState)
                    .heightIn(min = height).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp), content = content
            )
        }
    }
}

@Composable
fun FormField(label: String, value: String, change: (String) -> Unit,
              placeholder: String = "", password: Boolean = false, error: Boolean = false,
              enabled: Boolean = true, multiline: Boolean = false) {
    val strings = LocalUiStrings.current
    var visible by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, fontSize = 14.sp)
        OutlinedTextField(value, change, Modifier.fillMaxWidth().semantics { contentDescription = label },
            placeholder = { Text(placeholder) }, singleLine = !multiline, enabled = enabled,
            isError = error, shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface),
            keyboardOptions = KeyboardOptions(keyboardType = when {
                password -> KeyboardType.Password
                label == strings[R.string.email] -> KeyboardType.Email
                else -> KeyboardType.Text
            }),
            visualTransformation = if (password && !visible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = if (password) {{ TextButton(onClick = { visible = !visible }) {
                PasswordEye(visible)
            } }} else null
        )
    }
}

@Composable
fun MainButton(text: String, enabled: Boolean = true, action: () -> Unit) {
    val strings = LocalUiStrings.current
    Button(action, Modifier.fillMaxWidth().heightIn(min = 52.dp), enabled = enabled) { Text(text) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChoiceField(label: String, value: String, options: List<String>, change: (String) -> Unit) {
    val strings = LocalUiStrings.current
    var expanded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val enabled = options.isNotEmpty()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, fontSize = 14.sp)
        ExposedDropdownMenuBox(expanded && enabled, { if (enabled) expanded = !expanded }) {
            OutlinedTextField(value, {}, readOnly = true, enabled = enabled,
                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled).fillMaxWidth().semantics { contentDescription = label },
                singleLine = true, shape = RoundedCornerShape(8.dp),
                placeholder = { Text(strings[if(enabled) R.string.select_4dd259 else R.string.choose_a_country_first]) },
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) })
            ExposedDropdownMenu(expanded && enabled, { expanded = false; query = "" }) {
                if(options.size > 8) OutlinedTextField(query, { query = it },
                    modifier = Modifier.padding(8.dp), singleLine = true,
                    placeholder = { Text(strings[R.string.search]) })
                options.filter { it.contains(query, ignoreCase = true) }.forEach { option ->
                    DropdownMenuItem(text = { Text(option) },
                        trailingIcon = if(option == value) {{ Text("✓") }} else null,
                        onClick = { change(option); expanded = false; query = "" })
                }
            }
        }
    }
}

@Composable
fun BirthdayField(value: String, change: (String) -> Unit) {
    val strings = LocalUiStrings.current
    val context = LocalContext.current
    Text(strings[R.string.date_of_birth], fontSize = 14.sp)
    OutlinedButton(onClick = {
        val initial = Calendar.getInstance().apply { add(Calendar.YEAR, -20) }
        if (value.isNotBlank()) {
            runCatching {
                SimpleDateFormat("dd.MM.yyyy", Locale.ROOT).apply { isLenient = false }.parse(value)
            }.getOrNull()?.let { initial.time = it }
        }
        DatePickerDialog(context, { _, year, month, day ->
            change("%02d.%02d.%04d".format(day, month + 1, year))
        }, initial.get(Calendar.YEAR), initial.get(Calendar.MONTH), initial.get(Calendar.DAY_OF_MONTH)).apply {
            datePicker.maxDate = System.currentTimeMillis()
            setButton(DatePickerDialog.BUTTON_NEUTRAL, strings[R.string.clear]) { _, _ -> change("") }
        }.show()
    }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
        Text(value.ifEmpty { strings[R.string.dd_mm_yyyy] })
        Spacer(Modifier.weight(1f))
        Text("▦")
    }
}


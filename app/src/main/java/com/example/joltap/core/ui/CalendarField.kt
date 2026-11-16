package com.example.joltap.core.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.joltap.R
import com.example.joltap.core.i18n.LocalUiStrings
import java.text.SimpleDateFormat
import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale

@Composable fun BirthdayField(value: String, change: (String) -> Unit) {
 val s=LocalUiStrings.current
 var open by rememberSaveable { mutableStateOf(false) }
 Text(s[R.string.date_of_birth],style=MaterialTheme.typography.bodyMedium)
 OutlinedButton({open=true},Modifier.fillMaxWidth().heightIn(min=52.dp),shape=RoundedCornerShape(8.dp)) {
  Text(value.ifEmpty {s[R.string.dd_mm_yyyy]},Modifier.weight(1f));Text("▦")
 }
 if(open) key(value) {
  val initial=remember {Calendar.getInstance().apply {
   add(Calendar.YEAR,-20)
   runCatching {SimpleDateFormat("dd.MM.yyyy",Locale.ROOT).apply{isLenient=false}.parse(value)}.getOrNull()?.let{time=it}
  }}
  var year by rememberSaveable {mutableIntStateOf(initial.get(Calendar.YEAR))}
  var month by rememberSaveable {mutableIntStateOf(initial.get(Calendar.MONTH))}
  var selected by rememberSaveable {mutableStateOf(value)}
  var years by rememberSaveable {mutableStateOf(false)}
  var yearStart by rememberSaveable {mutableIntStateOf(year-5)}
  val today=Calendar.getInstance()
  Dialog({open=false}) {
   Surface(shape=RoundedCornerShape(24.dp)) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
     Row(verticalAlignment=Alignment.CenterVertically) {
      IconButton({if(years) yearStart-=12 else if(month==0){month=11;year--}else month--},Modifier.semantics{contentDescription=s[R.string.calendar_previous]}) {Text("‹")}
      TextButton({years=!years;yearStart=year-5},Modifier.weight(1f).testTag("calendar_mode")) {
       Text(if(years) "$yearStart–${yearStart+11}" else DateFormatSymbols(s.locale).months[month]+" $year")
      }
      IconButton({if(years) yearStart+=12 else if(month==11){month=0;year++}else month++},Modifier.semantics{contentDescription=s[R.string.next]}) {Text("›")}
     }
     if(years) {
      repeat(4) {row -> Row {repeat(3) {col -> val candidate=yearStart+row*3+col
       TextButton({year=candidate;years=false},Modifier.weight(1f).heightIn(min=48.dp),enabled=candidate<=today.get(Calendar.YEAR)) {Text(candidate.toString())}
      }}}
     } else {
      val first=Calendar.getInstance().apply{clear();set(year,month,1)}
      val offset=(first.get(Calendar.DAY_OF_WEEK)+5)%7
      val count=first.getActualMaximum(Calendar.DAY_OF_MONTH)
      val names=DateFormatSymbols(s.locale).shortWeekdays
      Row {repeat(7) {index -> Text(names[(index+1)%7+1],Modifier.weight(1f),style=MaterialTheme.typography.labelSmall)}}
      repeat((offset+count+6)/7) {row -> Row {
       repeat(7) {col ->
        val day=row*7+col-offset+1
        if(day !in 1..count) Spacer(Modifier.weight(1f).height(44.dp)) else {
         val date=Calendar.getInstance().apply{clear();set(year,month,day)}
         val text=String.format(Locale.ROOT,"%02d.%02d.%04d",day,month+1,year)
         TextButton({selected=text},Modifier.weight(1f).heightIn(min=44.dp).semantics{contentDescription=text},enabled=date.timeInMillis<=today.timeInMillis,
          contentPadding=PaddingValues(0.dp),colors=ButtonDefaults.textButtonColors(containerColor=if(selected==text) MaterialTheme.colorScheme.secondaryContainer else androidx.compose.ui.graphics.Color.Transparent)) {Text(day.toString())}
        }
       }
      }}
     }
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
      TextButton({change("");open=false}) {Text(s[R.string.clear])}
      Button({change(selected);open=false},enabled=selected.isNotBlank(),modifier=Modifier.testTag("calendar_done")) {Text(s[R.string.calendar_done])}
     }
    }
   }
  }
 }
}

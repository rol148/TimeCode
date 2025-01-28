package com.nvrsk.timecode

import android.annotation.SuppressLint
import android.widget.DatePicker
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.DatePicker
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.substring
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.nvrsk.timecode.Sources.alphabet
import com.nvrsk.timecode.Sources.getZodiacs
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Date
import java.util.Locale

@Composable
fun Code() {
    ViginerCodeScreen()
}

@Composable
fun ViginerCodeScreen() {
    val clipboardManager = LocalClipboardManager.current
    var showDatePicker by remember { mutableStateOf(false) }

    var text by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(getCurrentDate()) }

    if (showDatePicker) {
        DatePickerModal(
            onDateSelected = { pickedDate ->
                date =
                    Instant.ofEpochMilli(pickedDate!!).atZone(ZoneId.systemDefault()).toLocalDate()
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(56.dp)
    ) {
        Row {
            TextField(
                value = date.dayOfMonth.toString() + " " + date.month.getDisplayName(
                    TextStyle.FULL,
                    Locale("ru")
                ) + " " + date.year.toString(),
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(
                            painter = painterResource(id = R.drawable.calendar_month_24dp),
                            contentDescription = "Calendar"
                        )
                    }
                }
            )

        }
        Box(Modifier.weight(1F)) {

            OutlinedTextField(
                modifier = Modifier.fillMaxSize(),
                value = text,
                onValueChange = { text = it },
                label = { Text("Введите сообщение") },
            )
            IconButton(
                onClick = { copy(text, clipboardManager) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(vertical = 8.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.content_copy_24dp),
                    contentDescription = "Copy"
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth()) {
            FilledTonalButton(
                onClick = { text = decrypt(text, date) },
                modifier = Modifier.weight(1F),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text("Расшифровать")
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(
                onClick = { text = encrypt(text, date) },
                modifier = Modifier.weight(1F),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text("Зашифровать")
            }
        }
        Spacer(modifier = Modifier.height(80.dp))

    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerModal(
    onDateSelected: (Long?) -> Unit,
    onDismiss: () -> Unit,
) {
    val datePickerState = rememberDatePickerState()

    DatePickerDialog(
        confirmButton = {
            TextButton(
                onClick = {
                    onDateSelected(datePickerState.selectedDateMillis)
                    onDismiss()
                }
            ) { Text("Ok") }
        },
        onDismissRequest = onDismiss,
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) {
        DatePicker(state = datePickerState)
    }
}


@Composable
fun TextFieldWithIcon(modifier: Modifier, content: String) {
    var text by remember { mutableStateOf(content) }

    Box(modifier = modifier) {

        OutlinedTextField(
            modifier = Modifier.fillMaxSize(),
            value = text,
            onValueChange = { text = it },
            label = { Text("Введите сообщение") },
        )
        IconButton(
            onClick = { /*TODO*/ },
            modifier = Modifier
                .padding(8.dp)
                .align(Alignment.TopEnd)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.content_copy_24dp),
                contentDescription = "Copy"
            )
        }
    }
}

fun copy(text: String, clipboardManager: ClipboardManager) {
    clipboardManager.setText(AnnotatedString(text))
}

fun getCurrentDate(): LocalDate {
    val date = LocalDate.now()
    return date
}

fun encrypt(text: String, date: LocalDate = getCurrentDate()): String {

    val codeText = text.replace("[^а-яА-Я]".toRegex(), "").lowercase()
    val shifts = getShifts(codeText.length, date)
    val keyText = getKeyText(codeText.length, date)
    var encryptedText = ""

    for (i in codeText.indices) {
        val keyLetter = keyText[i]
        val letter = codeText[i]
        val letterIndex = alphabet.indexOf(letter)
        val keyLetterIndex = alphabet.indexOf(keyLetter)
        val newLetterIndex = (letterIndex + keyLetterIndex + shifts[i] % 10) % alphabet.length
        encryptedText += alphabet[newLetterIndex]
    }

    return encryptedText
}

fun decrypt(text: String, date: LocalDate = getCurrentDate()): String {

    val keyText = getKeyText(text.length, date)
    val shifts = getShifts(text.length, date)
    var decryptedText = ""

    for (i in text.indices) {
        val keyLetter = keyText[i]
        val letter = text[i]
        val letterIndex = alphabet.indexOf(letter)
        val keyLetterIndex = alphabet.indexOf(keyLetter)
        val oldLetterIndex =
            (letterIndex - keyLetterIndex - shifts[i] % 10 + alphabet.length) % alphabet.length
        decryptedText += alphabet[oldLetterIndex]
    }

    return decryptedText
}

fun getShifts(length: Int, date: LocalDate = getCurrentDate()): List<Int> {
    val formatter = DateTimeFormatter.ofPattern("ddMMyyyy")
    var shift = date.format(formatter).replace("0", "").take(4).toInt()
    val shifts = mutableListOf<Int>()
    for (i in 1..length) {
        shift = (shift * shift) % 1000000 / 100
        shifts.add(shift)
    }
    return shifts
}

fun getKeyText(textLength: Int, date: LocalDate = getCurrentDate()): String {
    var key = ""

    getZodiacs(date).forEach { it ->
        if (date in it.dateBefore..it.dateAfter) {
            val dayOfWeek = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale("ru"))
            val zodiac = it.zodiac
            if (date.dayOfMonth % 2 == 0) {
                repeat(5) { i -> key += if (i % 2 == 0) zodiac[i] else dayOfWeek[i] }
            } else {
                repeat(5) { i -> key += if (i % 2 == 0) dayOfWeek[i] else zodiac[i] }
            }
        }
    }
    val keyText = key.repeat(textLength / key.length + 1).substring(0, textLength)
    return keyText
}

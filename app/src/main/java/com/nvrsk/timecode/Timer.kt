package com.nvrsk.timecode

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun Timer() {
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val primaryColor = MaterialTheme.colorScheme.primary

    var currentTime by remember { mutableStateOf(LocalTime.now()) }
    var textColor by remember { mutableStateOf(secondaryColor) }

    fun toggleTextColor() {
        textColor = if (textColor == secondaryColor) primaryColor else secondaryColor
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = LocalTime.now()
            delay(1000)
        }
    }

    val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    val formattedTime = currentTime.format(formatter)

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.align(Alignment.Center)) {
            Box(
                modifier = Modifier
                    .size(400.dp)
            ) {

                Icon(
                    painter = painterResource(id = R.drawable.empty_timer_24dp),
                    contentDescription = "Timer",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxSize(),
                    tint = MaterialTheme.colorScheme.secondaryContainer
                )

                Text(
                    text = formattedTime,
                    fontSize = 48.sp,
                    color = textColor,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = 16.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { toggleTextColor() }),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun IconContainer(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
    ) {
        /*Image(
            painter = painterResource(id = R.drawable.empty_timer_24dp),
            contentDescription = "Timer",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )*/

        Icon(
            painter = painterResource(id = R.drawable.empty_timer_24dp),
            contentDescription = "Timer",
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxSize(),
            tint = MaterialTheme.colorScheme.secondaryContainer
        )

        Text(
            text = "00:00:00",
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.align(Alignment.Center),
            fontSize = 48.sp,
            textAlign = TextAlign.Center
        )
    }
}
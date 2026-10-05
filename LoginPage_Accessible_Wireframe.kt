// Testing code merge

package com.example.a11yui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val BgBlack = Color(0xFF000000)
val TextWhite = Color(0xFFFFFFFF)
val AccentYellow = Color(0xFFFFFF00)
val ErrorRed = Color(0xFFFF0000)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AccessibleWireframe() }
    }
}

@Composable
fun AccessibleWireframe() {
    var name by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgBlack)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "WELCOME",
            color = TextWhite,
            fontSize = 40.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.semantics {
                contentDescription = "Welcome screen title"
            }
        )
        Text(
            text = "ENTER YOUR NAME",
            color = AccentYellow,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            textStyle = LocalTextStyle.current.copy(
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .semantics { contentDescription = "Name input field" },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentYellow,
                unfocusedBorderColor = TextWhite,
                cursorColor = AccentYellow
            )
        )
        Button(
            onClick = { },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 88.dp)
                .semantics { contentDescription = "Continue button" },
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentYellow,
                contentColor = BgBlack
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "CONTINUE",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black
            )
        }
        OutlinedButton(
            onClick = {  },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 88.dp)
                .semantics { contentDescription = "Cancel button" },
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = ErrorRed
            )
        ) {
            Text(
                text = "⚠ CANCEL",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = ErrorRed
            )
        }
    }
}

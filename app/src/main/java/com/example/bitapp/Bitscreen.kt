package com.example.bitapp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

@Composable
fun BitScreen() {
    val clipboard = LocalClipboardManager.current
    var selectedTab by remember { mutableStateOf(0) }

    var value: Int by remember { mutableStateOf(0) }
    var inputText by remember { mutableStateOf("0") }

    var numA: Int by remember { mutableStateOf(13) }
    var numB: Int by remember { mutableStateOf(7) }
    var opIndex by remember { mutableStateOf(0) }
    val ops = listOf("AND", "OR", "XOR")

    val res = if (opIndex == 0) {
        numA and numB
    } else if (opIndex == 1) {
        numA or numB
    } else {
        numA xor numB
    }

    Column(
        modifier = Modifier
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("32 бита") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Операции A и B") }
            )
        }

        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (selectedTab == 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("DEC: $value", fontSize = 22.sp)
                        Text("HEX: ${toHexText(value)}", fontSize = 18.sp)
                        Text("BIN: ${toBinText(value)}", fontSize = 14.sp)
                    }
                    Button(onClick = {
                        val copyText = "DEC: $value\nHEX: ${toHexText(value)}\nBIN: ${toBinText(value)}"
                        clipboard.setText(AnnotatedString(copyText))
                    }) {
                        Text("Копировать")
                    }
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { text ->
                        inputText = text
                        val number = text.toIntOrNull()
                        if (number != null) {
                            value = number
                        }
                    },
                    label = { Text("Введите число") }
                )

                for (r in 0..3) {
                    BitRow8(value, 31 - r * 8, false) { i ->
                        value = value xor (1 shl i)
                        inputText = value.toString()
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    Button(onClick = {
                        value = 0
                        inputText = "0"
                    }) {
                        Text("Сброс")
                    }
                    Button(onClick = {
                        value = Random.nextInt()
                        inputText = value.toString()
                    }) {
                        Text("Случайное число")
                    }
                    Button(onClick = {
                        value = value.inv()
                        inputText = value.toString()
                    }) {
                        Text("NOT")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    Button(onClick = {
                        value = value shl 1
                        inputText = value.toString()
                    }) {
                        Text("<<")
                    }
                    Button(onClick = {
                        value = value shr 1
                        inputText = value.toString()
                    }) {
                        Text(">>")
                    }
                    Button(onClick = {
                        value = value ushr 1
                        inputText = value.toString()
                    }) {
                        Text(">>>")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    Button(onClick = {
                        value = value - 1
                        inputText = value.toString()
                    }) {
                        Text("-1")
                    }
                    Button(onClick = {
                        value = value + 1
                        inputText = value.toString()
                    }) {
                        Text("+1")
                    }
                }
            } else {
                Text("A — DEC: $numA, HEX: ${toHexText(numA)}")
                BitRow8(numA, 7, false) { i ->
                    numA = numA xor (1 shl i)
                }

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    for (idx in 0..2) {
                        SegmentedButton(
                            selected = opIndex == idx,
                            onClick = { opIndex = idx },
                            shape = SegmentedButtonDefaults.itemShape(idx, 3)
                        ) {
                            Text(ops[idx])
                        }
                    }
                }

                Text("B — DEC: $numB, HEX: ${toHexText(numB)}")
                BitRow8(numB, 7, false) { i ->
                    numB = numB xor (1 shl i)
                }

                Text("DEC: $res, HEX: ${toHexText(res)}")
                BitRow8(res, 7, true) {}
            }
        }
    }
}

@Composable
fun BitRow8(num: Int, startBit: Int, isResult: Boolean, onClick: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (c in 0..7) {
            val i = startBit - c
            val bit = (num shr i) and 1

            val bgColor = if (bit == 1) {
                if (isResult) Color(0xFFFF9800) else Color.Blue
            } else {
                Color.LightGray
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .background(bgColor)
                    .clickable(enabled = !isResult) { onClick(i) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = bit.toString(),
                    color = if (bit == 1 && !isResult) Color.White else Color.Black
                )
            }
        }
    }
}
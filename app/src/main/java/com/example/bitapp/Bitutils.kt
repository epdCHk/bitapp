package com.example.bitapp

fun toHexText(value: Int): String = "0x" + String.format("%08X", value)

fun toBinText(value: Int): String =
    (31 downTo 0).joinToString("") { i ->
        val bit = (value shr i) and 1
        if (i % 8 == 0 && i != 0) "$bit " else "$bit"
    }
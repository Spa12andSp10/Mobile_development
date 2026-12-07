package com.example.cryptowatch.data

enum class Fiat(val code: String) {
    USD("usd"),
    EUR("eur"),
    JPY("jpy");

    override fun toString(): String = code.uppercase()
}

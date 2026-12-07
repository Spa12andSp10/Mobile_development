package com.example.cryptowatch.data

enum class Crypto(val symbol: String, val title: String) {
    BTC("BTC", "Bitcoin (BTC)"),
    ETH("ETH", "Ethereum (ETH)"),
    SOL("SOL", "Solana (SOL)");

    override fun toString(): String = title
}

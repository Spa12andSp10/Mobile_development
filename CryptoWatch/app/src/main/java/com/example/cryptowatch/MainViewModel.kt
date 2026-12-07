package com.example.cryptowatch

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cryptowatch.data.Crypto
import com.example.cryptowatch.data.Fiat
import com.example.cryptowatch.data.Quote
import com.example.cryptowatch.data.QuoteLoader
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val quoteLoader = QuoteLoader()

    private val _quotes = MutableLiveData<List<Quote>>(emptyList())
    val quotes: LiveData<List<Quote>> = _quotes

    private val _selectedCrypto = MutableLiveData(Crypto.BTC)
    val selectedCrypto: LiveData<Crypto> = _selectedCrypto

    private val _selectedFiat = MutableLiveData(Fiat.USD)
    val selectedFiat: LiveData<Fiat> = _selectedFiat

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    init {
        loadQuotes()
    }

    fun selectCrypto(crypto: Crypto) {
        if (_selectedCrypto.value == crypto) return

        _selectedCrypto.value = crypto
        _quotes.value = emptyList()
        loadQuotes()
    }

    fun selectFiat(fiat: Fiat) {
        _selectedFiat.value = fiat
    }

    fun loadQuotes() {
        val crypto = _selectedCrypto.value ?: return

        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            try {
                quoteLoader.loadQuotes(crypto)
                    .onSuccess { _quotes.value = it }
                    .onFailure { _error.value = it.message ?: "Не удалось загрузить котировки" }
            } finally {
                _loading.value = false
            }
        }
    }
}

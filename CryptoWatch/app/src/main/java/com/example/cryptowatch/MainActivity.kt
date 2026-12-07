package com.example.cryptowatch

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.cryptowatch.data.Crypto
import com.example.cryptowatch.data.Fiat
import com.example.cryptowatch.data.Quote
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel

    private lateinit var cryptoSpinner: Spinner
    private lateinit var fiatSpinner: Spinner
    private lateinit var pairTextView: TextView
    private lateinit var priceTextView: TextView
    private lateinit var errorTextView: TextView
    private lateinit var progressBar: ProgressBar

    private var quotes: List<Quote> = emptyList()
    private var selectedCrypto: Crypto = Crypto.BTC
    private var selectedFiat: Fiat = Fiat.USD

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this).get(MainViewModel::class.java)

        initView()
        observeViewModel()
    }

    private fun initView() {
        cryptoSpinner = findViewById(R.id.spinner_crypto)
        fiatSpinner = findViewById(R.id.spinner_fiat)
        pairTextView = findViewById(R.id.text_pair)
        priceTextView = findViewById(R.id.text_price)
        errorTextView = findViewById(R.id.text_error)
        progressBar = findViewById(R.id.progress)
        val refreshButton: Button = findViewById(R.id.btn_refresh)

        cryptoSpinner.adapter = createAdapter(Crypto.entries.map { it.title })
        fiatSpinner.adapter = createAdapter(Fiat.entries.map { it.code.uppercase() })

        cryptoSpinner.setSelection(Crypto.entries.indexOf(selectedCrypto))
        fiatSpinner.setSelection(Fiat.entries.indexOf(selectedFiat))

        cryptoSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                selectedCrypto = Crypto.entries[position]
                viewModel.selectCrypto(selectedCrypto)
                renderPair()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        fiatSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                selectedFiat = Fiat.entries[position]
                viewModel.selectFiat(selectedFiat)
                renderPair()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        refreshButton.setOnClickListener { viewModel.loadQuotes() }
    }

    private fun createAdapter(items: List<String>): ArrayAdapter<String> {
        return ArrayAdapter(this, android.R.layout.simple_spinner_item, items).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
    }

    private fun observeViewModel() {
        viewModel.quotes.observe(this) { loadedQuotes ->
            quotes = loadedQuotes
            renderPair()
        }

        viewModel.loading.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            cryptoSpinner.isEnabled = !isLoading
            fiatSpinner.isEnabled = !isLoading
        }

        viewModel.error.observe(this) { message ->
            if (message.isNullOrBlank()) {
                errorTextView.visibility = View.GONE
            } else {
                errorTextView.text = message
                errorTextView.visibility = View.VISIBLE
            }
        }

        viewModel.selectedCrypto.observe(this) { crypto ->
            selectedCrypto = crypto
            val position = Crypto.entries.indexOf(crypto)
            if (position >= 0 && cryptoSpinner.selectedItemPosition != position) {
                cryptoSpinner.setSelection(position)
            }
            renderPair()
        }

        viewModel.selectedFiat.observe(this) { fiat ->
            selectedFiat = fiat
            val position = Fiat.entries.indexOf(fiat)
            if (position >= 0 && fiatSpinner.selectedItemPosition != position) {
                fiatSpinner.setSelection(position)
            }
            renderPair()
        }
    }

    private fun renderPair() {
        val fiatCode = selectedFiat.code.uppercase()
        pairTextView.text = getString(R.string.pair_format, selectedCrypto.symbol, fiatCode)

        val quote = quotes.firstOrNull {
            it.symbol == selectedCrypto.symbol && it.currency == fiatCode
        }

        priceTextView.text = if (quote == null) {
            getString(R.string.price_placeholder)
        } else {
            getString(R.string.price_format, formatPrice(quote.price), fiatCode)
        }
    }

    private fun formatPrice(price: Double): String {
        return if (price >= 1.0) {
            String.format(Locale.US, "%,.2f", price)
        } else {
            String.format(Locale.US, "%.6f", price)
        }
    }
}

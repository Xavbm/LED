package com.example.ledv2

import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
import android.graphics.PorterDuff
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import androidx.appcompat.app.AppCompatActivity
import android.widget.LinearLayout
import android.widget.PopupWindow
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.ledv2.databinding.ActivityMainBinding
import com.example.ledv2.databinding.PopupViewBinding
import com.madrapps.pikolo.listeners.SimpleColorSelectionListener
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.request
import io.ktor.http.HttpMethod
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var END_POINT = "http://192.168."
    private lateinit var ENDING_NUMBER: String
    private val client = HttpClient()
    private var _connected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize View Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.imageView.background.setColorFilter(-8553094, PorterDuff.Mode.MULTIPLY)

        ENDING_NUMBER = getIpEndSharedPref() ?: "1"
        binding.endingIpAddress.setText(ENDING_NUMBER)

        binding.ipResult.setOnClickListener {
            val inflater = getSystemService(LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val popupBinding = PopupViewBinding.inflate(inflater)  // View Binding for the popup

            val popupWindow = PopupWindow(
                popupBinding.root,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            popupWindow.showAtLocation(binding.mainLayout, Gravity.CENTER, 0, 0)
            popupWindow.isFocusable = true
            popupWindow.update()

            popupBinding.etPopup.setText(ENDING_NUMBER)

            popupBinding.btPopup.setOnClickListener {
                try {
                    ENDING_NUMBER = popupBinding.etPopup.text.toString()
                    binding.endingIpAddress.text = ENDING_NUMBER
                    lifecycleScope.launch { testServer() }
                } catch (e: Exception) {
                    binding.ipResult.text = getString(R.string.ip_address_not_connected)
                    binding.ipResult.setTextColor(getColor(R.color.server_not_connected))
                }
                popupWindow.dismiss()
            }
        }

        // Test server on app startup
        lifecycleScope.launch { testServer() }
        binding.buttonOpenAll.setOnClickListener {
            if (_connected) {
                lifecycleScope.launch {
                    client.request("$END_POINT$ENDING_NUMBER/all/open") {
                        method = HttpMethod.Get
                    }
                }
                binding.imageView.background.setColorFilter(-1, PorterDuff.Mode.MULTIPLY)
            }
        }

        binding.buttonCloseAll.setOnClickListener {
            if (_connected) {
                lifecycleScope.launch {
                    client.request("$END_POINT$ENDING_NUMBER/all/close") {
                        method = HttpMethod.Get
                    }
                }
                binding.imageView.background.setColorFilter(-16777216, PorterDuff.Mode.MULTIPLY)
            }
        }

        binding.colorPicker.setColorSelectionListener(object : SimpleColorSelectionListener() {
            override fun onColorSelected(color: Int) {
                binding.imageView.background.setColorFilter(color, PorterDuff.Mode.MULTIPLY)
                val colorHexa = String.format("#%06X", 0xFFFFFF and color).trimStart('#')
                if (_connected) {
                    lifecycleScope.launch {
                        client.request("$END_POINT$ENDING_NUMBER/all/color?color=$colorHexa") {
                            method = HttpMethod.Post
                            headers.append("Connection", "close")
                        }
                    }
                }
            }
        })
    }

    private suspend fun testServer() {
        setIpEndSharedPref()
        try {
            withTimeout(3000) {
                val response = client.request("$END_POINT$ENDING_NUMBER/") {
                    method = HttpMethod.Get
                }

                val body: String = response.body()
                if (body == "Hello Led God") {
                    binding.ipResult.text = getString(R.string.ip_address_connected)
                    binding.ipResult.setTextColor(getColor(R.color.server_connected))
                    ENDING_NUMBER = binding.endingIpAddress.text.toString()
                    _connected = true
                }
            }
        } catch (e: Exception) {
            binding.ipResult.text = getString(R.string.ip_address_not_connected)
            binding.ipResult.setTextColor(getColor(R.color.server_not_connected))
        }
    }

    private fun setIpEndSharedPref() {
        val sharedPref = this.getPreferences(MODE_PRIVATE) ?: return
        with(sharedPref.edit()) {
            putString(getString(R.string.shared_pref_id_end), ENDING_NUMBER)
            apply()
        }
    }

    private fun getIpEndSharedPref(): String? {
        val sharedPref = this.getPreferences(MODE_PRIVATE)
        return sharedPref.getString(getString(R.string.shared_pref_id_end), "1")
    }
}
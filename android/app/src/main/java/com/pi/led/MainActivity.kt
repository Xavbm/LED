package com.pi.led

import android.graphics.PorterDuff
import android.os.Bundle
import android.view.TextureView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.madrapps.pikolo.listeners.SimpleColorSelectionListener
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.utils.io.streams.asOutput
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.coroutines.*
import java.io.IOException
import java.lang.Exception
import java.lang.Thread.sleep
import java.net.ConnectException
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private var END_POINT = "http://192.168.0."
    private var ENDING_NUMBER = "123"
    private val client = HttpClient()
    private var _connected = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ending_ip_address.setText(ENDING_NUMBER)

        GlobalScope.launch {
            testServer()
        }

        button_open_all.setOnClickListener {
            if(_connected){
                GlobalScope.launch {
                    client.get<String>(
                        "$END_POINT$ENDING_NUMBER/all/open"
                    )
                }
            }
        }

        button_close_all.setOnClickListener {
            if(_connected){
                GlobalScope.launch {
                    client.get<String>(
                        "$END_POINT$ENDING_NUMBER/all/close"
                    )
                }
            }
        }

        colorPicker.setColorSelectionListener(object : SimpleColorSelectionListener() {
            override fun onColorSelected(color: Int) { // Do whatever you want with the color
                imageView.background.setColorFilter(color, PorterDuff.Mode.MULTIPLY)
                val colorHexa = String.format("#%06X",0xFFFFFF and color).trimStart('#')
                if(_connected){
                    GlobalScope.launch {
                        client.post<String>(
                            "$END_POINT$ENDING_NUMBER/all/color?color=$colorHexa"
                        )
                    }
                }
            }
        })
    }

    private suspend fun testServer() {
        try {
            val result = client.get<String>("$END_POINT$ENDING_NUMBER/"){
                withTimeout(3000){
                    ip_result.text = getString(R.string.ip_address_not_connected)
                    ip_result.setTextColor(getColor(R.color.server_not_connected))
                }
            }

            if(result == "Hello Led God") {
                ip_result.text = getString(R.string.ip_address_connected)
                ip_result.setTextColor(getColor(R.color.server_connected))
                ENDING_NUMBER = ending_ip_address.text.toString()
                _connected = true
            }
        }  catch (e: Exception){
            ip_result.text = getString(R.string.ip_address_not_connected)
            ip_result.setTextColor(getColor(R.color.server_not_connected))
        }

    }
}

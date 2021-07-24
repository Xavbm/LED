package com.pi.led

import android.content.Context
import android.graphics.PorterDuff
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.PopupWindow
import androidx.appcompat.app.AppCompatActivity
import com.madrapps.pikolo.listeners.SimpleColorSelectionListener
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.android.synthetic.main.popup_view.view.*
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class MainActivity : AppCompatActivity() {

    private var END_POINT = "http://192.168.1."
    private lateinit var ENDING_NUMBER : String
    private val client = HttpClient()
    private var _connected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imageView.background.setColorFilter(-8553094, PorterDuff.Mode.MULTIPLY)

        ENDING_NUMBER = getIpEndSharedPref()?: "1"
        ending_ip_address.setText(ENDING_NUMBER)

        ip_result.setOnClickListener {
            val inflater:LayoutInflater = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val view = inflater.inflate(R.layout.popup_view,null)
            val bt = view.bt_popup
            val et = view.et_popup

            val popupWindow = PopupWindow(
                view, // Custom view to show in popup window
                LinearLayout.LayoutParams.WRAP_CONTENT, // Width of popup window
                LinearLayout.LayoutParams.WRAP_CONTENT // Window height
            )
            popupWindow.showAtLocation(main_layout, Gravity.CENTER,0,0)

            popupWindow.setFocusable(true);
            popupWindow.update();

            et.setText(ENDING_NUMBER)

            bt.setOnClickListener {
                try {
                    ENDING_NUMBER = et.text.toString()
                    ending_ip_address.text = ENDING_NUMBER
                    GlobalScope.launch {
                        testServer()
                    }
                } catch (e: Exception){
                    ip_result.text = getString(R.string.ip_address_not_connected)
                    ip_result.setTextColor(getColor(R.color.server_not_connected))
                }
                popupWindow.dismiss()
            }
        }

        // Test server on APP's opening
        GlobalScope.launch {
            testServer()
        }

        // Button OPEN lights
        button_open_all.setOnClickListener {
            if(_connected){
                GlobalScope.launch {
                    client.get<String>(
                        "$END_POINT$ENDING_NUMBER/all/open"
                    )
                }
                imageView.background.setColorFilter(-1, PorterDuff.Mode.MULTIPLY)
            }
        }

        // Button CLOSE lights
        button_close_all.setOnClickListener {
            if(_connected){
                GlobalScope.launch {
                    client.get<String>(
                        "$END_POINT$ENDING_NUMBER/all/close"
                    )
                }
                imageView.background.setColorFilter(-16777216, PorterDuff.Mode.MULTIPLY)
            }
        }

        // Set color with ColorPicker
        colorPicker.setColorSelectionListener(object : SimpleColorSelectionListener() {
            override fun onColorSelected(color: Int) { // Do whatever you want with the color
                imageView.background.setColorFilter(color, PorterDuff.Mode.MULTIPLY)
                print(color)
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

    // Test connection on server
    private suspend fun testServer() {
        setIpEndSharedPref()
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

    // Saved IP in memory
    private fun setIpEndSharedPref(){
        val sharedPref = this.getPreferences(Context.MODE_PRIVATE) ?: return
        with (sharedPref.edit()) {
            putString(getString(R.string.shared_pref_id_end), ENDING_NUMBER)
            commit()
        }
    }

    private fun getIpEndSharedPref(): String?{
        val sharedPref = this.getPreferences(Context.MODE_PRIVATE)
        return sharedPref.getString(getString(R.string.shared_pref_id_end), "1")
    }
}

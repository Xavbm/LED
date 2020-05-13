package com.example.led.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.led.R
import kotlinx.android.synthetic.main.fragment_main.view.*

class PageViewModel : ViewModel() {

    private val _index = MutableLiveData<Int>()
    val textButtonOpenAll: LiveData<String> = Transformations.map(_index) {
        R.string.tab_1_button_open_all.toString()
    }

    val textButtonCloseAll: LiveData<String> = Transformations.map(_index) {
        R.string.tab_1_button_close_all.toString()
    }

    fun setIndex(index: Int) {
        _index.value = index
    }
}
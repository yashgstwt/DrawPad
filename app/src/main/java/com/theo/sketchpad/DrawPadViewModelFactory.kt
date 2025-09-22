package com.theo.sketchpad

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class DrawPadViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DrawPadViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DrawPadViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
package com.theo.sketchpad

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import io.ak1.drawbox.DrawBoxPayLoad
import io.ak1.drawbox.PathWrapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "draw_pad_settings")

class DrawPadViewModel(context: Context) : ViewModel() {

    private val dataStore = context.dataStore
    private val gson = Gson()

    private val _penColor = MutableStateFlow(Color.White)
    val penColor = _penColor.asStateFlow()

    private val _strokeWidth = MutableStateFlow(10f)
    val strokeWidth = _strokeWidth.asStateFlow()

    private val _bgColor = MutableStateFlow(Color.Black)
    val bgColor = _bgColor.asStateFlow()

    private val _drawBoxPayLoad = MutableStateFlow<DrawBoxPayLoad?>(null)
    val drawBoxPayLoad = _drawBoxPayLoad.asStateFlow()

    init {
        viewModelScope.launch {
            val preferences = dataStore.data.first()
            _penColor.value = Color(preferences[PEN_COLOR_KEY] ?: Color.White.toArgb())
            _strokeWidth.value = preferences[STROKE_WIDTH_KEY] ?: 10f
            _bgColor.value = Color(preferences[BG_COLOR_KEY] ?: Color.Black.toArgb())
            val pathsJson = preferences[PATHS_KEY]
            if (pathsJson != null) {
                val type = object : TypeToken<DrawBoxPayLoad>() {}.type
                _drawBoxPayLoad.value = gson.fromJson(pathsJson, type)
            }
        }
    }

    fun setPenColor(color: Color) {
        _penColor.value = color
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[PEN_COLOR_KEY] = color.toArgb()
            }
        }
    }

    fun setStrokeWidth(width: Float) {
        _strokeWidth.value = width
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[STROKE_WIDTH_KEY] = width
            }
        }
    }

    fun setBgColor(color: Color) {
        _bgColor.value = color
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[BG_COLOR_KEY] = color.toArgb()
            }
        }
    }

    fun setDrawBoxPayLoad(payload: DrawBoxPayLoad) {
        _drawBoxPayLoad.value = payload
        viewModelScope.launch {
            val json = gson.toJson(payload)
            dataStore.edit { preferences ->
                preferences[PATHS_KEY] = json
            }
        }
    }

    companion object {
        private val PEN_COLOR_KEY = intPreferencesKey("pen_color")
        private val STROKE_WIDTH_KEY = floatPreferencesKey("stroke_width")
        private val BG_COLOR_KEY = intPreferencesKey("bg_color")
        private val PATHS_KEY = stringPreferencesKey("paths")
    }
}

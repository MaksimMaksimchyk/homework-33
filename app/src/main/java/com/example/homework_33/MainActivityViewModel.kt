package com.example.homework_33

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class MainActivityViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<UIstate>(UIstate.Start())
    val uiState = _uiState.asStateFlow()

    private val _progress = MutableStateFlow<Int>(0)
    val progress = _progress.asStateFlow()

    fun startDownload() {
        viewModelScope.launch {
            _progress.value = 0
            _uiState.value = UIstate.Loading("Загрузка...")
            withContext(Dispatchers.IO) {
                fakeLoad()
            }
            _uiState.value = UIstate.Success("Данные загружены")
        }
    }

    private suspend fun fakeLoad() {
        while (_progress.value < 100) {
            delay(1000)
            val random = Random.nextInt(5, 20)
            _progress.value += random
            if (_progress.value > 100) _progress.value = 100
        }
    }

    sealed interface UIstate {
        data class Loading(val message: String) : UIstate
        data class Success(val result: String) : UIstate
        class Start() : UIstate
    }
}
package mfa.ai.trend_hairstyles.ui.feature.setting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import mfa.ai.trend_hairstyles.data.TraditionalRepository
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(
    private val repository: TraditionalRepository
) : ViewModel() {
    private val _totalCountGenerator = MutableStateFlow<Int>(0)
    val totalCountGenerator : StateFlow<Int> = _totalCountGenerator.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getTotalCountGenerator().collect{
                _totalCountGenerator.value = it
            }
        }
    }

    val turns = repository.getTotalCountGenerator().stateIn(
        scope = viewModelScope,
        initialValue = 4,
        started = SharingStarted.WhileSubscribed(5000)
    )

    fun updateTurnsWatchAds() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentTurns = turns.value
            repository.setTotalCountGenerator(currentTurns + 3)
        }
    }
}
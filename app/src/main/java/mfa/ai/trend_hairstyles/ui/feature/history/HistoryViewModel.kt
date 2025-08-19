package mfa.ai.trend_hairstyles.ui.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mfa.ai.trend_hairstyles.data.TraditionalHistoryEntity
import mfa.ai.trend_hairstyles.data.TraditionalRepository
import javax.inject.Inject

sealed class HistoryState{
    object Loading : HistoryState()
    object Success : HistoryState()
    data class Error(val message: String) : HistoryState()
    object Initial : HistoryState()
}

@HiltViewModel
class HistoryViewModel @Inject constructor(private val repository: TraditionalRepository) : ViewModel() {
    private var _state = MutableStateFlow<HistoryState>(HistoryState.Loading)
    val state : StateFlow<HistoryState> = _state.asStateFlow()

    private var _listHistory = MutableStateFlow<List<TraditionalHistoryEntity>>(mutableListOf())
    val listHistory : StateFlow<List<TraditionalHistoryEntity>> = _listHistory.asStateFlow()
    private val _totalCountGenerator = MutableStateFlow<Int>(0)
    val totalCountGenerator : StateFlow<Int> = _totalCountGenerator.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getAllHistory().collect {
                _listHistory.value = it
                _state.value = HistoryState.Success
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            repository.getTotalCountGenerator().collect{
                _totalCountGenerator.value = it
            }
        }
    }


}
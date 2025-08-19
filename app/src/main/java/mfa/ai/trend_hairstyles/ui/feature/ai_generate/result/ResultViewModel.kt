package mfa.ai.trend_hairstyles.ui.feature.ai_generate.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mfa.ai.trend_hairstyles.data.TraditionalHistoryEntity
import mfa.ai.trend_hairstyles.data.TraditionalRepository
import javax.inject.Inject

sealed class ResultImageState{
    object Loading : ResultImageState()
    object Success : ResultImageState()
    data class Error(val message: String) : ResultImageState()
}
@HiltViewModel
class ResultViewModel @Inject constructor(
    private val repository: TraditionalRepository
) : ViewModel() {
    private val _state = MutableStateFlow<ResultImageState>(ResultImageState.Loading)
    val state : StateFlow<ResultImageState> = _state.asStateFlow()
    var id: Int? = null
    private val _traditionalHistoryEntity = MutableStateFlow<TraditionalHistoryEntity?>(null)
    val traditionalHistoryEntity : StateFlow<TraditionalHistoryEntity?> = _traditionalHistoryEntity.asStateFlow()

    fun getID(id : Int) {
        viewModelScope.launch {
            if (id != -1 ) {
                id.let {
                    _traditionalHistoryEntity.value = repository.getHistory(it)
                    _state.value = ResultImageState.Success
                }
            } else {
                _traditionalHistoryEntity.value = repository.getLastedHistory()
                _state.value = ResultImageState.Success
            }
        }
    }

    fun deleteHistory(navigateToBack: () -> Unit) {
        viewModelScope.launch {
            traditionalHistoryEntity.value?.let {
                repository.deleteHistory(it)
                navigateToBack()
            }
        }
    }


}
package mfa.ai.trend_hairstyles.ui.feature.ai_generate

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mfa.ai.trend_hairstyles.BuildConfig
import mfa.ai.trend_hairstyles.R
import mfa.ai.trend_hairstyles.data.TraditionalHistoryEntity
import mfa.ai.trend_hairstyles.data.TraditionalRepository
import mfa.ai.trend_hairstyles.data.remote.AiService
import mfa.ai.trend_hairstyles.data.remote.ContentRequest
import mfa.ai.trend_hairstyles.data.remote.GenerationConfigRequest
import mfa.ai.trend_hairstyles.data.remote.InlineDataRequest
import mfa.ai.trend_hairstyles.data.remote.PartRequest
import mfa.ai.trend_hairstyles.data.remote.RequestModel
import mfa.ai.trend_hairstyles.ui.model.Hairstyle
import mfa.ai.trend_hairstyles.ui.utils.ConvertImage.base64ToBitmap
import mfa.ai.trend_hairstyles.ui.utils.DataDummy
import mfa.ai.trend_hairstyles.ui.utils.DateUtils.checkNewDay
import mfa.ai.trend_hairstyles.ui.utils.DateUtils.convertDateCurrentToString
import mfa.ai.trend_hairstyles.ui.utils.DateUtils.convertStringToDate
import mfa.ai.trend_hairstyles.ui.utils.InternalStorageUtils.saveBitmapToInternalStorage
import mfa.ai.trend_hairstyles.ui.utils.InternetUtils.isConnectedInternet
import mfa.ai.trend_hairstyles.ui.utils.RewardAdUtils
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject


data class AiGenerateImageState (
    val data: Hairstyle? =null,
    val message: String = "",
    val isLoading: Boolean = false
)

@HiltViewModel
class AiGenerateImageViewModel @Inject constructor(
    private val gson : Gson,
    private val apiService : AiService,
    private val repository: TraditionalRepository
) : ViewModel() {
    private val _state = MutableStateFlow(AiGenerateImageState())
    val state : StateFlow<AiGenerateImageState> = _state.asStateFlow()
    private val _totalCountGenerator = MutableStateFlow<Int>(0)
    val totalCountGenerator : StateFlow<Int> = _totalCountGenerator.asStateFlow()
    private var description = ""
    private var nameHairstyle = ""
    private var imageString = ""
    private var colorHex = ""
    val turn : StateFlow<Int> = repository.getTotalCountGenerator()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 4
        )
    val ads = RewardAdUtils()


    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getTotalCountGenerator().collect{
                _totalCountGenerator.value = it
            }
        }
        val data = gson.fromJson(DataDummy.HAIRSTYLE, Hairstyle::class.java)
        nameHairstyle = data[0].name
        description = data[0].description
        _state.update {
            it.copy(data = data)
        }
        handleNextDayTurns()
    }

    fun  setClothesDescription(name : String, theme : String, colorHex : String) {
        description = theme
        nameHairstyle = name
        this.colorHex = colorHex
        Log.d("colorHex", colorHex)
    }

    fun setImageString(value : String) {
        imageString = value
    }

    fun clearErrorText() {
        _state.update { state ->
            state.copy(isLoading = false, message = "")
        }
    }

    fun setStateLoading(isShow : Boolean) {
        _state.update { state ->
            state.copy(isLoading = isShow)
        }
    }

    fun generaImageFromAI(context: Context, resultSuccess : () -> Unit) {
        if (imageString.isEmpty()) {
            _state.update { state ->
                state.copy(isLoading = false,
                    message = context.getString(
                        R.string.choose_your_image
                    ) )
            }
            return
        }

        if(isConnectedInternet(context)) {
            _state.update {
                it.copy(isLoading = true)
            }
            viewModelScope.launch(Dispatchers.IO) {
                val promote = "Edit this photo: Change the hairstyle of the person in the photo to a $nameHairstyle hairstyle. $description. Use the hex hair color '$colorHex'. 'Do not change the face or facial features'."
                Log.d("colorHex", promote)
                val content = ContentRequest(
                    parts = listOf(
                        PartRequest(
                            text = promote,
                            inline_data = null
                        ),
                        PartRequest(
                            text = null,
                            inline_data = InlineDataRequest(
                                mime_type = "image/jpeg",
                                data = imageString
                            )
                        )
                    )
                )
                val config = GenerationConfigRequest(responseModalities = listOf("TEXT", "IMAGE"))
                val requestModel = RequestModel(listOf(content), config)
                val key = randomKey()
                val result = apiService.generateImage("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash-preview-image-generation:generateContent",
                    key, request = requestModel)
                saveUsedKey(key)
                if (result.isSuccessful) {
                    val response = result.body()
                    response?.let {
                        if (it.candidates != null && it.candidates.isNotEmpty()) {
                            var imageResult: String? =  ""
                            if (it.candidates[0].content.parts.size == 2) {
                                if (it.candidates[0].content.parts[0].inlineData != null
                                    && it.candidates[0].content.parts[0].inlineData?.data !=null ) {
                                    val imageBitmap = base64ToBitmap(it.candidates[0].content.parts[0].inlineData?.data ?: "")
                                    imageResult = saveBitmapToInternalStorage(context,imageBitmap!!)
                                } else {
                                    val imageBitmap = base64ToBitmap(it.candidates[0].content.parts[1].inlineData?.data ?: "")
                                    imageResult = saveBitmapToInternalStorage(context,imageBitmap!!)
                                }
                                val entity = TraditionalHistoryEntity(name = nameHairstyle,
                                    des = "",
                                    date = ZonedDateTime.now().format(DateTimeFormatter.ofPattern(("yyyy-MM-dd HH:mm:ss"))),
                                    image = imageResult!!)
                                repository.saveHistory(entity)
                                withContext(Dispatchers.Main) {
                                    resultSuccess()
                                }
                            } else if (it.candidates[0].content.parts.size == 1) {
                                if (it.candidates[0].content.parts[0].inlineData != null) {
                                    val imageBitmap = base64ToBitmap(it.candidates[0].content.parts[0].inlineData?.data ?: "")
                                    imageResult = saveBitmapToInternalStorage(context,imageBitmap!!)
                                    val entity = TraditionalHistoryEntity(name = nameHairstyle,
                                        des = "",
                                        date = ZonedDateTime.now().format(DateTimeFormatter.ofPattern(("yyyy-MM-dd HH:mm:ss"))),
                                        image = imageResult!!)
                                    repository.saveHistory(entity)
                                    withContext(Dispatchers.Main) {
                                        resultSuccess()
                                    }
                                } else {
                                    _state.update { state ->
                                        state.copy(isLoading = false,
                                            message = context.getString(
                                                R.string.generate_images_failure
                                            ) )
                                    }
                                }

                            } else if (it.content != null) {
                                if (it.content.parts.size == 2) {
                                    if (it.content.parts[0].inlineData != null
                                        && it.content.parts[0].inlineData?.data !=null ) {
                                        val imageBitmap = base64ToBitmap(it.content.parts[0].inlineData?.data ?: "")
                                        imageResult = saveBitmapToInternalStorage(context,imageBitmap!!)
                                    } else {
                                        val imageBitmap = base64ToBitmap(it.content.parts[1].inlineData?.data ?: "")
                                        imageResult = saveBitmapToInternalStorage(context,imageBitmap!!)
                                    }
                                    val entity = TraditionalHistoryEntity(name = nameHairstyle,
                                        des = "",
                                        date = ZonedDateTime.now().format(DateTimeFormatter.ofPattern(("yyyy-MM-dd HH:mm:ss"))),
                                        image = imageResult!!)
                                    repository.saveHistory(entity)
                                    withContext(Dispatchers.Main) {
                                        resultSuccess()
                                    }
                                } else if (it.candidates[0].content.parts.size == 1) {
                                    if (it.candidates[0].content.parts[0].inlineData != null) {
                                        val imageBitmap = base64ToBitmap(it.candidates[0].content.parts[0].inlineData?.data ?: "")
                                        imageResult = saveBitmapToInternalStorage(context,imageBitmap!!)
                                        val entity = TraditionalHistoryEntity(name = nameHairstyle,
                                            des = "",
                                            date = ZonedDateTime.now().format(DateTimeFormatter.ofPattern(("yyyy-MM-dd HH:mm:ss"))),
                                            image = imageResult!!)
                                        repository.saveHistory(entity)
                                        withContext(Dispatchers.Main) {
                                            resultSuccess()
                                        }
                                    } else {
                                        _state.update { state ->
                                            state.copy(isLoading = false,
                                                message = context.getString(
                                                    R.string.generate_images_failure
                                                ) )
                                        }
                                    }

                                }
                            } else {
                                _state.update { state ->
                                    state.copy(isLoading = false,
                                        message = context.getString(
                                            R.string.generate_images_failure
                                        ) )
                                }
                            }
                        } else {
                            _state.update { state ->
                                state.copy(isLoading = false,
                                    message = context.getString(
                                        R.string.generate_images_failure
                                    ) )
                            }
                        }
                    }
                    _state.update {
                        it.copy(isLoading = false)
                    }
                } else {
                    _state.update { state ->
                        state.copy(isLoading = false,
                            message = context.getString(
                                R.string.generate_images_failure
                            ) )
                    }
                }
            }
        } else {
            _state.update { state ->
                state.copy(isLoading = false,
                    message = context.getString(
                        R.string.no_internet
                    ) )
            }
        }

    }

    fun handleNextDayTurns() {
        viewModelScope.launch(Dispatchers.IO) {
            val dateString =  repository.isSyncToday()
            val dateSave = convertStringToDate(dateString)
            if (dateSave != null && checkNewDay(dateSave))  {
                repository.setTotalCountGenerator(4)
                repository.setIsSyncToday(convertDateCurrentToString())
            } else if (dateSave == null) {
                repository.setTotalCountGenerator(4)
                repository.setIsSyncToday(convertDateCurrentToString())
            }
        }
    }

    fun updateTurnsAfterUse() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentTurns = turn.value
            if (currentTurns > 0) {
                repository.setTotalCountGenerator(currentTurns - 1)
            }
        }
    }

    fun loadAds(context : Context) {
        _state.update { state -> state.copy(isLoading = true) }
        ads.loadInterstitial(context) {
            _state.update { state -> state.copy(isLoading = false) }
            if (it) {
                ads.showInterstitial(context) {
                    viewModelScope.launch(Dispatchers.IO) {
                        val currentTurns = turn.value
                        repository.setTotalCountGenerator(currentTurns + 3)
                    }
                }
            } else {
                Toast.makeText(
                    context,
                    "Some error occurred, don't get reward ads",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    suspend fun randomKey() : String{
        val keys = listOf(BuildConfig.KEY1, BuildConfig.KEY2, BuildConfig.KEY2, BuildConfig.KEY3,
            BuildConfig.KEY4, BuildConfig.KEY5, BuildConfig.KEY6, BuildConfig.KEY7, BuildConfig.KEY8,
            BuildConfig.KEY9, BuildConfig.KEY10)
        val keyUse =repository.getUsedKeyGenerator()
        val listKeyUse = keyUse.split(",")
        val notUse = keys.filter { !listKeyUse.contains(it) }
        if (notUse.isNotEmpty()) {
            val key = notUse.random()
            return  key
        } else {
            repository.setUsedKeyGenerator("")
            return keys.random()
        }

    }
    suspend fun saveUsedKey(key : String) {

        val keyUse =repository.getUsedKeyGenerator()
        if (keyUse.isEmpty()) {
            repository.setUsedKeyGenerator(key)
        } else {
            repository.setUsedKeyGenerator("$keyUse,$key")
        }
    }
}

package mfa.ai.trend_hairstyles.ui.feature.ai_generate

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import androidx.compose.ui.window.Dialog
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.graphics.toColorInt
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.rememberAsyncImagePainter
import com.github.skydoves.colorpicker.compose.AlphaTile
import com.github.skydoves.colorpicker.compose.BrightnessSlider
import com.github.skydoves.colorpicker.compose.ColorEnvelope
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import mfa.ai.trend_hairstyles.BuildConfig
import mfa.ai.trend_hairstyles.R
import mfa.ai.trend_hairstyles.ui.model.Hairstyle
import mfa.ai.trend_hairstyles.ui.utils.InterstitialAdUtils
import mfa.ai.trend_hairstyles.ui.utils.ViewWithBannerAd
import mfa.ai.trend_hairstyles.ui.utils.toHairstyleDrawable
import mfa.ai.trend_hairstyles.ui.utils.toRgbHexString
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiGenerateImage(
    viewModel: AiGenerateImageViewModel = hiltViewModel(),
    navigateToResult: (Int) -> Unit,
) {
    val context = LocalContext.current
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val turns by viewModel.turn.collectAsStateWithLifecycle()
    var hasCameraPermission by remember { mutableStateOf(false) }
    var rememberUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var tempUri : Uri? = null
    val ads = remember { InterstitialAdUtils() }
    var showDialog by remember { mutableStateOf(false) }
    val totalCountGenerator by viewModel.totalCountGenerator.collectAsStateWithLifecycle()


    val launcherPhoto =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) {
            if (it != null) {
                rememberUri = it
                val value = getBitmapFromUri(context, it)
                if (value.isEmpty()) {
                    Toast.makeText(context, "No image selected", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.setImageString(value)
                }
            } else {
                Toast.makeText(context, "No image selected", Toast.LENGTH_SHORT).show()
            }
            viewModel.setStateLoading(false)
        }
    val launcherCamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) {
        if (it) {
            rememberUri = tempUri
            val value = getBitmapFromUri(context, rememberUri!!)
            if (value.isEmpty()) {
                Toast.makeText(context, "No image selected", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.setImageString(value)
            }
        } else {
            Toast.makeText(context, "No image selected", Toast.LENGTH_SHORT).show()
        }
        viewModel.setStateLoading(false)
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (isGranted) {
            val imageFile = File.createTempFile("IMG_", ".jpg", context.cacheDir).apply {
                createNewFile()
                deleteOnExit()
            }
            val photoUri = FileProvider.getUriForFile(
                context, "${context.packageName}.fileprovider", // Make sure this matches your Manifest
                imageFile
            )
            tempUri = photoUri
            launcherCamera.launch(photoUri)
        }
    }

    SideEffect {
        ads.loadInterstitial(context)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ), title = {
                    Text(
                        text = context.getString(
                            R.string.ai_generate
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }, actions = {
                    Card(
                        modifier = Modifier.padding(end = 12.dp), colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 3.dp, horizontal = 10.dp)
                        ) {
                            Text(
                                text = "$totalCountGenerator",
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.W500
                            )
                            Spacer(Modifier.size(5.dp))
                            Icon(
                                painter = painterResource(id = R.drawable.autorenew_24px),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                })
        },
    ) { innerPadding ->
        ViewWithBannerAd(
            modifier = Modifier.padding(innerPadding), adUnitId = BuildConfig.BANNER2
        ) {
            ConstraintLayout(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp)
            )
            {
                val (contentView,bottomButton) = createRefs()
                Column(
                    modifier = Modifier
                        .constrainAs(contentView) {
                            top.linkTo(parent.top)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            bottom.linkTo(bottomButton.top)
                            height = Dimension.fillToConstraints
                            width = Dimension.fillToConstraints
                        }
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.Start,
                )
                {
                    HairstyleAndThemes(context, uiState.data!!) { nameHairStyle, description, colorHex ->
                        viewModel.setClothesDescription(nameHairStyle, description, colorHex)
                    }

                    Text(
                        text = context.getString(R.string.photo_options),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 12.dp),
                        color = Color.Black.copy(0.8f)
                    )


                    Row(
                        modifier = Modifier
                            .padding(vertical = 8.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                    {
                        Button(
                            onClick = {
                                launcherPhoto.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                                viewModel.setStateLoading(true)
                            }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.baseline_image_24),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.size(5.dp))
                            Text(
                                text = context.getString(R.string.lib_photo),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Spacer(Modifier.size(10.dp))
                        Button(
                            onClick = {
                                hasCameraPermission = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (!hasCameraPermission) {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                } else {
                                    val imageFile = File.createTempFile("IMG_", ".jpg", context.cacheDir).apply {
                                        createNewFile()
                                        deleteOnExit()
                                    }
                                    val photoUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", imageFile)
                                    tempUri = photoUri
                                    launcherCamera.launch(tempUri)
                                    viewModel.setStateLoading(true)
                                }
                            }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.baseline_photo_camera_24),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = context.getString(R.string.take_photo),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    if (rememberUri != null) {
                        Image(
                            painter = rememberAsyncImagePainter(
                                rememberUri
                            ),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .height(400.dp)
                                .fillMaxWidth(),
                            alignment = Alignment.Center

                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .height(400.dp)
                                .fillMaxWidth()
                                .clip(shape = RoundedCornerShape(15.dp))
                                .background(Color.Black.copy(0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.baseline_image_24),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(Color.White.copy(0.6f)),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth(0.5f)
                                    .aspectRatio(1f)// Đảm bảo hình vuông (tuỳ bạn)
                            )
                        }
                    }

                }
                Button(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .constrainAs(bottomButton) {
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            bottom.linkTo(parent.bottom, margin = 12.dp)
                        }
                        .fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    onClick = {
                        if (turns <= 0) {
                            showDialog = true
                        } else {
                            var finishAds = false
                            var finishApi = false
                            ads.showInterstitial(context) {
                                finishAds = true
                                if (finishApi) {
                                    navigateToResult(-1)
                                }
                            }
                            viewModel.generaImageFromAI(context) {
                                finishApi = true
                                viewModel.updateTurnsAfterUse()
                                if (finishAds) {
                                    navigateToResult(-1)
                                }
                            }
                        }
                    },
                )
                {
                    Text(
                        text = context.getString(R.string.generate_images),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(
                                Color.Black.copy(0.8f), shape = MaterialTheme.shapes.medium
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.padding(top = 12.dp))
                        Text(
                            stringResource(R.string.text_gererate_result),
                            style = TextStyle(color = Color.White)
                        )
                    }
                }
            }
            if (!uiState.message.isEmpty()) {
                Toast.makeText(
                    context,
                    uiState.message,
                    Toast.LENGTH_SHORT
                ).show()
                viewModel.clearErrorText()
            }

            if (showDialog) {
                WarningTotalCount(context, viewModel) { showDialog = false }
            }
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HairstyleAndThemes(
    context: Context, data: Hairstyle, onSelected: (String, String, String) -> Unit
) {
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedHairStyleName by remember {
        mutableStateOf(
            data[selectedIndex].name
        )
    }
    var selectedDescription by remember { mutableStateOf(data[selectedIndex].description) }
    var selectedColorHex by rememberSaveable { mutableStateOf("#ff0000") }
    var isDisplayDialog by remember { mutableStateOf(false) }

    ElevatedCard(
        modifier = Modifier
            .padding(top = 6.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        ), colors = CardDefaults.cardColors(
            MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = context.getString(R.string.select_country),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(end = 6.dp),
                color = Color.Black.copy(0.9f),
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.size(4.dp))
            LazyRow {
                data.fastForEachIndexed { index, hairstyle ->
                    item {
                        hairstyle.image.toHairstyleDrawable()?.let {
                            Card(
                                border = BorderStroke(
                                    color = if (selectedIndex == index) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    width = 1.5.dp
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 4.dp
                                ),
                                modifier = Modifier
                                    .width(100.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )

                            ) {
                                Column(
                                    modifier = Modifier
                                        .clickable(
                                            onClick = {
                                                selectedIndex = index
                                                onSelected(hairstyle.name, hairstyle.description, selectedColorHex)
                                            }
                                        ),
                                ) {
                                    Image(
                                        painter = painterResource(id = it),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(100.dp),
                                    )

                                    Text(
                                        text = hairstyle.name,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelMedium,
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        hairstyle.gender.forEachIndexed { index, gender ->
                                            Text(
                                                text = gender,
                                                modifier = Modifier,
                                                style = MaterialTheme.typography.labelSmall,
                                            )
                                            if (index < hairstyle.gender.size - 1) {
                                                Text(
                                                    text = ",",
                                                    style = MaterialTheme.typography.labelSmall,
                                                )
                                            }
                                        }
                                    }
                                }
                                }
                            Spacer(Modifier.size(10.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.size(13.dp))
            HorizontalDivider(color = Color.Gray, thickness = 0.5.dp)
            Spacer(Modifier.size(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = context.getString(R.string.prompt_option),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black.copy(0.9f),
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.size(4.dp))
                Card(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable(
                            onClick = {
                                isDisplayDialog = true
                            }
                        ),
                    border = BorderStroke(
                        color = Color(selectedColorHex.toColorInt()),
                        width = 1.dp
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(selectedColorHex.toColorInt())
                    )
                ) {}

            }

            if (isDisplayDialog) {
                SelectColorDialog(
                    onDismissRequest = { isDisplayDialog = false },
                    initialColor = Color(selectedColorHex.toColorInt()),
                    onSelect = { color ->
                        selectedColorHex = color.toRgbHexString()
                        isDisplayDialog = false
                        onSelected(selectedHairStyleName, selectedDescription, color.toRgbHexString())
                    }
                )
            }
        }
    }
}

@Composable
fun SelectColorDialog(
    initialColor: Color,
    onDismissRequest: () -> Unit,
    onSelect: (Color) -> Unit
) {
    Dialog(
        onDismissRequest = { onDismissRequest() },
    ) {
        val controller = rememberColorPickerController()
        var color by remember { mutableStateOf(initialColor) }

        Card {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(12.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            )
            {
                Text(
                    text = "Select Color",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 25.dp)
                )

                Row (
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(bottom = 15.dp)
                ){
                    AlphaTile(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        controller = controller
                    )
                    Spacer(Modifier.size(5.dp))
                    Text(
                        text = color.toRgbHexString(),
                        modifier = Modifier.padding(start = 16.dp),
                        textAlign = TextAlign.Center,
                        color = color
                    )
                }

                HsvColorPicker(
                    modifier = Modifier
                        .size(150.dp)
                        .padding(bottom = 10.dp),
                    controller = controller,
                    initialColor = color,
                    onColorChanged = { colorEnvelope: ColorEnvelope ->
                        color = colorEnvelope.color
                    }
                )
                BrightnessSlider(
                    modifier = Modifier
                        .wrapContentSize()
                        .padding(bottom = 20.dp)
                        .height(35.dp),
                    controller = controller,
                )
                Button(
                    onClick = {
                        onSelect(color)
                    }
                ) {
                    Text(text = "Select")
                }
            }
        }
    }
}


fun getBitmapFromUri(context: Context, uri: Uri): String {
    try {
        var bitmap = context.contentResolver.openInputStream(uri)?.use { inputStream ->
            BitmapFactory.decodeStream(inputStream)
        }
        if (bitmap == null) {
            return ""
        }

        // Define HD resolution
        val hdWidth = 1280
        val hdHeight = 720

        // Check if image size is greater than HD
        if (bitmap.width > hdWidth || bitmap.height > hdHeight) {
            // Calculate new dimensions while maintaining aspect ratio
            val aspectRatio = bitmap.width.toFloat() / bitmap.height.toFloat()
            val newWidth: Int
            val newHeight: Int
            if (bitmap.width > bitmap.height) { // Landscape
                newWidth = hdWidth
                newHeight = (newWidth / aspectRatio).toInt()
            } else { // Portrait or Square
                newHeight = hdHeight
                newWidth = (newHeight * aspectRatio).toInt()
            }
            bitmap = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
        }
        Log.e("Bitmap", "Width: ${bitmap.width}, Height: ${bitmap.height}")
        val outputStream = ByteArrayOutputStream()
        // Compress the bitmap to PNG format (you can use JPEG or other formats)
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
        // Convert to byte array
        val byteArray = outputStream.toByteArray()
        // Encode to Base64 string
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    } catch (e: IOException) {
        e.printStackTrace()
        return ""
    }
}


@Composable
fun WarningTotalCount(
    context: Context,
    viewModel: AiGenerateImageViewModel,
    isDialogVisible: (Boolean) -> Unit,
) {
    AlertDialog(
        title = { Text(text = stringResource(id = R.string.text_total_count_by_zero)) },
        onDismissRequest = {
            isDialogVisible(false)
        },
        confirmButton = {
            TextButton(onClick = {
                viewModel.loadAds(context)
                isDialogVisible(false)
            }) {
                Text(text = stringResource(id = R.string.dialog_watch_ads))
            }
        })
}
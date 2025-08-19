package mfa.ai.trend_hairstyles.ui.feature.ai_generate.result

import android.content.Intent
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mfa.ai.trend_hairstyles.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import mfa.ai.trend_hairstyles.BuildConfig
import mfa.ai.trend_hairstyles.ui.utils.ViewWithBannerAd
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    viewmodel: ResultViewModel = hiltViewModel(),
    id: Int,
    navigateToBack: () -> Unit
) {
    LaunchedEffect(id) {
        viewmodel.getID(id)
    }
    val context = LocalContext.current
    val uiState by viewmodel.state.collectAsStateWithLifecycle()
    val traditionalHistoryEntity by viewmodel.traditionalHistoryEntity.collectAsStateWithLifecycle()
    var isShowDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                title = {
                    Text(
                        text = stringResource(if (id == -1) R.string.result_title else R.string.history_detail),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navigateToBack() },
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.outline_arrow_back_24),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
            )
        }
    ) { innerPadding ->
        ViewWithBannerAd(
            modifier = Modifier.padding(innerPadding),
            adUnitId = BuildConfig.BANNER3
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()) {
                when (uiState) {
                    is ResultImageState.Loading -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .align(Alignment.Center)
                                .background(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = MaterialTheme.shapes.medium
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
                                stringResource(R.string.loading),
                                style = TextStyle(color = Color.White)
                            )
                        }
                    }

                    is ResultImageState.Success -> {
                        Column(
                            verticalArrangement = Arrangement.Top,
                            horizontalAlignment = Alignment.Start,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                        ){
                            ElevatedCard (
                                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                                modifier = Modifier
                                    .padding(bottom = 12.dp)
                            ){
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if(traditionalHistoryEntity!!.name != "") {
                                        Text(
                                            text = stringResource(R.string.clothes) + " " + traditionalHistoryEntity!!.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            modifier = Modifier
                                                .padding(bottom = 8.dp),
                                            color = Color.Black.copy(0.9f),
                                        )
                                    }
                                    Text(
                                        text = traditionalHistoryEntity!!.date,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.Black.copy(0.9f),
                                    )
                                }
                            }

                            ElevatedCard(
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .weight(1f),
                                shape = RoundedCornerShape(15.dp),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 1.dp
                                )
                            ) {
                                AsyncImage(
                                    modifier = Modifier
                                        .fillMaxSize(),
                                    model = traditionalHistoryEntity!!.image,
                                    contentDescription = null,
                                    contentScale = ContentScale.FillHeight,
                                )
                            }

                            Spacer(Modifier.size(15.dp))

                            Row{
                                Button(
                                    onClick = {
                                        val fileUri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            File(traditionalHistoryEntity!!.image)
                                        )
                                        val shareIntent: Intent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_STREAM, fileUri)
                                            type = "image/jpeg"
                                        }.apply { addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                                        context.startActivity(
                                            Intent.createChooser(
                                                shareIntent,
                                                "Share Image"
                                            )
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.outline_share_24),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Spacer(Modifier.size(5.dp))
                                    Text(
                                        text = stringResource(R.string.share),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color =  MaterialTheme.colorScheme.onPrimary
                                    )
                                }

                                if (id != -1) {
                                    Spacer(Modifier.size(20.dp))
                                    Button(
                                        onClick = { isShowDialog = true },
                                        modifier = Modifier
                                            .weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error
                                        )
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.outline_delete_24),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onError
                                        )
                                        Spacer(Modifier.size(5.dp))
                                        Text(
                                            text = stringResource(R.string.delete),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onError
                                        )
                                    }
                                }
                            }
                        }
                        if (isShowDialog) {
                            AlertDialogExample(
                                onDismissRequest = { isShowDialog = false },
                                onConfirmation = {
                                    viewmodel.deleteHistory() {
                                        isShowDialog = false
                                        navigateToBack()
                                    }
                                },
                                dialogTitle = R.string.delete,
                                dialogText = R.string.message_dialog_delete,
                                icon = R.drawable.outline_delete_24
                            )
                        }
                    }

                    else -> {
                        Text(text = (uiState as ResultImageState.Error).message)
                    }

                }
            }
        }
    }
}

@Composable
fun AlertDialogExample(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    @StringRes dialogTitle: Int,
    @StringRes dialogText: Int,
    @DrawableRes icon: Int,
) {
    Log.d("TAG", "AlertDialogExample: Rendering dialog") // Log khi dialog được render
    AlertDialog(
        icon = {
            Icon(
                painter = painterResource(id = icon), contentDescription = "Example Icon",
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = {
            Text(
                text = stringResource(dialogTitle),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.scrim
            )
        },
        text = {
            Text(
                text = stringResource(dialogText),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.scrim
            )
        },
        onDismissRequest = {
            onDismissRequest()
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmation()
                }
            ) {
                Text(
                    stringResource(R.string.ok),
                    color = MaterialTheme.colorScheme.scrim
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismissRequest()
                }
            ) {
                Text(
                    stringResource(R.string.cancel),
                    color = MaterialTheme.colorScheme.scrim
                )
            }
        }
    )
}



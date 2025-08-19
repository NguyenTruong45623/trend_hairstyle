package mfa.ai.trend_hairstyles.ui.feature.history

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import mfa.ai.trend_hairstyles.BuildConfig
import mfa.ai.trend_hairstyles.R
import mfa.ai.trend_hairstyles.ui.utils.ViewWithBannerAd
import java.io.File


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel = hiltViewModel(),
    navigateToResult: (Int) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val listHistory by viewModel.listHistory.collectAsState()
    val context = LocalContext.current
    val totalCountGenerator by viewModel.totalCountGenerator.collectAsStateWithLifecycle()
    Scaffold(

        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                title = {
                    Text(
                        text = stringResource(R.string.history),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                actions = {
                    Card(
                        modifier = Modifier
                            .padding( end = 12.dp),
                        colors = CardDefaults.cardColors(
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
                }
            )
        }

    ) { innerPadding ->
        ViewWithBannerAd(modifier = Modifier.padding(innerPadding),
            adUnitId = BuildConfig.BANNER1) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(10.dp),
                modifier = Modifier
                    .padding()
                    .fillMaxSize(),
                content = {
                    if (state is HistoryState.Success) {
                        items(listHistory, key = { it.id }) { historyItem ->
                            ElevatedCard(
                                onClick = { navigateToResult(historyItem.id) },
                                modifier = Modifier.padding(5.dp),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 2.dp
                                )
                            ) {
                                ConstraintLayout {
                                    val (image, surface, button) = createRefs()
                                    AsyncImage(
                                        model = historyItem.image,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .constrainAs(image) {
                                                top.linkTo(parent.top)
                                                start.linkTo(parent.start)
                                                end.linkTo(parent.end)
                                                bottom.linkTo(parent.bottom)
                                            }
                                            .aspectRatio(2.5f / 4f)
                                    )

                                    ElevatedCard(
                                        modifier = Modifier
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                            .wrapContentSize()
                                            .constrainAs(surface){
                                                bottom.linkTo(image.bottom)
                                                start.linkTo(image.start)
                                                end.linkTo(image.end)
                                            },
                                        shape = CircleShape,
                                        elevation = CardDefaults.cardElevation(
                                            defaultElevation = 5.dp,
                                        ),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface.copy(0.9f)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(4.dp)
                                                .clip(shape = CircleShape),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            if(historyItem.name != "") {
                                                Text(
                                                    text = historyItem.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(0.7f),
                                                )
                                            }
                                        }
                                    }

                                    IconButton(
                                        onClick = {
                                            val fileUri = FileProvider.getUriForFile(
                                                context,
                                                "${context.packageName}.fileprovider",
                                                File(historyItem.image)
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
                                        colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.primary
                                        ),
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .constrainAs(button) {
                                                top.linkTo(parent.top)
                                                end.linkTo(parent.end)
                                            }
                                            .wrapContentSize(),

                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.outline_share_24),
                                            contentDescription = null
                                        )
                                    }
                                }
                            }
                        }

                    }
                }
            )
        }
    }
}


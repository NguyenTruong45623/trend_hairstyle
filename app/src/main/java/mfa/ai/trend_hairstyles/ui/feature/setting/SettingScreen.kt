@file:OptIn(ExperimentalMaterial3Api::class)

package mfa.ai.trend_hairstyles.ui.feature.setting

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mfa.ai.trend_hairstyles.BuildConfig
import mfa.ai.trend_hairstyles.R
import mfa.ai.trend_hairstyles.ui.utils.RewardAdUtils
import mfa.ai.trend_hairstyles.ui.utils.ViewWithBannerAd

@Composable
fun SettingScreen(
    viewModel: SettingViewModel = hiltViewModel()
) {
    val ads = RewardAdUtils()
    var showLoading by remember { mutableStateOf(false) }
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
                        text = stringResource(R.string.setting),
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
        val context = LocalContext.current
        ViewWithBannerAd(
            modifier = Modifier.padding(innerPadding),
            adUnitId = BuildConfig.BANNER3
        ) {
            Box {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                ) {
                    ItemSetting(
                        title = stringResource(R.string.watch_ad_to_get_more),
                        onClick = {
                            showLoading = true
                            ads.loadInterstitial(context) {
                                showLoading = false
                                if (it) {
                                    ads.showInterstitial(context) {
                                        viewModel.updateTurnsWatchAds()
                                    }
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Some error occurred, don't get reward ads",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        icon = R.drawable.ads_click_24px
                    )
                    ItemSetting(
                        title = stringResource(R.string.share_app),
                        onClick = {
                            val sendIntent: Intent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "${context.getString(R.string.share_application_message)}${context.packageName}"
                                )
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, null)
                            context.startActivity(shareIntent)
                        },
                        icon = R.drawable.mobile_share_24px
                    )
                    ItemSetting(
                        title = stringResource(R.string.rate_app),
                        onClick = {
                            try {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("market://details?id=${context.packageName}")
                                    )
                                )
                            } catch (e: ActivityNotFoundException) {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")
                                    )
                                )
                            }
                        },
                        icon = R.drawable.star_rate_24px
                    )
                    ItemSetting(
                        title = stringResource(R.string.explore_more_apps),
                        onClick = {
                            try {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("market://dev?id=3T-Tech")
                                    )
                                )
                            } catch (e: ActivityNotFoundException) {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://play.google.com/store/apps/developer?id=3T-Tech")
                                    )
                                )
                            }
                        },
                        icon = R.drawable.captive_portal_24px
                    )
                }
            }
            if (showLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background.copy(0.2f)),
                ) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(
                                MaterialTheme.colorScheme.surface,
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
                            stringResource(R.string.text_gererate_result),
                            style = TextStyle(color = Color.White)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ItemSetting(
    title: String,
    onClick: () -> Unit,
    @DrawableRes icon: Int,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 10.dp,
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.onSurface
            )

            Icon(
                painter = painterResource(id = R.drawable.outline_keyboard_arrow_right_24),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

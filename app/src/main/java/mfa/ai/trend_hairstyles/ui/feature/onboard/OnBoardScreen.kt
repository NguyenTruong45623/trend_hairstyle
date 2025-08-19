package mfa.ai.trend_hairstyles.ui.feature.onboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import mfa.ai.trend_hairstyles.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.delay

@Composable
fun OnBoardScreen(
    navigateAiGenerate: () -> Unit
) {
    val samples = listOf(R.drawable.temp1, R.drawable.temp2, R.drawable.temp3, R.drawable.temp4, R.drawable.temp5)
    var imageSample by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val navigationBarHeightDp = with(density) {
        WindowInsets.navigationBars.getBottom(this).toDp()
    }


    LaunchedEffect(Unit) {
        while (true) {
            imageSample = (imageSample + 1) % samples.size
            delay(5000)
        }
    }
    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        contentWindowInsets = WindowInsets(top = 0.dp, bottom = 0.dp)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Image(
                painter = painterResource(id = samples[imageSample]),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.scrim.copy(0.9f)
                        ),
                        startY = 0f
                    ))
            )

            Column(
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(0.8f),
                )

                Text(
                    text = stringResource(R.string.introduce_text),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .padding(16.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimary.copy(0.8f)
                )

                Button(
                    onClick = { navigateAiGenerate() },
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(20.dp),
                    contentPadding = PaddingValues(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text(
                        text = stringResource(R.string.get_start),
                        color = MaterialTheme.colorScheme.onSecondary,
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.outline_arrow_forward_24),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = 8.dp),
                        tint = MaterialTheme.colorScheme.onSecondary
                    )
                }
                Spacer(Modifier.height(navigationBarHeightDp))
            }
        }
    }
}

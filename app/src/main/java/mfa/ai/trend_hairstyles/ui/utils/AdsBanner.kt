package mfa.ai.trend_hairstyles.ui.utils

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

@Composable
fun BannerAd(adUnitId: String,  modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context ->
            AdView(context).apply {
                setAdSize( AdSize.BANNER)
                this.adUnitId = adUnitId
                adListener = object : AdListener() {
                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        Log.e("BannerAd", "onAdFailedToLoad: ${adError.message}")
                    }

                    override fun onAdLoaded() {
                        Log.e("BannerAd", "Success")
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        },
        modifier = modifier.fillMaxWidth()
    )
}


@Composable
fun ViewWithBannerAd(adUnitId: String,  modifier: Modifier = Modifier,  content: @Composable () -> Unit) {
    ConstraintLayout (modifier = modifier.fillMaxSize()){
        val (content, bannerAd) = createRefs()
        Box(
            Modifier
                .constrainAs(content) {
                    top.linkTo(parent.top)
                    bottom.linkTo(bannerAd.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                }.fillMaxSize()) {
            content()
        }
        BannerAd(adUnitId, modifier = Modifier.height(AdSize.BANNER.height.dp)
            .constrainAs(bannerAd) {
                bottom.linkTo(parent.bottom)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            })
    }
}
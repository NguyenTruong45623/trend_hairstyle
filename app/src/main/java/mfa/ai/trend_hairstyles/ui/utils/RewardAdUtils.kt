package mfa.ai.trend_hairstyles.ui.utils

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import mfa.ai.trend_hairstyles.BuildConfig

class RewardAdUtils {
    var rewardedAd: RewardedAd? = null
    fun loadInterstitial(context: Context, onCallback: (Boolean) -> Unit) {
        RewardedAd.load(
            context,
            BuildConfig.REWARD,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    onCallback(true)
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    rewardedAd = null
                    onCallback(false)
                }
            },
        )
    }

    fun showInterstitial(context: Context, onAdDismissed: (Int) -> Unit) {
        val activity = context.findActivity()

        if (rewardedAd != null && activity != null) {
            rewardedAd?.fullScreenContentCallback =
                object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        // Called when fullscreen content is dismissed.
                        // Don't forget to set the ad reference to null so you
                        // don't show the ad a second time.
                        removeInterstitial()
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                        // Called when fullscreen content failed to show.
                        // Don't forget to set the ad reference to null so you
                        // don't show the ad a second time.
                        removeInterstitial()
                        onAdDismissed(0)
                    }

                    override fun onAdShowedFullScreenContent() {
                        // Called when fullscreen content is shown.

                    }

                    override fun onAdImpression() {
                        // Called when an impression is recorded for an ad.
                    }

                    override fun onAdClicked() {

                    }
                }
            rewardedAd?.show(activity){
                val rewardAmount = it.amount
                onAdDismissed(rewardAmount)
            }
        }
    }

    fun removeInterstitial() {
        rewardedAd?.fullScreenContentCallback = null
        rewardedAd = null
    }

    fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
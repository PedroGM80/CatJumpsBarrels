package com.teckelsoft.catjump

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Anuncios intersticiales de AdMob con consentimiento UMP (RGPD).
 * Se muestran solo al acabar una partida y como mucho uno cada BuildConfig.AD_MIN_INTERVAL_MS.
 */
class AdManager(private val activity: Activity) {

    private val consentInfo = UserMessagingPlatform.getConsentInformation(activity)
    private val initialized = AtomicBoolean(false)
    private val handler = Handler(Looper.getMainLooper())
    private var interstitial: InterstitialAd? = null
    private var loading = false
    private var lastShownAt = SystemClock.elapsedRealtime()

    fun start() {
        val params = ConsentRequestParameters.Builder().build()
        consentInfo.requestConsentInfoUpdate(activity, params, {
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                if (consentInfo.canRequestAds()) initAds()
            }
        }, {
            // Sin respuesta del servidor de consentimiento: se usa lo que hubiera guardado
            if (consentInfo.canRequestAds()) initAds()
        })
        if (consentInfo.canRequestAds()) initAds()
    }

    private fun initAds() {
        if (!initialized.compareAndSet(false, true)) return
        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder()
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_PG)
                .build()
        )
        Thread {
            MobileAds.initialize(activity) {}
            handler.post { load() }
        }.start()
    }

    private fun load() {
        if (loading || interstitial != null || !initialized.get()) return
        loading = true
        InterstitialAd.load(activity, BuildConfig.INTERSTITIAL_ID, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    loading = false
                    interstitial = ad
                    Log.d(TAG, "Intersticial cargado")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    loading = false
                    Log.d(TAG, "Fallo al cargar: ${error.message}")
                    handler.postDelayed({ load() }, RETRY_MS)
                }
            })
    }

    /** Llamar al acabar una partida. No hace nada si es pronto o no hay anuncio listo. */
    fun showInterstitialIfAllowed() {
        handler.post {
            val ad = interstitial ?: return@post load()
            if (SystemClock.elapsedRealtime() - lastShownAt < BuildConfig.AD_MIN_INTERVAL_MS) return@post
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    interstitial = null
                    load()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    interstitial = null
                    load()
                }
            }
            lastShownAt = SystemClock.elapsedRealtime()
            Log.d(TAG, "Mostrando intersticial")
            ad.show(activity)
        }
    }

    fun privacyOptionsRequired(): Boolean =
        consentInfo.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    fun showPrivacyOptions() {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) {}
    }

    private companion object {
        const val TAG = "CatJumpAds"
        const val RETRY_MS = 30_000L
    }
}

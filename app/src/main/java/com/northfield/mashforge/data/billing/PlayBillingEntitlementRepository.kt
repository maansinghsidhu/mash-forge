package com.northfield.mashforge.data.billing

import android.app.Activity
import android.content.Context
import android.os.Build
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.mashforge.BuildConfig
import com.northfield.mashforge.data.prefs.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AppTier {
    FREE,
    PRO,
}

data class ProProductInfo(
    val productId: String,
    val title: String,
    val displayPrice: String,
    val periodLabel: String,
    val isSubscription: Boolean,
    val isBestValue: Boolean = false,
)

data class EntitlementState(
    val tier: AppTier = AppTier.FREE,
    val isDebugPreview: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val isBillingConnected: Boolean = false,
    val activeProductId: String? = null,
    val statusMessage: String = "",
)

interface EntitlementRepository {
    val state: StateFlow<EntitlementState>
    val products: StateFlow<List<ProProductInfo>>
    val isDebugPreviewAllowed: Boolean
    suspend fun refreshEntitlements()
    fun launchPurchase(activity: Activity, productId: String)
    suspend fun setDebugProPreview(enabled: Boolean)
}

object BillingCatalog {
    const val PRO_MONTHLY_ID = "mashforge_pro_monthly"
    const val PRO_YEARLY_ID = "mashforge_pro_yearly"
    const val PRO_LIFETIME_ID = "mashforge_pro_lifetime"

    val defaultProducts: List<ProProductInfo> = listOf(
        ProProductInfo(
            productId = PRO_MONTHLY_ID,
            title = "MashForge Pro Monthly",
            displayPrice = "$4.99",
            periodLabel = "/month",
            isSubscription = true,
        ),
        ProProductInfo(
            productId = PRO_YEARLY_ID,
            title = "MashForge Pro Annual",
            displayPrice = "$29.99",
            periodLabel = "/year",
            isSubscription = true,
            isBestValue = true,
        ),
        ProProductInfo(
            productId = PRO_LIFETIME_ID,
            title = "MashForge Pro Lifetime",
            displayPrice = "$59.99",
            periodLabel = "one-time",
            isSubscription = false,
        ),
    )
}

class PlayBillingEntitlementRepository(
    context: Context,
    private val preferencesRepository: PreferencesRepository,
) : EntitlementRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val productDetailsCache = mutableMapOf<String, ProductDetails>()

    private val _state = MutableStateFlow(EntitlementState())
    override val state: StateFlow<EntitlementState> = _state.asStateFlow()

    private val _products = MutableStateFlow(BillingCatalog.defaultProducts)
    override val products: StateFlow<List<ProProductInfo>> = _products.asStateFlow()

    override val isDebugPreviewAllowed: Boolean
        get() = BuildConfig.DEBUG

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                scope.launch { handlePurchases(purchases.orEmpty()) }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.value = _state.value.copy(statusMessage = "Purchase canceled.")
            }
            else -> {
                val msg = billingResult.debugMessage.ifBlank { "Error ${billingResult.responseCode}" }
                _state.value = _state.value.copy(
                    statusMessage = "Billing update: $msg",
                )
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .build()

    init {
        scope.launch {
            val prefs = preferencesRepository.getSnapshot()
            if (isDebugPreviewAllowed && prefs.debugProPreview) {
                _state.value = _state.value.copy(
                    tier = AppTier.PRO,
                    isDebugPreview = true,
                    statusMessage = "Debug Pro Preview active",
                )
            }
            connectAndQuery()
        }
    }

    private fun connectAndQuery() {
        if (Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) {
            return
        }
        if (billingClient.isReady) {
            queryCatalogAndPurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        val connected = result.responseCode == BillingClient.BillingResponseCode.OK
                        _state.value = _state.value.copy(isBillingConnected = connected)
                        if (connected) {
                            queryCatalogAndPurchases()
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.value = _state.value.copy(isBillingConnected = false)
                    }
                },
            )
        }
    }

    private fun queryCatalogAndPurchases() {
        querySubsDetails()
        queryInAppDetails()
        scope.launch { refreshEntitlements() }
    }

    private fun querySubsDetails() {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(BillingCatalog.PRO_MONTHLY_ID)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(BillingCatalog.PRO_YEARLY_ID)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                ),
            )
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, result ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                updateCatalogFromDetails(result.productDetailsList)
            }
        }
    }

    private fun queryInAppDetails() {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(BillingCatalog.PRO_LIFETIME_ID)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                ),
            )
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, result ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                updateCatalogFromDetails(result.productDetailsList)
            }
        }
    }

    private fun updateCatalogFromDetails(detailsList: List<ProductDetails>) {
        if (detailsList.isEmpty()) return
        detailsList.forEach { productDetailsCache[it.productId] = it }
        _products.value = BillingCatalog.defaultProducts.map { base ->
            val live = productDetailsCache[base.productId] ?: return@map base
            val formattedPrice = if (base.isSubscription) {
                live.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
                    ?: base.displayPrice
            } else {
                live.oneTimePurchaseOfferDetails?.formattedPrice ?: base.displayPrice
            }
            base.copy(displayPrice = formattedPrice)
        }
    }

    override suspend fun refreshEntitlements() {
        val prefs = preferencesRepository.getSnapshot()
        if (isDebugPreviewAllowed && prefs.debugProPreview) {
            _state.value = _state.value.copy(
                tier = AppTier.PRO,
                isDebugPreview = true,
                isPendingPurchase = false,
                statusMessage = "Debug Pro Preview active",
            )
            return
        }

        if (!billingClient.isReady) {
            connectAndQuery()
            return
        }

        val allPurchases = mutableListOf<Purchase>()
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(),
        ) { res, list ->
            if (res.responseCode == BillingClient.BillingResponseCode.OK) {
                allPurchases += list
            }
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),
            ) { inAppRes, inAppList ->
                if (inAppRes.responseCode == BillingClient.BillingResponseCode.OK) {
                    allPurchases += inAppList
                }
                scope.launch { handlePurchases(allPurchases) }
            }
        }
    }

    private suspend fun handlePurchases(purchases: List<Purchase>) {
        val prefs = preferencesRepository.getSnapshot()
        if (isDebugPreviewAllowed && prefs.debugProPreview) {
            _state.value = _state.value.copy(
                tier = AppTier.PRO,
                isDebugPreview = true,
                isPendingPurchase = false,
            )
            return
        }

        val validIds = setOf(
            BillingCatalog.PRO_MONTHLY_ID,
            BillingCatalog.PRO_YEARLY_ID,
            BillingCatalog.PRO_LIFETIME_ID,
        )
        val matching = purchases.filter { p -> p.products.any { it in validIds } }
        val purchased = matching.firstOrNull { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        val pending = matching.any { it.purchaseState == Purchase.PurchaseState.PENDING }

        if (purchased != null) {
            if (!purchased.isAcknowledged) {
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchased.purchaseToken)
                    .build()
                billingClient.acknowledgePurchase(ackParams) { }
            }
            _state.value = _state.value.copy(
                tier = AppTier.PRO,
                isDebugPreview = false,
                isPendingPurchase = false,
                activeProductId = purchased.products.firstOrNull(),
                statusMessage = "MashForge Pro active",
            )
        } else if (pending) {
            _state.value = _state.value.copy(
                tier = AppTier.FREE,
                isDebugPreview = false,
                isPendingPurchase = true,
                statusMessage = "Purchase pending Google Play confirmation",
            )
        } else {
            _state.value = _state.value.copy(
                tier = AppTier.FREE,
                isDebugPreview = false,
                isPendingPurchase = false,
                activeProductId = null,
            )
        }
    }

    override fun launchPurchase(activity: Activity, productId: String) {
        val details = productDetailsCache[productId]
        if (!billingClient.isReady || details == null) {
            _state.value = _state.value.copy(
                statusMessage = "Google Play Billing unavailable on this device. Install via Google Play to subscribe.",
            )
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    override suspend fun setDebugProPreview(enabled: Boolean) {
        if (!isDebugPreviewAllowed) return
        if (enabled) {
            _state.value = _state.value.copy(
                tier = AppTier.PRO,
                isDebugPreview = true,
                isPendingPurchase = false,
                statusMessage = "Debug Pro Preview enabled for verification",
            )
            preferencesRepository.setDebugProPreview(true)
        } else {
            _state.value = _state.value.copy(
                tier = AppTier.FREE,
                isDebugPreview = false,
                statusMessage = "Returned to Free tier",
            )
            preferencesRepository.setDebugProPreview(false)
            refreshEntitlements()
        }
    }
}

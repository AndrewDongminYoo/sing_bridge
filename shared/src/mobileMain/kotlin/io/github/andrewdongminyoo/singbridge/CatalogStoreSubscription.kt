package io.github.andrewdongminyoo.singbridge

import com.revenuecat.purchases.kmp.Purchases
import com.revenuecat.purchases.kmp.PurchasesConfiguration
import com.revenuecat.purchases.kmp.models.CacheFetchPolicy
import com.revenuecat.purchases.kmp.models.CustomerInfo
import com.revenuecat.purchases.kmp.models.DeviceIdentifierCollectionMode
import com.revenuecat.purchases.kmp.models.EntitlementVerificationMode
import com.revenuecat.purchases.kmp.models.OwnershipType
import com.revenuecat.purchases.kmp.models.Package
import com.revenuecat.purchases.kmp.models.PeriodUnit
import com.revenuecat.purchases.kmp.models.PurchasesError
import com.revenuecat.purchases.kmp.models.PurchasesErrorCode
import com.revenuecat.purchases.kmp.models.Store
import com.revenuecat.purchases.kmp.models.SubscriptionOption
import com.revenuecat.purchases.kmp.models.VerificationResult
import com.revenuecat.purchases.kmp.models.billingPeriod
import com.revenuecat.purchases.kmp.models.fullPricePhase
import com.revenuecat.purchases.kmp.models.isPrepaid

// Each native WebView owns a controller and sends fixed action names and numeric access check IDs.
class CatalogStoreSubscription(
    publicKey: String,
    android: Boolean,
    private val evaluate: (String) -> Unit,
    private val confirm: (String) -> Unit,
) {
    private val store = if (android) Store.PLAY_STORE else Store.APP_STORE
    private val purchases = publicKey.takeIf { it.startsWith(if (android) "goog_" else "appl_") }?.let { key ->
        runCatching {
            if (Purchases.isConfigured) {
                Purchases.sharedInstance
            } else {
                Purchases.configure(
                    PurchasesConfiguration.Builder(key)
                        .deviceIdentifierCollectionMode(DeviceIdentifierCollectionMode.MANUAL_ONLY)
                        .verificationMode(EntitlementVerificationMode.INFORMATIONAL)
                        .build(),
                )
            }
        }.getOrNull()
    }
    private var latestCheckId = 0
    private var revision = 0
    private var transaction = false
    private var disposed = false
    private var confirmedPurchase: (() -> Unit)? = null

    fun receive(message: String, interactive: Boolean) {
        if (disposed || message.length > 24) return
        val action = message.substringBefore(':')
        val id = message.substringAfter(':', "").toIntOrNull() ?: return
        val catalogRestore = id == 0 && action == "restore"
        if (id <= 0 && !catalogRestore) return
        when (action) {
            "refresh" -> {
                if (id <= latestCheckId) return
                latestCheckId = id
                if (transaction) publish("checking") else refresh()
            }

            "purchase", "restore" -> {
                if (!interactive || (!catalogRestore && id != latestCheckId) || transaction) return
                val sdk = purchases
                if (sdk == null) {
                    if (catalogRestore) publishCatalogRestore("unavailable") else publish("unavailable")
                    return
                }
                transaction = true
                revision++
                if (catalogRestore) publishCatalogRestore("checking") else publish("checking")
                if (action == "purchase") purchase(sdk) else restore(sdk, catalogRestore)
            }
        }
    }

    fun dispose() {
        disposed = true
        confirmedPurchase = null
    }

    fun completePurchaseConfirmation(accepted: Boolean) {
        val startPurchase = confirmedPurchase ?: return
        confirmedPurchase = null
        if (accepted) startPurchase() else finish()
    }

    private fun refresh(notice: String = "", restored: Boolean = false) {
        if (disposed) return
        val sdk = purchases
        if (sdk == null) {
            publish("unavailable")
            return
        }
        val request = ++revision
        sdk.getCustomerInfo(
            fetchPolicy = CacheFetchPolicy.FETCH_CURRENT,
            onError = { if (request == revision) publish("unavailable", notice) },
            onSuccess = { info ->
                if (request == revision) {
                    val state = accessState(info)
                    publish(
                        state,
                        if (restored && state == "inactive") "noPurchase" else notice,
                        if (state ==
                            "active"
                        ) {
                            info.entitlements.active["catalog_lyrics"]?.expirationDateMillis
                        } else {
                            null
                        },
                    )
                }
            },
        )
    }

    private fun purchase(sdk: Purchases) {
        sdk.getOfferings(
            onError = { finish("noOffer") },
            onSuccess = { offerings ->
                if (disposed) return@getOfferings
                val monthly = offerings.current?.monthly
                val product = monthly?.storeProduct
                val basePlan = product?.subscriptionOptions?.basePlan
                val period = if (store == Store.PLAY_STORE) basePlan?.billingPeriod else product?.period
                val price = if (store == Store.PLAY_STORE) basePlan?.fullPricePhase?.price else product?.price
                if (monthly == null || period?.unit != PeriodUnit.MONTH || period.value != 1 ||
                    price == null || basePlan?.isPrepaid == true
                ) {
                    finish("noOffer")
                    return@getOfferings
                }
                confirmedPurchase = { buy(sdk, monthly, basePlan) }
                confirm(price.formatted)
            },
        )
    }

    private fun buy(sdk: Purchases, monthly: Package, basePlan: SubscriptionOption?) {
        val onError: (PurchasesError, Boolean) -> Unit = { error, cancelled ->
            finish(
                when {
                    cancelled -> ""
                    error.code == PurchasesErrorCode.PaymentPendingError -> "pending"
                    else -> "error"
                },
            )
        }
        if (basePlan == null) {
            sdk.purchase(monthly, onError = onError, onSuccess = { _, _ -> finish() })
        } else {
            sdk.purchase(basePlan, onError = onError, onSuccess = { _, _ -> finish() })
        }
    }

    private fun accessState(info: CustomerInfo): String {
        val entitlement = info.entitlements.active["catalog_lyrics"]
        return when {
            info.entitlements.verification == VerificationResult.FAILED -> "unavailable"
            entitlement?.store == store && entitlement.ownershipType != OwnershipType.FAMILY_SHARED -> "active"
            else -> "inactive"
        }
    }

    private fun restore(sdk: Purchases, catalogRestore: Boolean) {
        sdk.restorePurchases(
            onError = {
                if (catalogRestore) publishCatalogRestore("unavailable")
                finish("restoreError")
            },
            onSuccess = { info ->
                if (catalogRestore) publishCatalogRestore(accessState(info))
                finish(restored = true)
            },
        )
    }

    private fun finish(notice: String = "", restored: Boolean = false) {
        transaction = false
        refresh(notice, restored)
    }

    private fun publish(state: String, notice: String = "", expiration: Long? = null) {
        if (disposed || latestCheckId == 0) return
        evaluate("window.singBridgeSetLyricAccess?.($latestCheckId, '$state', '$notice', $expiration)")
    }

    private fun publishCatalogRestore(state: String) {
        if (!disposed) evaluate("window.singBridgeSetCatalogRestore?.('$state')")
    }
}

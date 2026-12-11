package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.SlickoCatalogData
import com.example.data.fashion.FitPreferences
import com.example.data.fashion.GiftOptions
import com.example.data.fashion.LiveDropData
import com.example.data.fashion.PreferredFit
import com.example.data.fashion.SlickoFashionData
import com.example.data.fashion.TrialBagStage
import com.example.data.fashion.TryBeforeYouBuyData
import com.example.data.geo.SlickoGeoEngine
import com.example.data.i18n.AppLanguage
import com.example.data.i18n.SlickoI18n
import com.example.data.model.CartItem
import com.example.viewmodel.SlickoUiState
import com.example.viewmodel.SlickoViewModel
import com.example.widget.SlickoHomeWidgetProvider
import com.example.widget.SlickoWidgetSnapshot
import com.example.widget.SlickoWidgetSync
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SlickoRegressionTest {

    @Test
    fun `category scoped 500 to 100 cashback ignores gift wrap fee and ineligible electronics`() {
        val eligibleProduct = SlickoCatalogData.products.first { it.isCashbackEligibleCategory }
        val ineligibleProduct = SlickoCatalogData.products.first { !it.isCashbackEligibleCategory }

        val stateEligible = SlickoUiState(
            cartItems = listOf(
                CartItem(
                    id = "c1",
                    productSlug = eligibleProduct.slug,
                    selectedSize = eligibleProduct.sizes.firstOrNull() ?: "M",
                    selectedColor = eligibleProduct.colors.firstOrNull()?.name ?: "Default",
                    quantity = 1
                )
            ),
            giftOptions = GiftOptions(isGift = true, wrapFeeInr = 49)
        )
        val eligibleBreakdown = stateEligible.calculatePriceBreakdown()
        assertEquals(49, eligibleBreakdown.giftWrapFeeInr)
        assertEquals(eligibleBreakdown.subtotalInr, eligibleBreakdown.eligibleCashbackSubtotalInr)
        assertTrue(eligibleBreakdown.eligibleCashbackSubtotalInr >= 500)

        val stateIneligible = SlickoUiState(
            cartItems = listOf(
                CartItem(
                    id = "c2",
                    productSlug = ineligibleProduct.slug,
                    selectedSize = ineligibleProduct.sizes.firstOrNull() ?: "Standard",
                    selectedColor = ineligibleProduct.colors.firstOrNull()?.name ?: "Default",
                    quantity = 1
                )
            ),
            giftOptions = GiftOptions(isGift = true, wrapFeeInr = 49)
        )
        val ineligibleBreakdown = stateIneligible.calculatePriceBreakdown()
        assertEquals(0, ineligibleBreakdown.eligibleCashbackSubtotalInr)
        assertTrue(ineligibleBreakdown.hasIneligibleItems)
        assertEquals(49, ineligibleBreakdown.giftWrapFeeInr)
    }

    @Test
    fun `buy now flow stays strictly isolated from persistent cart`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = SlickoViewModel(app)
        val initialCartCount = vm.uiState.value.cartItems.size
        val targetProduct = SlickoCatalogData.products.last { it.stockStatus.name != "OUT_OF_STOCK" }

        vm.startBuyNow(product = targetProduct, quantity = 1)
        val stateAfterBuyNow = vm.uiState.value
        assertEquals(initialCartCount, stateAfterBuyNow.cartItems.size)
        assertNotNull(stateAfterBuyNow.buyNowItem)
        assertEquals(1, stateAfterBuyNow.activeCheckoutItems.size)
        assertEquals(targetProduct.slug, stateAfterBuyNow.activeCheckoutItems.first().productSlug)

        vm.clearBuyNow()
        assertEquals(initialCartCount, vm.uiState.value.cartItems.size)
    }

    @Test
    fun `bengaluru geospatial engine routes 560041 express 60 min vs 560056 standard`() {
        val jayanagar = SlickoGeoEngine.resolveDeliveryPromise("560041", null)
        assertTrue(jayanagar.isExpress60MinEligible)
        assertTrue(jayanagar.etaMinutes <= 60)
        assertEquals("560041", jayanagar.nearestHub.pinCode)

        val kengeri = SlickoGeoEngine.resolveDeliveryPromise("560056", null)
        assertFalse(kengeri.isExpress60MinEligible)
        assertTrue(kengeri.distanceKm > 6.5)
    }

    @Test
    fun `smart fit score and complete the look bundle rules hold`() {
        val apparel = SlickoCatalogData.products.first { SlickoFashionData.isApparelOrFootwear(it) }
        val fitResult = SlickoFashionData.computeFitScore(
            apparel,
            FitPreferences(heightCm = 178, weightKg = 74, preferredFit = PreferredFit.REGULAR)
        )
        assertTrue(fitResult.matchPercent in 80..99)
        assertTrue(fitResult.recommendedSize.isNotBlank())

        val bundle = SlickoFashionData.buildCompleteLookForProduct(apparel, SlickoCatalogData.products)
        assertTrue(bundle.pieces.isNotEmpty())
        assertEquals(350, bundle.bundleDiscountInr)
    }

    @Test
    fun `try before you buy enforces 3 item limit and refunds 199 deposit when all returned`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = SlickoViewModel(app)
        val eligible = TryBeforeYouBuyData.eligibleProducts(SlickoCatalogData.products)
        assertTrue(eligible.size >= 4)

        eligible.take(4).forEach { vm.addToTrialBag(it) }
        assertEquals(TryBeforeYouBuyData.MAX_TRIAL_ITEMS, vm.uiState.value.trialBagSession.items.size)

        vm.bookTrialBag()
        assertEquals(TrialBagStage.PACKING, vm.uiState.value.trialBagSession.stage)
        vm.advanceTrialBagStage()
        assertEquals(TrialBagStage.EN_ROUTE_60_MIN, vm.uiState.value.trialBagSession.stage)
        vm.advanceTrialBagStage()
        assertEquals(TrialBagStage.DOORSTEP_TRIAL, vm.uiState.value.trialBagSession.stage)

        val balanceBefore = vm.uiState.value.slickoCashBalanceInr
        vm.uiState.value.trialBagSession.items.forEach { item ->
            vm.toggleTrialItemKept(item.productSlug, false)
        }
        vm.completeTrialSettlement()
        assertEquals(TrialBagStage.SETTLED, vm.uiState.value.trialBagSession.stage)
        assertEquals(balanceBefore + TryBeforeYouBuyData.REFUNDABLE_DEPOSIT_INR, vm.uiState.value.slickoCashBalanceInr)
    }

    @Test
    fun `regional i18n kannada hindi and lite mode image optimization work`() {
        val kn = SlickoI18n.stringsFor(AppLanguage.KN)
        val hi = SlickoI18n.stringsFor(AppLanguage.HI)
        assertEquals("ಮುಖಪುಟ", kn.tabHome)
        assertEquals("होम", hi.tabHome)

        val rawUrl = "https://images.unsplash.com/photo-12345?auto=format&fit=crop&w=900&q=80"
        val liteUrl = SlickoFashionData.optimizeImageUrlForLiteMode(rawUrl, isLiteMode = true)
        assertNotNull(liteUrl)
        assertTrue(liteUrl!!.contains("w=400"))
        assertTrue(liteUrl.contains("q=60"))
    }

    @Test
    fun `live drops rooms and home screen widget snapshot sync cleanly`() {
        val rooms = LiveDropData.buildLiveRooms(SlickoCatalogData.products)
        assertEquals(3, rooms.size)
        assertTrue(rooms.all { room ->
            val prod = SlickoCatalogData.products.first { it.slug == room.featuredProduct.productSlug }
            room.featuredProduct.flashPriceInr <= prod.priceInr && room.featuredProduct.stockRemaining in 1..room.featuredProduct.stockTotal
        })

        val context = ApplicationProvider.getApplicationContext<Context>()
        val snap = SlickoWidgetSnapshot(
            walletBalanceInr = 1250,
            slickoCoins = 340,
            streakDays = 5,
            pinCode = "560041",
            hubBadge = "⚡ ~28m BLR • 560041",
            orderNumber = "SLK-2026-9901",
            orderStatusLabel = "Out for Delivery",
            orderEtaSubtitle = "Arriving from Jayanagar Hub"
        )
        SlickoWidgetSync.saveAndBroadcast(context, snap)
        val readBack = SlickoWidgetSync.readSnapshot(context)
        assertEquals(1250, readBack.walletBalanceInr)
        assertEquals(5, readBack.streakDays)
        assertEquals("SLK-2026-9901", readBack.orderNumber)

        val remoteViews = SlickoHomeWidgetProvider.buildRemoteViews(context, readBack)
        assertNotNull(remoteViews)
    }
}

package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

data class SlickoWidgetSnapshot(
    val walletBalanceInr: Int = 650,
    val slickoCoins: Int = 180,
    val streakDays: Int = 3,
    val pinCode: String = "560041",
    val hubBadge: String = "⚡ 60-Min BLR • 560041",
    val orderNumber: String = "SLK-2026-8841",
    val orderStatusLabel: String = "Out for Delivery",
    val orderEtaSubtitle: String = "Arriving from Jayanagar Hub"
)

object SlickoWidgetSync {
    private const val PREFS_NAME = "slicko_home_widget_prefs"
    private const val KEY_WALLET_INR = "wallet_inr"
    private const val KEY_COINS = "coins"
    private const val KEY_STREAK = "streak_days"
    private const val KEY_PIN = "pin_code"
    private const val KEY_HUB_BADGE = "hub_badge"
    private const val KEY_ORDER_NUM = "order_num"
    private const val KEY_ORDER_STATUS = "order_status"
    private const val KEY_ORDER_SUBTITLE = "order_subtitle"

    fun saveAndBroadcast(context: Context, snapshot: SlickoWidgetSnapshot) {
        val appCtx = context.applicationContext
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_WALLET_INR, snapshot.walletBalanceInr)
            .putInt(KEY_COINS, snapshot.slickoCoins)
            .putInt(KEY_STREAK, snapshot.streakDays)
            .putString(KEY_PIN, snapshot.pinCode)
            .putString(KEY_HUB_BADGE, snapshot.hubBadge)
            .putString(KEY_ORDER_NUM, snapshot.orderNumber)
            .putString(KEY_ORDER_STATUS, snapshot.orderStatusLabel)
            .putString(KEY_ORDER_SUBTITLE, snapshot.orderEtaSubtitle)
            .apply()

        val manager = AppWidgetManager.getInstance(appCtx)
        val component = ComponentName(appCtx, SlickoHomeWidgetProvider::class.java)
        val ids = manager.getAppWidgetIds(component)
        if (ids.isNotEmpty()) {
            val intent = Intent(appCtx, SlickoHomeWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            appCtx.sendBroadcast(intent)
        }
    }

    fun readSnapshot(context: Context): SlickoWidgetSnapshot {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return SlickoWidgetSnapshot(
            walletBalanceInr = prefs.getInt(KEY_WALLET_INR, 650),
            slickoCoins = prefs.getInt(KEY_COINS, 180),
            streakDays = prefs.getInt(KEY_STREAK, 3),
            pinCode = prefs.getString(KEY_PIN, "560041") ?: "560041",
            hubBadge = prefs.getString(KEY_HUB_BADGE, "⚡ 60-Min BLR • 560041") ?: "⚡ 60-Min BLR • 560041",
            orderNumber = prefs.getString(KEY_ORDER_NUM, "SLK-2026-8841") ?: "SLK-2026-8841",
            orderStatusLabel = prefs.getString(KEY_ORDER_STATUS, "Out for Delivery") ?: "Out for Delivery",
            orderEtaSubtitle = prefs.getString(KEY_ORDER_SUBTITLE, "Arriving from Jayanagar Hub") ?: "Arriving from Jayanagar Hub"
        )
    }
}

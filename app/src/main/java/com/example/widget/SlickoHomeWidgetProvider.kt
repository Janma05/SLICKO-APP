package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.model.formatInr

class SlickoHomeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val snapshot = SlickoWidgetSync.readSnapshot(context)
        appWidgetIds.forEach { widgetId ->
            val views = buildRemoteViews(context, snapshot)
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    companion object {
        fun buildRemoteViews(context: Context, snapshot: SlickoWidgetSnapshot): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_slicko_dashboard)
            views.setTextViewText(R.id.widget_hub_badge, snapshot.hubBadge)
            views.setTextViewText(R.id.widget_wallet_balance, formatInr(snapshot.walletBalanceInr))
            views.setTextViewText(
                R.id.widget_streak_text,
                "🔥 Day ${snapshot.streakDays} • ${snapshot.slickoCoins} Coins"
            )
            views.setTextViewText(R.id.widget_order_status, snapshot.orderStatusLabel)
            views.setTextViewText(R.id.widget_order_subtitle, snapshot.orderEtaSubtitle)

            views.setOnClickPendingIntent(
                R.id.widget_wallet_tile,
                createDeepLinkPendingIntent(context, "slicko://account/wallet", 1001)
            )
            views.setOnClickPendingIntent(
                R.id.widget_order_tile,
                createDeepLinkPendingIntent(context, "slicko://orders/${snapshot.orderNumber}", 1002)
            )
            views.setOnClickPendingIntent(
                R.id.widget_cta_snap,
                createDeepLinkPendingIntent(context, "slicko://snap-to-shop", 1003)
            )
            views.setOnClickPendingIntent(
                R.id.widget_cta_trial,
                createDeepLinkPendingIntent(context, "slicko://trial-bag", 1004)
            )
            return views
        }

        private fun createDeepLinkPendingIntent(
            context: Context,
            uriString: String,
            requestCode: Int
        ): PendingIntent {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString), context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}

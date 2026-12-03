package com.xtreme.forecast;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

/** Home-screen widget showing the last fetched weather for the saved place. */
public class WeatherWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context ctx, AppWidgetManager manager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            manager.updateAppWidget(id, buildViews(ctx));
        }
    }

    public static void updateAll(Context ctx) {
        AppWidgetManager manager = AppWidgetManager.getInstance(ctx);
        int[] ids = manager.getAppWidgetIds(new ComponentName(ctx, WeatherWidgetProvider.class));
        for (int id : ids) {
            manager.updateAppWidget(id, buildViews(ctx));
        }
    }

    private static RemoteViews buildViews(Context ctx) {
        SharedPreferences p = ctx.getSharedPreferences("xtreme_forecast", Context.MODE_PRIVATE);
        RemoteViews views = new RemoteViews(ctx.getPackageName(), R.layout.widget_weather);
        views.setTextViewText(R.id.widget_city, p.getString("widget_city", "X-TREME FORECAST"));
        views.setTextViewText(R.id.widget_temp, p.getString("widget_temp", "--°"));
        views.setTextViewText(R.id.widget_condition,
                p.getString("widget_condition", "Tap to open"));
        views.setTextViewText(R.id.widget_meta, p.getString("widget_meta", ""));
        Intent open = new Intent(ctx, MainActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_city, pi);
        views.setOnClickPendingIntent(R.id.widget_temp, pi);
        views.setOnClickPendingIntent(R.id.widget_condition, pi);
        return views;
    }
}

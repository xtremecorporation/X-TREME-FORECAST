package com.xtreme.forecast;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Background weather checks for rain / severe / AQI / daily notifications.
 * Uses inexact alarms (battery friendly); no background location.
 */
public class WeatherReceiver extends BroadcastReceiver {

    public static final String ACTION_CHECK = "com.xtreme.forecast.CHECK_WEATHER";

    public static void schedule(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent intent = new Intent(ctx, WeatherReceiver.class).setAction(ACTION_CHECK);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, 10, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.setInexactRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                SystemClock.elapsedRealtime() + 60 * 60 * 1000,
                6 * 60 * 60 * 1000, pi);

        Intent daily = new Intent(ctx, WeatherReceiver.class).setAction(ACTION_CHECK)
                .putExtra("daily", true);
        PendingIntent dpi = PendingIntent.getBroadcast(ctx, 11, daily,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 7);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY, dpi);
    }

    public static void createChannels(Context ctx) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        nm.createNotificationChannel(new NotificationChannel(
                "severe", "Severe Weather", NotificationManager.IMPORTANCE_HIGH));
        nm.createNotificationChannel(new NotificationChannel(
                "rain", "Rain Updates", NotificationManager.IMPORTANCE_DEFAULT));
        nm.createNotificationChannel(new NotificationChannel(
                "daily", "Daily Forecast", NotificationManager.IMPORTANCE_LOW));
        nm.createNotificationChannel(new NotificationChannel(
                "aqi", "Air Quality", NotificationManager.IMPORTANCE_DEFAULT));
    }

    @Override
    public void onReceive(final Context ctx, Intent intent) {
        schedule(ctx);
        final boolean daily = intent != null && intent.getBooleanExtra("daily", false);
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    check(ctx, daily);
                } catch (Exception ignored) {
                } finally {
                    pending.finish();
                }
            }
        }).start();
    }

    private void check(Context ctx, boolean daily) throws Exception {
        SharedPreferences p = ctx.getSharedPreferences("xtreme_forecast", Context.MODE_PRIVATE);
        if (!p.getBoolean("notif_enabled", false)) return;
        String lat = p.getString("lat", "22.47");
        String lon = p.getString("lon", "90.17");
        String city = p.getString("city", "Rajapur");
        String url = "https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon
                + "&current=temperature_2m,weather_code,wind_gusts_10m"
                + "&hourly=precipitation_probability,precipitation,weather_code"
                + "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max,weather_code"
                + "&timezone=auto&forecast_days=2";
        JSONObject data = new JSONObject(httpGet(url));
        JSONObject cur = data.getJSONObject("current");
        JSONObject hourly = data.getJSONObject("hourly");
        JSONArray prob = hourly.getJSONArray("precipitation_probability");
        JSONArray precip = hourly.getJSONArray("precipitation");
        JSONArray codes = hourly.getJSONArray("weather_code");
        int maxProb = 0;
        double rain6 = 0;
        boolean thunder = false;
        for (int i = 0; i < Math.min(12, prob.length()); i++) {
            if (!prob.isNull(i)) maxProb = Math.max(maxProb, prob.optInt(i, 0));
            if (i < 6) rain6 += precip.optDouble(i, 0);
            int c = codes.optInt(i, 0);
            if (c == 95 || c == 96 || c == 99) thunder = true;
        }
        double gust = cur.optDouble("wind_gusts_10m", 0);
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(new Date());

        if (p.getBoolean("notif_severe", true) && (thunder || gust >= 70)) {
            notifyOnce(ctx, p, today + "-severe", "severe", 1001,
                    "⚠ Severe weather risk — " + city,
                    thunder ? "Thunderstorms are possible in the next 12 hours. Stay alert."
                            : "Damaging wind gusts up to " + Math.round(gust) + " km/h expected.");
        } else if (p.getBoolean("notif_rain", true) && (rain6 >= 2 || maxProb >= 80)) {
            notifyOnce(ctx, p, today + "-rain", "rain", 1002,
                    "🌧 Rain expected — " + city,
                    "Rain chance up to " + maxProb + "% in the coming hours. Carry an umbrella.");
        }
        if (p.getBoolean("notif_aqi", false)) {
            try {
                JSONObject aq = new JSONObject(httpGet(
                        "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=" + lat
                                + "&longitude=" + lon + "&current=us_aqi&timezone=auto"));
                int aqi = aq.getJSONObject("current").optInt("us_aqi", 0);
                if (aqi >= 151) {
                    notifyOnce(ctx, p, today + "-aqi", "aqi", 1003,
                            "🍃 Unhealthy air — " + city,
                            "US AQI is " + aqi + ". Limit outdoor exertion and consider a mask.");
                }
            } catch (Exception ignored) { }
        }
        if (daily && p.getBoolean("notif_daily", false)) {
            JSONObject d = data.getJSONObject("daily");
            double hi = d.getJSONArray("temperature_2m_max").optDouble(0, 0);
            double lo = d.getJSONArray("temperature_2m_min").optDouble(0, 0);
            int rp = d.getJSONArray("precipitation_probability_max").optInt(0, 0);
            notifyOnce(ctx, p, today + "-daily", "daily", 1004,
                    "☀ Today in " + city,
                    "High " + Math.round(hi) + "° · Low " + Math.round(lo)
                            + "° · Rain chance " + rp + "%");
        }
    }

    private void notifyOnce(Context ctx, SharedPreferences p, String key, String channel,
                            int id, String title, String text) {
        if (p.getBoolean("notified_" + key, false)) return;
        p.edit().putBoolean("notified_" + key, true).apply();
        createChannels(ctx);
        Intent open = new Intent(ctx, MainActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, id, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        int icon = ctx.getResources().getIdentifier("ic_stat_forecast", "drawable", ctx.getPackageName());
        android.app.Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new android.app.Notification.Builder(ctx, channel)
                : new android.app.Notification.Builder(ctx);
        b.setSmallIcon(icon != 0 ? icon : android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new android.app.Notification.BigTextStyle().bigText(text))
                .setContentIntent(pi)
                .setAutoCancel(true);
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(id, b.build());
    }

    private String httpGet(String urlStr) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setConnectTimeout(12000);
        conn.setReadTimeout(12000);
        conn.setRequestProperty("User-Agent", "X-TREME-FORECAST Android");
        BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) sb.append(line);
        r.close();
        conn.disconnect();
        return sb.toString();
    }
}

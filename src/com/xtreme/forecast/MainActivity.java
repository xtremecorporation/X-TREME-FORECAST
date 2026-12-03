package com.xtreme.forecast;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

/**
 * X-TREME FORECAST 2.0 — native Android weather app by X-TREME CORPORATION.
 * Data: Open-Meteo (national weather service models: DWD ICON, NOAA GFS,
 * ECMWF IFS, UKMO, JMA...) + CAMS air quality. No API key, no account,
 * no tracking. Pure Java, no AndroidX.
 */
public class MainActivity extends Activity {

    // Pages
    private static final int PAGE_HOME = 0, PAGE_FORECAST = 1, PAGE_INSIGHTS = 2, PAGE_ABOUT = 3,
            PAGE_MAP = 4, PAGE_ALERTS = 5, PAGE_MORE = 6, PAGE_LOCATIONS = 7, PAGE_HISTORY = 8,
            PAGE_MODELS = 9, PAGE_ASSISTANT = 10, PAGE_SETTINGS = 11;
    private int page = PAGE_HOME;
    private int expandedDay = -1;

    // Palette (resolved from theme)
    private boolean dark = true;
    private int cText, cMuted, cAccent, cAccent2, cCard, cCardStroke, cChip, cOnAccent;
    private int[] cBg;

    // State
    private String cityName = "Rajapur";
    private String countryName = "Bangladesh";
    private double lat = 22.47, lon = 90.17;
    private boolean fahrenheit = false;
    private boolean mph = false;
    private int windUnit = 0; // 0 km/h, 1 mph, 2 m/s
    private boolean rainInches = false;
    private boolean pressureInHg = false;
    private boolean clock24 = false;
    private String lang = "en"; // en | bn
    private boolean onboarded = false;
    private int onboardStep = 0;
    private boolean splashDone = false;
    private int themeMode = 0; // 0 auto, 1 light, 2 dark
    private JSONObject lastData = null;
    private JSONObject lastAqi = null;
    private long lastFetch = 0;
    private boolean offlineCache = false;
    private final List<String[]> favorites = new ArrayList<String[]>();

    // Views
    private LinearLayout pageContainer;
    private LinearLayout suggestionsBox;
    private EditText searchBox;
    private ProgressBar progress;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private int searchToken = 0;

    private static final String[][] CITIES = {
            {"Rajapur", "Bangladesh", "22.47", "90.17"},
            {"Dhaka", "Bangladesh", "23.8103", "90.4125"},
            {"Barishal", "Bangladesh", "22.7010", "90.3535"},
            {"Chattogram", "Bangladesh", "22.3569", "91.7832"},
            {"Khulna", "Bangladesh", "22.8456", "89.5403"},
            {"Rajshahi", "Bangladesh", "24.3745", "88.6042"},
            {"Sylhet", "Bangladesh", "24.9045", "91.8611"},
            {"Cox's Bazar", "Bangladesh", "21.4272", "92.0058"},
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences p = prefs();
        cityName = p.getString("city", cityName);
        countryName = p.getString("country", countryName);
        lat = parseD(p.getString("lat", "22.47"), 22.47);
        lon = parseD(p.getString("lon", "90.17"), 90.17);
        fahrenheit = p.getBoolean("fahrenheit", false);
        mph = p.getBoolean("mph", false);
        windUnit = p.getInt("windUnit", mph ? 1 : 0);
        rainInches = p.getBoolean("rainInches", false);
        pressureInHg = p.getBoolean("pressureInHg", false);
        clock24 = p.getBoolean("clock24", false);
        lang = p.getString("lang", "en");
        onboarded = p.getBoolean("onboarded", false);
        themeMode = p.getInt("themeMode", 0);
        loadFavorites();
        applyPalette();
        WeatherReceiver.createChannels(this);
        WeatherReceiver.schedule(this);
        buildUi();
        uiHandler.postDelayed(new Runnable() {
            @Override public void run() {
                splashDone = true;
                buildUi();
                renderPage();
                checkForUpdates(false);
            }
        }, 1100);
        // Show cached data instantly, then refresh live.
        String cache = p.getString("cache_data", null);
        if (cache != null) {
            try {
                lastData = new JSONObject(cache);
                String aq = p.getString("cache_aqi", null);
                if (aq != null) lastAqi = new JSONObject(aq);
                offlineCache = true;
                renderPage();
            } catch (Exception ignored) { }
        }
        loadWeather();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (lastFetch > 0 && System.currentTimeMillis() - lastFetch > 30 * 60 * 1000) {
            loadWeather();
        }
    }

    private SharedPreferences prefs() {
        return getSharedPreferences("xtreme_forecast", MODE_PRIVATE);
    }

    private double parseD(String s, double def) {
        try { return Double.parseDouble(s); } catch (Exception e) { return def; }
    }

    private void applyPalette() {
        boolean systemDark = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        dark = themeMode == 2 || (themeMode == 0 && systemDark);
        if (dark) {
            cText = Color.WHITE;
            cMuted = Color.parseColor("#AFC6E4");
            cAccent = Color.parseColor("#54B6F5");
            cAccent2 = Color.parseColor("#FF8A36");
            cCard = Color.argb(34, 255, 255, 255);
            cCardStroke = Color.argb(64, 255, 255, 255);
            cChip = Color.argb(44, 255, 255, 255);
            cOnAccent = Color.parseColor("#04222E");
            cBg = new int[]{Color.parseColor("#070D24"), Color.parseColor("#0B2748"),
                    Color.parseColor("#0A3D54")};
            getWindow().setStatusBarColor(Color.parseColor("#070D24"));
            getWindow().setNavigationBarColor(Color.parseColor("#070D24"));
            getWindow().getDecorView().setSystemUiVisibility(0);
        } else {
            cText = Color.parseColor("#10233F");
            cMuted = Color.parseColor("#4E6A8C");
            cAccent = Color.parseColor("#0B6FD6");
            cAccent2 = Color.parseColor("#FF6A16");
            cCard = Color.argb(178, 255, 255, 255);
            cCardStroke = Color.argb(210, 255, 255, 255);
            cChip = Color.argb(150, 255, 255, 255);
            cOnAccent = Color.WHITE;
            cBg = new int[]{Color.parseColor("#1B6FD1"), Color.parseColor("#49A9F5"),
                    Color.parseColor("#BFE6FF")};
            getWindow().setStatusBarColor(Color.parseColor("#1B6FD1"));
            getWindow().setNavigationBarColor(Color.parseColor("#BFE6FF"));
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
    }

    // ---------- small UI helpers ----------

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    /** Icy glass card: translucent fill, bright rim, soft shadow. */
    private GradientDrawable glass() {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                dark ? new int[]{Color.argb(52, 255, 255, 255), Color.argb(24, 255, 255, 255)}
                     : new int[]{Color.argb(205, 255, 255, 255), Color.argb(140, 255, 255, 255)});
        g.setCornerRadius(dp(26));
        g.setStroke(dp(1), cCardStroke);
        return g;
    }

    private TextView tv(String text, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setLineSpacing(0, 1.12f);
        return t;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private LinearLayout.LayoutParams lpM(int w, int h, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.topMargin = dp(top);
        return p;
    }

    private Button pillButton(String text, boolean primary) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(14);
        b.setAllCaps(false);
        if (primary) {
            b.setTextColor(cOnAccent);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setBackground(rounded(cAccent, 18));
        } else {
            b.setTextColor(cAccent);
            b.setBackground(rounded(cChip, 18));
        }
        b.setPadding(dp(16), dp(10), dp(16), dp(10));
        return b;
    }

    private LinearLayout sectionCard(LinearLayout parent, String title) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(glass());
        card.setElevation(dp(6));
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        TextView t = tv(title, 12.5f, cAccent, true);
        t.setLetterSpacing(0.2f);
        card.addView(t);
        parent.addView(card, lpM(-1, -2, 14));
        return card;
    }

    private int logoRes() {
        return getResources().getIdentifier("app_logo", "drawable", getPackageName());
    }

    // ---------- scaffold ----------

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, skyColors());
        root.setBackground(bg);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        pageContainer = new LinearLayout(this);
        pageContainer.setOrientation(LinearLayout.VERTICAL);
        pageContainer.setPadding(dp(18), dp(20), dp(18), dp(24));
        scroll.addView(pageContainer, lp(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        // Floating glass bottom navigation: Home · Map · GPS · Alerts · More
        if (splashDone && onboarded) {
            LinearLayout navWrap = new LinearLayout(this);
            navWrap.setOrientation(LinearLayout.VERTICAL);
            navWrap.setPadding(dp(14), dp(6), dp(14), dp(12));
            LinearLayout nav = new LinearLayout(this);
            nav.setOrientation(LinearLayout.HORIZONTAL);
            nav.setGravity(Gravity.CENTER_VERTICAL);
            GradientDrawable navBg = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    dark ? new int[]{Color.argb(70, 255, 255, 255), Color.argb(40, 255, 255, 255)}
                         : new int[]{Color.argb(225, 255, 255, 255), Color.argb(185, 235, 248, 255)});
            navBg.setCornerRadius(dp(34));
            navBg.setStroke(dp(1), cCardStroke);
            nav.setBackground(navBg);
            nav.setElevation(dp(12));
            nav.setPadding(dp(8), dp(8), dp(8), dp(8));
            nav.addView(navButton("⌂", tr("Home", "হোম"), PAGE_HOME), new LinearLayout.LayoutParams(0, dp(56), 1f));
            nav.addView(navButton("🗺", tr("Map", "ম্যাপ"), PAGE_MAP), new LinearLayout.LayoutParams(0, dp(56), 1f));
            Button gpsBtn = new Button(this);
            gpsBtn.setText("➤");
            gpsBtn.setTextSize(24);
            gpsBtn.setTextColor(Color.WHITE);
            GradientDrawable gpsBg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{Color.parseColor("#49A9F5"), Color.parseColor("#1267C5")});
            gpsBg.setShape(GradientDrawable.OVAL);
            gpsBtn.setBackground(gpsBg);
            gpsBtn.setElevation(dp(10));
            gpsBtn.setContentDescription("Use my location");
            gpsBtn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { useMyLocation(); }
            });
            LinearLayout.LayoutParams gpsLp = new LinearLayout.LayoutParams(dp(64), dp(64));
            gpsLp.leftMargin = dp(4);
            gpsLp.rightMargin = dp(4);
            nav.addView(gpsBtn, gpsLp);
            nav.addView(navButton("🔔", tr("Alerts", "সতর্কতা"), PAGE_ALERTS), new LinearLayout.LayoutParams(0, dp(56), 1f));
            nav.addView(navButton("•••", tr("More", "আরও"), PAGE_MORE), new LinearLayout.LayoutParams(0, dp(56), 1f));
            navWrap.addView(nav, lp(-1, -2));
            root.addView(navWrap, lp(-1, -2));
        }
        setContentView(root);
    }

    private Button navButton(String icon, String label, final int target) {
        Button b = new Button(this);
        b.setText(icon + "\n" + label);
        b.setTextSize(11.5f);
        b.setAllCaps(false);
        b.setLineSpacing(0, 1.05f);
        boolean selected = page == target
                || (target == PAGE_MORE && page != PAGE_HOME && page != PAGE_MAP && page != PAGE_ALERTS);
        if (selected) {
            b.setTextColor(dark ? Color.WHITE : Color.parseColor("#0B6FD6"));
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setBackground(rounded(dark ? Color.argb(60, 84, 182, 245)
                    : Color.argb(70, 73, 169, 245), 26));
        } else {
            b.setTextColor(cMuted);
            b.setBackground(rounded(Color.TRANSPARENT, 26));
        }
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (page != target) { page = target; buildUi(); renderPage(); }
            }
        });
        return b;
    }

    private void goPage(int target) {
        page = target;
        buildUi();
        renderPage();
    }

    private void renderPage() {
        if (pageContainer == null) return;
        pageContainer.removeAllViews();
        progress = new ProgressBar(this);
        progress.setVisibility(View.GONE);
        if (!splashDone) { renderSplash(); return; }
        if (!onboarded) { renderOnboarding(); return; }
        if (page == PAGE_HOME) renderHome();
        else if (page == PAGE_FORECAST) renderForecast();
        else if (page == PAGE_INSIGHTS) renderInsights();
        else if (page == PAGE_MAP) renderMap();
        else if (page == PAGE_ALERTS) renderAlerts();
        else if (page == PAGE_MORE) renderMore();
        else if (page == PAGE_LOCATIONS) renderLocations();
        else if (page == PAGE_HISTORY) renderHistory();
        else if (page == PAGE_MODELS) renderModels();
        else if (page == PAGE_ASSISTANT) renderAssistant();
        else if (page == PAGE_SETTINGS) renderSettings();
        else renderAbout();
    }

    /** Weather-reactive sky gradient (UI reference: bright blue sky). */
    private int[] skyColors() {
        if (dark) return cBg;
        int code = -1;
        boolean day = true;
        try {
            if (lastData != null) {
                JSONObject cur = lastData.getJSONObject("current");
                code = cur.optInt("weather_code", -1);
                day = cur.optInt("is_day", 1) == 1;
            }
        } catch (Exception ignored) { }
        if (!day) return new int[]{Color.parseColor("#0B1E42"), Color.parseColor("#173A6B"),
                Color.parseColor("#2C5B8F")};
        if (code == 95 || code == 96 || code == 99)
            return new int[]{Color.parseColor("#232A5E"), Color.parseColor("#3D4A8F"),
                    Color.parseColor("#7E93C4")};
        if (code >= 51 && code <= 82)
            return new int[]{Color.parseColor("#2E5F8F"), Color.parseColor("#5E93BE"),
                    Color.parseColor("#B9D9EE")};
        if (code == 3 || code == 45 || code == 48)
            return new int[]{Color.parseColor("#4E7CA8"), Color.parseColor("#87B2D4"),
                    Color.parseColor("#D9EBF7")};
        if (code >= 71 && code <= 86)
            return new int[]{Color.parseColor("#7FB6DE"), Color.parseColor("#BFE3F7"),
                    Color.parseColor("#F2FAFF")};
        return cBg;
    }

    private String tr(String en, String bn) {
        return "bn".equals(lang) ? bn : en;
    }

    private String bnNum(String s) {
        if (!"bn".equals(lang)) return s;
        String digits = "০১২৩৪৫৬৭৮৯";
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c >= '0' && c <= '9') sb.append(digits.charAt(c - '0'));
            else sb.append(c);
        }
        return sb.toString();
    }

    private void addProgress() {
        LinearLayout.LayoutParams p = lp(-2, -2);
        p.gravity = Gravity.CENTER_HORIZONTAL;
        p.topMargin = dp(18);
        pageContainer.addView(progress, p);
    }

    private void needData() {
        addProgress();
        progress.setVisibility(View.VISIBLE);
        TextView t = tv("Loading live weather…", 15, cMuted, false);
        t.setGravity(Gravity.CENTER);
        pageContainer.addView(t, lpM(-1, -2, 12));
    }

    // ---------- header + search (Home) ----------

    private void addHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        ImageView logo = new ImageView(this);
        int res = logoRes();
        if (res != 0) logo.setImageResource(res);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        header.addView(logo, lp(dp(46), dp(46)));

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlp = lp(-2, -2);
        tlp.leftMargin = dp(10);
        TextView brand = tv("X-TREME", 19, Color.WHITE, true);
        brand.setLetterSpacing(0.05f);
        TextView sub = tv("F O R E C A S T", 10, Color.parseColor("#DFF3FF"), true);
        sub.setLetterSpacing(0.32f);
        titles.addView(brand);
        titles.addView(sub);
        header.addView(titles, tlp);

        View spacer = new View(this);
        header.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        Button pill = new Button(this);
        pill.setText("📍 " + cityName + "  ⌄");
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(15);
        pill.setAllCaps(false);
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(Color.argb(52, 255, 255, 255));
        pillBg.setCornerRadius(dp(24));
        pillBg.setStroke(dp(1), Color.argb(90, 255, 255, 255));
        pill.setBackground(pillBg);
        pill.setPadding(dp(16), dp(8), dp(16), dp(8));
        pill.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { goPage(PAGE_LOCATIONS); }
        });
        header.addView(pill, lp(-2, dp(48)));

        Button bell = new Button(this);
        boolean hasAlert = false;
        try { hasAlert = lastData != null && alertText(lastData) != null; } catch (Exception ignored) { }
        bell.setText(hasAlert ? "🔔•" : "🔔");
        bell.setTextSize(19);
        GradientDrawable bellBg = new GradientDrawable();
        bellBg.setShape(GradientDrawable.OVAL);
        bellBg.setColor(Color.argb(52, 255, 255, 255));
        bellBg.setStroke(dp(1), Color.argb(90, 255, 255, 255));
        bell.setBackground(bellBg);
        bell.setContentDescription("Alerts");
        bell.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { goPage(PAGE_ALERTS); }
        });
        LinearLayout.LayoutParams blp = lp(dp(50), dp(50));
        blp.leftMargin = dp(10);
        header.addView(bell, blp);
        pageContainer.addView(header);
    }

    private void addSearch() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        searchBox = new EditText(this);
        searchBox.setHint("Search any city in the world…");
        searchBox.setHintTextColor(cMuted);
        searchBox.setTextColor(cText);
        searchBox.setTextSize(15);
        searchBox.setSingleLine(true);
        searchBox.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchBox.setPadding(dp(18), dp(12), dp(18), dp(12));
        GradientDrawable inputBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                dark ? new int[]{Color.argb(56, 255, 255, 255), Color.argb(30, 255, 255, 255)}
                     : new int[]{Color.argb(220, 255, 255, 255), Color.argb(160, 255, 255, 255)});
        inputBg.setCornerRadius(dp(20));
        inputBg.setStroke(dp(1), cCardStroke);
        searchBox.setBackground(inputBg);
        searchBox.setElevation(dp(4));
        searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                final String q = s.toString().trim();
                final int token = ++searchToken;
                if (q.length() < 2) {
                    if (suggestionsBox != null) suggestionsBox.removeAllViews();
                    return;
                }
                uiHandler.postDelayed(new Runnable() {
                    @Override public void run() {
                        if (token == searchToken) fetchSuggestions(q, token);
                    }
                }, 320);
            }
        });
        row.addView(searchBox, new LinearLayout.LayoutParams(0, dp(54), 1f));

        Button gps = pillButton("◎ GPS", true);
        gps.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { useMyLocation(); }
        });
        LinearLayout.LayoutParams glp = lp(dp(86), dp(54));
        glp.leftMargin = dp(10);
        row.addView(gps, glp);
        pageContainer.addView(row, lpM(-1, -2, 16));

        suggestionsBox = new LinearLayout(this);
        suggestionsBox.setOrientation(LinearLayout.VERTICAL);
        pageContainer.addView(suggestionsBox, lp(-1, -2));
    }

    private void fetchSuggestions(final String q, final int token) {
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    String url = "https://geocoding-api.open-meteo.com/v1/search?name="
                            + URLEncoder.encode(q, "UTF-8") + "&count=6&language=en&format=json";
                    JSONObject res = new JSONObject(httpGet(url));
                    final JSONArray results = res.optJSONArray("results");
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (token != searchToken || suggestionsBox == null) return;
                            suggestionsBox.removeAllViews();
                            if (results == null || results.length() == 0) {
                                TextView none = tv("No places found for “" + q + "”", 14, cMuted, false);
                                none.setPadding(dp(16), dp(12), dp(16), dp(12));
                                suggestionsBox.addView(none);
                                return;
                            }
                            LinearLayout card = new LinearLayout(MainActivity.this);
                            card.setOrientation(LinearLayout.VERTICAL);
                            card.setBackground(glass());
                            card.setElevation(dp(8));
                            card.setPadding(dp(8), dp(8), dp(8), dp(8));
                            for (int i = 0; i < results.length(); i++) {
                                final JSONObject place = results.optJSONObject(i);
                                if (place == null) continue;
                                String name = place.optString("name", "");
                                String admin = place.optString("admin1", "");
                                String country = place.optString("country", "");
                                String detail = admin.length() > 0 ? admin + ", " + country : country;
                                LinearLayout item = new LinearLayout(MainActivity.this);
                                item.setOrientation(LinearLayout.VERTICAL);
                                item.setPadding(dp(14), dp(10), dp(14), dp(10));
                                item.setBackground(rounded(cChip, 16));
                                item.addView(tv("📍 " + name, 16, cText, true));
                                item.addView(tv(detail, 13, cMuted, false));
                                item.setOnClickListener(new View.OnClickListener() {
                                    @Override public void onClick(View v) {
                                        cityName = place.optString("name", cityName);
                                        countryName = place.optString("country", "");
                                        lat = place.optDouble("latitude", lat);
                                        lon = place.optDouble("longitude", lon);
                                        searchToken++;
                                        savePrefs();
                                        loadWeather();
                                    }
                                });
                                LinearLayout.LayoutParams ilp = lp(-1, -2);
                                if (i > 0) ilp.topMargin = dp(6);
                                card.addView(item, ilp);
                            }
                            suggestionsBox.addView(card, lpM(-1, -2, 8));
                        }
                    });
                } catch (Exception ignored) { }
            }
        }).start();
    }

    private void addChips() {
        // Saved places
        if (!favorites.isEmpty()) {
            TextView label = tv("★ SAVED PLACES", 11.5f, cAccent, true);
            label.setLetterSpacing(0.18f);
            pageContainer.addView(label, lpM(-2, -2, 16));
            pageContainer.addView(chipRow(favorites), lpM(-1, -2, 8));
        }
        TextView label2 = tv("QUICK CITIES", 11.5f, cAccent, true);
        label2.setLetterSpacing(0.18f);
        pageContainer.addView(label2, lpM(-2, -2, 16));
        List<String[]> quick = new ArrayList<String[]>();
        for (String[] c : CITIES) quick.add(c);
        pageContainer.addView(chipRow(quick), lpM(-1, -2, 8));
    }

    private HorizontalScrollView chipRow(List<String[]> places) {
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (final String[] c : places) {
            Button chip = pillButton(c[0], false);
            chip.setTextColor(cText);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    cityName = c[0];
                    countryName = c[1];
                    lat = parseD(c[2], lat);
                    lon = parseD(c[3], lon);
                    savePrefs();
                    loadWeather();
                }
            });
            LinearLayout.LayoutParams clp = lp(-2, dp(44));
            clp.rightMargin = dp(8);
            row.addView(chip, clp);
        }
        scroll.addView(row);
        return scroll;
    }

    // ---------- Home ----------

    private void renderHome() {
        addHeader();
        addProgress();
        if (lastData == null) {
            progress.setVisibility(View.VISIBLE);
            TextView t = tv("Loading live weather…", 15, cMuted, false);
            t.setGravity(Gravity.CENTER);
            pageContainer.addView(t, lpM(-1, -2, 12));
            return;
        }
        try {
            renderHomeBody(lastData);
        } catch (Exception e) {
            showErrorCard();
        }
    }

    private void renderHomeBody(JSONObject data) throws Exception {
        JSONObject cur = data.getJSONObject("current");
        JSONObject daily = data.getJSONObject("daily");
        boolean day = cur.optInt("is_day", 1) == 1;
        int code = cur.optInt("weather_code", 0);
        double tNow = cur.optDouble("temperature_2m", 0);
        double feels = cur.optDouble("apparent_temperature", tNow);
        double tMax = daily.getJSONArray("temperature_2m_max").optDouble(0, tNow);
        double tMin = daily.getJSONArray("temperature_2m_min").optDouble(0, tNow);

        if (offlineCache) {
            pageContainer.addView(banner("📴 Showing last saved weather — reconnecting…",
                    Color.argb(60, 255, 176, 58)), lpM(-1, -2, 14));
        }
        String alert = alertText(data);
        if (alert != null) {
            LinearLayout alertCard = new LinearLayout(this);
            alertCard.setOrientation(LinearLayout.HORIZONTAL);
            alertCard.setGravity(Gravity.CENTER_VERTICAL);
            alertCard.setBackground(glass());
            alertCard.setElevation(dp(6));
            alertCard.setPadding(dp(16), dp(14), dp(16), dp(14));
            alertCard.addView(tv("⚠️", 30, cAccent2, false));
            LinearLayout alertCol = new LinearLayout(this);
            alertCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams acLp = new LinearLayout.LayoutParams(0, -2, 1f);
            acLp.leftMargin = dp(12);
            alertCol.addView(tv(alert, 15.5f, cText, true));
            alertCol.addView(tv(rainOutlookText(data), 13, cMuted, false), lpM(-1, -2, 3));
            alertCard.addView(alertCol, acLp);
            alertCard.addView(tv("›", 26, cMuted, false));
            alertCard.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { goPage(PAGE_ALERTS); }
            });
            pageContainer.addView(alertCard, lpM(-1, -2, 14));
        }

        // Hero (UI reference): huge temperature on the sky, condition, feels/H/L
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(4), dp(18), dp(4), dp(6));

        LinearLayout heroRow = new LinearLayout(this);
        heroRow.setOrientation(LinearLayout.HORIZONTAL);
        heroRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout heroLeft = new LinearLayout(this);
        heroLeft.setOrientation(LinearLayout.VERTICAL);
        TextView big = tv(bnNum(temp(tNow)) + (fahrenheit ? "°F" : "°C"), 92, Color.WHITE, false);
        big.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        heroLeft.addView(big);
        TextView cond = tv(emoji(code, day) + "  " + condition(code, day), 23, Color.WHITE, true);
        heroLeft.addView(cond, lpM(-2, -2, 2));
        TextView hl = tv(tr("Feels like ", "অনুভূত হচ্ছে ") + bnNum(temp(feels))
                + "  •  H: " + bnNum(temp(tMax)) + "  L: " + bnNum(temp(tMin)),
                15.5f, Color.parseColor("#EAF6FF"), false);
        heroLeft.addView(hl, lpM(-2, -2, 6));
        heroRow.addView(heroLeft, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView bigEmoji = tv(emoji(code, day), 84, Color.WHITE, false);
        bigEmoji.setGravity(Gravity.CENTER);
        heroRow.addView(bigEmoji, lp(dp(120), -2));
        hero.addView(heroRow);

        LinearLayout subRow = new LinearLayout(this);
        subRow.setOrientation(LinearLayout.HORIZONTAL);
        subRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView summary = tv(summaryText(data), 14, Color.parseColor("#EAF6FF"), false);
        subRow.addView(summary, new LinearLayout.LayoutParams(0, -2, 1f));
        final boolean fav = isFavorite();
        Button star = pillButton(fav ? "★" : "☆", fav);
        star.setTextSize(17);
        star.setContentDescription("Save place");
        star.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { toggleFavorite(); renderPage(); }
        });
        subRow.addView(star, lp(dp(52), dp(44)));
        hero.addView(subRow, lpM(-1, -2, 10));
        pageContainer.addView(hero, lpM(-1, -2, 6));

        addMetricsStrip(data);

        // Hourly + 10-day preview (reference order), then rain outlook
        addHourlyCard(data, 24);
        addDailyCard(data, 4);
        Button seeAll = pillButton(tr("See full forecast  →", "সম্পূর্ণ পূর্বাভাস  →"), false);
        seeAll.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { goPage(PAGE_FORECAST); }
        });
        pageContainer.addView(seeAll, lpM(-1, dp(48), 12));

        // Rain outlook (next 2 hours, 15-minute steps)
        LinearLayout rain = sectionCard(pageContainer, "🌧 RAIN OUTLOOK — NEXT 2 HOURS");
        rain.addView(tv(rainOutlookText(data), 15, cText, false), lpM(-1, -2, 10));
        double[] precip = nextPrecip15(data, 8);
        if (precip != null) {
            PrecipBarsView bars = new PrecipBarsView(precip);
            rain.addView(bars, lpM(-1, dp(64), 10));
            LinearLayout labels = new LinearLayout(this);
            labels.setOrientation(LinearLayout.HORIZONTAL);
            String[] lab = {"Now", "+30m", "+1h", "+1.5h", "+2h"};
            for (String s : lab) {
                TextView lt = tv(s, 11, cMuted, false);
                lt.setGravity(Gravity.CENTER);
                labels.addView(lt, new LinearLayout.LayoutParams(0, -2, 1f));
            }
            rain.addView(labels, lpM(-1, -2, 4));
        }

        // Details grid
        addDetailsCard(data);

        // Air quality summary
        if (lastAqi != null) addAqiCard(false);

        // Refresh + footer
        Button refresh = pillButton("↻  Refresh live weather", false);
        refresh.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { loadWeather(); }
        });
        pageContainer.addView(refresh, lpM(-1, dp(50), 16));
        TextView footer = tv("Updated " + updatedTime() + "  •  Open-Meteo models  •  X-TREME CORPORATION",
                11, cMuted, false);
        footer.setGravity(Gravity.CENTER);
        pageContainer.addView(footer, lpM(-1, -2, 14));
    }

    private LinearLayout banner(String text, int color) {
        LinearLayout b = new LinearLayout(this);
        b.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable g = rounded(color, 20);
        g.setStroke(dp(1), cCardStroke);
        b.setBackground(g);
        b.setPadding(dp(16), dp(13), dp(16), dp(13));
        b.addView(tv(text, 14.5f, cText, true));
        return b;
    }

    private void showErrorCard() {
        LinearLayout card = sectionCard(pageContainer, "⚠ SOMETHING WENT WRONG");
        card.addView(tv("Could not read the weather data. Check your internet and try again.",
                15, cText, false), lpM(-1, -2, 10));
        Button retry = pillButton("Retry", true);
        retry.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { loadWeather(); }
        });
        card.addView(retry, lpM(-2, dp(48), 14));
    }

    // ---------- shared cards ----------

    private int hourStartIndex(JSONObject data) throws Exception {
        JSONArray times = data.getJSONObject("hourly").getJSONArray("time");
        String nowIso = data.getJSONObject("current").optString("time", "");
        for (int i = 0; i < times.length(); i++) {
            if (times.optString(i).compareTo(nowIso) >= 0) return i;
        }
        return 0;
    }

    private void addHourlyCard(JSONObject data, int hours) throws Exception {
        JSONObject hourly = data.getJSONObject("hourly");
        JSONArray times = hourly.getJSONArray("time");
        JSONArray temps = hourly.getJSONArray("temperature_2m");
        JSONArray codes = hourly.getJSONArray("weather_code");
        JSONArray rainP = hourly.getJSONArray("precipitation_probability");
        JSONArray isDay = hourly.optJSONArray("is_day");
        int start = hourStartIndex(data);
        int count = Math.min(hours, times.length() - start);

        LinearLayout card = sectionCard(pageContainer, "🕐 HOURLY — NEXT " + count + " HOURS");
        float[] chartTemps = new float[count];
        for (int i = 0; i < count; i++) chartTemps[i] = (float) temps.optDouble(start + i, 0);
        TempChartView chart = new TempChartView(chartTemps);
        card.addView(chart, lpM(-1, dp(92), 12));

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(12), 0, dp(2));
        for (int i = 0; i < count; i++) {
            int idx = start + i;
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setBackground(rounded(cChip, 18));
            cell.setPadding(dp(10), dp(10), dp(10), dp(10));
            cell.addView(tv(i == 0 ? "Now" : hourLabel(times.optString(idx)), 12, cMuted, i == 0));
            boolean d = isDay == null || isDay.optInt(idx, 1) == 1;
            cell.addView(tv(emoji(codes.optInt(idx, 0), d), 22, cText, false));
            cell.addView(tv(temp(temps.optDouble(idx, 0)), 16, cText, true));
            int rp = rainP.isNull(idx) ? 0 : rainP.optInt(idx, 0);
            cell.addView(tv("💧" + rp + "%", 11.5f, cAccent, false));
            LinearLayout.LayoutParams clp = lp(dp(74), -2);
            clp.rightMargin = dp(8);
            row.addView(cell, clp);
        }
        scroll.addView(row);
        card.addView(scroll);
    }

    private void addDetailsCard(JSONObject data) throws Exception {
        JSONObject cur = data.getJSONObject("current");
        JSONObject hourly = data.getJSONObject("hourly");
        JSONObject daily = data.getJSONObject("daily");
        int hi = hourStartIndex(data);
        double uv = hourly.getJSONArray("uv_index").optDouble(hi, 0);
        double dew = hourly.getJSONArray("dew_point_2m").optDouble(hi, 0);
        double vis = hourly.getJSONArray("visibility").optDouble(hi, 0);
        String uvLabel = uv < 3 ? "Low" : uv < 6 ? "Moderate" : uv < 8 ? "High"
                : uv < 11 ? "Very high" : "Extreme";
        int rainChance = daily.getJSONArray("precipitation_probability_max").optInt(0, 0);

        LinearLayout card = sectionCard(pageContainer, "✦ DETAILS");
        String[][] items = {
                {"💧 Humidity", cur.optInt("relative_humidity_2m", 0) + "%"},
                {"🌡 Dew point", temp(dew)},
                {"🌬 Wind", windText(cur.optDouble("wind_speed_10m", 0)) + " "
                        + compass(cur.optDouble("wind_direction_10m", 0))},
                {"💨 Gusts", windText(cur.optDouble("wind_gusts_10m", 0))},
                {"🧭 Pressure", pressureText(cur.optDouble("pressure_msl", 0))},
                {"☁ Cloud cover", cur.optInt("cloud_cover", 0) + "%"},
                {"👁 Visibility", String.format(Locale.ENGLISH, "%.1f km", vis / 1000.0)},
                {"☀ UV index", Math.round(uv) + " · " + uvLabel},
                {"🌧 Precipitation", precipText(cur.optDouble("precipitation", 0))},
                {"☔ Rain chance", rainChance + "% today"},
                {"🌅 Sunrise", time12(daily.getJSONArray("sunrise").optString(0, ""))},
                {"🌇 Sunset", time12(daily.getJSONArray("sunset").optString(0, ""))},
        };
        for (int i = 0; i < items.length; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = i; j < Math.min(i + 2, items.length); j++) {
                LinearLayout cell = new LinearLayout(this);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.setBackground(rounded(cChip, 18));
                cell.setPadding(dp(14), dp(12), dp(14), dp(12));
                cell.addView(tv(items[j][0], 12, cMuted, false));
                cell.addView(tv(items[j][1], 17, cText, true), lpM(-2, -2, 3));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, -2, 1f);
                clp.topMargin = dp(10);
                if (j == i) clp.rightMargin = dp(10);
                row.addView(cell, clp);
            }
            card.addView(row);
        }
    }

    private String aqiLabel(int aqi) {
        if (aqi <= 50) return "Good";
        if (aqi <= 100) return "Moderate";
        if (aqi <= 150) return "Unhealthy for sensitive groups";
        if (aqi <= 200) return "Unhealthy";
        if (aqi <= 300) return "Very unhealthy";
        return "Hazardous";
    }

    private int aqiColor(int aqi) {
        if (aqi <= 50) return Color.parseColor("#2ECC71");
        if (aqi <= 100) return Color.parseColor("#F1C40F");
        if (aqi <= 150) return Color.parseColor("#E67E22");
        if (aqi <= 200) return Color.parseColor("#E74C3C");
        if (aqi <= 300) return Color.parseColor("#9B59B6");
        return Color.parseColor("#7E0023");
    }

    private void addAqiCard(boolean detailed) {
        try {
            JSONObject cur = lastAqi.getJSONObject("current");
            int aqi = cur.optInt("us_aqi", 0);
            LinearLayout card = sectionCard(pageContainer, "🍃 AIR QUALITY");
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView big = tv(String.valueOf(aqi), 42, aqiColor(aqi), true);
            row.addView(big);
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, -2, 1f);
            clp.leftMargin = dp(16);
            col.addView(tv("US AQI · " + aqiLabel(aqi), 16, cText, true));
            col.addView(tv(aqiAdvice(aqi), 13.5f, cMuted, false), lpM(-1, -2, 4));
            row.addView(col, clp);
            card.addView(row, lpM(-1, -2, 10));
            // AQI scale bar
            LinearLayout bar = new LinearLayout(this);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            int[] scale = {50, 50, 50, 50, 100, 200};
            int[] colors = {Color.parseColor("#2ECC71"), Color.parseColor("#F1C40F"),
                    Color.parseColor("#E67E22"), Color.parseColor("#E74C3C"),
                    Color.parseColor("#9B59B6"), Color.parseColor("#7E0023")};
            for (int i = 0; i < scale.length; i++) {
                View seg = new View(this);
                seg.setBackground(rounded(colors[i], 6));
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, dp(10), scale[i]);
                if (i > 0) slp.leftMargin = dp(3);
                bar.addView(seg, slp);
            }
            card.addView(bar, lpM(-1, -2, 12));
            if (detailed) {
                String[][] items = {
                        {"PM2.5", oneDecimal(cur.optDouble("pm2_5", 0)) + " µg/m³"},
                        {"PM10", oneDecimal(cur.optDouble("pm10", 0)) + " µg/m³"},
                        {"Ozone O₃", oneDecimal(cur.optDouble("ozone", 0)) + " µg/m³"},
                        {"NO₂", oneDecimal(cur.optDouble("nitrogen_dioxide", 0)) + " µg/m³"},
                        {"SO₂", oneDecimal(cur.optDouble("sulphur_dioxide", 0)) + " µg/m³"},
                        {"CO", oneDecimal(cur.optDouble("carbon_monoxide", 0)) + " µg/m³"},
                };
                for (int i = 0; i < items.length; i += 2) {
                    LinearLayout r = new LinearLayout(this);
                    r.setOrientation(LinearLayout.HORIZONTAL);
                    for (int j = i; j < Math.min(i + 2, items.length); j++) {
                        LinearLayout cell = new LinearLayout(this);
                        cell.setOrientation(LinearLayout.VERTICAL);
                        cell.setBackground(rounded(cChip, 16));
                        cell.setPadding(dp(14), dp(11), dp(14), dp(11));
                        cell.addView(tv(items[j][0], 12, cMuted, false));
                        cell.addView(tv(items[j][1], 16, cText, true), lpM(-2, -2, 3));
                        LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(0, -2, 1f);
                        cellLp.topMargin = dp(10);
                        if (j == i) cellLp.rightMargin = dp(10);
                        r.addView(cell, cellLp);
                    }
                    card.addView(r);
                }
            }
        } catch (Exception ignored) { }
    }

    private String aqiAdvice(int aqi) {
        if (aqi <= 50) return "Air is clean — great for outdoor activity.";
        if (aqi <= 100) return "Acceptable air. Sensitive people, take it easy outdoors.";
        if (aqi <= 150) return "Children, elderly and asthma patients should limit long outdoor exertion.";
        if (aqi <= 200) return "Everyone may feel effects. Reduce outdoor exercise, consider a mask.";
        if (aqi <= 300) return "Health alert — avoid outdoor exertion, keep windows closed.";
        return "Emergency conditions — stay indoors as much as possible.";
    }

    private void addDailyCard(JSONObject data, int days) throws Exception {
        JSONObject daily = data.getJSONObject("daily");
        JSONArray times = daily.getJSONArray("time");
        JSONArray codes = daily.getJSONArray("weather_code");
        JSONArray max = daily.getJSONArray("temperature_2m_max");
        JSONArray min = daily.getJSONArray("temperature_2m_min");
        JSONArray rainP = daily.getJSONArray("precipitation_probability_max");
        int n = Math.min(days, times.length());
        LinearLayout card = sectionCard(pageContainer,
                days >= 10 ? "📅 " + tr("10-DAY FORECAST — TAP A DAY FOR DETAILS", "১০ দিনের পূর্বাভাস")
                        : days == 4 ? "📅 " + tr("10-DAY FORECAST", "১০ দিনের পূর্বাভাস")
                        : "📅 " + tr("7-DAY FORECAST", "৭ দিনের পূর্বাভাস"));
        // temperature range scale across shown days
        double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            lo = Math.min(lo, min.optDouble(i, 0));
            hi = Math.max(hi, max.optDouble(i, 0));
        }
        final double rangeLo = lo, rangeHi = Math.max(hi, lo + 1);
        SimpleDateFormat inFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
        SimpleDateFormat outFmt = new SimpleDateFormat("EEE, d MMM", Locale.ENGLISH);
        for (int i = 0; i < n; i++) {
            final int idx = i;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(6), dp(11), dp(6), dp(11));
            String dayName;
            if (i == 0) dayName = "Today";
            else {
                try { dayName = outFmt.format(inFmt.parse(times.optString(i))); }
                catch (Exception e) { dayName = times.optString(i); }
            }
            row.addView(tv(dayName, 15, cText, i == 0), new LinearLayout.LayoutParams(0, -2, 1.5f));
            row.addView(tv(emoji(codes.optInt(i, 0), true), 20, cText, false),
                    new LinearLayout.LayoutParams(0, -2, 0.6f));
            int rp = rainP.isNull(i) ? 0 : rainP.optInt(i, 0);
            row.addView(tv("💧" + rp + "%", 12.5f, cAccent, false),
                    new LinearLayout.LayoutParams(0, -2, 0.9f));
            TextView minTv = tv(temp(min.optDouble(i, 0)), 15, cMuted, false);
            minTv.setGravity(Gravity.END);
            row.addView(minTv, new LinearLayout.LayoutParams(0, -2, 0.7f));
            // range bar
            LinearLayout barWrap = new LinearLayout(this);
            barWrap.setOrientation(LinearLayout.HORIZONTAL);
            barWrap.setGravity(Gravity.CENTER_VERTICAL);
            double f1 = (min.optDouble(i, 0) - rangeLo) / (rangeHi - rangeLo);
            double f2 = (max.optDouble(i, 0) - rangeLo) / (rangeHi - rangeLo);
            View spacer = new View(this);
            barWrap.addView(spacer, new LinearLayout.LayoutParams(0, dp(8), (float) Math.max(f1, 0.001)));
            View fill = new View(this);
            GradientDrawable fillBg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{Color.parseColor("#3FE0FF"), Color.parseColor("#FFB03A")});
            fillBg.setCornerRadius(dp(5));
            fill.setBackground(fillBg);
            barWrap.addView(fill, new LinearLayout.LayoutParams(0, dp(8), (float) Math.max(f2 - f1, 0.02)));
            View rest = new View(this);
            barWrap.addView(rest, new LinearLayout.LayoutParams(0, dp(8), (float) Math.max(1 - f2, 0.001)));
            LinearLayout.LayoutParams bwLp = new LinearLayout.LayoutParams(0, -2, 1.6f);
            bwLp.leftMargin = dp(8);
            bwLp.rightMargin = dp(8);
            row.addView(barWrap, bwLp);
            TextView maxTv = tv(temp(max.optDouble(i, 0)), 15, cText, true);
            row.addView(maxTv, new LinearLayout.LayoutParams(0, -2, 0.7f));
            if (days >= 10) {
                row.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        expandedDay = expandedDay == idx ? -1 : idx;
                        renderPage();
                    }
                });
            }
            card.addView(row);
            if (days >= 10 && expandedDay == i) {
                TextView detail = tv(dayDetailText(daily, i), 13.5f, cMuted, false);
                detail.setBackground(rounded(cChip, 16));
                detail.setPadding(dp(14), dp(12), dp(14), dp(12));
                card.addView(detail, lpM(-1, -2, 2));
            }
            if (i < n - 1) {
                View divider = new View(this);
                divider.setBackgroundColor(dark ? Color.argb(36, 255, 255, 255)
                        : Color.argb(40, 12, 36, 64));
                card.addView(divider, lp(-1, dp(1)));
            }
        }
    }

    private String dayDetailText(JSONObject daily, int i) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append(condition(daily.getJSONArray("weather_code").optInt(i, 0), true));
        sb.append("  •  Feels ").append(temp(daily.getJSONArray("apparent_temperature_min").optDouble(i, 0)))
                .append(" – ").append(temp(daily.getJSONArray("apparent_temperature_max").optDouble(i, 0)));
        sb.append("\n🌧 Rain total ").append(oneDecimal(daily.getJSONArray("precipitation_sum").optDouble(i, 0)))
                .append(" mm over ").append(oneDecimal(daily.getJSONArray("precipitation_hours").optDouble(i, 0))).append(" h");
        sb.append("\n🌬 Wind up to ").append(windText(daily.getJSONArray("wind_speed_10m_max").optDouble(i, 0)))
                .append(" ").append(compass(daily.getJSONArray("wind_direction_10m_dominant").optDouble(i, 0)))
                .append(", gusts ").append(windText(daily.getJSONArray("wind_gusts_10m_max").optDouble(i, 0)));
        sb.append("\n☀ UV max ").append(Math.round(daily.getJSONArray("uv_index_max").optDouble(i, 0)));
        sb.append("  •  🌅 ").append(time12(daily.getJSONArray("sunrise").optString(i, "")));
        sb.append("  •  🌇 ").append(time12(daily.getJSONArray("sunset").optString(i, "")));
        return sb.toString();
    }

    // ---------- Forecast page ----------

    private void renderForecast() {
        addPageTitle("Forecast", placeLine());
        if (lastData == null) { needData(); return; }
        try {
            addHourlyCard(lastData, 24);
            addDailyCard(lastData, 10);
            // Sun & moon
            JSONObject daily = lastData.getJSONObject("daily");
            LinearLayout sun = sectionCard(pageContainer, "🌅 SUN & MOON");
            double daylight = daily.getJSONArray("daylight_duration").optDouble(0, 0) / 3600.0;
            double sunshine = daily.getJSONArray("sunshine_duration").optDouble(0, 0) / 3600.0;
            sun.addView(tv("Sunrise " + time12(daily.getJSONArray("sunrise").optString(0, ""))
                    + "   •   Sunset " + time12(daily.getJSONArray("sunset").optString(0, "")),
                    15.5f, cText, true), lpM(-1, -2, 10));
            sun.addView(tv(String.format(Locale.ENGLISH,
                    "Daylight %.1f hours  •  Expected sunshine %.1f hours", daylight, sunshine),
                    14, cMuted, false), lpM(-1, -2, 6));
            sun.addView(tv(moonText(), 14, cMuted, false), lpM(-1, -2, 6));
            // Radar
            LinearLayout radar = sectionCard(pageContainer, "🛰 LIVE RADAR & MAPS");
            radar.addView(tv("Open the live wind, rain and cloud map for " + cityName
                    + " (Windy).", 14.5f, cText, false), lpM(-1, -2, 10));
            Button open = pillButton("Open live radar map", true);
            open.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    openUrl("https://www.windy.com/?" + lat + "," + lon + ",8");
                }
            });
            radar.addView(open, lpM(-1, dp(50), 12));
        } catch (Exception e) {
            showErrorCard();
        }
    }

    private String moonText() {
        double synodic = 29.53058867;
        double knownNew = 947182440000.0; // 2000-01-06 18:14 UTC
        double age = ((System.currentTimeMillis() - knownNew) / 86400000.0) % synodic;
        if (age < 0) age += synodic;
        double illum = (1 - Math.cos(2 * Math.PI * age / synodic)) / 2 * 100;
        String phase;
        String icon;
        if (age < 1.8) { phase = "New moon"; icon = "🌑"; }
        else if (age < 5.5) { phase = "Waxing crescent"; icon = "🌒"; }
        else if (age < 9.2) { phase = "First quarter"; icon = "🌓"; }
        else if (age < 12.9) { phase = "Waxing gibbous"; icon = "🌔"; }
        else if (age < 16.6) { phase = "Full moon"; icon = "🌕"; }
        else if (age < 20.3) { phase = "Waning gibbous"; icon = "🌖"; }
        else if (age < 24.0) { phase = "Last quarter"; icon = "🌗"; }
        else if (age < 27.7) { phase = "Waning crescent"; icon = "🌘"; }
        else { phase = "New moon"; icon = "🌑"; }
        return icon + " " + phase + "  •  " + Math.round(illum) + "% illuminated";
    }

    private void addPageTitle(String title, String subtitle) {
        TextView t = tv(title, 28, cText, true);
        pageContainer.addView(t);
        TextView s = tv(subtitle, 14, cMuted, false);
        pageContainer.addView(s, lpM(-1, -2, 2));
    }

    private String placeLine() {
        return countryName.length() > 0 ? cityName + ", " + countryName : cityName;
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, "No browser found", Toast.LENGTH_SHORT).show();
        }
    }

    // ---------- Insights: smart tips & scores ----------

    private static class Agg {
        double tNow, feels, tMax, tMin, humidity, wind, gust, uv, visKm;
        double rainNext6, rainNext24, rainProbMax24, windMax24;
        boolean thunder;
        int aqi = -1;
        String bestHour = "";
    }

    private Agg aggregate(JSONObject data) throws Exception {
        Agg a = new Agg();
        JSONObject cur = data.getJSONObject("current");
        JSONObject hourly = data.getJSONObject("hourly");
        JSONObject daily = data.getJSONObject("daily");
        int start = hourStartIndex(data);
        a.tNow = cur.optDouble("temperature_2m", 0);
        a.feels = cur.optDouble("apparent_temperature", a.tNow);
        a.humidity = cur.optInt("relative_humidity_2m", 0);
        a.wind = cur.optDouble("wind_speed_10m", 0);
        a.gust = cur.optDouble("wind_gusts_10m", 0);
        a.tMax = daily.getJSONArray("temperature_2m_max").optDouble(0, a.tNow);
        a.tMin = daily.getJSONArray("temperature_2m_min").optDouble(0, a.tNow);
        a.uv = hourly.getJSONArray("uv_index").optDouble(start, 0);
        a.visKm = hourly.getJSONArray("visibility").optDouble(start, 10000) / 1000.0;
        JSONArray precip = hourly.getJSONArray("precipitation");
        JSONArray prob = hourly.getJSONArray("precipitation_probability");
        JSONArray codes = hourly.getJSONArray("weather_code");
        JSONArray winds = hourly.getJSONArray("wind_speed_10m");
        JSONArray temps = hourly.getJSONArray("temperature_2m");
        JSONArray times = hourly.getJSONArray("time");
        double bestScore = -1;
        for (int i = 0; i < 24 && start + i < precip.length(); i++) {
            int idx = start + i;
            double p = precip.optDouble(idx, 0);
            if (i < 6) a.rainNext6 += p;
            a.rainNext24 += p;
            int rp = prob.isNull(idx) ? 0 : prob.optInt(idx, 0);
            a.rainProbMax24 = Math.max(a.rainProbMax24, rp);
            a.windMax24 = Math.max(a.windMax24, winds.optDouble(idx, 0));
            int c = codes.optInt(idx, 0);
            if (c == 95 || c == 96 || c == 99) a.thunder = true;
            if (i < 14) {
                double score = 100 - rp * 0.7 - Math.abs(temps.optDouble(idx, 22) - 24) * 2
                        - Math.max(0, winds.optDouble(idx, 0) - 25);
                if (score > bestScore) {
                    bestScore = score;
                    a.bestHour = hourLabel(times.optString(idx));
                }
            }
        }
        if (lastAqi != null) {
            a.aqi = lastAqi.getJSONObject("current").optInt("us_aqi", -1);
        }
        return a;
    }

    private void renderInsights() {
        addPageTitle("Insights", "Smart tips for " + placeLine());
        if (lastData == null) { needData(); return; }
        try {
            Agg a = aggregate(lastData);
            // Scores
            LinearLayout scores = sectionCard(pageContainer, "✦ TODAY'S SCORES");
            addScore(scores, "🏃 Outdoor activity", outdoorScore(a));
            addScore(scores, "🌾 Field work / agriculture", farmScore(a));
            if (a.aqi >= 0) addScore(scores, "🍃 Air quality", Math.max(0, 100 - a.aqi / 2));
            addScore(scores, "🚗 Travel comfort", travelScore(a));

            addTipCard("🌾 AGRICULTURE TIPS", farmTips(a));
            addTipCard("❤ HEALTH & COMFORT", healthTips(a));
            addTipCard("🧭 OUTDOOR & TRAVEL", outdoorTips(a));
            addTipCard("🏠 HOME & ENERGY", homeTips(a));

            if (lastAqi != null) addAqiCard(true);
        } catch (Exception e) {
            showErrorCard();
        }
    }

    private int clampScore(double s) {
        return (int) Math.max(0, Math.min(100, Math.round(s)));
    }

    private int outdoorScore(Agg a) {
        double s = 100 - a.rainProbMax24 * 0.35 - Math.min(25, a.rainNext24 * 2)
                - Math.max(0, a.windMax24 - 28) * 0.8
                - Math.max(0, a.tMax - 33) * 3 - Math.max(0, 12 - a.tMin) * 2
                - Math.max(0, a.uv - 7) * 3 - (a.thunder ? 35 : 0)
                - (a.aqi > 100 ? (a.aqi - 100) * 0.15 : 0);
        return clampScore(s);
    }

    private int farmScore(Agg a) {
        double s = 100 - Math.min(35, a.rainNext24 * 2.5) - a.rainProbMax24 * 0.25
                - Math.max(0, a.windMax24 - 25) * 1.0
                - Math.max(0, a.tMax - 35) * 3 - Math.max(0, 8 - a.tMin) * 2
                - (a.thunder ? 40 : 0);
        return clampScore(s);
    }

    private int travelScore(Agg a) {
        double s = 100 - a.rainProbMax24 * 0.3 - Math.min(20, a.rainNext24 * 1.5)
                - (a.visKm < 2 ? 30 : a.visKm < 5 ? 15 : 0)
                - Math.max(0, a.gust - 45) * 0.6 - (a.thunder ? 30 : 0);
        return clampScore(s);
    }

    private void addScore(LinearLayout card, String label, int score) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(tv(label, 14.5f, cText, false), new LinearLayout.LayoutParams(0, -2, 1.4f));
        TextView val = tv(score + "/100", 15, score >= 70 ? Color.parseColor("#2ECC71")
                : score >= 45 ? cAccent2 : Color.parseColor("#E74C3C"), true);
        val.setGravity(Gravity.END);
        row.addView(val, new LinearLayout.LayoutParams(0, -2, 0.6f));
        card.addView(row, lpM(-1, -2, 12));
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        View fill = new View(this);
        fill.setBackground(rounded(score >= 70 ? Color.parseColor("#2ECC71")
                : score >= 45 ? cAccent2 : Color.parseColor("#E74C3C"), 6));
        bar.addView(fill, new LinearLayout.LayoutParams(0, dp(9), Math.max(score, 1)));
        View rest = new View(this);
        rest.setBackground(rounded(cChip, 6));
        bar.addView(rest, new LinearLayout.LayoutParams(0, dp(9), Math.max(100 - score, 1)));
        card.addView(bar, lpM(-1, -2, 6));
    }

    private void addTipCard(String title, List<String> tips) {
        LinearLayout card = sectionCard(pageContainer, title);
        for (String tip : tips) {
            TextView t = tv("•  " + tip, 14.5f, cText, false);
            card.addView(t, lpM(-1, -2, 9));
        }
    }

    private List<String> farmTips(Agg a) {
        List<String> tips = new ArrayList<String>();
        if (a.thunder) tips.add("Thunderstorm risk in the next 24 hours — keep workers and livestock away from open fields and tall trees during storms.");
        if (a.rainNext24 >= 10) {
            tips.add("Heavy rain expected (" + oneDecimal(a.rainNext24) + " mm in 24h). Delay fertilizer and pesticide spraying — it will wash away. Check field drainage and bunds.");
            tips.add("Avoid harvesting wet crops; dry harvested grain under cover to prevent mold.");
        } else if (a.rainNext6 >= 1 || a.rainProbMax24 >= 60) {
            tips.add("Rain is likely soon. Postpone irrigation and spraying until the rain passes.");
        }
        if (a.rainNext24 < 1 && a.tMax >= 32) {
            tips.add("Hot and dry day. Irrigate early morning or evening to reduce evaporation, and mulch soil around plants to hold moisture.");
        }
        if (a.windMax24 >= 30) {
            tips.add("Strong wind expected (up to " + windText(a.windMax24) + "). Avoid spraying — chemicals will drift. Secure seedling nets, polythene and light structures.");
        }
        if (a.tMin <= 6) {
            tips.add("Cold night ahead (" + temp(a.tMin) + "). Cover seedlings and nursery beds; light evening irrigation can reduce frost damage.");
        }
        if (a.humidity >= 85 && a.tNow >= 24) {
            tips.add("Warm and very humid — fungal disease risk is high. Keep spacing and airflow, avoid wetting leaves, and inspect crops for spots or blight.");
        }
        if (a.uv >= 8) {
            tips.add("Very strong sun. Provide shade and extra drinking water for livestock and poultry; young seedlings may scorch at midday.");
        }
        if (tips.isEmpty()) {
            tips.add("Good field-work weather. Soil moisture and temperature look friendly for sowing, weeding and general farm work.");
        }
        if (a.bestHour.length() > 0) {
            tips.add("Best outdoor work window in the next hours: around " + a.bestHour + ".");
        }
        return tips;
    }

    private List<String> healthTips(Agg a) {
        List<String> tips = new ArrayList<String>();
        if (a.feels >= 38) tips.add("Dangerous heat (feels like " + temp(a.feels) + "). Drink water often, rest in shade, and avoid heavy work between 11 AM and 3 PM.");
        else if (a.feels >= 33) tips.add("Hot and humid (feels like " + temp(a.feels) + "). Carry water, wear light cotton clothes and take shade breaks.");
        if (a.tNow <= 8) tips.add("Cold weather — wear warm layers, cover ears and hands, and keep elderly family members warm indoors.");
        else if (a.tNow <= 15) tips.add("Cool weather — a light jacket or shawl will keep you comfortable, especially in the morning and evening.");
        if (a.uv >= 6) tips.add("UV is " + Math.round(a.uv) + " — use sunscreen or cover skin, wear sunglasses, and seek shade at midday.");
        if (a.aqi >= 151) tips.add("Air quality is unhealthy (AQI " + a.aqi + "). Wear a good mask outdoors and avoid exercise near roads.");
        else if (a.aqi >= 101) tips.add("Air quality is poor for sensitive groups (AQI " + a.aqi + "). Children and asthma patients should limit long outdoor time.");
        if (a.humidity >= 85) tips.add("Very humid air can worsen dust-mite and mold allergies. Ventilate rooms when it is dry outside.");
        if (tips.isEmpty()) tips.add("Comfortable conditions for most people. A walk or light exercise outdoors is a good idea today.");
        return tips;
    }

    private List<String> outdoorTips(Agg a) {
        List<String> tips = new ArrayList<String>();
        if (a.thunder) tips.add("Thunderstorms possible — avoid open water, boats, rooftops and standing under tall trees. Wait 30 minutes after the last thunder.");
        if (a.visKm < 2) tips.add("Visibility is low (" + oneDecimal(a.visKm) + " km). Drive slowly with headlights on and keep extra distance.");
        else if (a.visKm < 5) tips.add("Hazy conditions — visibility about " + oneDecimal(a.visKm) + " km. Take care on highways and river routes.");
        if (a.rainProbMax24 >= 60) tips.add("High rain chance (" + Math.round(a.rainProbMax24) + "%). Carry an umbrella or raincoat and protect documents and electronics.");
        if (a.gust >= 50) tips.add("Strong gusts up to " + windText(a.gust) + " — secure loose items and be careful on motorcycles and small boats.");
        if (a.bestHour.length() > 0) tips.add("Most pleasant time to go out in the next hours: around " + a.bestHour + ".");
        if (tips.size() == 1 && a.rainProbMax24 < 30) tips.add("Roads and skies look friendly — good day for travel and outdoor plans.");
        return tips;
    }

    private List<String> homeTips(Agg a) {
        List<String> tips = new ArrayList<String>();
        if (a.rainNext24 >= 5) tips.add("Rain coming — check roof leaks and drains, bring laundry inside, and keep electronics away from wet walls.");
        if (a.tMax >= 34) tips.add("Very hot day. Close curtains on sunny windows, run fans, and set AC around 25–26°C to save electricity.");
        if (a.tMin <= 10) tips.add("Cold night — close windows early in the evening and use thick blankets; keep a small ventilation gap if using a heater.");
        if (a.rainNext24 < 1 && a.uv >= 5) tips.add("Dry and sunny — perfect day to dry clothes, grains and bedding in the sun.");
        if (a.windMax24 >= 35) tips.add("Windy — tie down tin sheets, signboards and anything light on the roof or balcony.");
        if (tips.isEmpty()) tips.add("Normal day at home. Open windows for fresh air when it feels pleasant outside.");
        return tips;
    }

    // ---------- About ----------

    private void renderAbout() {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setBackground(glass());
        hero.setElevation(dp(8));
        hero.setPadding(dp(22), dp(26), dp(22), dp(26));
        ImageView logo = new ImageView(this);
        int res = logoRes();
        if (res != 0) logo.setImageResource(res);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        hero.addView(logo, lp(dp(132), dp(132)));
        TextView name = tv("X-TREME FORECAST", 24, cText, true);
        name.setGravity(Gravity.CENTER);
        hero.addView(name, lpM(-1, -2, 14));
        TextView ver = tv("Version 3.1  •  Stay Ahead. Be Prepared.", 13, cMuted, false);
        ver.setGravity(Gravity.CENTER);
        hero.addView(ver, lpM(-1, -2, 4));
        TextView desc = tv("A premium weather experience — live conditions, rain outlook, "
                + "hourly and 10-day forecasts, air quality and smart agriculture, health "
                + "and travel tips for anywhere on Earth.", 14.5f, cMuted, false);
        desc.setGravity(Gravity.CENTER);
        hero.addView(desc, lpM(-1, -2, 12));
        pageContainer.addView(hero);

        LinearLayout brand = sectionCard(pageContainer, "🏢 ABOUT THE BRAND");
        brand.addView(tv("X-TREME CORPORATION", 18, cText, true), lpM(-1, -2, 10));
        brand.addView(tv("Technology. Creativity. Innovation.\n\n"
                + "X-TREME CORPORATION is a digital venture founded by Abu Rayhan, building "
                + "websites, apps and digital products from Rajapur, Jhalokathi, Bangladesh. "
                + "X-TREME FORECAST is the corporation's weather product — designed to be fast, "
                + "beautiful and genuinely useful, from farmers planning field work to "
                + "travellers planning their day.", 14.5f, cMuted, false), lpM(-1, -2, 8));
        Button site = pillButton("🌐  Visit xtcorp.pro.bd", true);
        site.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openUrl("https://xtcorp.pro.bd"); }
        });
        brand.addView(site, lpM(-1, dp(52), 16));
        Button upd = pillButton(tr("⬆ Check for updates", "⬆ আপডেট আছে কিনা দেখুন"), false);
        upd.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { checkForUpdates(true); }
        });
        brand.addView(upd, lpM(-1, dp(52), 10));

        LinearLayout features = sectionCard(pageContainer, "✦ WHAT'S INSIDE");
        String[] feats = {
                "Live weather with feels-like, humidity, dew point, wind & gusts",
                "Rain outlook for the next 2 hours in 15-minute steps",
                "Hourly temperature chart and 10-day forecast with day details",
                "Air quality (US AQI, PM2.5, PM10 and pollutants)",
                "Smart tips: agriculture, health, outdoor & travel, home & energy",
                "Daily scores for outdoor activity, field work and travel",
                "Worldwide city search with live suggestions + GPS location",
                "Saved places, light / dark / auto themes, °C–°F and wind units",
                "Sunrise, sunset, daylight and moon phase",
                "Offline cache — last weather stays visible without internet",
        };
        for (String f : feats) {
            features.addView(tv("•  " + f, 14.5f, cText, false), lpM(-1, -2, 9));
        }

        LinearLayout settings = sectionCard(pageContainer, "⚙ SETTINGS");
        settings.addView(tv("Theme", 14, cMuted, true), lpM(-1, -2, 10));
        LinearLayout themeRow = new LinearLayout(this);
        themeRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] themeNames = {"◐ Auto", "☀ Light", "☾ Dark"};
        for (int i = 0; i < 3; i++) {
            final int mode = i;
            Button b = pillButton(themeNames[i], themeMode == i);
            if (themeMode != i) b.setTextColor(cText);
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    themeMode = mode;
                    prefs().edit().putInt("themeMode", themeMode).apply();
                    applyPalette();
                    buildUi();
                    renderPage();
                }
            });
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, dp(48), 1f);
            if (i > 0) blp.leftMargin = dp(8);
            themeRow.addView(b, blp);
        }
        settings.addView(themeRow, lpM(-1, -2, 8));

        settings.addView(tv("Units", 14, cMuted, true), lpM(-1, -2, 16));
        LinearLayout unitRow = new LinearLayout(this);
        unitRow.setOrientation(LinearLayout.HORIZONTAL);
        Button cBtn = pillButton("°C Celsius", !fahrenheit);
        if (fahrenheit) cBtn.setTextColor(cText);
        cBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { fahrenheit = false; savePrefs(); renderPage(); }
        });
        Button fBtn = pillButton("°F Fahrenheit", fahrenheit);
        if (!fahrenheit) fBtn.setTextColor(cText);
        fBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { fahrenheit = true; savePrefs(); renderPage(); }
        });
        Button kmhBtn = pillButton("km/h", !mph);
        if (mph) kmhBtn.setTextColor(cText);
        kmhBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { mph = false; savePrefs(); renderPage(); }
        });
        Button mphBtn = pillButton("mph", mph);
        if (!mph) mphBtn.setTextColor(cText);
        mphBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { mph = true; savePrefs(); renderPage(); }
        });
        Button[] unitBtns = {cBtn, fBtn, kmhBtn, mphBtn};
        for (int i = 0; i < unitBtns.length; i++) {
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, dp(48), 1f);
            if (i > 0) blp.leftMargin = dp(8);
            unitRow.addView(unitBtns[i], blp);
        }
        settings.addView(unitRow, lpM(-1, -2, 8));

        LinearLayout data = sectionCard(pageContainer, "🛰 DATA SOURCES & PRIVACY");
        data.addView(tv("Forecasts come from Open-Meteo, which blends numerical models from "
                + "national weather services — DWD ICON (Germany), NOAA GFS (USA), ECMWF IFS "
                + "(Europe), UK Met Office, JMA (Japan) and more — choosing the best model for "
                + "each location. Air quality comes from the Copernicus CAMS programme. "
                + "No API key is required, so the service stays free and long-lived.\n\n"
                + "Privacy: no account, no ads, no tracking. Your saved places and settings "
                + "stay only on this phone. Location is used only when you tap GPS.\n\n"
                + "Note: forecasts are model estimates. For official severe-weather warnings, "
                + "always follow your national meteorological department.",
                14, cMuted, false), lpM(-1, -2, 10));

        TextView footer = tv("Made with pride by X-TREME CORPORATION\nFounder: Abu Rayhan",
                12.5f, cMuted, false);
        footer.setGravity(Gravity.CENTER);
        pageContainer.addView(footer, lpM(-1, -2, 20));
    }

    // ---------- data loading ----------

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

    private void loadWeather() {
        if (progress != null) progress.setVisibility(View.VISIBLE);
        final double qLat = lat, qLon = lon;
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    String url = "https://api.open-meteo.com/v1/forecast?latitude=" + qLat
                            + "&longitude=" + qLon
                            + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,"
                            + "precipitation,rain,showers,snowfall,weather_code,cloud_cover,pressure_msl,"
                            + "surface_pressure,wind_speed_10m,wind_direction_10m,wind_gusts_10m"
                            + "&minutely_15=temperature_2m,precipitation,weather_code"
                            + "&hourly=temperature_2m,relative_humidity_2m,dew_point_2m,apparent_temperature,"
                            + "precipitation_probability,precipitation,weather_code,pressure_msl,cloud_cover,"
                            + "visibility,wind_speed_10m,wind_gusts_10m,uv_index,is_day"
                            + "&daily=weather_code,temperature_2m_max,temperature_2m_min,"
                            + "apparent_temperature_max,apparent_temperature_min,sunrise,sunset,"
                            + "daylight_duration,sunshine_duration,uv_index_max,precipitation_sum,rain_sum,"
                            + "showers_sum,snowfall_sum,precipitation_hours,precipitation_probability_max,"
                            + "wind_speed_10m_max,wind_gusts_10m_max,wind_direction_10m_dominant"
                            + "&timezone=auto&forecast_days=10";
                    final JSONObject data = new JSONObject(httpGet(url));
                    JSONObject aqi = null;
                    try {
                        String aqUrl = "https://air-quality-api.open-meteo.com/v1/air-quality?latitude="
                                + qLat + "&longitude=" + qLon
                                + "&current=us_aqi,european_aqi,pm2_5,pm10,carbon_monoxide,"
                                + "nitrogen_dioxide,sulphur_dioxide,ozone&timezone=auto";
                        aqi = new JSONObject(httpGet(aqUrl));
                    } catch (Exception ignored) { }
                    final JSONObject finalAqi = aqi;
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            lastData = data;
                            if (finalAqi != null) lastAqi = finalAqi;
                            lastFetch = System.currentTimeMillis();
                            offlineCache = false;
                            try {
                                JSONObject c = data.getJSONObject("current");
                                JSONObject d = data.getJSONObject("daily");
                                prefs().edit()
                                        .putString("widget_city", placeLine())
                                        .putString("widget_temp", temp(c.optDouble("temperature_2m", 0))
                                                + (fahrenheit ? "F" : "C"))
                                        .putString("widget_condition",
                                                emoji(c.optInt("weather_code", 0), c.optInt("is_day", 1) == 1)
                                                        + " " + condition(c.optInt("weather_code", 0),
                                                        c.optInt("is_day", 1) == 1))
                                        .putString("widget_meta", "H "
                                                + temp(d.getJSONArray("temperature_2m_max").optDouble(0, 0))
                                                + "  L " + temp(d.getJSONArray("temperature_2m_min").optDouble(0, 0))
                                                + "  •  " + updatedTime())
                                        .apply();
                                WeatherWidgetProvider.updateAll(MainActivity.this);
                            } catch (Exception ignored) { }
                            SharedPreferences.Editor e = prefs().edit()
                                    .putString("cache_data", data.toString());
                            if (finalAqi != null) e.putString("cache_aqi", finalAqi.toString());
                            e.apply();
                            renderPage();
                        }
                    });
                } catch (Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (progress != null) progress.setVisibility(View.GONE);
                            if (lastData != null) {
                                offlineCache = true;
                                renderPage();
                                Toast.makeText(MainActivity.this,
                                        "Offline — showing last saved weather", Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(MainActivity.this,
                                        "Could not load weather. Check your internet.",
                                        Toast.LENGTH_LONG).show();
                                renderPage();
                            }
                        }
                    });
                }
            }
        }).start();
    }

    // ---------- favorites & prefs ----------

    private void loadFavorites() {
        favorites.clear();
        String raw = prefs().getString("favorites", "");
        if (raw.length() == 0) return;
        for (String line : raw.split("\n")) {
            String[] parts = line.split("\\|", -1);
            if (parts.length == 4) favorites.add(parts);
        }
    }

    private void storeFavorites() {
        StringBuilder sb = new StringBuilder();
        for (String[] f : favorites) {
            if (sb.length() > 0) sb.append("\n");
            sb.append(f[0]).append("|").append(f[1]).append("|").append(f[2]).append("|").append(f[3]);
        }
        prefs().edit().putString("favorites", sb.toString()).apply();
    }

    private boolean isFavorite() {
        for (String[] f : favorites) {
            if (Math.abs(parseD(f[2], 0) - lat) < 0.01 && Math.abs(parseD(f[3], 0) - lon) < 0.01) {
                return true;
            }
        }
        return false;
    }

    private void toggleFavorite() {
        for (int i = 0; i < favorites.size(); i++) {
            String[] f = favorites.get(i);
            if (Math.abs(parseD(f[2], 0) - lat) < 0.01 && Math.abs(parseD(f[3], 0) - lon) < 0.01) {
                favorites.remove(i);
                storeFavorites();
                Toast.makeText(this, "Removed from saved places", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        favorites.add(new String[]{cityName, countryName, String.valueOf(lat), String.valueOf(lon)});
        storeFavorites();
        Toast.makeText(this, "★ Saved " + cityName, Toast.LENGTH_SHORT).show();
    }

    private void savePrefs() {
        prefs().edit()
                .putString("city", cityName)
                .putString("country", countryName)
                .putString("lat", String.valueOf(lat))
                .putString("lon", String.valueOf(lon))
                .putBoolean("fahrenheit", fahrenheit)
                .putBoolean("mph", mph)
                .putInt("windUnit", windUnit)
                .putBoolean("rainInches", rainInches)
                .putBoolean("pressureInHg", pressureInHg)
                .putBoolean("clock24", clock24)
                .putString("lang", lang)
                .apply();
        recordRecent();
    }

    private void recordRecent() {
        List<String[]> recent = loadPlaces("recent");
        for (int i = recent.size() - 1; i >= 0; i--) {
            if (Math.abs(parseD(recent.get(i)[2], 0) - lat) < 0.01
                    && Math.abs(parseD(recent.get(i)[3], 0) - lon) < 0.01) {
                recent.remove(i);
            }
        }
        recent.add(0, new String[]{cityName, countryName, String.valueOf(lat), String.valueOf(lon)});
        while (recent.size() > 6) recent.remove(recent.size() - 1);
        storePlaces("recent", recent);
    }

    private List<String[]> loadPlaces(String key) {
        List<String[]> out = new ArrayList<String[]>();
        String raw = prefs().getString(key, "");
        if (raw.length() == 0) return out;
        for (String line : raw.split("\n")) {
            String[] parts = line.split("\\|", -1);
            if (parts.length == 4) out.add(parts);
        }
        return out;
    }

    private void storePlaces(String key, List<String[]> places) {
        StringBuilder sb = new StringBuilder();
        for (String[] f : places) {
            if (sb.length() > 0) sb.append("\n");
            sb.append(f[0]).append("|").append(f[1]).append("|").append(f[2]).append("|").append(f[3]);
        }
        prefs().edit().putString(key, sb.toString()).apply();
    }

    // ---------- GPS ----------

    private void useMyLocation() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
            return;
        }
        final LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) return;
        Location best = null;
        try {
            for (String prov : lm.getProviders(true)) {
                Location l = lm.getLastKnownLocation(prov);
                if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
            }
        } catch (SecurityException ignored) { }
        if (best != null && System.currentTimeMillis() - best.getTime() < 10 * 60 * 1000) {
            applyLocation(best);
            return;
        }
        if (progress != null) progress.setVisibility(View.VISIBLE);
        Toast.makeText(this, "Finding your location…", Toast.LENGTH_SHORT).show();
        final LocationListener listener = new LocationListener() {
            @Override public void onLocationChanged(Location location) {
                try { lm.removeUpdates(this); } catch (Exception ignored) { }
                applyLocation(location);
            }
            @Override public void onStatusChanged(String p, int s, Bundle b) { }
            @Override public void onProviderEnabled(String p) { }
            @Override public void onProviderDisabled(String p) { }
        };
        try {
            String provider = lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
                    ? LocationManager.GPS_PROVIDER : LocationManager.NETWORK_PROVIDER;
            lm.requestLocationUpdates(provider, 0, 0, listener);
            uiHandler.postDelayed(new Runnable() {
                @Override public void run() {
                    try { lm.removeUpdates(listener); } catch (Exception ignored) { }
                }
            }, 20000);
        } catch (SecurityException e) {
            if (progress != null) progress.setVisibility(View.GONE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            useMyLocation();
        } else if (requestCode == 1) {
            Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
        }
    }

    private void applyLocation(final Location loc) {
        lat = loc.getLatitude();
        lon = loc.getLongitude();
        cityName = "My Location";
        countryName = "";
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    Geocoder geo = new Geocoder(MainActivity.this, Locale.ENGLISH);
                    List<Address> list = geo.getFromLocation(lat, lon, 1);
                    if (list != null && !list.isEmpty()) {
                        Address a = list.get(0);
                        String name = a.getLocality();
                        if (name == null) name = a.getSubAdminArea();
                        if (name == null) name = a.getAdminArea();
                        if (name != null) cityName = name;
                        if (a.getCountryName() != null) countryName = a.getCountryName();
                    }
                } catch (Exception ignored) { }
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        savePrefs();
                        loadWeather();
                    }
                });
            }
        }).start();
    }

    // ---------- summaries & alerts ----------

    private String summaryText(JSONObject data) throws Exception {
        Agg a = aggregate(data);
        JSONObject cur = data.getJSONObject("current");
        StringBuilder sb = new StringBuilder();
        sb.append(condition(cur.optInt("weather_code", 0), cur.optInt("is_day", 1) == 1));
        sb.append(" and ").append(a.feels >= 35 ? "very hot" : a.feels >= 29 ? "warm"
                : a.feels >= 20 ? "pleasant" : a.feels >= 12 ? "cool" : "cold");
        sb.append(" in ").append(cityName).append(". ");
        if (a.rainNext6 >= 2) sb.append("Rain expected in the next few hours — carry an umbrella.");
        else if (a.rainProbMax24 >= 60) sb.append("Rain is likely later today.");
        else if (a.rainProbMax24 >= 30) sb.append("A shower is possible today.");
        else sb.append("Rain is unlikely today.");
        return sb.toString();
    }

    private String alertText(JSONObject data) throws Exception {
        Agg a = aggregate(data);
        List<String> alerts = new ArrayList<String>();
        if (a.thunder) alerts.add("Thunderstorm risk in the next 24 hours");
        if (a.tMax >= 40) alerts.add("Extreme heat today (" + temp(a.tMax) + ")");
        else if (a.tMax >= 37) alerts.add("Heat alert today (" + temp(a.tMax) + ")");
        if (a.tMin <= 2) alerts.add("Frost / freezing night (" + temp(a.tMin) + ")");
        if (a.gust >= 70 || a.windMax24 >= 55) alerts.add("Damaging wind gusts expected");
        if (a.rainNext24 >= 50) alerts.add("Very heavy rain expected (" + oneDecimal(a.rainNext24) + " mm)");
        if (a.aqi >= 201) alerts.add("Very unhealthy air (AQI " + a.aqi + ")");
        if (a.visKm < 0.5) alerts.add("Dense fog — visibility under 500 m");
        if (alerts.isEmpty()) return null;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(2, alerts.size()); i++) {
            if (i > 0) sb.append("  •  ");
            sb.append(alerts.get(i));
        }
        return sb.toString();
    }

    private double[] nextPrecip15(JSONObject data, int count) {
        try {
            JSONObject m = data.optJSONObject("minutely_15");
            if (m == null) return null;
            JSONArray times = m.getJSONArray("time");
            JSONArray precip = m.getJSONArray("precipitation");
            String nowIso = data.getJSONObject("current").optString("time", "");
            int start = 0;
            for (int i = 0; i < times.length(); i++) {
                if (times.optString(i).compareTo(nowIso) >= 0) { start = i; break; }
            }
            double[] out = new double[count];
            for (int i = 0; i < count; i++) {
                int idx = start + i;
                out[i] = idx < precip.length() ? precip.optDouble(idx, 0) : 0;
            }
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    private String rainOutlookText(JSONObject data) throws Exception {
        double[] p = nextPrecip15(data, 8);
        Agg a = aggregate(data);
        if (p != null) {
            int firstRain = -1;
            double total = 0;
            for (int i = 0; i < p.length; i++) {
                total += p[i];
                if (firstRain < 0 && p[i] >= 0.1) firstRain = i;
            }
            if (firstRain == 0) return "🌧 Rain is falling or starting right now in " + cityName
                    + " (about " + oneDecimal(total) + " mm in the next 2 hours).";
            if (firstRain > 0) return "🌦 Rain may start in about " + (firstRain * 15)
                    + " minutes (about " + oneDecimal(total) + " mm in the next 2 hours).";
            if (total > 0) return "💧 Only a trace of rain is expected in the next 2 hours.";
        }
        if (a.rainProbMax24 >= 60) return "☔ No rain in the next 2 hours, but rain is likely later today ("
                + Math.round(a.rainProbMax24) + "% chance).";
        return "☀ No rain expected in the next 2 hours in " + cityName + ".";
    }

    // ---------- formatting ----------

    private String temp(double celsius) {
        double v = fahrenheit ? celsius * 9.0 / 5.0 + 32.0 : celsius;
        return Math.round(v) + "°";
    }

    private String windText(double kmh) {
        if (windUnit == 1) return Math.round(kmh * 0.621371) + " mph";
        if (windUnit == 2) return oneDecimal(kmh / 3.6) + " m/s";
        return Math.round(kmh) + " km/h";
    }

    private String precipText(double mm) {
        if (rainInches) return String.format(Locale.ENGLISH, "%.2f in", mm / 25.4);
        return oneDecimal(mm) + " mm";
    }

    private String pressureText(double hpa) {
        if (pressureInHg) return String.format(Locale.ENGLISH, "%.2f inHg", hpa * 0.02953);
        return Math.round(hpa) + " hPa";
    }

    private String oneDecimal(double v) {
        return String.format(Locale.ENGLISH, "%.1f", v);
    }

    private String updatedTime() {
        if (lastFetch == 0) return "—";
        return new SimpleDateFormat("h:mm a", Locale.ENGLISH).format(new Date(lastFetch));
    }

    private String compass(double deg) {
        String[] dirs = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        return dirs[(int) Math.round(((deg % 360) / 45.0)) % 8];
    }

    private String time12(String iso) {
        try {
            int h = Integer.parseInt(iso.substring(11, 13));
            String m = iso.substring(14, 16);
            if (clock24) return String.format(Locale.ENGLISH, "%02d:%s", h, m);
            String ampm = h >= 12 ? "PM" : "AM";
            int h12 = h % 12;
            if (h12 == 0) h12 = 12;
            return h12 + ":" + m + " " + ampm;
        } catch (Exception e) {
            return iso;
        }
    }

    private String hourLabel(String iso) {
        try {
            int h = Integer.parseInt(iso.substring(11, 13));
            if (clock24) return String.format(Locale.ENGLISH, "%02d:00", h);
            String ampm = h >= 12 ? "PM" : "AM";
            int h12 = h % 12;
            if (h12 == 0) h12 = 12;
            return h12 + " " + ampm;
        } catch (Exception e) {
            return iso;
        }
    }

    private String condition(int code, boolean day) {
        if ("bn".equals(lang)) {
            switch (code) {
                case 0: return day ? "পরিষ্কার আকাশ" : "পরিষ্কার রাত";
                case 1: return "প্রায় পরিষ্কার";
                case 2: return "আংশিক মেঘলা";
                case 3: return "মেঘাচ্ছন্ন";
                case 45: case 48: return "কুয়াশা";
                case 51: case 53: case 55: return "গুঁড়ি গুঁড়ি বৃষ্টি";
                case 61: return "হালকা বৃষ্টি";
                case 63: return "বৃষ্টি";
                case 65: return "ভারী বৃষ্টি";
                case 71: case 73: case 75: case 77: return "তুষারপাত";
                case 80: return "হালকা ঝরনা বৃষ্টি";
                case 81: return "ঝরনা বৃষ্টি";
                case 82: return "প্রবল ঝরনা বৃষ্টি";
                case 95: return "বজ্রঝড়";
                case 96: case 99: return "শিলাবৃষ্টিসহ বজ্রঝড়";
                default: return "—";
            }
        }
        switch (code) {
            case 0: return day ? "Clear sky" : "Clear night";
            case 1: return "Mainly clear";
            case 2: return "Partly cloudy";
            case 3: return "Overcast";
            case 45: case 48: return "Foggy";
            case 51: case 53: case 55: return "Drizzle";
            case 56: case 57: return "Freezing drizzle";
            case 61: return "Light rain";
            case 63: return "Rain";
            case 65: return "Heavy rain";
            case 66: case 67: return "Freezing rain";
            case 71: case 73: case 75: case 77: return "Snow";
            case 80: return "Light showers";
            case 81: return "Showers";
            case 82: return "Violent showers";
            case 85: case 86: return "Snow showers";
            case 95: return "Thunderstorm";
            case 96: case 99: return "Thunderstorm with hail";
            default: return "—";
        }
    }

    private String emoji(int code, boolean day) {
        switch (code) {
            case 0: return day ? "☀️" : "🌙";
            case 1: return day ? "🌤️" : "🌙";
            case 2: return "⛅";
            case 3: return "☁️";
            case 45: case 48: return "🌫️";
            case 51: case 53: case 55: case 56: case 57: return "🌦️";
            case 61: case 63: case 65: case 66: case 67: return "🌧️";
            case 71: case 73: case 75: case 77: case 85: case 86: return "❄️";
            case 80: case 81: case 82: return "🌦️";
            case 95: case 96: case 99: return "⛈️";
            default: return "🌡️";
        }
    }

    // ---------- custom chart views ----------

    private class TempChartView extends View {
        private final float[] temps;
        private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);

        TempChartView(float[] temps) {
            super(MainActivity.this);
            this.temps = temps;
            line.setColor(cAccent);
            line.setStrokeWidth(dp(3));
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeCap(Paint.Cap.ROUND);
            line.setStrokeJoin(Paint.Join.ROUND);
            fill.setColor(Color.argb(dark ? 52 : 70, 63, 224, 255));
            fill.setStyle(Paint.Style.FILL);
            dot.setColor(cAccent2);
            dot.setStyle(Paint.Style.FILL);
            label.setColor(cMuted);
            label.setTextSize(dp(11));
            label.setTypeface(Typeface.DEFAULT_BOLD);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (temps.length < 2) return;
            float min = Float.MAX_VALUE, max = -Float.MAX_VALUE;
            for (float t : temps) { min = Math.min(min, t); max = Math.max(max, t); }
            if (max - min < 2) { max += 1; min -= 1; }
            float w = getWidth(), h = getHeight();
            float padX = dp(14), top = dp(20), bottom = h - dp(8);
            Path path = new Path();
            float[] xs = new float[temps.length];
            float[] ys = new float[temps.length];
            for (int i = 0; i < temps.length; i++) {
                xs[i] = padX + (w - 2 * padX) * i / (temps.length - 1);
                ys[i] = top + (bottom - top) * (1 - (temps[i] - min) / (max - min));
                if (i == 0) path.moveTo(xs[i], ys[i]);
                else {
                    float midX = (xs[i - 1] + xs[i]) / 2;
                    path.cubicTo(midX, ys[i - 1], midX, ys[i], xs[i], ys[i]);
                }
            }
            Path area = new Path(path);
            area.lineTo(xs[xs.length - 1], bottom);
            area.lineTo(xs[0], bottom);
            area.close();
            canvas.drawPath(area, fill);
            canvas.drawPath(path, line);
            // min / max markers + labels
            int iMin = 0, iMax = 0;
            for (int i = 0; i < temps.length; i++) {
                if (temps[i] < temps[iMin]) iMin = i;
                if (temps[i] > temps[iMax]) iMax = i;
            }
            canvas.drawCircle(xs[iMax], ys[iMax], dp(4), dot);
            canvas.drawCircle(xs[iMin], ys[iMin], dp(4), dot);
            label.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(temp(max), xs[iMax], Math.max(ys[iMax] - dp(9), dp(12)), label);
            canvas.drawText(temp(min), xs[iMin], Math.min(ys[iMin] + dp(18), h - dp(2)), label);
        }
    }

    private class PrecipBarsView extends View {
        private final double[] values;
        private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint empty = new Paint(Paint.ANTI_ALIAS_FLAG);

        PrecipBarsView(double[] values) {
            super(MainActivity.this);
            this.values = values;
            bar.setColor(cAccent);
            empty.setColor(dark ? Color.argb(50, 255, 255, 255) : Color.argb(60, 12, 36, 64));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            double max = 0.5;
            for (double v : values) max = Math.max(max, v);
            float w = getWidth(), h = getHeight();
            float slot = w / values.length;
            float barW = slot * 0.55f;
            for (int i = 0; i < values.length; i++) {
                float x = slot * i + (slot - barW) / 2;
                float bh = (float) Math.max(dp(4), (h - dp(6)) * values[i] / max);
                Paint p = values[i] >= 0.1 ? bar : empty;
                canvas.drawRoundRect(x, h - bh, x + barW, h, dp(5), dp(5), p);
            }
        }
    }

    // ---------- in-app update checker (GitHub Releases) ----------

    private static final String APP_VERSION = "3.1";
    private static final String UPDATE_REPO = "xtremecorporation/X-TREME-FORECAST";

    private void checkForUpdates(final boolean manual) {
        if (manual) Toast.makeText(this, tr("Checking for updates…", "আপডেট খোঁজা হচ্ছে…"),
                Toast.LENGTH_SHORT).show();
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    JSONObject rel = new JSONObject(httpGet(
                            "https://api.github.com/repos/" + UPDATE_REPO + "/releases/latest"));
                    final String tag = rel.optString("tag_name", "").replace("v", "");
                    final String notes = rel.optString("body", "");
                    String apkUrl = "";
                    JSONArray assets = rel.optJSONArray("assets");
                    if (assets != null) {
                        for (int i = 0; i < assets.length(); i++) {
                            JSONObject a = assets.getJSONObject(i);
                            if (a.optString("name", "").toLowerCase(Locale.ENGLISH).endsWith(".apk")) {
                                apkUrl = a.optString("browser_download_url", "");
                                break;
                            }
                        }
                    }
                    final String download = apkUrl.length() > 0 ? apkUrl
                            : rel.optString("html_url", "https://github.com/" + UPDATE_REPO + "/releases");
                    final boolean newer = isNewerVersion(tag, APP_VERSION);
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (newer) {
                                new AlertDialog.Builder(MainActivity.this)
                                        .setTitle(tr("Update available: v", "নতুন আপডেট: v") + tag)
                                        .setMessage(notes.length() > 600 ? notes.substring(0, 600) + "…" : notes)
                                        .setPositiveButton(tr("Download", "ডাউনলোড"),
                                                new android.content.DialogInterface.OnClickListener() {
                                            @Override public void onClick(
                                                    android.content.DialogInterface d, int w) {
                                                openUrl(download);
                                            }
                                        })
                                        .setNegativeButton(tr("Later", "পরে"), null)
                                        .show();
                            } else if (manual) {
                                Toast.makeText(MainActivity.this,
                                        tr("You are on the latest version (v" + APP_VERSION + ")",
                                                "আপনি সর্বশেষ সংস্করণেই আছেন (v" + APP_VERSION + ")"),
                                        Toast.LENGTH_LONG).show();
                            }
                        }
                    });
                } catch (Exception e) {
                    if (manual) {
                        runOnUiThread(new Runnable() {
                            @Override public void run() {
                                Toast.makeText(MainActivity.this,
                                        tr("Could not check for updates", "আপডেট যাচাই করা যায়নি"),
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                }
            }
        }).start();
    }

    private boolean isNewerVersion(String latest, String current) {
        try {
            String[] a = latest.split("\\.");
            String[] b = current.split("\\.");
            for (int i = 0; i < Math.max(a.length, b.length); i++) {
                int av = i < a.length ? Integer.parseInt(a[i].replaceAll("[^0-9]", "")) : 0;
                int bv = i < b.length ? Integer.parseInt(b[i].replaceAll("[^0-9]", "")) : 0;
                if (av != bv) return av > bv;
            }
        } catch (Exception ignored) { }
        return false;
    }

    // ---------- splash & onboarding ----------

    private void renderSplash() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(0, dp(120), 0, 0);
        ImageView logo = new ImageView(this);
        int res = logoRes();
        if (res != 0) logo.setImageResource(res);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        col.addView(logo, lp(dp(150), dp(150)));
        TextView name = tv("X-TREME FORECAST", 26, Color.WHITE, true);
        name.setGravity(Gravity.CENTER);
        col.addView(name, lpM(-1, -2, 18));
        TextView slogan = tv("Stay Ahead. Be Prepared.", 15, Color.parseColor("#DFF3FF"), false);
        slogan.setGravity(Gravity.CENTER);
        col.addView(slogan, lpM(-1, -2, 6));
        pageContainer.addView(col);
    }

    private void renderOnboarding() {
        String[] titles = {
                tr("Weather Intelligence,\nBeyond Forecasts.", "আবহাওয়ার বুদ্ধিমত্তা,\nপূর্বাভাসের ঊর্ধ্বে।"),
                tr("Choose Your Language", "আপনার ভাষা বেছে নিন"),
                tr("Make It Yours", "নিজের মতো সাজান"),
                tr("Units & Preferences", "একক ও পছন্দ"),
                tr("Weather Around You", "আপনার চারপাশের আবহাওয়া"),
                tr("Stay Ahead of\nChanging Weather", "আবহাওয়ার পরিবর্তনে\nএগিয়ে থাকুন"),
                tr("Your Interests", "আপনার আগ্রহ"),
                tr("Privacy First", "গোপনীয়তা সবার আগে"),
                tr("You're All Set", "সব তৈরি!"),
        };
        String[] subs = {
                tr("Everything you need to understand the weather, wherever life takes you.",
                        "যেখানেই থাকুন, আবহাওয়া বোঝার সবকিছু এক জায়গায়।"),
                tr("Experience weather intelligence in your preferred language.",
                        "পছন্দের ভাষায় আবহাওয়ার তথ্য দেখুন।"),
                tr("Pick a look. You can change it anytime in Settings.",
                        "একটি থিম বেছে নিন। পরে সেটিংস থেকে বদলানো যাবে।"),
                tr("Choose how measurements are shown.", "পরিমাপ কীভাবে দেখানো হবে বেছে নিন।"),
                tr("Allow location for hyperlocal forecasts and alerts — or search manually. Never forced.",
                        "নির্ভুল স্থানীয় পূর্বাভাসের জন্য লোকেশন দিন — অথবা নিজে খুঁজুন। কখনো বাধ্য করা হবে না।"),
                tr("Rain, thunderstorm, severe weather, UV and air-quality notifications. You control every category.",
                        "বৃষ্টি, বজ্রঝড়, খারাপ আবহাওয়া, UV ও বাতাসের মানের নোটিফিকেশন। সব আপনার নিয়ন্ত্রণে।"),
                tr("Tell us what matters to you. Smart tips will adapt.",
                        "কোন বিষয়গুলো আপনার জন্য গুরুত্বপূর্ণ জানান। টিপস সেভাবেই সাজবে।"),
                tr("No account. No ads. No tracking. Saved places and settings stay on this phone. Location is used only when you tap GPS.",
                        "কোনো অ্যাকাউন্ট নেই। বিজ্ঞাপন নেই। ট্র্যাকিং নেই। সেভ করা জায়গা ও সেটিংস এই ফোনেই থাকে। GPS চাপলেই কেবল লোকেশন ব্যবহার হয়।"),
                tr("Your personal weather intelligence experience is ready.",
                        "আপনার ব্যক্তিগত আবহাওয়া অভিজ্ঞতা তৈরি।"),
        };
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(dp(6), dp(36), dp(6), 0);
        ImageView logo = new ImageView(this);
        int res = logoRes();
        if (res != 0) logo.setImageResource(res);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        col.addView(logo, lp(dp(112), dp(112)));
        TextView title = tv(titles[onboardStep], 29, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        col.addView(title, lpM(-1, -2, 20));
        TextView sub = tv(subs[onboardStep], 15, Color.parseColor("#EAF6FF"), false);
        sub.setGravity(Gravity.CENTER);
        col.addView(sub, lpM(-1, -2, 10));

        LinearLayout options = new LinearLayout(this);
        options.setOrientation(LinearLayout.VERTICAL);
        options.setPadding(0, dp(22), 0, 0);
        if (onboardStep == 1) {
            options.addView(choiceButton("English", "en".equals(lang), new Runnable() {
                @Override public void run() { lang = "en"; savePrefs(); renderPage(); }
            }));
            options.addView(choiceButton("বাংলা (বাংলাদেশ)", "bn".equals(lang), new Runnable() {
                @Override public void run() { lang = "bn"; savePrefs(); renderPage(); }
            }));
        } else if (onboardStep == 2) {
            String[] names = {tr("◐ System Default", "◐ সিস্টেম ডিফল্ট"),
                    tr("☀ Light", "☀ লাইট"), tr("☾ Dark", "☾ ডার্ক")};
            for (int i = 0; i < 3; i++) {
                final int mode = i;
                options.addView(choiceButton(names[i], themeMode == i, new Runnable() {
                    @Override public void run() {
                        themeMode = mode;
                        prefs().edit().putInt("themeMode", themeMode).apply();
                        applyPalette(); buildUi(); renderPage();
                    }
                }));
            }
        } else if (onboardStep == 3) {
            options.addView(choiceButton("°C Celsius", !fahrenheit, new Runnable() {
                @Override public void run() { fahrenheit = false; savePrefs(); renderPage(); }
            }));
            options.addView(choiceButton("°F Fahrenheit", fahrenheit, new Runnable() {
                @Override public void run() { fahrenheit = true; savePrefs(); renderPage(); }
            }));
            options.addView(choiceButton(tr("Wind: km/h", "বাতাস: km/h"), windUnit == 0, new Runnable() {
                @Override public void run() { windUnit = 0; savePrefs(); renderPage(); }
            }));
            options.addView(choiceButton(tr("Wind: mph", "বাতাস: mph"), windUnit == 1, new Runnable() {
                @Override public void run() { windUnit = 1; savePrefs(); renderPage(); }
            }));
        } else if (onboardStep == 4) {
            Button gps = pillButton(tr("◎ Use Current Location", "◎ বর্তমান লোকেশন ব্যবহার করুন"), true);
            gps.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { useMyLocation(); onboardStep++; renderPage(); }
            });
            options.addView(gps, lpM(-1, dp(54), 8));
            options.addView(choiceButton(tr("Search for a City", "শহর খুঁজুন"), false, new Runnable() {
                @Override public void run() { finishOnboarding(PAGE_LOCATIONS); }
            }));
        } else if (onboardStep == 5) {
            options.addView(choiceButton(tr("Enable weather notifications", "আবহাওয়ার নোটিফিকেশন চালু করুন"),
                    prefs().getBoolean("notif_enabled", false), new Runnable() {
                @Override public void run() { enableNotifications(); renderPage(); }
            }));
        } else if (onboardStep == 6) {
            String[] interests = {"🌾 " + tr("Farming", "কৃষি"), "🧭 " + tr("Travel", "ভ্রমণ"),
                    "🏃 " + tr("Outdoor & Sports", "খেলাধুলা"), "📷 " + tr("Photography", "ফটোগ্রাফি")};
            for (final String interest : interests) {
                final String key = "interest_" + interest.hashCode();
                options.addView(choiceButton(interest, prefs().getBoolean(key, false), new Runnable() {
                    @Override public void run() {
                        prefs().edit().putBoolean(key, !prefs().getBoolean(key, false)).apply();
                        renderPage();
                    }
                }));
            }
        }
        col.addView(options, lp(-1, -2));

        // progress dots
        LinearLayout dots = new LinearLayout(this);
        dots.setOrientation(LinearLayout.HORIZONTAL);
        dots.setGravity(Gravity.CENTER);
        for (int i = 0; i < titles.length; i++) {
            View dot = new View(this);
            dot.setBackground(rounded(i == onboardStep ? Color.WHITE
                    : Color.argb(90, 255, 255, 255), 6));
            LinearLayout.LayoutParams dlp = lp(dp(i == onboardStep ? 22 : 8), dp(8));
            dlp.leftMargin = dp(3);
            dlp.rightMargin = dp(3);
            dots.addView(dot, dlp);
        }
        col.addView(dots, lpM(-1, -2, 30));

        boolean last = onboardStep == titles.length - 1;
        Button next = pillButton(last ? tr("Explore X-TREME FORECAST", "X-TREME FORECAST দেখুন")
                : onboardStep == 0 ? tr("Get Started", "শুরু করুন") : tr("Continue", "এগিয়ে যান"), true);
        next.setTextSize(16);
        next.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (onboardStep >= 8) finishOnboarding(PAGE_HOME);
                else { onboardStep++; renderPage(); }
            }
        });
        col.addView(next, lpM(-1, dp(56), 20));
        if (!last && onboardStep > 0) {
            Button skip = pillButton(tr("Skip", "এড়িয়ে যান"), false);
            skip.setTextColor(Color.WHITE);
            skip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { onboardStep++; renderPage(); }
            });
            col.addView(skip, lpM(-1, dp(48), 8));
        }
        pageContainer.addView(col);
    }

    private Button choiceButton(String text, boolean selected, final Runnable action) {
        Button b = pillButton((selected ? "●  " : "○  ") + text, selected);
        if (!selected) b.setTextColor(cText);
        b.setTextSize(15.5f);
        b.setGravity(Gravity.CENTER);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { action.run(); }
        });
        LinearLayout.LayoutParams blp = lpM(-1, dp(54), 8);
        b.setLayoutParams(blp);
        return b;
    }

    private void finishOnboarding(int targetPage) {
        onboarded = true;
        prefs().edit().putBoolean("onboarded", true).apply();
        goPage(targetPage);
    }

    private void enableNotifications() {
        prefs().edit().putBoolean("notif_enabled", true)
                .putBoolean("notif_severe", true)
                .putBoolean("notif_rain", true).apply();
        WeatherReceiver.createChannels(this);
        WeatherReceiver.schedule(this);
        if (android.os.Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2);
        }
    }

    // ---------- metrics strip + detail dialogs ----------

    private void addMetricsStrip(JSONObject data) throws Exception {
        JSONObject cur = data.getJSONObject("current");
        JSONObject hourly = data.getJSONObject("hourly");
        int hi = hourStartIndex(data);
        double uv = hourly.getJSONArray("uv_index").optDouble(hi, 0);
        double vis = hourly.getJSONArray("visibility").optDouble(hi, 0) / 1000.0;
        String uvLabel = uv < 3 ? tr("Low", "কম") : uv < 6 ? tr("Moderate", "মাঝারি")
                : uv < 8 ? tr("High", "বেশি") : tr("Very high", "অনেক বেশি");
        String[][] metrics = {
                {"💧", tr("Humidity", "আর্দ্রতা"), cur.optInt("relative_humidity_2m", 0) + "%",
                        tr("Relative humidity — how much moisture the air holds. Above 80% feels sticky and helps mold grow.",
                           "বাতাসে আর্দ্রতার পরিমাণ। ৮০%-এর বেশি হলে গুমোট লাগে।")},
                {"🌬", tr("Wind", "বাতাস"), windText(cur.optDouble("wind_speed_10m", 0)),
                        tr("Wind from the ", "বাতাসের দিক ") + compass(cur.optDouble("wind_direction_10m", 0))
                                + tr(", gusting to ", ", দমকা ") + windText(cur.optDouble("wind_gusts_10m", 0)) + "."},
                {"☀", tr("UV Index", "UV সূচক"), Math.round(uv) + " " + uvLabel,
                        tr("Ultraviolet radiation strength. 6+ means sun protection is recommended at midday.",
                           "সূর্যের অতিবেগুনি রশ্মির মাত্রা। ৬-এর বেশি হলে দুপুরে সুরক্ষা দরকার।")},
                {"👁", tr("Visibility", "দৃশ্যমানতা"), oneDecimal(vis) + " km",
                        tr("How far you can see clearly. Under 2 km means fog or heavy rain — drive carefully.",
                           "কত দূর পর্যন্ত পরিষ্কার দেখা যায়। ২ কিমি-এর কম হলে কুয়াশা বা ভারী বৃষ্টি।")},
        };
        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setBackground(glass());
        strip.setElevation(dp(6));
        strip.setPadding(dp(8), dp(14), dp(8), dp(14));
        for (int i = 0; i < metrics.length; i++) {
            final String[] m = metrics[i];
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.addView(tv(m[0], 22, cAccent, false));
            TextView label = tv(m[1], 12.5f, cMuted, false);
            label.setGravity(Gravity.CENTER);
            cell.addView(label, lpM(-1, -2, 4));
            TextView value = tv(m[2], 16, cText, true);
            value.setGravity(Gravity.CENTER);
            cell.addView(value, lpM(-1, -2, 2));
            cell.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle(m[0] + " " + m[1] + " — " + m[2])
                            .setMessage(m[3])
                            .setPositiveButton("OK", null)
                            .show();
                }
            });
            strip.addView(cell, new LinearLayout.LayoutParams(0, -2, 1f));
            if (i < metrics.length - 1) {
                View divider = new View(this);
                divider.setBackgroundColor(dark ? Color.argb(50, 255, 255, 255)
                        : Color.argb(50, 12, 36, 64));
                strip.addView(divider, lp(dp(1), -1));
            }
        }
        pageContainer.addView(strip, lpM(-1, -2, 14));
    }


    // ---------- Map & live radar ----------

    private String radarHost = null;
    private String radarPath = null;
    private long radarTime = 0;
    private boolean radarOn = true;
    private MapTileView mapView = null;

    private void renderMap() {
        addPageTitle(tr("Map & Radar", "ম্যাপ ও রাডার"), placeLine());
        LinearLayout card = sectionCard(pageContainer, "🛰 " + tr("LIVE PRECIPITATION RADAR", "লাইভ বৃষ্টির রাডার"));
        mapView = new MapTileView();
        card.addView(mapView, lpM(-1, dp(420), 12));
        TextView meta = tv(tr("Loading radar…", "রাডার লোড হচ্ছে…"), 12.5f, cMuted, false);
        card.addView(meta, lpM(-1, -2, 10));
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        Button zoomIn = pillButton("＋", false);
        zoomIn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { if (mapView != null) mapView.zoomBy(1); }
        });
        Button zoomOut = pillButton("－", false);
        zoomOut.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { if (mapView != null) mapView.zoomBy(-1); }
        });
        Button recenter = pillButton("◎ " + cityName, false);
        recenter.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { if (mapView != null) mapView.recenter(); }
        });
        final Button layer = pillButton(radarOn ? tr("Radar: ON", "রাডার: চালু")
                : tr("Radar: OFF", "রাডার: বন্ধ"), radarOn);
        layer.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                radarOn = !radarOn;
                renderPage();
            }
        });
        Button windy = pillButton(tr("Windy map ↗", "Windy ম্যাপ ↗"), false);
        windy.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                openUrl("https://www.windy.com/?" + lat + "," + lon + ",8");
            }
        });
        Button[] btns = {zoomIn, zoomOut, recenter, layer, windy};
        for (int i = 0; i < btns.length; i++) {
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, dp(48), i == 2 ? 1.6f : 1f);
            if (i > 0) blp.leftMargin = dp(8);
            controls.addView(btns[i], blp);
        }
        card.addView(controls, lpM(-1, -2, 12));
        card.addView(tv(tr("Drag to explore. Base map © OpenStreetMap contributors. "
                        + "Radar © RainViewer — observed precipitation, not a forecast.",
                        "টেনে ঘুরে দেখুন। বেস ম্যাপ © OpenStreetMap। রাডার © RainViewer — পর্যবেক্ষণ করা বৃষ্টি, পূর্বাভাস নয়।"),
                11.5f, cMuted, false), lpM(-1, -2, 10));
        fetchRadarMeta(meta);
    }

    private void fetchRadarMeta(final TextView meta) {
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    JSONObject d = new JSONObject(httpGet("https://api.rainviewer.com/public/weather-maps.json"));
                    radarHost = d.optString("host", "https://tilecache.rainviewer.com");
                    JSONArray past = d.getJSONObject("radar").getJSONArray("past");
                    JSONObject latest = past.getJSONObject(past.length() - 1);
                    radarPath = latest.optString("path", "");
                    radarTime = latest.optLong("time", 0);
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            String when = radarTime > 0
                                    ? new SimpleDateFormat("h:mm a", Locale.ENGLISH)
                                            .format(new Date(radarTime * 1000))
                                    : "—";
                            meta.setText(tr("Radar frame: ", "রাডার ফ্রেম: ") + when
                                    + "  •  " + placeLine());
                            if (mapView != null) mapView.invalidate();
                        }
                    });
                } catch (Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            meta.setText(tr("Radar unavailable right now — base map only.",
                                    "এখন রাডার পাওয়া যাচ্ছে না — শুধু বেস ম্যাপ।"));
                        }
                    });
                }
            }
        }).start();
    }

    private class MapTileView extends View {
        private double centerLat = lat, centerLon = lon;
        private int zoom = 7;
        private float dragX = 0, dragY = 0, lastX = 0, lastY = 0;
        private final Map<String, Bitmap> cache = new HashMap<String, Bitmap>();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint marker = new Paint(Paint.ANTI_ALIAS_FLAG);

        MapTileView() {
            super(MainActivity.this);
            marker.setColor(Color.parseColor("#FF6A16"));
            marker.setStyle(Paint.Style.FILL);
            setBackground(rounded(Color.parseColor("#BFE3F7"), 20));
        }

        void zoomBy(int delta) {
            zoom = Math.max(3, Math.min(11, zoom + delta));
            invalidate();
        }

        void recenter() {
            centerLat = lat;
            centerLon = lon;
            dragX = 0; dragY = 0;
            invalidate();
        }

        private double tileX(double lonDeg) {
            return (lonDeg + 180.0) / 360.0 * Math.pow(2, zoom);
        }

        private double tileY(double latDeg) {
            double r = Math.toRadians(latDeg);
            return (1 - Math.log(Math.tan(r) + 1 / Math.cos(r)) / Math.PI) / 2 * Math.pow(2, zoom);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                lastX = e.getX(); lastY = e.getY();
                return true;
            }
            if (e.getAction() == MotionEvent.ACTION_MOVE) {
                dragX += e.getX() - lastX;
                dragY += e.getY() - lastY;
                lastX = e.getX(); lastY = e.getY();
                invalidate();
                return true;
            }
            if (e.getAction() == MotionEvent.ACTION_UP) {
                double scale = getWidth() / 3.0 / 256.0;
                double dxTiles = dragX / 256.0 / scale;
                double dyTiles = dragY / 256.0 / scale;
                double cx = tileX(centerLon) - dxTiles;
                double cy = tileY(centerLat) - dyTiles;
                double n = Math.pow(2, zoom);
                centerLon = cx / n * 360.0 - 180.0;
                double latRad = Math.atan(Math.sinh(Math.PI * (1 - 2 * cy / n)));
                centerLat = Math.toDegrees(latRad);
                dragX = 0; dragY = 0;
                invalidate();
                return true;
            }
            return super.onTouchEvent(e);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            float tilePx = w / 3f;
            double cx = tileX(centerLon), cy = tileY(centerLat);
            int baseX = (int) Math.floor(cx), baseY = (int) Math.floor(cy);
            float offX = (float) ((cx - baseX) * tilePx);
            float offY = (float) ((cy - baseY) * tilePx);
            int maxTile = (int) Math.pow(2, zoom);
            for (int i = -1; i <= 3; i++) {
                for (int j = -1; j <= 3; j++) {
                    int tx = baseX + i, ty = baseY + j;
                    if (ty < 0 || ty >= maxTile) continue;
                    int wrappedX = ((tx % maxTile) + maxTile) % maxTile;
                    float left = w / 2 - offX + (i - 0) * tilePx - tilePx / 2 + dragX;
                    float top = h / 2 - offY + (j - 0) * tilePx - tilePx / 2 + dragY;
                    // center tile (i=0,j=0) contains center point at its offX/offY
                    left = w / 2 - offX + i * tilePx + dragX;
                    top = h / 2 - offY + j * tilePx + dragY;
                    Bitmap base = tile("https://tile.openstreetmap.org/" + zoom + "/"
                            + wrappedX + "/" + ty + ".png");
                    if (base != null) {
                        canvas.drawBitmap(base, null,
                                new android.graphics.RectF(left, top, left + tilePx, top + tilePx), paint);
                    }
                    if (radarOn && radarHost != null && radarPath != null && radarPath.length() > 0) {
                        Bitmap radar = tile(radarHost + radarPath + "/256/" + zoom + "/"
                                + wrappedX + "/" + ty + "/2/1_1.png");
                        if (radar != null) {
                            paint.setAlpha(190);
                            canvas.drawBitmap(radar, null,
                                    new android.graphics.RectF(left, top, left + tilePx, top + tilePx), paint);
                            paint.setAlpha(255);
                        }
                    }
                }
            }
            // selected place marker
            double mx = tileX(lon), my = tileY(lat);
            float px = (float) (w / 2 + (mx - cx) * tilePx + dragX);
            float py = (float) (h / 2 + (my - cy) * tilePx + dragY);
            canvas.drawCircle(px, py, dp(9), marker);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(px, py, dp(4), paint);
            paint.setColor(Color.BLACK);
        }

        private Bitmap tile(final String url) {
            Bitmap b = cache.get(url);
            if (b != null) return b;
            if (cache.containsKey(url)) return null;
            cache.put(url, null);
            new Thread(new Runnable() {
                @Override public void run() {
                    try {
                        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                        conn.setConnectTimeout(10000);
                        conn.setReadTimeout(10000);
                        conn.setRequestProperty("User-Agent", "X-TREME-FORECAST Android");
                        InputStream in = conn.getInputStream();
                        Bitmap bmp = BitmapFactory.decodeStream(in);
                        in.close();
                        conn.disconnect();
                        if (bmp != null) {
                            cache.put(url, bmp);
                            post(new Runnable() {
                                @Override public void run() { invalidate(); }
                            });
                        }
                    } catch (Exception ignored) { }
                }
            }).start();
            return null;
        }
    }

    // ---------- Alerts ----------

    private void renderAlerts() {
        addPageTitle(tr("Alerts", "সতর্কতা"), placeLine());
        if (lastData == null) { needData(); return; }
        try {
            Agg a = aggregate(lastData);
            List<String[]> advisories = new ArrayList<String[]>();
            if (a.thunder) advisories.add(new String[]{"⛈", tr("Thunderstorm risk", "বজ্রঝড়ের ঝুঁকি"),
                    tr("Thunderstorms are possible in the next 24 hours. Avoid open water, rooftops and tall trees during storms.",
                       "পরের ২৪ ঘণ্টায় বজ্রঝড় হতে পারে। ঝড়ের সময় খোলা পানি, ছাদ ও বড় গাছ এড়িয়ে চলুন।"), "Warning"});
            if (a.rainNext24 >= 30) advisories.add(new String[]{"🌧", tr("Heavy rainfall", "ভারী বৃষ্টি"),
                    tr("About ", "প্রায় ") + precipText(a.rainNext24)
                            + tr(" of rain expected in 24 hours. Watch for waterlogging in low areas.",
                                 " বৃষ্টি হতে পারে ২৪ ঘণ্টায়। নিচু এলাকায় জলাবদ্ধতার দিকে খেয়াল রাখুন।"), "Warning"});
            else if (a.rainProbMax24 >= 70) advisories.add(new String[]{"☔", tr("Rain likely", "বৃষ্টির সম্ভাবনা"),
                    tr("Rain chance up to ", "বৃষ্টির সম্ভাবনা ") + Math.round(a.rainProbMax24) + "%"
                            + tr(" today. Carry an umbrella.", " পর্যন্ত আজ। ছাতা সঙ্গে রাখুন।"), "Advisory"});
            if (a.tMax >= 37) advisories.add(new String[]{"🥵", tr("Heat alert", "তাপপ্রবাহ সতর্কতা"),
                    tr("High of ", "সর্বোচ্চ ") + temp(a.tMax)
                            + tr(" today. Hydrate often and avoid midday exertion.",
                                 " আজ। পানি পান করুন, দুপুরে পরিশ্রম এড়ান।"), "Warning"});
            if (a.tMin <= 4) advisories.add(new String[]{"🥶", tr("Cold / frost", "ঠান্ডা / তুষার"),
                    tr("Low of ", "সর্বনিম্ন ") + temp(a.tMin)
                            + tr(" tonight. Protect seedlings and keep warm.", " আজ রাতে। চারা রক্ষা করুন, গরম থাকুন।"), "Advisory"});
            if (a.gust >= 55) advisories.add(new String[]{"💨", tr("Strong wind", "প্রবল বাতাস"),
                    tr("Gusts up to ", "দমকা বাতাস ") + windText(a.gust)
                            + tr(". Secure loose items; careful on boats and motorcycles.",
                                 " পর্যন্ত। হালকা জিনিস বেঁধে রাখুন; নৌকা ও মোটরসাইকেলে সতর্ক থাকুন।"), "Advisory"});
            if (a.visKm < 2) advisories.add(new String[]{"🌫", tr("Low visibility", "কম দৃশ্যমানতা"),
                    tr("Visibility about ", "দৃশ্যমানতা প্রায় ") + oneDecimal(a.visKm)
                            + tr(" km. Drive slowly with headlights on.", " কিমি। ধীরে চালান, হেডলাইট জ্বালান।"), "Advisory"});
            if (a.uv >= 8) advisories.add(new String[]{"☀", tr("Very high UV", "অতিরিক্ত UV"),
                    tr("UV index ", "UV সূচক ") + Math.round(a.uv)
                            + tr(". Sun protection is essential at midday.", "। দুপুরে রোদ থেকে সুরক্ষা জরুরি।"), "Advisory"});
            if (a.aqi >= 151) advisories.add(new String[]{"🍃", tr("Unhealthy air", "অস্বাস্থ্যকর বাতাস"),
                    "US AQI " + a.aqi + tr(". Limit outdoor exertion; consider a mask.",
                            "। বাইরে পরিশ্রম কমান; মাস্ক পরুন।"), "Warning"});

            if (advisories.isEmpty()) {
                LinearLayout ok = sectionCard(pageContainer, "✅ " + tr("ALL CLEAR", "সব ঠিক আছে"));
                ok.addView(tv(tr("No active weather advisories for ", "কোনো সক্রিয় আবহাওয়া সতর্কতা নেই ")
                        + cityName + tr(" right now.", " এলাকায় এখন।"), 15.5f, cText, false), lpM(-1, -2, 10));
            } else {
                for (String[] adv : advisories) {
                    LinearLayout card = sectionCard(pageContainer,
                            adv[3].toUpperCase(Locale.ENGLISH) + "  •  " + tr("FORECAST ADVISORY", "পূর্বাভাস সতর্কতা"));
                    LinearLayout row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.addView(tv(adv[0], 30, cText, false));
                    LinearLayout col = new LinearLayout(this);
                    col.setOrientation(LinearLayout.VERTICAL);
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, -2, 1f);
                    clp.leftMargin = dp(12);
                    col.addView(tv(adv[1], 17, cText, true));
                    col.addView(tv(adv[2], 14, cMuted, false), lpM(-1, -2, 4));
                    row.addView(col, clp);
                    card.addView(row, lpM(-1, -2, 10));
                }
            }
            LinearLayout official = sectionCard(pageContainer, "🏛 " + tr("OFFICIAL WARNINGS", "সরকারি সতর্কবার্তা"));
            official.addView(tv(tr("Advisories above are generated from forecast data — they are not official warnings. "
                            + "For cyclones, floods and official signals in Bangladesh, always follow the "
                            + "Bangladesh Meteorological Department (BMD).",
                            "উপরের সতর্কতাগুলো পূর্বাভাস ডাটা থেকে তৈরি — এগুলো সরকারি সতর্কবার্তা নয়। "
                            + "ঘূর্ণিঝড়, বন্যা ও সরকারি সংকেতের জন্য বাংলাদেশ আবহাওয়া অধিদপ্তর (BMD) অনুসরণ করুন।"),
                    14, cMuted, false), lpM(-1, -2, 10));
            Button bmd = pillButton(tr("Open BMD website ↗", "BMD ওয়েবসাইট খুলুন ↗"), true);
            bmd.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { openUrl("https://www.bmd.gov.bd"); }
            });
            official.addView(bmd, lpM(-1, dp(50), 12));

            addNotificationSettings();
        } catch (Exception e) {
            showErrorCard();
        }
    }

    private void addNotificationSettings() {
        LinearLayout card = sectionCard(pageContainer, "🔔 " + tr("NOTIFICATIONS", "নোটিফিকেশন"));
        card.addView(notifToggle(tr("Weather notifications", "আবহাওয়ার নোটিফিকেশন"), "notif_enabled", false));
        card.addView(notifToggle(tr("Severe weather", "খারাপ আবহাওয়া"), "notif_severe", true));
        card.addView(notifToggle(tr("Rain updates", "বৃষ্টির খবর"), "notif_rain", true));
        card.addView(notifToggle(tr("Daily forecast (7 AM)", "দৈনিক পূর্বাভাস (সকাল ৭টা)"), "notif_daily", false));
        card.addView(notifToggle(tr("Air quality warnings", "বাতাসের মান সতর্কতা"), "notif_aqi", false));
        card.addView(tv(tr("Checks run about every 6 hours, battery-friendly. No promotional notifications, ever.",
                        "প্রায় প্রতি ৬ ঘণ্টায় চেক হয়, ব্যাটারি-বান্ধব। কোনো প্রচারণামূলক নোটিফিকেশন নয়।"),
                12.5f, cMuted, false), lpM(-1, -2, 12));
    }

    private Button notifToggle(final String label, final String key, boolean def) {
        final boolean on = prefs().getBoolean(key, def);
        Button b = pillButton((on ? "●  " : "○  ") + label, on);
        if (!on) b.setTextColor(cText);
        b.setGravity(Gravity.CENTER);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean now = !prefs().getBoolean(key, false);
                prefs().edit().putBoolean(key, now).apply();
                if (now) enableNotifications();
                renderPage();
            }
        });
        b.setLayoutParams(lpM(-1, dp(52), 8));
        return b;
    }

    // ---------- More menu ----------

    private void renderMore() {
        addPageTitle(tr("More", "আরও"), "X-TREME FORECAST");
        LinearLayout menu = sectionCard(pageContainer, "✦ " + tr("EXPLORE", "ঘুরে দেখুন"));
        addMenuRow(menu, "📅", tr("Forecast Center", "পূর্বাভাস কেন্দ্র"),
                tr("Hourly chart, 10-day details, sun & moon", "ঘণ্টার চার্ট, ১০ দিনের বিস্তারিত, সূর্য ও চাঁদ"), PAGE_FORECAST);
        addMenuRow(menu, "💡", tr("Insights & Smart Tips", "ইনসাইট ও স্মার্ট টিপস"),
                tr("Agriculture, health, travel and home guidance", "কৃষি, স্বাস্থ্য, ভ্রমণ ও বাসার পরামর্শ"), PAGE_INSIGHTS);
        addMenuRow(menu, "📍", tr("Locations", "জায়গাসমূহ"),
                tr("Search, saved places, recent and compare", "খুঁজুন, সেভ করা জায়গা, তুলনা"), PAGE_LOCATIONS);
        addMenuRow(menu, "🕰", tr("Weather History", "আবহাওয়ার ইতিহাস"),
                tr("Past 14 days from reanalysis data", "গত ১৪ দিনের তথ্য"), PAGE_HISTORY);
        addMenuRow(menu, "🧮", tr("Model Comparison", "মডেল তুলনা"),
                tr("ECMWF vs GFS vs ICON agreement", "ECMWF, GFS ও ICON-এর মিল"), PAGE_MODELS);
        addMenuRow(menu, "🤖", tr("Weather Intelligence Assistant", "আবহাওয়া সহকারী"),
                tr("Ask about rain, travel, clothing and more", "বৃষ্টি, ভ্রমণ, পোশাক নিয়ে জিজ্ঞেস করুন"), PAGE_ASSISTANT);
        addMenuRow(menu, "⚙", tr("Settings", "সেটিংস"),
                tr("Language, theme, units, privacy", "ভাষা, থিম, একক, গোপনীয়তা"), PAGE_SETTINGS);
        addMenuRow(menu, "ⓘ", tr("About X-TREME", "X-TREME সম্পর্কে"),
                tr("Brand, founder, website and data sources", "ব্র্যান্ড, প্রতিষ্ঠাতা, ওয়েবসাইট ও ডাটা উৎস"), PAGE_ABOUT);
    }

    private void addMenuRow(LinearLayout parent, String icon, String title, String subtitle,
                            final int target) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(rounded(cChip, 18));
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        row.addView(tv(icon, 24, cText, false));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, -2, 1f);
        clp.leftMargin = dp(14);
        col.addView(tv(title, 16.5f, cText, true));
        col.addView(tv(subtitle, 13, cMuted, false), lpM(-1, -2, 2));
        row.addView(col, clp);
        row.addView(tv("›", 26, cMuted, false));
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { goPage(target); }
        });
        parent.addView(row, lpM(-1, -2, 10));
    }

    // ---------- Locations & comparison ----------

    private void renderLocations() {
        addPageTitle(tr("Locations", "জায়গাসমূহ"), placeLine());
        addSearch();
        Button gps = pillButton(tr("◎ Use my current location", "◎ বর্তমান লোকেশন ব্যবহার করুন"), true);
        gps.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { useMyLocation(); goPage(PAGE_HOME); }
        });
        pageContainer.addView(gps, lpM(-1, dp(52), 12));

        if (!favorites.isEmpty()) {
            LinearLayout saved = sectionCard(pageContainer, "★ " + tr("SAVED PLACES", "সেভ করা জায়গা"));
            for (final String[] f : favorites) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setBackground(rounded(cChip, 16));
                row.setPadding(dp(14), dp(12), dp(14), dp(12));
                LinearLayout col = new LinearLayout(this);
                col.setOrientation(LinearLayout.VERTICAL);
                col.addView(tv(f[0], 16, cText, true));
                col.addView(tv(f[1], 12.5f, cMuted, false));
                row.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));
                Button remove = pillButton("✕", false);
                remove.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        favorites.remove(f);
                        storeFavorites();
                        renderPage();
                    }
                });
                row.addView(remove, lp(dp(48), dp(44)));
                row.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        cityName = f[0]; countryName = f[1];
                        lat = parseD(f[2], lat); lon = parseD(f[3], lon);
                        savePrefs(); loadWeather(); goPage(PAGE_HOME);
                    }
                });
                saved.addView(row, lpM(-1, -2, 8));
            }
        }

        List<String[]> recent = loadPlaces("recent");
        if (!recent.isEmpty()) {
            TextView label = tv(tr("RECENT", "সাম্প্রতিক"), 11.5f, cAccent, true);
            label.setLetterSpacing(0.18f);
            pageContainer.addView(label, lpM(-2, -2, 18));
            pageContainer.addView(chipRow(recent), lpM(-1, -2, 8));
        }
        addChips();

        LinearLayout compare = sectionCard(pageContainer, "⚖ " + tr("COMPARE PLACES", "জায়গার তুলনা"));
        final LinearLayout compareBody = new LinearLayout(this);
        compareBody.setOrientation(LinearLayout.VERTICAL);
        compare.addView(compareBody, lpM(-1, -2, 6));
        Button cmpBtn = pillButton(tr("Compare saved + quick cities", "সেভ করা ও প্রধান শহরগুলোর তুলনা"), true);
        cmpBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { fetchComparison(compareBody); }
        });
        compare.addView(cmpBtn, lpM(-1, dp(50), 12));
    }

    private void fetchComparison(final LinearLayout body) {
        body.removeAllViews();
        body.addView(tv(tr("Loading…", "লোড হচ্ছে…"), 14, cMuted, false), lpM(-1, -2, 8));
        final List<String[]> places = new ArrayList<String[]>();
        places.add(new String[]{cityName, countryName, String.valueOf(lat), String.valueOf(lon)});
        for (String[] f : favorites) if (places.size() < 5) places.add(f);
        for (String[] c : CITIES) {
            if (places.size() >= 5) break;
            boolean dup = false;
            for (String[] p : places) if (p[0].equals(c[0])) dup = true;
            if (!dup) places.add(c);
        }
        new Thread(new Runnable() {
            @Override public void run() {
                final List<String> rows = new ArrayList<String>();
                for (String[] p : places) {
                    try {
                        String url = "https://api.open-meteo.com/v1/forecast?latitude=" + p[2]
                                + "&longitude=" + p[3]
                                + "&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m,is_day"
                                + "&daily=precipitation_probability_max&timezone=auto&forecast_days=1";
                        JSONObject d = new JSONObject(httpGet(url));
                        JSONObject cur = d.getJSONObject("current");
                        int rp = d.getJSONObject("daily")
                                .getJSONArray("precipitation_probability_max").optInt(0, 0);
                        rows.add(emoji(cur.optInt("weather_code", 0), cur.optInt("is_day", 1) == 1)
                                + "  " + p[0] + " — " + temp(cur.optDouble("temperature_2m", 0))
                                + tr(" (feels ", " (অনুভূত ") + temp(cur.optDouble("apparent_temperature", 0)) + ")"
                                + "  •  💧" + cur.optInt("relative_humidity_2m", 0) + "%"
                                + "  •  🌬" + windText(cur.optDouble("wind_speed_10m", 0))
                                + "  •  ☔" + rp + "%");
                    } catch (Exception e) {
                        rows.add("⚠ " + p[0] + tr(" — unavailable", " — পাওয়া যায়নি"));
                    }
                }
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        body.removeAllViews();
                        for (String r : rows) {
                            TextView t = tv(r, 14.5f, cText, false);
                            t.setBackground(rounded(cChip, 14));
                            t.setPadding(dp(14), dp(11), dp(14), dp(11));
                            body.addView(t, lpM(-1, -2, 8));
                        }
                    }
                });
            }
        }).start();
    }


    // ---------- History ----------

    private void renderHistory() {
        addPageTitle(tr("Weather History", "আবহাওয়ার ইতিহাস"), placeLine());
        LinearLayout card = sectionCard(pageContainer, "🕰 " + tr("PAST 14 DAYS", "গত ১৪ দিন"));
        final LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.addView(tv(tr("Loading historical data…", "ঐতিহাসিক ডাটা লোড হচ্ছে…"), 14, cMuted, false),
                lpM(-1, -2, 10));
        card.addView(body);
        card.addView(tv(tr("Source: Open-Meteo archive (ERA5 reanalysis) — reconstructed past weather, "
                        + "not station observations.",
                        "উৎস: Open-Meteo আর্কাইভ (ERA5) — পুনর্গঠিত অতীত আবহাওয়া, স্টেশন পর্যবেক্ষণ নয়।"),
                11.5f, cMuted, false), lpM(-1, -2, 12));
        final double qLat = lat, qLon = lon;
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
                    long now = System.currentTimeMillis();
                    String end = fmt.format(new Date(now - 86400000L));
                    String start = fmt.format(new Date(now - 14 * 86400000L));
                    String url = "https://archive-api.open-meteo.com/v1/archive?latitude=" + qLat
                            + "&longitude=" + qLon + "&start_date=" + start + "&end_date=" + end
                            + "&daily=temperature_2m_max,temperature_2m_min,precipitation_sum,wind_speed_10m_max"
                            + "&timezone=auto";
                    final JSONObject d = new JSONObject(httpGet(url));
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            try {
                                JSONObject daily = d.getJSONObject("daily");
                                JSONArray times = daily.getJSONArray("time");
                                JSONArray max = daily.getJSONArray("temperature_2m_max");
                                JSONArray min = daily.getJSONArray("temperature_2m_min");
                                JSONArray rain = daily.getJSONArray("precipitation_sum");
                                JSONArray wind = daily.getJSONArray("wind_speed_10m_max");
                                body.removeAllViews();
                                double rainTotal = 0, maxAvg = 0;
                                SimpleDateFormat inF = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
                                SimpleDateFormat outF = new SimpleDateFormat("EEE, d MMM", Locale.ENGLISH);
                                for (int i = times.length() - 1; i >= 0; i--) {
                                    rainTotal += rain.optDouble(i, 0);
                                    maxAvg += max.optDouble(i, 0);
                                    String day;
                                    try { day = outF.format(inF.parse(times.optString(i))); }
                                    catch (Exception e) { day = times.optString(i); }
                                    LinearLayout row = new LinearLayout(MainActivity.this);
                                    row.setOrientation(LinearLayout.HORIZONTAL);
                                    row.setPadding(dp(4), dp(9), dp(4), dp(9));
                                    row.addView(tv(day, 14.5f, cText, false),
                                            new LinearLayout.LayoutParams(0, -2, 1.4f));
                                    row.addView(tv(temp(min.optDouble(i, 0)) + " – "
                                                    + temp(max.optDouble(i, 0)), 14.5f, cText, true),
                                            new LinearLayout.LayoutParams(0, -2, 1f));
                                    row.addView(tv("🌧 " + precipText(rain.optDouble(i, 0)), 13, cAccent, false),
                                            new LinearLayout.LayoutParams(0, -2, 1f));
                                    row.addView(tv("🌬 " + windText(wind.optDouble(i, 0)), 13, cMuted, false),
                                            new LinearLayout.LayoutParams(0, -2, 1f));
                                    body.addView(row);
                                }
                                if (times.length() > 0) maxAvg /= times.length();
                                TextView summary = tv(tr("14-day summary: average high ", "১৪ দিনের সারসংক্ষেপ: গড় সর্বোচ্চ ")
                                        + temp(maxAvg) + tr(", total rain ", ", মোট বৃষ্টি ")
                                        + precipText(rainTotal) + ".", 14, cMuted, false);
                                body.addView(summary, lpM(-1, -2, 12));
                            } catch (Exception e) {
                                body.removeAllViews();
                                body.addView(tv(tr("History unavailable.", "ইতিহাস পাওয়া যায়নি।"),
                                        14, cMuted, false), lpM(-1, -2, 10));
                            }
                        }
                    });
                } catch (Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            body.removeAllViews();
                            body.addView(tv(tr("History unavailable — check your internet.",
                                    "ইতিহাস পাওয়া যায়নি — ইন্টারনেট দেখুন।"), 14, cMuted, false), lpM(-1, -2, 10));
                        }
                    });
                }
            }
        }).start();
    }

    // ---------- Multi-model comparison & confidence ----------

    private void renderModels() {
        addPageTitle(tr("Model Comparison", "মডেল তুলনা"), placeLine());
        LinearLayout card = sectionCard(pageContainer, "🧮 ECMWF · GFS · ICON");
        final LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.addView(tv(tr("Comparing forecast models…", "পূর্বাভাস মডেল তুলনা হচ্ছে…"), 14, cMuted, false),
                lpM(-1, -2, 10));
        card.addView(body);
        card.addView(tv(tr("When independent national models agree, confidence is higher. "
                        + "Longer-range days are naturally more uncertain.",
                        "স্বতন্ত্র জাতীয় মডেলগুলো একমত হলে আস্থা বেশি। দূরের দিনগুলো স্বাভাবিকভাবেই অনিশ্চিত।"),
                12, cMuted, false), lpM(-1, -2, 12));
        final double qLat = lat, qLon = lon;
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    String url = "https://api.open-meteo.com/v1/forecast?latitude=" + qLat
                            + "&longitude=" + qLon
                            + "&daily=temperature_2m_max,precipitation_sum"
                            + "&models=ecmwf_ifs025,gfs_seamless,icon_seamless"
                            + "&timezone=auto&forecast_days=5";
                    final JSONObject d = new JSONObject(httpGet(url));
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            try {
                                JSONObject daily = d.getJSONObject("daily");
                                JSONArray times = daily.getJSONArray("time");
                                String[][] models = {
                                        {"ECMWF IFS (Europe)", "ecmwf_ifs025"},
                                        {"NOAA GFS (USA)", "gfs_seamless"},
                                        {"DWD ICON (Germany)", "icon_seamless"},
                                };
                                body.removeAllViews();
                                SimpleDateFormat inF = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
                                SimpleDateFormat outF = new SimpleDateFormat("EEE, d MMM", Locale.ENGLISH);
                                for (int i = 0; i < times.length(); i++) {
                                    String day;
                                    try { day = i == 0 ? tr("Today", "আজ")
                                            : outF.format(inF.parse(times.optString(i))); }
                                    catch (Exception e) { day = times.optString(i); }
                                    double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
                                    StringBuilder sb = new StringBuilder();
                                    for (String[] m : models) {
                                        JSONArray tArr = daily.optJSONArray("temperature_2m_max_" + m[1]);
                                        JSONArray rArr = daily.optJSONArray("precipitation_sum_" + m[1]);
                                        if (tArr == null || tArr.isNull(i)) continue;
                                        double t = tArr.optDouble(i, 0);
                                        lo = Math.min(lo, t);
                                        hi = Math.max(hi, t);
                                        sb.append("\n").append(m[0]).append(": ").append(temp(t))
                                                .append("  •  🌧 ").append(precipText(
                                                        rArr == null ? 0 : rArr.optDouble(i, 0)));
                                    }
                                    double spread = hi - lo;
                                    String confidence = spread <= 1.5
                                            ? tr("High agreement", "উচ্চ মিল")
                                            : spread <= 3 ? tr("Moderate agreement", "মাঝারি মিল")
                                            : tr("Models disagree — treat with caution", "মডেলগুলো ভিন্ন — সতর্ক থাকুন");
                                    TextView t = tv(day + "  •  " + confidence
                                            + " (±" + oneDecimal(spread / 2) + "°)" + sb.toString(),
                                            14, cText, false);
                                    t.setBackground(rounded(cChip, 16));
                                    t.setPadding(dp(14), dp(12), dp(14), dp(12));
                                    body.addView(t, lpM(-1, -2, 8));
                                }
                            } catch (Exception e) {
                                body.removeAllViews();
                                body.addView(tv(tr("Model data unavailable.", "মডেল ডাটা পাওয়া যায়নি।"),
                                        14, cMuted, false), lpM(-1, -2, 10));
                            }
                        }
                    });
                } catch (Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            body.removeAllViews();
                            body.addView(tv(tr("Model data unavailable — check your internet.",
                                    "মডেল ডাটা পাওয়া যায়নি — ইন্টারনেট দেখুন।"), 14, cMuted, false), lpM(-1, -2, 10));
                        }
                    });
                }
            }
        }).start();
    }

    // ---------- Weather Intelligence Assistant ----------

    private void renderAssistant() {
        addPageTitle(tr("Weather Intelligence", "আবহাওয়া সহকারী"),
                tr("Answers grounded in live forecast data for ", "লাইভ পূর্বাভাস ডাটার ভিত্তিতে উত্তর — ") + cityName);
        if (lastData == null) { needData(); return; }
        final LinearLayout answerCard = sectionCard(pageContainer, "🤖 X-TREME WEATHER INTELLIGENCE");
        final TextView answer = tv(tr("Ask me about rain, travel, clothing, farming, air quality or tomorrow's weather.",
                "বৃষ্টি, ভ্রমণ, পোশাক, কৃষি, বাতাসের মান বা আগামীকালের আবহাওয়া নিয়ে জিজ্ঞেস করুন।"),
                15, cText, false);
        answerCard.addView(answer, lpM(-1, -2, 10));

        String[] suggestions = {
                tr("Will it rain today?", "আজ কি বৃষ্টি হবে?"),
                tr("Should I carry an umbrella?", "ছাতা নেব কি?"),
                tr("Is tomorrow good for travel?", "আগামীকাল ভ্রমণের জন্য ভালো?"),
                tr("What should I wear?", "কী পোশাক পরব?"),
                tr("Farming advice today?", "আজ কৃষির পরামর্শ?"),
                tr("How is the air quality?", "বাতাসের মান কেমন?"),
                tr("Best time to go out?", "বাইরে যাওয়ার সেরা সময়?"),
                tr("Compare today and tomorrow", "আজ ও আগামীকালের তুলনা"),
        };
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setPadding(0, dp(14), 0, dp(4));
        for (final String q : suggestions) {
            Button chip = pillButton(q, false);
            chip.setTextColor(cText);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { answer.setText(assistantAnswer(q)); }
            });
            LinearLayout.LayoutParams clp = lp(-2, dp(46));
            clp.rightMargin = dp(8);
            chips.addView(chip, clp);
        }
        scroll.addView(chips);
        pageContainer.addView(scroll);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        final EditText input = new EditText(this);
        input.setHint(tr("Ask about the weather…", "আবহাওয়া নিয়ে জিজ্ঞেস করুন…"));
        input.setHintTextColor(cMuted);
        input.setTextColor(cText);
        input.setSingleLine(true);
        input.setPadding(dp(16), dp(12), dp(16), dp(12));
        input.setBackground(rounded(cChip, 18));
        row.addView(input, new LinearLayout.LayoutParams(0, dp(54), 1f));
        Button ask = pillButton(tr("Ask", "জিজ্ঞেস"), true);
        ask.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String q = input.getText().toString().trim();
                if (q.length() > 0) answer.setText(assistantAnswer(q));
            }
        });
        LinearLayout.LayoutParams alp = lp(dp(84), dp(54));
        alp.leftMargin = dp(10);
        row.addView(ask, alp);
        pageContainer.addView(row, lpM(-1, -2, 12));
        TextView note = tv(tr("Explanations are generated from Open-Meteo forecast data (updated ",
                        "ব্যাখ্যাগুলো Open-Meteo পূর্বাভাস ডাটা থেকে তৈরি (আপডেট ")
                + updatedTime() + tr("). Official warnings: follow BMD.",
                        ")। সরকারি সতর্কবার্তার জন্য BMD অনুসরণ করুন।"), 11.5f, cMuted, false);
        pageContainer.addView(note, lpM(-1, -2, 12));
    }

    private String assistantAnswer(String question) {
        try {
            Agg a = aggregate(lastData);
            JSONObject daily = lastData.getJSONObject("daily");
            String q = question.toLowerCase(Locale.ENGLISH);
            boolean bn = "bn".equals(lang);
            if (q.contains("umbrella") || q.contains("ছাতা")) {
                if (a.rainProbMax24 >= 50 || a.rainNext6 >= 1)
                    return bn ? "হ্যাঁ, ছাতা নিন। আজ বৃষ্টির সম্ভাবনা " + Math.round(a.rainProbMax24)
                            + "% পর্যন্ত, পরের ৬ ঘণ্টায় প্রায় " + precipText(a.rainNext6) + " বৃষ্টি হতে পারে।"
                            : "Yes, carry an umbrella. Rain chance reaches " + Math.round(a.rainProbMax24)
                            + "% today, with about " + precipText(a.rainNext6) + " expected in the next 6 hours.";
                return bn ? "ছাতা সম্ভবত লাগবে না। আজ বৃষ্টির সম্ভাবনা সর্বোচ্চ "
                        + Math.round(a.rainProbMax24) + "%।"
                        : "Probably not needed. Rain chance peaks at " + Math.round(a.rainProbMax24) + "% today.";
            }
            if (q.contains("rain") || q.contains("বৃষ্টি")) {
                return rainOutlookText(lastData) + (bn
                        ? " আজ মোট বৃষ্টির সম্ভাবনা সর্বোচ্চ " + Math.round(a.rainProbMax24) + "%।"
                        : " Today's rain chance peaks at " + Math.round(a.rainProbMax24) + "%.");
            }
            if (q.contains("tomorrow") && (q.contains("travel") || q.contains("ভ্রমণ"))
                    || q.contains("আগামীকাল") && q.contains("ভ্রমণ")) {
                double tMax = daily.getJSONArray("temperature_2m_max").optDouble(1, 0);
                int rp = daily.getJSONArray("precipitation_probability_max").optInt(1, 0);
                int code = daily.getJSONArray("weather_code").optInt(1, 0);
                return bn ? "আগামীকাল " + cityName + "-এ " + condition(code, true) + ", সর্বোচ্চ "
                        + temp(tMax) + ", বৃষ্টির সম্ভাবনা " + rp + "%। "
                        + (rp >= 60 ? "ভ্রমণে ছাতা ও অতিরিক্ত সময় রাখুন।" : "ভ্রমণের জন্য মোটামুটি ভালো দিন।")
                        : "Tomorrow in " + cityName + ": " + condition(code, true) + ", high "
                        + temp(tMax) + ", rain chance " + rp + "%. "
                        + (rp >= 60 ? "Pack an umbrella and allow extra travel time."
                        : "A fairly good day for travel.");
            }
            if (q.contains("compare") || q.contains("তুলনা")) {
                double todayMax = daily.getJSONArray("temperature_2m_max").optDouble(0, 0);
                double tomMax = daily.getJSONArray("temperature_2m_max").optDouble(1, 0);
                int todayRp = daily.getJSONArray("precipitation_probability_max").optInt(0, 0);
                int tomRp = daily.getJSONArray("precipitation_probability_max").optInt(1, 0);
                return bn ? "আজ সর্বোচ্চ " + temp(todayMax) + " (বৃষ্টি " + todayRp + "%), আগামীকাল সর্বোচ্চ "
                        + temp(tomMax) + " (বৃষ্টি " + tomRp + "%)।"
                        : "Today: high " + temp(todayMax) + ", rain " + todayRp
                        + "%. Tomorrow: high " + temp(tomMax) + ", rain " + tomRp + "%.";
            }
            if (q.contains("wear") || q.contains("পোশাক") || q.contains("পরব")) {
                if (a.feels >= 33) return bn ? "হালকা সুতির পোশাক পরুন — অনুভূত তাপমাত্রা " + temp(a.feels)
                        + "। পানি সঙ্গে রাখুন।" + (a.rainProbMax24 >= 50 ? " ছাতাও নিন।" : "")
                        : "Wear light cotton — it feels like " + temp(a.feels) + ". Carry water."
                        + (a.rainProbMax24 >= 50 ? " Take an umbrella too." : "");
                if (a.tNow <= 15) return bn ? "গরম পোশাক বা জ্যাকেট পরুন — এখন " + temp(a.tNow) + "।"
                        : "Wear warm layers or a jacket — it's " + temp(a.tNow) + " now.";
                return bn ? "আরামদায়ক সাধারণ পোশাকই যথেষ্ট — এখন " + temp(a.tNow)
                        + ", অনুভূত " + temp(a.feels) + "।"
                        : "Comfortable everyday clothing is fine — " + temp(a.tNow)
                        + " now, feels like " + temp(a.feels) + ".";
            }
            if (q.contains("farm") || q.contains("কৃষি") || q.contains("চাষ")) {
                StringBuilder sb = new StringBuilder();
                for (String tip : farmTips(a)) sb.append("• ").append(tip).append("\n");
                return sb.toString().trim();
            }
            if (q.contains("air") || q.contains("বাতাসের মান") || q.contains("aqi")) {
                if (a.aqi < 0) return bn ? "বাতাসের মানের ডাটা এখন পাওয়া যাচ্ছে না।"
                        : "Air-quality data is unavailable right now.";
                return "US AQI " + a.aqi + " — " + aqiLabel(a.aqi) + ". " + aqiAdvice(a.aqi);
            }
            if (q.contains("best time") || q.contains("সেরা সময়") || q.contains("go out")) {
                return bn ? "পরের কয়েক ঘণ্টায় বাইরে যাওয়ার সেরা সময় প্রায় " + a.bestHour
                        + " — তখন বৃষ্টির সম্ভাবনা ও তাপমাত্রা সবচেয়ে অনুকূল।"
                        : "The most pleasant window in the next hours is around " + a.bestHour
                        + ", balancing rain chance and temperature.";
            }
            if (q.contains("thunder") || q.contains("বজ্র") || q.contains("storm") || q.contains("ঝড়")) {
                return a.thunder
                        ? (bn ? "হ্যাঁ, পরের ২৪ ঘণ্টায় বজ্রঝড়ের ঝুঁকি আছে। ঝড়ের সময় নিরাপদ জায়গায় থাকুন।"
                              : "Yes — thunderstorm risk exists in the next 24 hours. Stay sheltered during storms.")
                        : (bn ? "পরের ২৪ ঘণ্টায় বজ্রঝড়ের পূর্বাভাস নেই।"
                              : "No thunderstorms are forecast in the next 24 hours.");
            }
            if (q.contains("uv") || q.contains("রোদ")) {
                return bn ? "এখন UV সূচক " + Math.round(a.uv) + "। "
                        + (a.uv >= 6 ? "দুপুরে রোদ থেকে সুরক্ষা নিন।" : "ঝুঁকি কম।")
                        : "UV index is " + Math.round(a.uv) + " now. "
                        + (a.uv >= 6 ? "Use sun protection at midday." : "Risk is low.");
            }
            return summaryText(lastData) + (bn
                    ? " বৃষ্টি, ভ্রমণ, পোশাক, কৃষি বা বাতাসের মান নিয়ে জিজ্ঞেস করে দেখুন।"
                    : " Try asking about rain, travel, clothing, farming or air quality.");
        } catch (Exception e) {
            return tr("I could not read the latest forecast. Please refresh and try again.",
                    "সর্বশেষ পূর্বাভাস পড়া যায়নি। রিফ্রেশ করে আবার চেষ্টা করুন।");
        }
    }

    // ---------- Settings ----------

    private void renderSettings() {
        addPageTitle(tr("Settings", "সেটিংস"), "X-TREME FORECAST");
        LinearLayout langCard = sectionCard(pageContainer, "🌐 " + tr("LANGUAGE", "ভাষা"));
        langCard.addView(choiceButton("English", "en".equals(lang), new Runnable() {
            @Override public void run() { lang = "en"; savePrefs(); buildUi(); renderPage(); }
        }));
        langCard.addView(choiceButton("বাংলা (বাংলাদেশ)", "bn".equals(lang), new Runnable() {
            @Override public void run() { lang = "bn"; savePrefs(); buildUi(); renderPage(); }
        }));
        langCard.addView(tv(tr("More languages are planned in the global localization roadmap.",
                "বিশ্বব্যাপী লোকালাইজেশন পরিকল্পনায় আরও ভাষা আসবে।"), 12, cMuted, false), lpM(-1, -2, 10));

        LinearLayout appearance = sectionCard(pageContainer, "🎨 " + tr("APPEARANCE", "থিম"));
        String[] themeNames = {tr("◐ System Default", "◐ সিস্টেম ডিফল্ট"),
                tr("☀ Light", "☀ লাইট"), tr("☾ Dark", "☾ ডার্ক")};
        for (int i = 0; i < 3; i++) {
            final int mode = i;
            appearance.addView(choiceButton(themeNames[i], themeMode == i, new Runnable() {
                @Override public void run() {
                    themeMode = mode;
                    prefs().edit().putInt("themeMode", themeMode).apply();
                    applyPalette(); buildUi(); renderPage();
                }
            }));
        }

        LinearLayout units = sectionCard(pageContainer, "📏 " + tr("UNITS", "একক"));
        units.addView(choiceButton("°C Celsius", !fahrenheit, new Runnable() {
            @Override public void run() { fahrenheit = false; savePrefs(); renderPage(); }
        }));
        units.addView(choiceButton("°F Fahrenheit", fahrenheit, new Runnable() {
            @Override public void run() { fahrenheit = true; savePrefs(); renderPage(); }
        }));
        String[] windNames = {"km/h", "mph", "m/s"};
        for (int i = 0; i < 3; i++) {
            final int unit = i;
            units.addView(choiceButton(tr("Wind: ", "বাতাস: ") + windNames[i], windUnit == i, new Runnable() {
                @Override public void run() { windUnit = unit; mph = unit == 1; savePrefs(); renderPage(); }
            }));
        }
        units.addView(choiceButton(tr("Rainfall: mm", "বৃষ্টি: mm"), !rainInches, new Runnable() {
            @Override public void run() { rainInches = false; savePrefs(); renderPage(); }
        }));
        units.addView(choiceButton(tr("Rainfall: inches", "বৃষ্টি: ইঞ্চি"), rainInches, new Runnable() {
            @Override public void run() { rainInches = true; savePrefs(); renderPage(); }
        }));
        units.addView(choiceButton(tr("Pressure: hPa", "চাপ: hPa"), !pressureInHg, new Runnable() {
            @Override public void run() { pressureInHg = false; savePrefs(); renderPage(); }
        }));
        units.addView(choiceButton(tr("Pressure: inHg", "চাপ: inHg"), pressureInHg, new Runnable() {
            @Override public void run() { pressureInHg = true; savePrefs(); renderPage(); }
        }));
        units.addView(choiceButton(tr("Clock: 12-hour", "ঘড়ি: ১২ ঘণ্টা"), !clock24, new Runnable() {
            @Override public void run() { clock24 = false; savePrefs(); renderPage(); }
        }));
        units.addView(choiceButton(tr("Clock: 24-hour", "ঘড়ি: ২৪ ঘণ্টা"), clock24, new Runnable() {
            @Override public void run() { clock24 = true; savePrefs(); renderPage(); }
        }));

        addNotificationSettings();

        LinearLayout privacy = sectionCard(pageContainer, "🔒 " + tr("PRIVACY & PERMISSIONS", "গোপনীয়তা ও অনুমতি"));
        boolean locGranted = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean notifGranted = android.os.Build.VERSION.SDK_INT < 33
                || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
        privacy.addView(tv(tr("Location permission: ", "লোকেশন অনুমতি: ")
                + (locGranted ? tr("Granted (foreground only)", "দেওয়া আছে (শুধু ব্যবহারের সময়)")
                : tr("Not granted — manual search still works", "দেওয়া নেই — নিজে খোঁজা যাবে")),
                14, cText, false), lpM(-1, -2, 10));
        privacy.addView(tv(tr("Notification permission: ", "নোটিফিকেশন অনুমতি: ")
                + (notifGranted ? tr("Granted", "দেওয়া আছে") : tr("Not granted", "দেওয়া নেই")),
                14, cText, false), lpM(-1, -2, 6));
        privacy.addView(tv(tr("No account, no ads, no tracking. Saved places, settings and cached "
                        + "weather stay only on this phone.",
                        "কোনো অ্যাকাউন্ট নেই, বিজ্ঞাপন নেই, ট্র্যাকিং নেই। সেভ করা জায়গা, সেটিংস ও ক্যাশ করা আবহাওয়া এই ফোনেই থাকে।"),
                13.5f, cMuted, false), lpM(-1, -2, 8));
        Button appSettings = pillButton(tr("Open Android app settings", "অ্যান্ড্রয়েড অ্যাপ সেটিংস খুলুন"), false);
        appSettings.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                } catch (Exception ignored) { }
            }
        });
        privacy.addView(appSettings, lpM(-1, dp(50), 12));
        Button clear = pillButton(tr("Delete my saved data", "আমার সেভ করা ডাটা মুছুন"), false);
        clear.setTextColor(Color.parseColor("#E5484D"));
        clear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle(tr("Delete saved data?", "সেভ করা ডাটা মুছবেন?"))
                        .setMessage(tr("Saved places, recent locations, settings and cached weather will be removed from this phone.",
                                "সেভ করা জায়গা, সাম্প্রতিক জায়গা, সেটিংস ও ক্যাশ করা আবহাওয়া এই ফোন থেকে মুছে যাবে।"))
                        .setPositiveButton(tr("Delete", "মুছুন"), new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(android.content.DialogInterface d, int w) {
                                prefs().edit().clear().apply();
                                favorites.clear();
                                onboarded = false;
                                onboardStep = 0;
                                applyPalette();
                                buildUi();
                                renderPage();
                            }
                        })
                        .setNegativeButton(tr("Cancel", "বাতিল"), null)
                        .show();
            }
        });
        privacy.addView(clear, lpM(-1, dp(50), 10));
    }

}

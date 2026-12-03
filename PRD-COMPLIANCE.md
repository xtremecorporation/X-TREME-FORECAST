# X-TREME FORECAST — PRD Compliance Status (v3.0, 2026-12-03)

Source documents (supplied by Rayhan):
- `PRD-1-master.md` — Master PRD (Parts 1–25)
- `PRD-2-admin-localization-native.md` — Admin portal, localization, onboarding, native Android (Parts 26–33)
- `PRD-3-ui-design-system.md` — UI/UX design system (Parts 34–60)
- `UI-REFERENCE.png` — Home screen visual reference

## Implemented in the Android app (v3.0)
- Native Android app (genuine native UI, no WebView wrapper), fox logo identity,
  splash screen, app icon, About branding.
- UI-reference Home: sky-reactive background, brand + location pill + alert bell,
  huge temperature, condition, feels-like/H/L, 4-metric glass strip
  (humidity/wind/UV/visibility, tap for explanation), alert card, hourly
  forecast, 10-day preview.
- Floating glass bottom navigation: Home · Map · GPS (center) · Alerts · More.
- Forecast Center: hourly chart + cells, 10-day expandable details with
  temperature range bars, sun & moon (sunrise/sunset/daylight/sunshine/phase).
- Rain intelligence: next-2-hours outlook in 15-minute steps with bars,
  start-time estimate, probability (never fabricated minute data).
- Live radar map: OpenStreetMap base tiles + RainViewer observed radar overlay,
  drag to explore, zoom, recenter, layer toggle, frame timestamp, attribution.
  Windy external map link for wind layers.
- Alerts center: forecast-based advisories with severity labels, clearly marked
  as NOT official warnings; BMD official source link (Bangladesh priority).
- Notifications: channels (severe/rain/daily/AQI), runtime permission,
  category toggles, ~6-hour background checks + 7 AM daily, deduplication,
  boot rescheduling. No promotional notifications.
- Air quality: US AQI gauge + scale, PM2.5/PM10/O₃/NO₂/SO₂/CO, health guidance.
- Insights: daily scores + agriculture/health/outdoor/home smart tips.
- Locations: worldwide autocomplete search, GPS + reverse geocode, saved
  places, recent places, quick cities, 5-place comparison.
- History: past 14 days (ERA5 reanalysis, labelled as such) + summary.
- Model comparison: ECMWF IFS vs NOAA GFS vs DWD ICON with agreement-based
  confidence labels (no invented percentages).
- Weather Intelligence Assistant: suggested + free-text questions answered
  from live structured forecast data with timestamps; no invented warnings.
- Onboarding (9 steps): welcome, language, theme, units, location,
  notifications, interests, privacy, ready — skippable, permissions explained
  before requesting, persisted.
- Localization: English + বাংলা (UI, conditions, tips, assistant, Bangla
  numerals for hero temperature). Architecture ready for more locales.
- Settings: language, theme (light/dark/system), units (°C/°F, km/h/mph/m/s,
  mm/inches, hPa/inHg, 12/24h), notifications, privacy & permissions status,
  open Android app settings, delete-my-data.
- Home-screen widget (place, temperature, condition, H/L, updated time).
- Offline cache with visible stale-data banner; error/retry states.
- Data: Open-Meteo best-match national models (ICON/GFS/ECMWF/UKMO/JMA…)
  + CAMS air quality + RainViewer radar + OSM tiles. No API keys, no account,
  no ads, no tracking. No fabricated data anywhere.

## Partially implemented / honest limitations
- Language coverage: EN + BN complete for core UI; global language list and
  RTL layouts are roadmap (architecture supports adding locales).
- Map layers: radar + base map in-app; wind/temperature/cloud layers via
  Windy link (licensed in-app layers need a tile provider plan).
- Satellite imagery: not in-app yet (RainViewer satellite feed was empty;
  will add when a reliable free source is confirmed).
- Official alert ingestion (BMD/cyclone signals): linked, not ingested —
  needs an official feed/API agreement; never fabricated.
- Pollen/dust: provider coverage limited; not shown rather than faked.
- Tablet/foldable adaptive layouts: single-column responsive for now.

## Not yet built (separate phases, by design)
These require server infrastructure, accounts and business decisions —
they are NOT faked inside the app:
- Separate Admin Web Portal + Laravel backend API + Supabase PostgreSQL
  (PRD Parts 18, 26, 30) — needs hosting + domain decisions (zero-cost
  options to evaluate with Rayhan).
- User accounts, cloud sync of saved locations, premium subscriptions/billing.
- Push notification server (FCM) — current notifications are on-device checks.
- Kotlin + Jetpack Compose rewrite (PRD Part 29/57): current app is genuine
  native Android in Java with the same UX; a Compose migration is a future
  engineering phase, not a user-visible feature.
- Play Store release: needs release keystore + developer account.

## Roadmap order (per PRD Part 24)
1. ✅ Product foundation + core weather (v1–v2)
2. ✅ Maps & GPS, intelligence, alerts, AQI, assistant, history, models,
   onboarding, localization EN/BN, notifications, widget (v3)
3. Next: backend + separate admin portal, accounts/sync, FCM push,
   more languages, satellite, Play Store release build.

# X-TREME FORECAST

Native Android weather app by X-TREME CORPORATION (Founder: Abu Rayhan).
Package: `com.xtreme.forecast` · Version 3.0 · Min Android 8.0 (API 26)
Website: https://xtcorp.pro.bd

## Design
Apple-inspired glossy glass / icy UI with Light, Dark and Auto themes.
App icon: glossy fox logo supplied by Rayhan (processed into adaptive +
legacy launcher icons and in-app logo).

## Features (v3.0 — PRD build)
- UI-reference Home: sky-reactive background, location pill, alert bell,
  huge temperature, 4-metric glass strip, alert card, hourly + 10-day preview
- Floating glass bottom navigation: Home · Map · GPS · Alerts · More
- Live radar map (OpenStreetMap + RainViewer observed radar)
- Alerts center + notification channels/categories/background checks
- 9-step onboarding (language/theme/units/location/notifications/interests/privacy)
- English + বাংলা localization
- Locations: autocomplete, saved, recent, 5-place comparison
- Weather history (14 days), ECMWF/GFS/ICON model comparison
- Weather Intelligence Assistant (data-grounded Q&A)
- Home-screen widget
- Live current weather + plain-language summary + severe-weather alert banner
- Rain outlook for the next 2 hours in 15-minute steps (with bar chart)
- Hourly forecast with temperature curve chart
- 10-day forecast, temperature range bars, tap a day for full details
- Details grid: humidity, dew point, wind + gusts, pressure, cloud cover,
  visibility, UV, precipitation, rain chance, sunrise/sunset
- Air quality: US AQI with scale bar, PM2.5, PM10, O₃, NO₂, SO₂, CO
- Insights: daily scores (outdoor, field work, air, travel) and smart tips
  for agriculture, health & comfort, outdoor & travel, home & energy
- Worldwide city search with live autocomplete suggestions
- Saved places (★), quick BD city chips, GPS location
- Sun & moon: sunrise/sunset, daylight, sunshine, moon phase
- Live radar map link (Windy) for the selected place
- About page: brand story, founder, website button, data sources, privacy
- Settings: theme (auto/light/dark), °C/°F, km/h/mph
- Offline cache: last weather stays visible without internet
- No account, no ads, no tracking

## Data sources
Open-Meteo best-match blend of national weather service models
(DWD ICON, NOAA GFS, ECMWF IFS, UK Met Office, JMA, Météo-France...)
plus Copernicus CAMS air quality. Free, no API key — built to last.

## Build
Pure Java (no AndroidX), JDK 17 + Android SDK 34 build-tools:
`./build.sh` → `X-TREME-FORECAST.apk`
Signed with the project keystore (`xtreme-debug.keystore`);
use a release keystore before Play Store publishing.
Toolchain lives in `~/workspace/tools/` (jdk17 + android-sdk).

See `PRD-COMPLIANCE.md` for the full PRD status matrix and roadmap.

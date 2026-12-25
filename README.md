# X-TREME FORECAST

**Stay Ahead. Be Prepared.**

A free, open-source native Android weather intelligence app by
[X-TREME CORPORATION](https://xtcorp.pro.bd) (Founder: Abu Rayhan).

![Version](https://img.shields.io/badge/version-3.1-blue)
![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-green)
![License](https://img.shields.io/badge/license-PolyForm%20Noncommercial-lightgrey)
![Language](https://img.shields.io/badge/language-English%20%2B%20%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE-orange)

- **Package:** `com.xtreme.forecast`
- **Version:** 3.1 (versionCode 4)
- **Minimum Android:** 8.0 (API 26)
- **APK size:** ~906 KB
- **Website:** https://xtcorp.pro.bd/products/x-treme-forecast

## Free Android weather app for Bangladesh — X-TREME FORECAST

Looking for a **free weather app for Android** made for **Bangladesh weather** — আবহাওয়া, বৃষ্টির রাডার আর সতর্কতা বাংলায়? **X-TREME FORECAST** is a free, open-source Android weather app by X-TREME CORPORATION with a live rain radar map, severe-weather alerts, air quality (AQI), ECMWF/GFS/ICON model comparison and smart agriculture tips, fully in **English and Bangla (বাংলা)**. No account, no ads, no tracking.

- **Product page (features and download):** https://xtcorp.pro.bd/products/x-treme-forecast
- **Project breakdown (why we built it, what it does, current status):** https://xtcorp.pro.bd/projects/x-treme-forecast

### More from X-TREME CORPORATION

- **[X-TREME PLAY'S](https://xtcorp.pro.bd/products/x-treme-plays)** — free Windows media player and music companion with a soundboard, offline downloads and Discord audio sharing.
- **[X-TREME FORECAST](https://xtcorp.pro.bd/products/x-treme-forecast)** — free Android weather app for Bangladesh with live rain radar, alerts and air quality, in English and Bangla.
- **[X-TREME TURBO MANAGER](https://xtcorp.pro.bd/products/x-treme-turbo-manager)** — free Windows download manager with segmented, resumable downloads, queues and a scheduler.
- **[Neko](https://xtcorp.pro.bd/products/neko)** — free Discord AI agent bot: connect ChatGPT, Claude or Gemini with your own API key and let your AI build and manage your Discord server.
- **[X-TREME RUN'S](https://xtcorp.pro.bd/products/x-treme-run-s)** — free link shortener with QR codes and click tracking at [xtr.asf.run](https://xtr.asf.run), plus 56 free online tools.

Made with ❤️ in Bangladesh by [X-TREME CORPORATION](https://xtcorp.pro.bd).

---

## Download & install

1. Go to [Releases](https://github.com/xtremecorporation/X-TREME-FORECAST/releases)
   and download `X-TREME-FORECAST.apk` from the latest release.
2. Open the APK on your Android phone (Android 8.0 or above) and tap **Install**.
   Android may ask you to allow installs from your browser/file manager once.
3. Future updates: the app checks GitHub Releases automatically and offers
   the new version inside the app (About → *Check for updates*).

## Features

- **Live weather** — sky-reactive glass UI, current conditions with a
  plain-language summary, hourly forecast and 10-day outlook
- **Live rain radar map** — OpenStreetMap tiles + RainViewer observed radar,
  drag/zoom/recenter, layer toggle and frame timestamp
- **Alerts center** — severe-weather advisories (clearly labelled
  non-official, with a link to the Bangladesh Meteorological Department)
  plus notification channels for severe weather, rain, daily forecast and AQI
- **Air quality** — US AQI with scale bar, PM2.5, PM10, O₃, NO₂, SO₂, CO (CAMS)
- **Model comparison** — ECMWF / GFS / ICON side by side with an
  agreement-based confidence indicator
- **Smart tips** — agriculture, health & comfort, outdoor & travel,
  home & energy guidance from the live data
- **Locations** — worldwide autocomplete search, saved places, recents,
  GPS, and 5-place comparison
- **History** — last 14 days of observed weather (ERA5 reanalysis)
- **Details** — humidity, dew point, wind + gusts, pressure, cloud cover,
  visibility, UV, precipitation, rain chance, sunrise/sunset, moon phase
- **English + বাংলা** — full localization, switchable in Settings
- **Home-screen widget**, offline cache of the last forecast
- **In-app update checker** via GitHub Releases
- **No account, no ads, no tracking**

## Data sources

- [Open-Meteo](https://open-meteo.com) — best-match blend of national
  weather service models (DWD ICON, NOAA GFS, ECMWF IFS, UK Met Office,
  JMA, Météo-France), geocoding and ERA5 archive. Free, no API key.
- [Copernicus CAMS](https://atmosphere.copernicus.eu) — air quality.
- [RainViewer](https://www.rainviewer.com) — observed rain radar.
- [OpenStreetMap](https://www.openstreetmap.org) — map tiles.

Weather data is provided for general information; always follow official
warnings from your national meteorological service for safety decisions.

## Privacy

No account, no ads, no analytics, no tracking. Your saved places and
settings stay on your device. Location is used only to show weather for
where you are, and only with your permission. You can delete all app
data anytime from Settings.

## Build from source

Pure Java (no AndroidX, no Gradle). Requires JDK 17 and Android SDK 34
build-tools:

```bash
./build.sh   # produces X-TREME-FORECAST.apk
```

`build.sh` restores the PNG icon/logo assets from their `.png.b64`
companions, compiles resources with `aapt2`, Java with `javac`, dexes
with `d8`, then aligns and signs the APK. Signing uses a project
keystore you provide (`xtreme-debug.keystore` is not in this repo —
generate your own with `keytool`); use a proper release keystore before
any store publishing.

See `PRD-COMPLIANCE.md` for the full feature/PRD status matrix and
roadmap, and `docs/` for the product requirement documents.

## Contributing

Issues and pull requests are welcome. Please keep changes focused,
test on a real device when possible, and keep both English and বাংলা
strings in sync for any user-facing text.

## License

PolyForm Noncommercial License 1.0.0 — see [LICENSE](LICENSE). Personal and other noncommercial use is permitted; commercial use requires written permission from X-TREME CORPORATION. The license covers the source code only:
the **X-TREME** name and the fox logo are brand assets of
X-TREME CORPORATION and are not licensed for reuse in other products.

---

© X-TREME CORPORATION · Founder: Abu Rayhan · https://xtcorp.pro.bd

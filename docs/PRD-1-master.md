# X-TREME FORECAST
## MASTER PRODUCT REQUIREMENTS DOCUMENT (PRD) + MASTER AI DEVELOPMENT PROMPT

**Product:** X-TREME FORECAST  
**Brand:** X-TREME CORPORATION  
**Product Category:** Advanced Weather Intelligence Platform  
**Product Vision:** A premium, intelligent, hyperlocal, real-time weather platform.  
**Design Philosophy:** Apple-inspired, premium, minimal, futuristic, fluid and highly functional.  
**Primary Experience:** Mobile-first, responsive, cross-platform.  
**Initial Priority Market:** Bangladesh, followed by worldwide coverage.  
**Product Positioning:** Premium weather intelligence, not just a weather forecast application.

---

# PART 1 — PRODUCT VISION

## 1.1 Mission

Build X-TREME FORECAST into a world-class weather intelligence platform that combines beautiful user experience, accurate weather information, hyperlocal GPS capabilities, interactive weather maps, intelligent alerts, environmental monitoring, historical analytics and AI-powered weather assistance.

The application should combine the strongest product ideas found in leading weather applications while establishing its own distinctive identity.

The experience must feel like a combination of:

- Apple Weather's visual quality and simplicity.
- AccuWeather's precipitation timing and RealFeel-style metrics.
- Windy's advanced weather maps and forecast model comparison.
- The Weather Channel's severe weather alerts.
- Weather Underground's hyperlocal observation concept.
- CARROT Weather's personalization.
- MyRadar's animated radar experience.
- Ventusky's visual atmospheric visualization.
- WeatherBug's environmental intelligence.
- meteoblue's multimodel forecast analysis.

Do not copy any competitor's branding, proprietary UI, assets or code. Create an original product inspired by their successful product principles.

## 1.2 Core Principles

1. Data accuracy and transparency.
2. Beautiful but functional UI.
3. Fast loading and smooth interactions.
4. Hyperlocal location intelligence.
5. Reliable safety alerts.
6. Privacy-first location management.
7. Global scalability.
8. Accessible design.
9. Clear separation between observed data, forecast data and AI-generated explanations.
10. No fabricated weather information or fake live data.

---

# PART 2 — PRODUCT ARCHITECTURE

Build the platform around these primary modules:

1. Weather Dashboard
2. Detailed Forecast
3. Interactive Weather Maps
4. Live Radar
5. Satellite Intelligence
6. GPS & Location Intelligence
7. Air Quality
8. Severe Weather Alerts
9. Weather Intelligence Assistant
10. Historical Weather
11. Weather Comparison
12. Outdoor Activity Intelligence
13. Weather Notifications
14. Personalization
15. Widgets
16. User Account
17. Premium Subscription
18. Admin Dashboard

Every module must be connected to a consistent weather-data architecture.

---

# PART 3 — UI/UX DESIGN SYSTEM

## 3.1 Brand Identity

Product name: X-TREME FORECAST.

Use the supplied official X-TREME fox emblem as the primary brand symbol.

Do not redesign, distort, replace or unnecessarily modify the original fox identity.

The logo must be integrated into:
- App splash screen.
- Loading animations.
- App icon.
- Navigation branding.
- About page.
- Notification identity.
- Empty states.

## 3.2 Visual Direction

Create a sophisticated Apple-inspired interface.

Design language:
- Premium Liquid Glass-inspired surfaces.
- Frosted glass panels.
- Soft translucent cards.
- Layered atmospheric backgrounds.
- Subtle reflections.
- Beautiful gradients.
- Smooth transitions.
- Refined shadows.
- Rounded corners.
- Excellent typography.
- Spacious composition.

The UI must look professional, not like a generic dashboard template.

## 3.3 Color System

Primary colors:
- Sky Blue: #49A9F5
- Ocean Blue: #1267C5
- Deep Navy: #071C3D
- Ice White: #F7FBFF
- Fox Orange: #FF6A16
- Warm Amber: #FFB62E

Dark theme:
- Background: #07111F
- Surface: #101F32
- Elevated Surface: #172B42
- Primary Text: #F5F8FF
- Secondary Text: #A7B9CC

Use weather-reactive accent colors carefully:
- Clear: warm amber.
- Cloudy: cool blue-gray.
- Rain: blue and cyan.
- Thunderstorm: deep indigo with controlled electric accents.
- Snow: icy white and pale blue.
- Extreme conditions: controlled red warning colors.

Never sacrifice readability for visual effects.

## 3.4 Typography

Use SF Pro-inspired typography.

Recommended:
- Inter or another modern, highly readable font.
- Large temperature numerals.
- Clear information hierarchy.
- Tabular numerals for measurements.
- Consistent iconography.

## 3.5 Animation

Implement subtle, performant animations:

- Animated weather backgrounds.
- Moving clouds.
- Rain particles.
- Snow particles.
- Lightning flashes.
- Sun glow.
- Radar sweep.
- Smooth card transitions.
- Animated temperature changes.
- Bottom navigation transitions.
- Skeleton loading.

Respect reduced-motion preferences.

Animations must never block interaction or significantly affect battery usage.

## 3.6 Responsive Design

Support:
- Mobile phones.
- Tablets.
- Desktop browsers.
- Large screens.
- Portrait and landscape orientations.

Create adaptive layouts rather than simply stretching mobile screens.

---

# PART 4 — INFORMATION ARCHITECTURE

## Main Navigation

Use a premium floating bottom navigation on mobile.

Recommended primary destinations:

1. Home
2. Radar
3. Map
4. Alerts
5. More

The More section contains:
- Air Quality.
- Forecast.
- Locations.
- History.
- Activities.
- AI Assistant.
- Settings.
- Account.

On desktop, use a refined sidebar or adaptive navigation rail.

Maintain consistent navigation and location context throughout the application.

---

# PART 5 — HOME WEATHER DASHBOARD

This is the most important screen.

Create an extremely polished, information-rich but visually clean dashboard.

## 5.1 Header

Display:
- X-TREME FORECAST brand identity.
- Current location.
- Location search.
- GPS location button.
- Notification bell.
- Profile or settings shortcut.

Location must be selectable.

Example:

Dhaka, Bangladesh  
Current location • Updated 2 minutes ago

Display the actual update timestamp from the data source, not a fabricated value.

## 5.2 Hero Weather Card

Display:
- Current temperature.
- Weather condition.
- Weather animation.
- Feels-like temperature.
- High and low temperature.
- Current observation time.
- Weather description.

Example layout:

32°C  
Partly Cloudy

Feels like 35°C

H: 34° | L: 26°

Create a visually dominant temperature section with beautiful atmospheric backgrounds.

## 5.3 Essential Weather Metrics

Create individual interactive cards for:

- Feels Like.
- Humidity.
- Wind Speed.
- Wind Direction.
- Wind Gust.
- UV Index.
- Visibility.
- Atmospheric Pressure.
- Dew Point.
- Cloud Coverage.
- Precipitation.
- Sunrise.
- Sunset.

Each card should open a detailed explanation.

## 5.4 Rain Intelligence

Create a dedicated rain forecast card.

Display:
- Probability of precipitation.
- Expected rainfall.
- Rain intensity.
- Estimated start time.
- Estimated end time.
- Rain duration.
- Precipitation timeline.

Where supported, show 1-minute or 15-minute precipitation forecasts.

If unavailable, clearly label the hourly forecast.

Never invent MinuteCast data.

## 5.5 Hourly Forecast

Create a horizontal scrolling hourly forecast.

Show:
- Time.
- Temperature.
- Weather icon.
- Rain probability.
- Wind speed.
- Precipitation amount.

Allow users to open a detailed hourly chart.

## 5.6 Daily Forecast

Display a 10-day forecast where data is available.

Each row:
- Day and date.
- Weather condition.
- Weather icon.
- Maximum temperature.
- Minimum temperature.
- Rain probability.
- Precipitation amount.

Expandable daily detail.

## 5.7 Weather Insights

Create smart insight cards:

- Rain expected soon.
- Temperature rising.
- Strong wind expected.
- High UV exposure.
- Poor air quality.
- Fog or low visibility.
- Potential thunderstorm.
- Best time for outdoor activities.

Only generate insights when supported by actual weather data and meaningful thresholds.

## 5.8 Daily Weather Summary

Generate a short natural-language summary.

Example:

"Expect a warm afternoon with partly cloudy skies. There is a chance of evening rain. Consider carrying an umbrella if you are travelling later."

The summary must be grounded in retrieved forecast information.

---

# PART 6 — GPS & LOCATION INTELLIGENCE

This is a core product feature.

## 6.1 GPS Detection

Implement browser or native device geolocation.

Features:
- Detect current location.
- Request permission only when needed.
- Show current GPS accuracy.
- Reverse geocode coordinates.
- Identify city, district, region and country.
- Automatically retrieve weather for coordinates.
- Allow manual location selection.
- Allow users to disable location access.

Never request background location unless a clearly explained feature requires it and the platform supports it.

## 6.2 Location Modes

Support:

1. Current GPS Location.
2. Manually Selected Location.
3. Saved Locations.
4. Recent Locations.
5. Nearby Places.

## 6.3 Saved Locations

Users can:
- Add unlimited locations subject to plan limits.
- Rename locations.
- Reorder locations.
- Remove locations.
- Set a default location.
- Compare weather between cities.

Example:
- Home.
- Work.
- Dhaka.
- Barisal.
- Chattogram.

## 6.4 Location Search

Implement:
- City search.
- District search.
- Country search.
- Area search where provider coverage permits.
- Autocomplete.
- Recent search suggestions.
- Map-based location selection.

## 6.5 Nearby Weather

Provide a nearby weather discovery feature.

Where data availability supports it, show:
- Nearby weather conditions.
- Nearby rain cells.
- Temperature variations.
- Wind conditions.
- Nearby weather stations.

Do not imply that a forecast grid represents a physical observation station.

## 6.6 Privacy

- Explain why GPS permission is requested.
- Provide a manual alternative.
- Do not expose precise coordinates publicly.
- Never store location history without an explicit product reason and appropriate consent.
- Provide location-data deletion controls.

---

# PART 7 — ADVANCED INTERACTIVE WEATHER MAP

The map must be one of the flagship features.

Build a full-screen, smooth, interactive map.

Use MapLibre GL JS or another appropriately licensed mapping solution.

## 7.1 Map Controls

Include:
- Zoom in/out.
- Compass.
- Current location.
- Fullscreen.
- Layer selector.
- Search.
- Time playback.
- Legend.
- Map style selector.

## 7.2 Base Map Styles

Provide:
- Standard.
- Satellite.
- Dark.
- Terrain.
- Minimal.

## 7.3 Weather Layers

Implement individual selectable layers:

1. Precipitation.
2. Rain Intensity.
3. Cloud Coverage.
4. Temperature.
5. Wind Speed.
6. Wind Direction.
7. Wind Gust.
8. Atmospheric Pressure.
9. Humidity.
10. Snowfall.
11. Visibility.
12. UV Index, where spatial data exists.
13. Air Quality, where spatial data exists.
14. Lightning, when a licensed data source exists.
15. Sea and marine conditions, where supported.

Each layer needs:
- Clear color legend.
- Units.
- Data timestamp.
- Source attribution.
- Loading state.
- Unavailable state.

## 7.4 Map Time Controls

Build a professional time slider.

Allow:
- Previous time.
- Play.
- Pause.
- Next time.
- Playback speed.
- Current time.
- Historical timeline.
- Forecast timeline.

Only show timeline periods actually provided by the selected data provider.

## 7.5 Map Interactions

Users should be able to:
- Tap any map location.
- Inspect coordinates.
- View local weather.
- View hourly forecast.
- View nearby alerts.
- Save a location.
- Navigate to detailed weather.

Use smoothly animated transitions.

## 7.6 Radar

Create a dedicated radar module.

Capabilities:
- Animated precipitation radar.
- Rain movement visualization.
- Rain intensity.
- Storm cell visualization where supported.
- Radar timestamps.
- Radar history.
- Short-range radar forecast where licensed and available.

Never create fake radar animations from static forecast values.

## 7.7 Satellite

Create satellite visualization:
- Visible imagery.
- Infrared imagery where supported.
- Cloud movement.
- Cyclone-related imagery where available.
- Satellite timestamps.

Display clear source and coverage information.

---

# PART 8 — ADVANCED WEATHER FORECASTING

## 8.1 Current Weather

Collect:
- Temperature.
- Apparent temperature.
- Relative humidity.
- Dew point.
- Wind speed.
- Wind direction.
- Wind gust.
- Pressure.
- Cloud coverage.
- Visibility.
- Precipitation.
- Weather condition.

## 8.2 Hourly Forecast

Support the provider's available hourly forecast horizon.

Display charts for:
- Temperature.
- Apparent temperature.
- Rain probability.
- Precipitation.
- Wind.
- Humidity.
- UV.
- Cloud coverage.

## 8.3 Long-Range Forecast

Support 7–16 days where provider data allows.

Show:
- Temperature range.
- Rain probability.
- Rainfall estimate.
- Wind.
- Weather condition.
- Forecast uncertainty.

Do not imply long-range predictions have the same confidence as near-term forecasts.

## 8.4 Forecast Confidence

Introduce a transparent Weather Confidence indicator.

Use:
- Forecast provider/model information.
- Model agreement.
- Forecast lead time.
- Available ensemble information.
- Data freshness.

Clearly distinguish a calculated confidence estimate from an official meteorological probability.

Never invent a percentage.

## 8.5 Multi-Model Forecast Comparison

Allow advanced users to compare available models.

Possible models include:
- ECMWF.
- GFS.
- ICON.
- Other regional models when available.

Display:
- Model name.
- Model update time.
- Temperature comparison.
- Rainfall comparison.
- Wind comparison.
- Differences between predictions.

Only show models actually available for the selected region.

---

# PART 9 — AIR QUALITY & ENVIRONMENT

Create a dedicated Air Quality dashboard.

Display:
- AQI.
- PM2.5.
- PM10.
- NO2.
- SO2.
- O3.
- CO.
- UV Index.
- Dust, where available.
- Pollen, where supported.

Features:
- AQI gauge.
- Health category.
- Pollutant breakdown.
- Hourly AQI forecast.
- Historical AQI chart.
- Location comparison.
- Outdoor exposure advice.

Clearly identify the AQI standard used, such as US AQI or European AQI.

Do not mix AQI scales without labelling them.

Provide general health guidance, not medical diagnosis.

---

# PART 10 — SEVERE WEATHER & ALERT INTELLIGENCE

Create a safety-focused alerts center.

Alert categories:
- Thunderstorm.
- Heavy rainfall.
- Flood.
- Flash flood.
- Tropical cyclone.
- Strong wind.
- Tornado, where relevant.
- Heatwave.
- Cold wave.
- Fog.
- Lightning.
- Coastal or marine warnings.
- Other official warnings.

Each alert should display:
- Severity.
- Official alert title.
- Issuing authority.
- Affected region.
- Issue time.
- Expiry time.
- Detailed description.
- Recommended precautions.
- Source link.

## Bangladesh Priority

Prioritize official Bangladesh Meteorological Department information where accessible.

Support cyclone tracking and official warning information when a reliable source is available.

Never fabricate official warnings.

## Notification System

Provide configurable notifications:
- Rain starting soon.
- Heavy rain.
- Severe weather warning.
- Temperature threshold.
- High UV.
- Poor air quality.
- Strong wind.
- Saved-location alerts.

Allow:
- Enable/disable by category.
- Location-specific preferences.
- Quiet hours.
- Notification priority.
- Alert history.

Safety-critical alerts should never be hidden behind a paid subscription.

---

# PART 11 — WEATHER INTELLIGENCE AI ASSISTANT

Create an intelligent assistant called:

**X-TREME WEATHER INTELLIGENCE**

Users can ask:

- Will it rain in my area today?
- When will the rain stop?
- Is tomorrow suitable for travelling?
- Should I carry an umbrella?
- Is it safe to go outside?
- Compare Dhaka and Barisal weather.
- Explain the upcoming cyclone warning.
- What does today's UV index mean?

Capabilities:
1. Natural-language weather questions.
2. Location-aware responses.
3. Forecast summarization.
4. Weather comparison.
5. Outdoor planning.
6. Severe alert explanation.
7. Weather trend analysis.
8. Unit conversion.
9. Historical weather queries.

The AI must use structured weather API data and official alert sources.

Rules:
- Never invent current conditions.
- Never invent weather warnings.
- State when data is unavailable.
- Include forecast timestamps.
- Identify forecast uncertainty.
- Avoid pretending to have access to live radar when it does not.
- Treat severe weather and emergency situations conservatively.

---

# PART 12 — WEATHER HISTORY & ANALYTICS

Create a Historical Weather module.

Where historical data is available, support:
- Daily historical weather.
- Hourly historical weather.
- Temperature history.
- Rainfall history.
- Wind history.
- Humidity history.
- Pressure history.
- Monthly summaries.
- Yearly comparisons.

Create:
- Temperature trend charts.
- Rainfall charts.
- Monthly climate summaries.
- Historical records.
- Anomaly indicators.

Clearly distinguish historical observations, reanalysis and previous forecast records.

---

# PART 13 — WEATHER COMPARISON

Create a comparison interface.

Allow users to compare 2–5 locations.

Compare:
- Current temperature.
- Feels-like temperature.
- Rain probability.
- Humidity.
- Wind speed.
- UV.
- Air quality.
- Daily forecast.
- Severe warnings.

Provide a visual comparison chart and clear summary.

---

# PART 14 — OUTDOOR ACTIVITY INTELLIGENCE

Build an activity-based weather recommendation engine.

Activities:
- Walking.
- Running.
- Cycling.
- Motorcycle riding.
- Travelling.
- Hiking.
- Fishing.
- Camping.
- Photography.
- Outdoor sports.
- Beach visits.
- Gardening.
- Farming.

For each activity, calculate a transparent suitability assessment based on relevant weather variables.

Example:
"Best outdoor window: 7:00 AM–9:00 AM."

Explain the factors:
- Temperature.
- Rain probability.
- Wind.
- UV.
- Visibility.
- Air quality.

These are planning recommendations, not safety guarantees.

---

# PART 15 — PERSONALIZATION & SETTINGS

Implement:
- Light theme.
- Dark theme.
- System theme.
- Celsius/Fahrenheit.
- km/h, mph, m/s.
- mm/inches.
- hPa, mbar, inHg.
- 12/24-hour clock.
- Language selection.
- Default location.
- Weather animation toggle.
- Reduced motion.
- Notification settings.
- Privacy controls.
- Widget settings.
- Data source transparency.

Support English and Bangla initially.

Use proper Bengali localization, date formatting, numbers and units.

---

# PART 16 — WIDGETS & NOTIFICATIONS

## Widgets

Prepare a widget system for:
- Current weather.
- Hourly forecast.
- Daily forecast.
- Rain forecast.
- Air quality.
- Multiple cities.

Widget layouts:
- Small.
- Medium.
- Large.

Implement actual native widgets only on supported platforms. For web, provide installable PWA experiences and supported home-screen shortcuts where available.

## Notifications

Create beautiful notification templates.

Examples:
- Rain expected in your area.
- Temperature will rise this afternoon.
- Heavy rainfall warning.
- UV exposure is high.
- Severe weather alert.

Do not send redundant notifications.

Use notification deduplication and configurable thresholds.

---

# PART 17 — PREMIUM SUBSCRIPTION

Create a future-ready subscription architecture.

Free:
- Current weather.
- Hourly forecast.
- Daily forecast.
- Basic radar, where available.
- Saved locations with reasonable limits.
- Essential official alerts.
- Basic air quality.

Premium:
- Advanced map layers.
- More saved locations.
- Advanced weather analytics.
- Model comparison.
- Historical analytics.
- Advanced widgets.
- Personalized activity intelligence.
- Extended customization.

Premium Plus:
- Advanced AI weather assistant.
- Advanced historical analysis.
- Additional forecast visualizations.
- More advanced personal alerts.

Never restrict essential emergency warnings to paid users.

Subscription pricing must be configurable by administrators and must not be hardcoded.

---

# PART 18 — ADMIN DASHBOARD

Create a secure administrative panel.

Admin capabilities:
- User management.
- Subscription management.
- Feature configuration.
- Weather provider configuration.
- API usage monitoring.
- API failure monitoring.
- Notification management.
- Alert source management.
- Content management.
- App announcements.
- Maintenance mode.
- Analytics.
- Error logs.
- Rate-limit configuration.
- Localization management.

Roles:
- Super Admin.
- Developer.
- Administrator.
- Support.

Use role-based access control.

Never expose secret API keys in frontend code.

---

# PART 19 — TECHNICAL ARCHITECTURE

## Recommended Stack

Frontend:
- Angular.
- TypeScript.
- Tailwind CSS.
- Component-based architecture.
- PWA support.

Backend:
- Laravel REST API.
- Service-oriented weather integration layer.

Database:
- Supabase PostgreSQL.

Authentication:
- Supabase Auth.

Optional:
- Redis for caching and queues.
- Firebase Cloud Messaging.
- Web Push.
- MapLibre GL JS.
- Recharts or ECharts.

The architecture should remain modular so that the frontend, backend and mobile clients can evolve independently.

## Weather Provider Abstraction

Create a provider adapter interface.

Suggested interface:

- getCurrentWeather()
- getHourlyForecast()
- getDailyForecast()
- getHistoricalWeather()
- getAirQuality()
- getWeatherAlerts()
- getRadarTiles()
- getGeocoding()
- getReverseGeocoding()

Do not tightly couple the application to a single provider.

Support multiple providers when legally and technically possible.

Implement provider fallback only when the replacement dataset is compatible and its source is disclosed.

## Data Normalization

Normalize all weather data into an internal schema.

Standardize:
- Temperature.
- Wind speed.
- Wind direction.
- Pressure.
- Rainfall.
- Humidity.
- Timestamps.
- Coordinates.
- Weather condition codes.
- Provider attribution.

Preserve original source metadata.

Never combine incompatible data without indicating the difference.

## Caching

Use appropriate cache strategies:

- Current conditions: short-lived cache.
- Hourly forecasts: configurable cache.
- Daily forecasts: longer cache.
- Geocoding: cache repeated queries.
- Historical data: longer-lived cache.
- Radar tiles: follow provider cache rules.
- Alerts: refresh frequently according to source requirements.

Always display last-updated timestamps.

Use stale-while-revalidate where appropriate.

---

# PART 20 — DATABASE DESIGN

Create a scalable relational schema.

Recommended tables:

1. profiles
2. user_preferences
3. saved_locations
4. recent_locations
5. weather_cache
6. forecast_cache
7. air_quality_cache
8. weather_alerts
9. alert_subscriptions
10. notification_preferences
11. notification_history
12. subscriptions
13. subscription_plans
14. payment_transactions
15. weather_providers
16. provider_usage_logs
17. api_request_logs
18. user_activity_logs
19. admin_roles
20. admin_audit_logs
21. weather_insights
22. historical_weather_cache
23. app_settings

Important:
- Add proper primary keys.
- Add foreign keys.
- Add indexes.
- Use timestamps.
- Use UUIDs where appropriate.
- Implement Row Level Security.
- Prevent users from accessing other users' private location and account data.
- Protect administrative operations.

Do not store every API response permanently without a clear retention strategy.

---

# PART 21 — SECURITY & PRIVACY

Implement:
- Secure authentication.
- Authorization.
- API key protection.
- Input validation.
- Rate limiting.
- CSRF protection where relevant.
- Secure HTTP headers.
- Server-side provider requests.
- Environment variable management.
- Database access policies.
- Audit logging.
- User data deletion.
- Privacy policy.
- Terms of service.

Do not expose provider API credentials in client bundles.

Do not allow frontend users to bypass subscription entitlements or admin roles.

---

# PART 22 — PERFORMANCE & RELIABILITY

Targets:

- Fast initial render.
- Smooth 60 FPS interactions where device capabilities permit.
- Lazy loading of advanced modules.
- Efficient weather data caching.
- Map layer optimization.
- Responsive skeleton loading.
- Optimized images and icons.
- Minimal unnecessary API calls.
- Graceful offline behavior.
- Clear error states.

Support:
- Slow internet.
- Intermittent connections.
- API rate limits.
- Provider downtime.
- GPS permission denial.
- Missing location data.
- Empty forecasts.
- Partial map coverage.

Never display stale data as live.

Provide offline access to the last cached forecast with a visible timestamp.

---

# PART 23 — TESTING & ACCEPTANCE CRITERIA

Test:

1. GPS permission granted.
2. GPS permission denied.
3. Manual location selection.
4. Reverse geocoding.
5. Multiple saved locations.
6. Weather provider failure.
7. Forecast refresh.
8. Radar layer switching.
9. Map time playback.
10. Notification delivery.
11. Severe weather alerts.
12. Air quality display.
13. Unit conversion.
14. Bengali localization.
15. Dark and light themes.
16. Mobile responsiveness.
17. Desktop responsiveness.
18. Authentication.
19. Database security.
20. Subscription authorization.
21. Offline mode.
22. Accessibility.
23. API rate limits.
24. Timezone correctness.
25. Data source attribution.

Acceptance requirements:

- No fabricated weather data.
- No fake radar.
- No misleading alert status.
- No broken navigation.
- No placeholder buttons presented as working features.
- No exposed secret API credentials.
- All interactive controls must perform their intended actions.
- Every forecast must show an appropriate time reference.
- Every data layer must disclose its source and availability.

---

# PART 24 — DEVELOPMENT ROADMAP

## Phase 1: Product Foundation

- Brand identity.
- Design system.
- Responsive application shell.
- Navigation.
- Authentication.
- User settings.
- Location management.

## Phase 2: Core Weather

- Current weather.
- Hourly forecast.
- Daily forecast.
- Weather metrics.
- Weather dashboard.
- Provider integration.
- Data caching.

## Phase 3: Maps & GPS

- GPS.
- Geocoding.
- Interactive MapLibre map.
- Radar integration.
- Weather overlays.
- Map timeline.
- Satellite integration where available.

## Phase 4: Intelligence

- Air quality.
- Weather alerts.
- Rain timing.
- Forecast confidence.
- Model comparison.
- Historical analytics.

## Phase 5: Advanced Features

- AI assistant.
- Outdoor activity recommendations.
- Smart notifications.
- Widgets.
- Weather comparison.
- Advanced personalization.

## Phase 6: Business & Operations

- Premium subscriptions.
- Admin dashboard.
- Analytics.
- Usage monitoring.
- Billing.
- Security audit.
- Performance optimization.

Do not attempt to build all phases as disconnected mockups. Build a working vertical slice, then expand the architecture.

---

# PART 25 — MASTER AI DEVELOPMENT INSTRUCTIONS

You are a senior product designer, UI/UX architect, weather-data engineer, full-stack developer, geospatial engineer and product strategist.

Your responsibility is to design and build X-TREME FORECAST as a production-oriented weather intelligence platform.

## Primary Mission

Turn this complete PRD into a working application with a beautiful, premium, Apple-inspired user experience and reliable weather functionality.

## Mandatory Development Rules

1. Read the entire PRD before implementation.
2. Respect the original X-TREME brand identity.
3. Build a consistent design system.
4. Use reusable components.
5. Implement real navigation.
6. Integrate real weather providers.
7. Use actual device GPS where available.
8. Implement real interactive maps.
9. Use genuine weather map and radar sources.
10. Make all visible controls functional.
11. Implement proper loading, error and empty states.
12. Implement responsive layouts.
13. Protect API credentials.
14. Use proper database permissions.
15. Never fabricate weather information.
16. Never claim an API feature is implemented if it is only a mockup.
17. Never show fake live data in production mode.
18. Clearly label demo data during development.
19. Track provider attribution and data timestamps.
20. Keep the architecture modular and maintainable.

## UI Quality Requirements

The application must feel like a premium consumer product.

Avoid:
- Generic dashboard templates.
- Excessive gradients.
- Excessive glass effects.
- Overcrowded cards.
- Tiny typography.
- Random icon styles.
- Inconsistent spacing.
- Unnecessary decorative elements.
- Unusable navigation.
- Fake weather visualizations.

Prioritize:
- Clear visual hierarchy.
- Excellent temperature presentation.
- Beautiful weather imagery.
- Premium cards.
- Consistent spacing.
- Smooth transitions.
- Useful data visualizations.
- Beautiful interactive maps.
- Excellent mobile usability.

## Implementation Strategy

First:
1. Analyze the PRD.
2. Define the application architecture.
3. Create the design system.
4. Define database schema.
5. Define weather-provider adapters.
6. Identify API credentials and provider limitations.
7. Build the application shell.

Then implement:
1. Home dashboard.
2. Location search and GPS.
3. Forecast details.
4. Interactive weather map.
5. Radar.
6. Air quality.
7. Alerts.
8. AI assistant.
9. Settings.
10. Admin dashboard.

After each phase:
- Run tests.
- Fix errors.
- Verify interactions.
- Check responsive layouts.
- Validate data.
- Update documentation.

## Deliverables

Produce:

1. Complete application.
2. Responsive UI.
3. Design system.
4. Reusable component library.
5. Database migrations.
6. Backend APIs.
7. Weather provider integrations.
8. GPS and geolocation functionality.
9. Interactive weather maps.
10. Notification architecture.
11. Authentication and authorization.
12. Admin dashboard.
13. Environment variable template.
14. Setup instructions.
15. API integration documentation.
16. Deployment documentation.
17. Testing documentation.

## Final Product Standard

X-TREME FORECAST should look and behave like a premium, globally competitive weather intelligence product.

It must combine:
- Apple's visual polish.
- Windy's geospatial capabilities.
- AccuWeather's practical forecast experience.
- The Weather Channel's alert-focused experience.
- Advanced AI-powered weather intelligence.

The final result must be original, reliable, scalable, secure, accessible and production-oriented.

**Brand slogan:**

"Stay Ahead. Be Prepared."

**X-TREME FORECAST — Weather Intelligence, Beyond Forecasts.**
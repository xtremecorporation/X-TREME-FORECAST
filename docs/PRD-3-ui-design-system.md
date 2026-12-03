# X-TREME FORECAST
# COMPLETE UI/UX DESIGN SYSTEM & SCREEN-BY-SCREEN SPECIFICATION

**Document Type:** Master UI/UX Design Specification  
**Product:** X-TREME FORECAST  
**Parent Brand:** X-TREME CORPORATION  
**Platform:** Native Android  
**UI Framework:** Kotlin + Jetpack Compose  
**Design Inspiration:** Apple Weather, Modern iOS Design Language, Premium Weather Intelligence Interfaces  
**Design Philosophy:** Minimalism • Clarity • Depth • Intelligence • Precision

---

# PART 34 — DESIGN VISION & PRODUCT IDENTITY

## 34.1 Design Philosophy

X-TREME FORECAST must deliver a world-class weather application experience inspired by the simplicity, elegance and visual quality of Apple Weather.

The interface must feel:

- Premium.
- Minimal.
- Clean.
- Modern.
- Intelligent.
- Atmospheric.
- Smooth.
- Professional.
- Visually immersive.
- Easy to understand.

The interface must not look like a generic weather dashboard filled with unnecessary cards, borders, buttons and information.

The main objective is to display important weather information immediately while allowing users to explore advanced weather intelligence when needed.

## 34.2 Visual Identity

Use the original X-TREME fox logo as the primary brand symbol.

Brand colors:
- Primary brand orange.
- Deep orange.
- Bright amber.
- White.
- Near-black.
- Atmospheric blue.

The orange fox identity must remain recognizable without forcing orange into every screen.

Use weather-specific colors for weather conditions.

Examples:
- Sunny: Warm yellow and orange.
- Cloudy: Cool grey and blue.
- Rainy: Blue and cyan.
- Thunderstorm: Deep navy and violet.
- Snow: Ice blue and white.
- Severe weather: Orange and red.

Use warning colors carefully and consistently.

## 34.3 Design Direction

The main application should combine three visual approaches:

**A. Atmospheric Weather Design**

Large weather illustrations, sky gradients, subtle cloud movement, rain effects and weather-specific backgrounds.

**B. Minimalist Information Design**

Large temperature typography, clean spacing, subtle dividers, organized data and easily readable charts.

**C. Premium Glass Interface**

Subtle translucent surfaces, controlled blur, delicate borders, layered backgrounds and refined shadows.

Do not use glass effects everywhere.

Glass surfaces should be reserved for elements that benefit from visual separation.

## 34.4 Brand Presentation

The original fox logo must be used in:

- Splash screen.
- Onboarding.
- App icon.
- About screen.
- Branded loading states.
- Selected brand-related elements.

Do not place a large brand logo on every weather screen.

The weather information must remain the visual priority.

---

# PART 35 — DESIGN SYSTEM

## 35.1 Color System

Create centralized design tokens.

### Light Theme

Suggested colors:

- Background: #F5F8FC
- Primary Text: #111827
- Secondary Text: #667085
- Surface: #FFFFFF
- Elevated Surface: #FFFFFF
- Primary Accent: #FF7417
- Secondary Accent: #2699ED
- Border: #E6EBF2
- Success: #16A36A
- Warning: #E99A16
- Critical: #E5484D

### Dark Theme

Suggested colors:

- Background: #080F1C
- Primary Text: #F8FAFC
- Secondary Text: #A3AEC0
- Surface: #111D2E
- Elevated Surface: #18263A
- Primary Accent: #FF8A36
- Secondary Accent: #54B6F5
- Border: #26374B
- Success: #35C78B
- Warning: #F3B54A
- Critical: #FF646B

These are initial design tokens, not mandatory hardcoded colors. Refine them through visual testing.

## 35.2 Typography

Use a clean, modern sans-serif type system.

Recommended:
- SF Pro-inspired typography.
- Roboto or system sans-serif as the default Android-compatible fallback.
- Noto Sans for Bengali and multilingual coverage.
- Noto Sans Arabic for Arabic and related scripts where needed.

Typography hierarchy:

- Hero Temperature: 88–112sp depending on screen size.
- Screen Title: 28–34sp.
- Section Heading: 19–22sp.
- Weather Condition: 20–24sp.
- Main Metric: 24–30sp.
- Body: 14–17sp.
- Secondary Metadata: 11–13sp.

Use large temperature typography with light font weight.

Never sacrifice readability for visual similarity.

## 35.3 Spacing System

Use a consistent spacing scale:

- 4dp: Micro spacing.
- 8dp: Tight spacing.
- 12dp: Small spacing.
- 16dp: Standard spacing.
- 20dp: Comfortable spacing.
- 24dp: Section spacing.
- 32dp: Large separation.
- 40dp: Major visual separation.

Use consistent screen margins, generally 20–24dp on phones.

## 35.4 Corner Radius

Recommended radius system:

- Small elements: 10dp.
- Buttons: 14dp.
- Standard cards: 20dp.
- Large panels: 26dp.
- Floating navigation surfaces: 28dp.
- Full-screen sheets: 28dp at the top corners.

Avoid excessive rounding on every small element.

## 35.5 Glassmorphism System

Create reusable glass components.

Types:

1. Light Glass.
2. Dark Glass.
3. Frosted Glass.
4. Floating Glass.
5. Highlighted Glass.

Properties:
- Semi-transparent backgrounds.
- Subtle blur.
- Thin translucent borders.
- Soft shadows.
- Controlled background contrast.

Glass must remain readable in both themes.

Provide non-blurred fallback surfaces for low-performance devices.

## 35.6 Iconography

Use consistent minimal line icons.

Recommended:
- Material Symbols.
- Custom vector weather icons.
- Carefully designed brand icons.

Weather iconography must include:

- Sun.
- Moon.
- Clouds.
- Partly cloudy.
- Rain.
- Drizzle.
- Heavy rain.
- Thunderstorm.
- Snow.
- Fog.
- Wind.
- Hail.
- Sunrise.
- Sunset.
- UV.
- Humidity.
- Pressure.
- Visibility.

Use consistent stroke weight and proportions.

## 35.7 Motion & Animation

Animations should be smooth and subtle.

Recommended:

- Screen transition: 220–350ms.
- Card appearance: 250–400ms.
- Bottom sheet: 300–400ms.
- Button feedback: 100–160ms.
- Weather background transitions: 500–900ms.

Use spring-based motion where appropriate.

Animations must respect Android's reduced-motion and animation settings where applicable.

---

# PART 36 — APPLICATION NAVIGATION ARCHITECTURE

## 36.1 Main Navigation

Create a five-destination bottom navigation system.

1. Home.
2. Forecast.
3. Map.
4. Alerts.
5. More.

The selected destination should have a clear visual state.

Use a floating, translucent bottom navigation surface when it improves the layout.

Avoid making the navigation overly large.

## 36.2 Navigation Behavior

Home:
Current weather and essential metrics.

Forecast:
Hourly and long-range forecasts.

Map:
Interactive map, radar and weather layers.

Alerts:
Official warnings and relevant weather notifications.

More:
Air Quality, Astronomy, Locations, AI Assistant, Settings and other advanced features.

## 36.3 Global Location Selector

The location selector should be accessible from the top of Home and relevant weather screens.

On tapping:

- Open a location selection sheet.
- Show current location.
- Show saved locations.
- Provide search.
- Provide map-based selection.
- Allow adding and removing locations.

Changing the active location must update the relevant weather information throughout the app.

## 36.4 Navigation Rules

- Maintain the previous scroll position when practical.
- Preserve selected forecast location.
- Support Android back navigation.
- Support deep links.
- Avoid unnecessary full-screen reloads.
- Show loading states during data changes.
- Maintain predictable navigation behavior.

---

# PART 37 — SPLASH SCREEN & FIRST-LAUNCH EXPERIENCE

## 37.1 Splash Screen

Create a minimal branded splash screen.

Elements:
- X-TREME fox logo.
- X-TREME FORECAST wordmark.
- Atmospheric gradient background.
- Very subtle animation.

Do not make the splash screen unnecessarily long.

Use the native Android splash screen API and transition smoothly into the application.

## 37.2 Onboarding Screen 1 — Welcome

Headline:

"Weather Intelligence, Beyond Forecasts."

Subtitle:

"Everything you need to understand the weather, wherever life takes you."

Show:
- Fox logo.
- Atmospheric weather illustration.
- Subtle moving clouds.
- Get Started button.

## 37.3 Onboarding Screen 2 — Language

Headline:

"Choose Your Language."

Show:
- Search bar.
- Popular languages.
- Native language names.
- Device language detection.
- Language preview.

Support all configured locales.

Apply the language immediately.

## 37.4 Onboarding Screen 3 — Appearance

Headline:

"Make It Yours."

Options:
- Light.
- Dark.
- System Default.

Show live visual previews.

Apply the selected theme to onboarding immediately.

## 37.5 Onboarding Screen 4 — Units

Let users choose:

- Temperature.
- Wind speed.
- Rainfall.
- Pressure.
- Visibility.
- Time format.

Provide automatic regional recommendations.

## 37.6 Onboarding Screen 5 — Location

Headline:

"Weather Around You."

Explain why location improves forecasts.

Options:
- Use Current Location.
- Search Manually.
- Select on Map.
- Skip.

Request location permissions only after the user understands the purpose.

## 37.7 Onboarding Screen 6 — Notifications

Headline:

"Stay Ahead of Changing Weather."

Show notification categories:

- Severe weather.
- Rain.
- Daily forecast.
- Air quality.
- Weather insights.

Let users choose categories.

Then request notification permission when appropriate.

## 37.8 Onboarding Screen 7 — Personalization

Allow:
- Preferred locations.
- Favorite weather metrics.
- Forecast interests.
- Dashboard customization.

## 37.9 Onboarding Screen 8 — Completion

Headline:

"Your Weather Experience Starts Here."

Button:

"Explore Now"

Navigate to Home.

The entire onboarding must be skippable where appropriate and must not force optional permissions.

---

# PART 38 — HOME DASHBOARD

## 38.1 Main Objective

Home is the most important screen.

It must communicate the current weather immediately without overwhelming the user.

The initial viewport should prioritize:

1. Location.
2. Current temperature.
3. Weather condition.
4. Feels-like temperature.
5. Daily high and low.
6. Important weather warning, if applicable.

Additional information should appear through natural vertical scrolling.

## 38.2 Header

Top area:

- Current location.
- Location dropdown.
- GPS status where useful.
- Notification shortcut.

Use a compact header.

Do not waste too much vertical space.

## 38.3 Hero Weather Section

The hero area contains:

- Large temperature.
- Weather condition.
- Weather illustration.
- Feels-like temperature.
- High and low temperatures.
- Optional sunrise/sunset context.

Example content:

32°
Partly Cloudy

Feels like 35°

H: 34°   L: 26°

All values must come from actual weather data.

## 38.4 Dynamic Weather Background

The hero background must adapt to weather conditions and time.

Examples:

Sunny:
Blue sky, soft sunlight and warm gradient.

Cloudy:
Soft grey-blue atmosphere with cloud formations.

Rainy:
Cool blue atmosphere with subtle rain effects.

Thunderstorm:
Deep blue atmosphere with restrained lightning effects.

Night:
Dark navy gradient with moon and stars.

Snow:
Cool pale-blue atmosphere with soft snow particles.

Do not allow visual effects to obscure weather information.

## 38.5 Weather Overview

Display key metrics in a horizontal metric panel or compact grid.

Metrics:

- Humidity.
- Wind speed.
- UV index.
- Visibility.

Each metric should have:
- Icon.
- Value.
- Label.
- Optional interpretation.

Allow tapping to open detailed information.

## 38.6 Hourly Forecast Preview

Create a horizontal scrolling hourly forecast.

Display:
- Current time.
- Time label.
- Weather icon.
- Temperature.
- Precipitation probability when available.

The selected hour may open a detailed hourly sheet.

Provide a See All action.

## 38.7 10-Day Forecast Preview

Show daily forecast rows.

Each row includes:

- Day.
- Weather condition icon.
- Minimum temperature.
- Maximum temperature.
- Precipitation probability.

Use a temperature range bar where appropriate.

Do not use misleading temperature comparisons.

## 38.8 Precipitation Alert Card

When relevant, display a contextual precipitation card.

Example:

"Rain Expected Soon"

"Rain may begin around 6 PM."

Show:
- Expected start.
- Duration if available.
- Expected intensity if available.
- Probability.
- Data freshness.

Do not show the card when no meaningful precipitation information exists.

## 38.9 Additional Home Sections

Allow optional cards for:

- Sunrise and Sunset.
- Air Quality.
- Wind Details.
- UV Index.
- Pressure.
- Visibility.
- Moon Phase.
- Severe Weather Warnings.
- Weather Insights.

Provide customization through Settings.

## 38.10 Home Screen Interaction

- Tap temperature to access detailed current conditions.
- Tap humidity to open humidity details.
- Tap wind to open wind details.
- Tap hourly forecast to view full hourly forecast.
- Tap 10-day forecast to view full forecast.
- Tap precipitation card to open precipitation details.
- Tap location to change location.

---

# PART 39 — CURRENT WEATHER DETAILS

Create a dedicated detailed weather screen.

Sections:

1. Current Conditions.
2. Temperature.
3. Feels Like.
4. Humidity.
5. Wind.
6. Pressure.
7. Visibility.
8. Dew Point.
9. UV Index.
10. Cloud Coverage.
11. Precipitation.
12. Sunrise and Sunset.

Every section should have a clear title and value.

Use expandable explanations for advanced metrics.

For example:

UV Index: 7

"High exposure risk. Sun protection is recommended."

Recommendations must be based on the actual metric and suitable local guidance.

Include:
- Last updated timestamp.
- Data provider attribution where required.
- Data freshness indicator.

---

# PART 40 — FORECAST CENTER

## 40.1 Forecast Overview

Create a dedicated Forecast destination.

At the top:
- Location.
- Forecast period selector.
- Current date.
- Short forecast summary.

## 40.2 Hourly Forecast

Provide an interactive hourly forecast.

Show:
- Time.
- Temperature.
- Weather condition.
- Rain probability.
- Wind speed.
- Humidity.

Provide a temperature chart.

The user should be able to scroll through available forecast hours.

## 40.3 Temperature Graph

Use a smooth, readable line chart.

Display:
- Hourly temperature.
- High and low points.
- Current time marker.
- Selected hour tooltip.

Allow switching between:

- Temperature.
- Feels-like temperature.

Do not create misleading curves or interpolate unsupported data.

## 40.4 Precipitation Graph

Display precipitation probability and expected precipitation amount separately.

Allow:
- Hourly precipitation.
- Daily precipitation.
- Rainfall accumulation.

Clearly label units.

## 40.5 Wind Forecast

Show:
- Wind speed.
- Wind gusts.
- Direction.
- Hourly changes.

Use directional indicators.

## 40.6 10-Day Forecast

Provide a full daily forecast list.

Include:
- Day and date.
- Condition.
- Maximum temperature.
- Minimum temperature.
- Precipitation chance.
- Wind.
- Optional detailed expansion.

## 40.7 Forecast Detail Sheet

Tapping a day opens a detailed view containing:

- Temperature range.
- Hourly breakdown.
- Expected rainfall.
- Wind conditions.
- Sunrise and sunset.
- Weather summary.

## 40.8 Forecast Confidence

Where provider data supports it, display confidence or uncertainty indicators.

Never invent confidence percentages.

Explain that longer-range forecasts are generally more uncertain.

---

# PART 41 — INTERACTIVE MAP & WEATHER RADAR

## 41.1 Map Screen

The Map screen must provide a professional, full-screen interactive map.

Use a clean map style with minimal visual clutter.

Map elements:

- Current location.
- Location search.
- Saved location markers.
- Zoom controls.
- Recenter button.
- Layer selector.
- Map legend.
- Time controls where supported.

## 41.2 Weather Layers

Support the following layers when genuine data is available:

1. Radar.
2. Precipitation.
3. Temperature.
4. Wind.
5. Cloud Coverage.
6. Pressure.
7. Humidity.
8. Air Quality.
9. Weather Alerts.

Clearly indicate unavailable layers.

## 41.3 Radar Timeline

Add a bottom radar timeline.

Features:

- Play/Pause.
- Previous frame.
- Next frame.
- Timeline slider.
- Current frame time.
- Animation speed.
- Forecast frames where supported.

Clearly distinguish observed radar from model-based future precipitation.

Never label forecast model output as live radar.

## 41.4 Map Interactions

- Pinch to zoom.
- Drag to move.
- Tap to inspect weather.
- Long press to select location.
- Tap a weather marker to view conditions.
- Switch layers.
- Recenter GPS.

## 41.5 Weather Map Detail Panel

When a user selects a location, display a bottom sheet.

Include:

- Place name.
- Current temperature.
- Condition.
- Rain probability.
- Wind.
- Weather alert status.
- View Forecast action.
- Save Location action.

## 41.6 Data Integrity

Map data must come from authorized and properly licensed sources.

Display:
- Provider.
- Last update.
- Time zone.
- Legend.
- Coverage limitations.

Do not generate fake radar imagery.

---

# PART 42 — WEATHER ALERT CENTER

## 42.1 Alerts Dashboard

Create a dedicated Alerts screen.

Separate:

- Active official warnings.
- Local weather notifications.
- Forecast-based advisories.
- Resolved alerts.
- Historical alerts.

## 42.2 Alert Card

Each alert card must show:

- Alert title.
- Severity.
- Affected area.
- Issuing authority.
- Issued time.
- Expiration time.
- Source.
- View Details action.

## 42.3 Alert Severity

Use consistent visual severity levels:

- Informational.
- Advisory.
- Watch.
- Warning.
- Emergency.

Map official source severity into the application's categories without misrepresenting the original classification.

## 42.4 Alert Detail Screen

Show:

- Full official alert text.
- Translated text where available.
- Issuing organization.
- Affected geographic area.
- Issued time.
- Validity period.
- Recommended protective actions.
- Original source link.

Official warning information must remain traceable to the original authority.

## 42.5 Alert Map

Display affected areas using map overlays where geographic data is available.

Never invent warning polygons.

---

# PART 43 — AIR QUALITY CENTER

Create a dedicated Air Quality experience.

Display:

- AQI.
- PM2.5.
- PM10.
- Ozone.
- Nitrogen dioxide.
- Other supported pollutants.

Show:

- Current air quality category.
- Health guidance.
- Historical trends.
- Forecast where available.
- Monitoring station information.
- Data timestamp.

Use an understandable AQI visual indicator.

Clearly state which AQI standard is being used.

Do not combine different standards without explanation.

---

# PART 44 — WIND & ATMOSPHERIC INTELLIGENCE

Create an advanced wind information screen.

Features:

- Current wind speed.
- Wind gusts.
- Direction.
- Wind chill.
- Hourly wind forecast.
- Wind direction compass.
- Wind visualization map where supported.

Additional atmospheric metrics:

- Atmospheric pressure.
- Pressure trend.
- Humidity.
- Dew point.
- Visibility.
- Cloud coverage.

Use charts and simple explanations.

---

# PART 45 — SUN, MOON & ASTRONOMY

Create an Astronomy section.

Features:

- Sunrise.
- Sunset.
- Day length.
- Moonrise.
- Moonset.
- Moon phase.
- Moon illumination.
- Solar noon.
- Golden hour.
- Blue hour.
- Twilight.
- Astronomical darkness.

Add a minimal circular sun and moon visualization.

Use location and date-aware calculations.

Do not show unsupported astronomical data.

---

# PART 46 — AI WEATHER ASSISTANT

Create a separate AI Weather Assistant screen.

Visual direction:
- Minimal conversational interface.
- Subtle glass input area.
- Clean typography.
- Weather context cards.
- Suggested questions.

Suggested questions:

- Will it rain today?
- Is it safe to travel?
- What should I wear?
- Will there be a thunderstorm?
- Compare today's weather with tomorrow.
- Is the weather suitable for outdoor activities?

The AI must use verified weather data.

It must not invent forecasts.

Every answer should distinguish:
- Actual observations.
- Forecast predictions.
- AI-generated explanations.
- Official alerts.

Provide data timestamps and sources when relevant.

---

# PART 47 — LOCATION MANAGEMENT

Create a dedicated Locations screen and location search sheet.

Features:

- Current GPS location.
- Search city.
- Search district.
- Search country.
- Map selection.
- Saved locations.
- Recent locations.
- Reorder favorites.
- Remove saved locations.

Support multiple saved locations.

Allow users to switch between locations with minimal interaction.

Display:
- Location name.
- Country.
- Current temperature.
- Condition.
- High/low temperature.

Use correct time zones for every location.

---

# PART 48 — SETTINGS & PERSONALIZATION

Create a structured Settings interface.

## 48.1 Appearance

- Light Mode.
- Dark Mode.
- System Default.
- Weather-based dynamic appearance if enabled.
- Animation preferences.

## 48.2 Language

- Current language.
- Search languages.
- Select locale.
- Change app language.
- Regional language preferences.

## 48.3 Measurement Units

- Temperature.
- Wind.
- Rainfall.
- Pressure.
- Visibility.

## 48.4 Notifications

Categories:

- Severe weather.
- Rain.
- Thunderstorms.
- Daily forecast.
- Air quality.
- Weather insights.
- Saved location updates.

Allow separate control for every category.

## 48.5 Location & Privacy

- Location permission status.
- Approximate/precise location.
- Location settings.
- Data usage information.
- Privacy controls.
- Data deletion.
- Privacy policy.

## 48.6 Dashboard Customization

Allow users to:
- Reorder supported sections.
- Hide unnecessary cards.
- Select preferred weather metrics.
- Customize dashboard layout.
- Choose default forecast view.

## 48.7 About

Display:
- App name.
- App version.
- Brand logo.
- X-TREME CORPORATION.
- Website.
- Support.
- Terms.
- Privacy policy.
- Open-source licenses.

---

# PART 49 — PREMIUM & SUBSCRIPTION EXPERIENCE

If a premium subscription model is introduced, design a separate premium experience.

Possible premium features:

- Advanced radar tools.
- Extended forecast views.
- More saved locations.
- Advanced weather analytics.
- Additional widgets.
- Custom dashboard options.
- Enhanced AI usage.
- Ad-free experience if applicable.

Design:
- Minimal pricing page.
- Clear subscription comparison.
- Monthly and annual plans.
- Restore purchases.
- Manage subscription.

Never imply that official emergency alerts are locked behind a premium subscription.

Subscription management must be connected to verified billing records.

---

# PART 50 — NOTIFICATION DESIGN

Create native Android notification styles.

Notification types:

1. Severe Weather Alert.
2. Rain Starting Soon.
3. Daily Forecast.
4. Air Quality Warning.
5. Saved Location Update.

Notification content must be concise.

Example:

"Rain Expected Soon"

"Rain may reach your selected location around 6 PM."

Include:
- Relevant icon.
- Location.
- Time.
- Severity when appropriate.
- Tap action.

Respect notification permission and category preferences.

Use Android notification channels.

Avoid excessive notifications.

---

# PART 51 — HOME SCREEN WIDGETS

Provide optional Android home-screen widgets using Jetpack Glance.

Widget sizes:

- 2×2 compact.
- 4×2 medium.
- 4×4 expanded.

Widget information:

Compact:
- Temperature.
- Weather icon.
- Location.

Medium:
- Temperature.
- Condition.
- High/low.
- Next-hour forecast.

Expanded:
- Current weather.
- Hourly forecast.
- Humidity.
- Wind.
- Precipitation probability.

Allow users to configure widget location and units.

Use cached data and display the last update time.

---

# PART 52 — INTERACTION & MICRO-ANIMATION

Implement consistent interaction patterns.

## 52.1 Buttons

- Subtle scale feedback.
- Pressed-state color.
- Clear disabled state.
- Loading indicator.

## 52.2 Cards

- Subtle elevation.
- Smooth state transitions.
- Tap feedback.
- Consistent touch target.

## 52.3 Bottom Sheets

Use bottom sheets for:
- Location selection.
- Weather metric details.
- Forecast details.
- Map layer selection.
- Quick settings.

## 52.4 Charts

- Interactive tooltips.
- Selected point highlight.
- Smooth graph transitions.
- Readable axis labels.

## 52.5 Weather Animations

Use condition-specific animation:

- Clouds: slow horizontal movement.
- Rain: subtle vertical particle movement.
- Snow: slow falling particles.
- Sun: restrained glow.
- Lightning: occasional brief flash.
- Night: subtle stars.

Animations must not consume excessive battery or reduce readability.

---

# PART 53 — LOADING, ERROR, OFFLINE & EMPTY STATES

Every screen must include production-quality states.

## Loading

Use skeleton placeholders.

Avoid full-screen spinners for ordinary content refreshes.

## Offline

Show:
"You're Offline"

Display cached weather data when available.

Clearly indicate when the information was last updated.

## API Error

Show:
"Weather data is temporarily unavailable."

Provide retry functionality.

## Empty Location

Show:
"Add a location to get started."

## No Alerts

Show:
"No active weather alerts."

## Missing Data

Do not replace unavailable metrics with zero.

Display:
"Unavailable" or an appropriate localized equivalent.

## Permission Denied

Explain what functionality is unavailable and provide manual alternatives.

---

# PART 54 — ACCESSIBILITY & INTERNATIONAL DESIGN

The application must support worldwide users.

Requirements:

- Dynamic text scaling.
- Screen reader labels.
- High contrast.
- Accessible touch targets.
- Color-independent warning indicators.
- RTL layouts.
- Multilingual typography.
- Localized dates and numbers.
- Local time zones.
- Metric and imperial units.
- Accessible charts with textual summaries.

Do not rely exclusively on colors to communicate severity or weather conditions.

---

# PART 55 — RESPONSIVE DESIGN

Although Android phone is the primary platform, the UI architecture should support multiple screen sizes.

## Compact Phones

- Single-column layout.
- Scrollable weather cards.
- Compact navigation.
- Responsive temperature typography.

## Large Phones

- More spacious dashboard.
- Larger forecast cards.
- Wider chart layouts.

## Tablets

- Two-column dashboard.
- Map and information panel.
- Expanded forecast layout.
- Adaptive navigation rail where appropriate.

## Foldable Devices

- Adapt to unfolded width.
- Avoid stretched phone layouts.
- Use additional space for weather details.

Use Jetpack Compose adaptive layout principles.

---

# PART 56 — COMPONENT LIBRARY

Build reusable native Compose components.

Core components:

- WeatherHero.
- TemperatureDisplay.
- WeatherConditionIcon.
- LocationHeader.
- WeatherMetricCard.
- HourlyForecastItem.
- DailyForecastRow.
- TemperatureRangeBar.
- WeatherChart.
- RainProbabilityCard.
- AlertCard.
- GlassSurface.
- WeatherBottomSheet.
- LocationSelector.
- MapLayerSelector.
- WeatherSectionHeader.
- EmptyState.
- ErrorState.
- LoadingSkeleton.
- ForecastTimeline.
- AQIIndicator.
- WindCompass.
- SunriseSunsetCard.

All components must use centralized design tokens.

Avoid duplicating UI implementations across screens.

---

# PART 57 — NATIVE IMPLEMENTATION RULES

## 57.1 Technology

Primary language: Kotlin.

UI: Jetpack Compose.

Architecture: MVVM with Clean Architecture principles.

Navigation: Navigation Compose.

Dependency Injection: Hilt.

Networking: Retrofit and OkHttp.

Local Database: Room.

Preferences: DataStore.

Background Updates: WorkManager.

Maps: MapLibre Native or a properly licensed alternative.

Widgets: Jetpack Glance.

Charts: Compose-compatible chart library.

## 57.2 UI Architecture

Organize the UI into independent feature modules.

Each feature must contain:

- UI screen.
- UI state.
- ViewModel.
- Reusable components where appropriate.
- Navigation destination.
- Data integration through repositories.

Keep business logic outside composable functions.

## 57.3 State Management

Support:

- Loading.
- Success.
- Partial Success.
- Error.
- Offline.
- Empty.
- Permission Required.

Use predictable state flows.

Avoid unnecessary recomposition.

## 57.4 Performance

Target:

- Smooth scrolling.
- Responsive interactions.
- Efficient image rendering.
- Controlled animations.
- Optimized map rendering.
- Efficient background updates.
- Battery-aware location access.

Do not refresh all weather data unnecessarily.

## 57.5 Native Design Quality

The application must feel like a real premium Android application.

Do not embed a website inside WebView to reproduce the design.

Use native Compose components, Android navigation, native permissions and platform integrations.

---

# PART 58 — SCREEN-BY-SCREEN ACCEPTANCE CRITERIA

A screen is not complete simply because it looks visually correct.

Every screen must pass these checks:

1. Correct visual hierarchy.
2. Correct light theme.
3. Correct dark theme.
4. Proper typography.
5. Responsive layout.
6. Functional navigation.
7. Real backend data integration where applicable.
8. Loading state.
9. Error state.
10. Offline behavior.
11. Accessibility.
12. Localization.
13. RTL support.
14. Correct Android back behavior.
15. No overlapping UI elements.

Every interactive component must have a working action.

No fake buttons, fake data or decorative controls presented as functional features.

---

# PART 59 — DESIGN DELIVERY REQUIREMENTS

Before implementation, establish a complete design system.

Deliverables:

1. Brand color tokens.
2. Typography system.
3. Spacing system.
4. Icon library.
5. Weather illustration library.
6. Light theme components.
7. Dark theme components.
8. Navigation design.
9. Onboarding screens.
10. Home dashboard.
11. Forecast screens.
12. Map and radar screens.
13. Alerts screens.
14. Air quality screens.
15. AI Assistant screens.
16. Location screens.
17. Settings screens.
18. Subscription screens.
19. Loading and error states.
20. Responsive layouts.

Maintain visual consistency across all screens.

Use the supplied X-TREME fox logo asset instead of recreating it with an unrelated icon.

---

# PART 60 — FINAL DESIGN DIRECTIVE

The final X-TREME FORECAST interface must combine the simplicity of Apple Weather with a unique X-TREME visual identity.

The main design priorities, in order:

1. Weather information must be immediately understandable.
2. The interface must be visually minimal.
3. Temperature and current conditions must receive the strongest hierarchy.
4. Weather backgrounds must be beautiful but restrained.
5. Cards must be organized, not overcrowded.
6. Light and Dark themes must both be professionally designed.
7. Every screen must share the same design language.
8. Navigation must remain simple.
9. Advanced features must be accessible without cluttering Home.
10. The experience must be genuinely native to Android.

The application should feel like a premium international weather product rather than a typical utility application.

**Final Product Identity**

X-TREME FORECAST

"Weather Intelligence, Beyond Forecasts."

A refined, intelligent and beautifully engineered weather experience by X-TREME CORPORATION.

**Final Instruction to the Development Team:**

Treat this document as the mandatory UI/UX implementation specification.

Do not implement only the Home Dashboard and leave the remaining screens as placeholders.

Design and implement the entire application as one consistent, fully functional product.

Prioritize quality, usability, real functionality, accessibility, visual consistency and long-term maintainability over unnecessary visual effects.
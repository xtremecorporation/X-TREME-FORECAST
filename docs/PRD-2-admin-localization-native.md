# X-TREME FORECAST
# ADDITIONAL MASTER PRD & TECHNICAL ARCHITECTURE
## Admin Web Portal • Global Localization • First-Run Onboarding • Native Android Engineering

This document extends the original X-TREME FORECAST Master PRD.

These requirements are mandatory and must be implemented as part of the original product architecture.

---

# PART 26 — STRICTLY SEPARATE ADMIN WEB PORTAL

## 26.1 Core Requirement

The Admin Panel must NOT exist inside the main X-TREME FORECAST mobile application.

Build a completely independent, standalone web-based Admin Control Center.

The mobile application and the administration platform must be two separate products that communicate through secure backend APIs.

Suggested structure:

- Main Android App: X-TREME FORECAST.
- Main Website: forecast.xtremecorporation.com
- Admin Portal: admin.forecast.xtremecorporation.com
- Backend API: api.forecast.xtremecorporation.com

These are example domains and must remain configurable.

## 26.2 Admin Portal Design

Build a premium, professional web administration dashboard.

Design direction:
- Apple-inspired enterprise dashboard.
- Clean white and dark themes.
- Professional sidebar navigation.
- Modern data tables.
- Advanced charts.
- Interactive maps.
- Real-time monitoring.
- Responsive desktop-first layout.
- Search, filtering and sorting.
- Notification center.
- Advanced analytics.

The admin interface should feel like a professional SaaS control center.

## 26.3 Admin Dashboard Overview

The main dashboard must show:

- Total registered users.
- Active users.
- Daily active users.
- Monthly active users.
- New registrations.
- Premium subscribers.
- Subscription revenue.
- API request volume.
- API provider status.
- API usage and remaining quotas where available.
- Weather data freshness.
- API errors.
- Server health.
- Notification delivery statistics.
- Most frequently searched locations.
- Most active countries.
- Feature usage analytics.

Use actual backend data, not static demo statistics.

## 26.4 Global User Management

Administrators can:

- View registered users.
- Search users.
- Filter by country.
- Filter by registration date.
- View account status.
- View subscription status.
- Suspend accounts with appropriate authorization.
- Restore accounts.
- Manage user roles.
- View user activity logs subject to privacy policies.
- Review support requests.
- Manage account deletion requests.

Never expose passwords or sensitive authentication tokens.

## 26.5 Global Weather Monitoring

Create a dedicated Weather Operations section.

Features:

- Monitor current weather API status.
- Inspect provider response status.
- Monitor data update timestamps.
- View API latency.
- Monitor provider rate limits.
- View provider errors.
- Monitor geographic coverage.
- View radar provider status.
- Inspect weather cache status.
- Configure provider priority.
- Configure compatible fallback providers.

Administrators must be able to identify when a weather provider stops responding.

## 26.6 Interactive Global Weather Map

Add a full-screen global map inside the Admin Portal.

Allow authorized administrators to inspect:

- Global weather conditions.
- Temperature distribution.
- Precipitation.
- Wind.
- Cloud coverage.
- Weather alerts.
- Cyclone locations.
- Radar availability.
- Data-provider coverage.

Show provider attribution and data timestamps.

## 26.7 Weather Alert Management

Create an Alert Operations Center.

Administrators can:

- View official alerts.
- Monitor alert ingestion.
- Manage alert source integrations.
- Review alert processing errors.
- Publish authorized platform announcements.
- Send permitted informational notifications.
- Inspect notification delivery status.
- Manage notification templates.

Official warnings must retain their original issuing authority and source.

Administrators must not be able to silently alter the content of official government warnings.

## 26.8 App Configuration Management

Allow authorized administrators to remotely configure:

- App announcements.
- Maintenance mode.
- Feature flags.
- Default units.
- Supported languages.
- Available map layers.
- Weather provider priorities.
- Premium feature availability.
- App-wide UI configuration.
- Help and support content.
- Legal documents.
- Release announcements.

Configuration changes must be validated and logged.

## 26.9 Subscription & Billing Management

Provide:

- Subscription overview.
- Active plans.
- Payment records.
- Subscription renewals.
- Cancellation status.
- Refund records.
- Entitlement management.
- Revenue analytics.

Use verified payment-provider events.

Never trust subscription status supplied directly by the mobile client.

## 26.10 Admin Roles & Security

Implement role-based access control.

Roles:

1. Super Admin.
2. Developer.
3. Operations Admin.
4. Weather Data Manager.
5. Support Agent.
6. Finance Manager.
7. Read-only Analyst.

Every role must have explicitly defined permissions.

Implement:
- Separate administrator authentication.
- Mandatory multi-factor authentication where supported.
- Secure sessions.
- Login attempt monitoring.
- Session expiration.
- Admin audit logs.
- Sensitive action confirmation.
- IP/device monitoring where appropriate.
- Server-side authorization.

Never rely on hiding frontend buttons as an authorization mechanism.

## 26.11 Strict Separation Rules

- No Admin Dashboard tab in the mobile app.
- No hidden admin route inside the mobile app.
- No administrator credentials stored in mobile application source code.
- No direct administrative database access from the public app.
- Admin API endpoints must have independent authorization.
- Mobile users must never gain admin access by modifying client requests.
- Admin and public API permissions must be separated.
- Use independent frontend deployments.

---

# PART 27 — GLOBAL LANGUAGE & LOCALIZATION SYSTEM

## 27.1 Global Language Vision

X-TREME FORECAST must be designed as a worldwide product.

The architecture must support all major world languages and be extensible to additional languages and regional variants.

Do not limit the system to English and Bengali.

Build a scalable localization architecture from the beginning.

Important distinction:

Supporting a language technically does not mean its translations are automatically complete. Every published language must have reviewed and usable translations.

## 27.2 First-Launch Language Selection

Language selection must be the first major onboarding step.

Design a beautiful language selection screen.

Title:

"Choose Your Language"

Subtitle:

"Experience weather intelligence in your preferred language."

Features:
- Searchable language list.
- Popular languages.
- Recently selected languages.
- Native language names.
- Language previews.
- Automatic device-language detection.
- Manual language selection.
- Continue button.

Examples:

- English.
- বাংলা.
- العربية.
- हिन्दी.
- اردو.
- 中文.
- 日本語.
- 한국어.
- Español.
- Français.
- Deutsch.
- Português.
- Русский.
- Türkçe.
- Bahasa Indonesia.
- Italiano.
- Nederlands.
- বাংলা (বাংলাদেশ).

Display languages using their own native names instead of translating every language name into the currently selected language.

Allow the user to change the language later.

## 27.3 Language Architecture

Use locale identifiers.

Examples:
- en-US
- en-GB
- bn-BD
- hi-IN
- ar-SA
- pt-BR
- zh-Hans
- zh-Hant

Support:
- Regional variations.
- Different date formats.
- Different number formats.
- Different calendars.
- Different measurement preferences.
- Right-to-left languages.
- Localized weather descriptions.
- Localized notifications.
- Localized onboarding.
- Localized settings.

Use Unicode throughout.

Never hardcode UI text directly into application components.

## 27.4 Right-to-Left Support

Properly support:

- Arabic.
- Urdu.
- Persian.
- Hebrew.
- Other RTL languages.

The entire layout must adapt where appropriate:
- Navigation direction.
- Text alignment.
- Icons.
- Arrows.
- Margins.
- Layout flow.
- Reading order.

Do not simply align all text to the right and consider RTL complete.

## 27.5 Translation Management

Create a centralized translation architecture.

Requirements:

- Translation resource files.
- Language metadata.
- Missing translation detection.
- Translation versioning.
- Translation review status.
- Fallback locale.
- Dynamic content localization.
- Pluralization rules.
- Date and number formatting.

Use professional human-reviewed translations for production-critical text.

AI-assisted translation may help expand language coverage, but translations must be validated before being published.

## 27.6 Weather Data Localization

Weather conditions must also be localized.

Examples:

- Partly Cloudy.
- আংশিক মেঘলা।
- غائم جزئياً.

Localize:
- Weather descriptions.
- Forecast summaries.
- Alert explanations.
- AI assistant responses.
- Activity recommendations.
- Notification messages.
- Error messages.

Preserve the original official warning text where necessary and provide a clearly labelled translation.

## 27.7 Global Language Management in Admin

The separate Admin Portal must include a Language Management module.

Administrators can:

- View available languages.
- Enable or disable supported languages.
- Add new locale configurations.
- Monitor translation completeness.
- Review untranslated strings.
- Import translation files.
- Export translation files.
- Manage fallback languages.
- Publish reviewed translations.

Do not let administrators publish incomplete critical translations accidentally.

---

# PART 28 — FIRST-RUN ONBOARDING EXPERIENCE

## 28.1 Onboarding Vision

Create a premium, elegant, step-by-step onboarding experience.

The first-run experience must feel like a high-quality Apple application.

Do not show all system permission dialogs immediately after installation.

Explain each feature first, then request the relevant permission at the appropriate step.

Allow users to skip optional permissions and continue using the application.

## 28.2 Onboarding Sequence

### Screen 1 — Welcome

Display:
- Official X-TREME FORECAST logo.
- Premium atmospheric background.
- Beautiful weather animation.
- Product name.
- Short introduction.

Headline:

"Weather Intelligence, Beyond Forecasts."

Subtitle:

"Discover a smarter way to understand the weather around you."

Button: Get Started.

### Screen 2 — Language Selection

Ask the user to select their preferred language.

Options:
- Automatically detect device language.
- Search all available supported languages.
- Select manually.

Apply the selected language immediately to all subsequent onboarding screens.

### Screen 3 — Theme Selection

Let users select their preferred appearance.

Options:

1. Light Mode.
2. Dark Mode.
3. System Default.

Show interactive previews of each theme.

Allow users to change the selection later.

The chosen theme must apply across the entire application.

### Screen 4 — Units & Regional Preferences

Allow users to select:

- Temperature: Celsius / Fahrenheit.
- Wind: km/h / mph / m/s / knots.
- Rainfall: mm / inches.
- Pressure: hPa / mbar / inHg.
- Clock: 12-hour / 24-hour.
- Date format.
- Automatic regional preferences.

Provide sensible defaults based on locale and device settings.

### Screen 5 — Location Setup

Headline:

"Weather Starts Where You Are."

Explain:

"Allow location access to receive weather forecasts, nearby conditions and relevant local alerts."

Options:

1. Use Current Location.
2. Search for a City.
3. Choose Location on Map.
4. Skip for Now.

When the user chooses Current Location:

- Explain the location requirement.
- Request foreground location permission.
- Support approximate location.
- Support precise location when needed.
- Obtain coordinates.
- Reverse geocode.
- Resolve city and country.
- Retrieve local weather.

If permission is denied, continue with manual location selection.

Never force location access.

### Screen 6 — Notification Setup

Headline:

"Never Miss Important Weather Updates."

Explain the benefits:

- Rain notifications.
- Thunderstorm warnings.
- Heavy rainfall alerts.
- Severe weather warnings.
- High UV notifications.
- Air quality notifications.
- Saved-location weather updates.

Allow users to choose notification categories before requesting permission.

Then request the Android notification permission at the appropriate moment.

If permission is denied, continue without notifications and provide a way to enable them later.

### Screen 7 — Personalization

Let users customize:

- Preferred home dashboard.
- Weather card visibility.
- Favorite locations.
- Weather animation.
- Notification preferences.
- Activity interests.

Possible interests:
- Travel.
- Outdoor activities.
- Cycling.
- Farming.
- Sports.
- Photography.
- General weather monitoring.

Allow users to skip this screen.

### Screen 8 — Privacy Overview

Explain clearly:

- Why location is used.
- What data is collected.
- How notifications work.
- How location can be disabled.
- How personal data can be deleted.
- How privacy settings can be changed.

Provide links to Privacy Policy and Terms of Service.

### Screen 9 — Ready to Explore

Display a beautiful completion screen.

Headline:

"You're All Set."

Subtitle:

"Your personal weather intelligence experience is ready."

Button:

"Explore X-TREME FORECAST"

Open the main weather dashboard.

## 28.3 Onboarding Persistence

Save onboarding preferences locally and synchronize with the user's account when authenticated.

Persist:

- Onboarding completion.
- Preferred language.
- Theme.
- Measurement units.
- Selected location.
- Notification preferences.
- Personalization settings.

Do not repeat onboarding every time the app launches.

Only show relevant setup steps when a user changes preferences or a feature needs permission.

---

# PART 29 — ANDROID NATIVE APPLICATION ENGINEERING

## 29.1 Critical Platform Requirement

Build a genuine native Android application.

Do not build the primary Android application as:

- A WebView wrapper.
- An embedded website.
- An Electron-like web container.
- A simple PWA packaged into an APK.

The application must use native Android architecture and native platform capabilities.

## 29.2 Recommended Programming Languages

Primary Android language:

**Kotlin**

UI framework:

**Jetpack Compose**

Development environment:

**Android Studio**

Build system:

**Gradle with Kotlin DSL**

Architecture:

**MVVM + Clean Architecture principles**

Dependency injection:

**Hilt**

Asynchronous programming:

**Kotlin Coroutines + Flow**

Networking:

**Retrofit + OkHttp** or an equivalent well-maintained HTTP client.

Local database:

**Room Database**

Preferences:

**DataStore**

Background tasks:

**WorkManager**

Push notifications:

**Firebase Cloud Messaging**

Location:

**Google Play Services Location APIs**, with appropriate platform fallbacks.

Maps:

**MapLibre Native Android SDK** or another properly licensed native mapping SDK.

Charts:

Native Compose-compatible charting library.

## 29.3 Native UI Engineering

Use Jetpack Compose to build:

- Weather dashboard.
- Navigation.
- Glassmorphism cards.
- Weather metrics.
- Forecast charts.
- Settings.
- Onboarding.
- Location selection.
- Alert screens.
- Premium interfaces.

Create reusable composable components.

Maintain consistent design tokens.

Use native gesture handling and animations.

Optimize all transitions for Android devices.

## 29.4 Native Android Features

Implement genuine native integrations:

- Foreground GPS access.
- Android notification channels.
- Runtime notification permissions.
- Native share functionality.
- Deep links.
- Android app shortcuts where appropriate.
- Home screen widgets using Glance.
- System theme detection.
- App language preferences.
- Network connectivity monitoring.
- Local weather caching.
- Background refresh using WorkManager.
- Android accessibility support.

Do not simulate native capabilities using web technologies.

## 29.5 Android Project Structure

Use a modular project structure.

Suggested:

app/
- MainActivity
- Application
- Navigation

core/
- design-system
- network
- database
- common
- permissions
- location
- localization

feature/
- onboarding
- home
- forecast
- radar
- maps
- air-quality
- alerts
- locations
- assistant
- settings
- premium

data/
- repository
- local
- remote
- models

domain/
- entities
- usecases
- interfaces

Each module must have clearly defined responsibilities.

## 29.6 Android Build Requirements

Use:
- Android Gradle Plugin.
- Kotlin Gradle Plugin.
- Version catalogs.
- Gradle Kotlin DSL.
- Debug and Release build variants.
- R8 optimization for release.
- Secure signing configuration.
- Environment-specific configuration.

Never commit signing credentials or API secrets.

Build distributable APKs for testing and Android App Bundles for Google Play distribution.

Set minimum Android SDK according to the chosen device-support strategy.

Target the current Google Play-required API level at release time.

---

# PART 30 — BACKEND & ADMIN WEB TECHNOLOGY

## 30.1 System Separation

The complete system consists of three independent applications/services:

A. Native Android Application.
B. Separate Admin Web Portal.
C. Backend API and data infrastructure.

They must communicate through documented, authenticated APIs.

## 30.2 Backend

Recommended:

- PHP 8.x.
- Laravel.
- Laravel REST API.
- Queue workers.
- Redis.
- Supabase PostgreSQL.

Use Laravel for:
- Weather provider orchestration.
- API normalization.
- User-related backend operations.
- Subscription entitlements.
- Notification orchestration.
- Administrative APIs.
- Weather insights.
- Rate limiting.
- Scheduled data refresh.

## 30.3 Database

Use PostgreSQL through Supabase.

Use:
- Supabase Auth.
- PostgreSQL.
- Row Level Security.
- Database migrations.
- Indexes.
- Proper foreign keys.

Use a clearly defined authentication strategy between the native application, Laravel backend and Supabase.

Never expose the Supabase service-role key to the Android client.

## 30.4 Separate Admin Web Portal Technology

Recommended:

- Angular.
- TypeScript.
- Tailwind CSS.
- Angular Router.
- Reactive Forms.
- Charting library.
- MapLibre GL JS.

Deploy the admin website independently from the Android application.

Suggested architecture:

Admin Frontend → Secure Admin API → Laravel Backend → PostgreSQL / Weather Providers.

## 30.5 API Separation

Organize APIs into distinct groups:

Public API:
- Weather.
- Forecast.
- Geocoding.
- Air Quality.
- Map metadata.
- Public alerts.

Authenticated User API:
- Preferences.
- Saved locations.
- Notifications.
- Account.
- Subscription.

Administrative API:
- User management.
- Weather operations.
- Provider configuration.
- Global settings.
- Translation management.
- Analytics.
- Audit logs.

All administrative endpoints must require server-verified administrator permissions.

---

# PART 31 — LOCATION & NOTIFICATION PERMISSION ENGINEERING

## 31.1 Location Permission Strategy

Request foreground location permission first.

Support:
- Approximate location.
- Precise location.
- Permission denied.
- Permission permanently denied.
- Location services disabled.
- Manual location selection.

Do not request background location as a default requirement.

Only introduce background location when a clearly defined feature genuinely requires it, after explaining the benefit and requesting the appropriate permission separately.

## 31.2 Notification Permission Strategy

For Android 13 and higher, implement the POST_NOTIFICATIONS runtime permission.

Create separate notification channels:

- Severe Weather.
- Rain Updates.
- Daily Forecast.
- Air Quality.
- Weather Insights.
- General Updates.

Let users control notification preferences.

Never send unwanted promotional notifications under the guise of emergency alerts.

## 31.3 Permission Management Screen

Create a dedicated section under Settings:

Permissions & Privacy.

Show:

- Location permission status.
- Precise/approximate access.
- Notification permission status.
- Enabled notification categories.
- Location services status.
- Background access status if applicable.

Provide appropriate links to Android system settings when permission changes must be made there.

---

# PART 32 — GLOBAL QUALITY & RELEASE REQUIREMENTS

Before release, verify:

1. Native Android build works.
2. No WebView dependency for primary app UI.
3. Onboarding works correctly.
4. Language selection works.
5. RTL layout works.
6. Theme selection works.
7. Location permissions work.
8. Notification permissions work.
9. Manual location works without GPS.
10. Saved locations synchronize.
11. Weather data is genuine.
12. Maps display licensed data.
13. Radar timestamps are visible.
14. Offline states work.
15. Admin portal is independent.
16. Admin authentication is secure.
17. Admin APIs are protected.
18. Database permissions are tested.
19. Language changes update the UI.
20. Settings persist after restart.
21. App handles slow internet.
22. Accessibility is tested.
23. Android battery usage is reasonable.
24. Release build is signed securely.

---

# PART 33 — FINAL IMPLEMENTATION COMMAND

You must incorporate this addendum into the original X-TREME FORECAST PRD.

Do not treat this document as an optional feature list.

The following requirements are mandatory:

1. A genuine native Android application written in Kotlin.
2. Jetpack Compose for the primary Android UI.
3. A completely separate web-based Admin Portal.
4. No Admin Panel inside the mobile app.
5. Global-ready language and localization architecture.
6. Language selection during first-run onboarding.
7. Light, Dark and System theme selection during onboarding.
8. Location setup and permission flow.
9. Notification setup and permission flow.
10. User-controlled privacy and permission settings.
11. Laravel-based backend API architecture.
12. PostgreSQL/Supabase data infrastructure.
13. Separate authentication and authorization for administrative operations.
14. Secure provider API integrations.
15. Production-quality error handling and testing.

## Final Brand Direction

Product: X-TREME FORECAST

Brand: X-TREME CORPORATION

Slogan: Stay Ahead. Be Prepared.

Product Identity:

"Weather Intelligence, Beyond Forecasts."

Build this as a globally scalable, premium, native Android weather intelligence platform with a completely independent administrative web control center.

The final product must prioritize user experience, reliable data, security, privacy, maintainability, internationalization and long-term scalability.

Do not sacrifice real functionality for visual demonstrations. Every feature must be implemented honestly and tested before being marked complete.
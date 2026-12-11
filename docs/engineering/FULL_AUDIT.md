# Full Project Audit — PRICE INTELLIGENCE

Date: 2026-12-11. Branch: feature/s14-reality-rebuild. Commit: 1284940.

## 1. Overview

Kotlin Multiplatform (Android + Desktop) price intelligence app. Compose UI. SQLDelight persistence. Two live price sources: Digikala (search only; details blocked 403) and Technolife (search + details). 135 tests pass on desktop and android.

## 2. Architecture

- commonMain: domain, connectors, normalization, validation, matching, search, settings, dashboard, sources, UI.
- androidMain/desktopMain: platform specifics (DB driver, logger).
- SQLDelight schema: PriceIntelligence.sq.
- Tests: commonTest (shared), run on both targets.

## 3. File-by-file findings

### App.kt
- Uses defaultSearchService (both sources). Good.
- Removed synthetic "Nokia 105" insert. Good.
- No splash skip; 800ms delay. Minor.
- LocalSearchService typed as SearchService. Good.

### Connectors
- DigikalaConnector: honest UA, search 200, details 403 → Blocked. Good.
- TechnolifeConnector: OkHttp desktop, __NEXT_DATA__ parse. Good.
- Connector framework (rate limit, retry, circuit breaker) present and tested.

### Normalization (Normalizer.kt)
- Digits, ي/ك, tatweel, ZWNJ now handled.
- Brand aliases present.
- extractSpecs for mobile phones. Good.
- cleanTitle removes noise. Good.

### Validation (Validation.kt)
- globalSeen bug fixed by callers using emptySet. But globalSeen field still exists; default validate(raw) uses it. Risk: any caller using default gets stateful behavior. Recommend remove globalSeen or make validate require seenKeys.

### Search (ScanManager, SearchService)
- Flow-based scan, cancel, timeout, batching, maxPages. Good.
- fetchProductDetails called for every result (wasteful for Digikala 403). Consider skipping details when source is Blocked.
- ValidatedCandidate now Serializable with thumbnailUrl.

### Matching (PriceComparison, ProductMatcher, TextSimilarity)
- Exact/Probable/Unknown levels. Good.
- match_pairs.csv (owner) still missing → S5 not fully verified.

### UI (SearchScreens, Screens, AppShell)
- SearchScreens: search, progress, results, comparison, sort, ProductPage. Good.
- Screens.kt: 20 screens, most are EmptyState placeholders. Only Dashboard, Search, SearchResults, Settings, Sources have real content. Dead weight.
- AppShell: bottom nav 5 items; navigation when handles all 20 screens. Placeholder screens reachable only via direct state (not in nav). Minor.
- ProductDetailsScreen, StoreComparisonScreen, etc. are placeholders.

### Settings (Settings.kt, SqlDelightSettingsStore)
- Key-value store. Good.
- ScanResultPersistence uses JSON in settings. Good.

### Dashboard (DashboardService)
- Reads from DB. Good.

### Sources (Source.kt, SourcesScreen)
- 6 statuses. Good.

### Database
- AppDatabaseWrapper wraps driver. Good.
- SQLDelight schema. verifyMigrations enabled. 1.sqm empty. Good.
- No DB-backed scan result table; persistence is settings JSON.

### Desktop/Android entry
- Main.kt: creates DB, opens window. Good.
- MainActivity: companion instance. Good.

## 4. Inconsistencies

1. SearchScreens creates its own defaultSearchService() instead of using LocalSearchService provided by App. Two instances. Minor.
2. AppShell bottom nav labels in Persian; Screen enum labels mixed.
3. Many placeholder screens reference DB directly (PriceHistoryScreen) — inconsistent with service layer.
4. DigikalaSearchService (old) still exists alongside ScanSearchService. App now uses defaultSearchService. Old class may be dead code.

## 5. Missing / incomplete

1. S5 match_pairs.csv (owner).
2. S7 Digikala details fixture (Blocked).
3. S14.4 design system (fonts, 8 polished pages).
4. S14.5 acceptance doc + S14_REPORT.
5. ErrorCenterScreen is placeholder.
6. Watchlist/Alerts/SmartCart/Monitoring/ScanJobs screens are placeholders.
7. Image loading (no Coil/Ktor dependency) → ProductPage no image.
8. Background polling for alerts.
9. DB-backed scan result table.

## 6. Limitations

- Digikala details 403 (Blocked) — cannot get seller/stock for Digikala.
- Anti-bot: honest UA, rate limits; no bypass.
- Hot reload broken (missing dependency).
- WiX/MSI not available (environment).
- Persian font file not bundled.

## 7. Development suggestions (priority)

High:
- Remove dead placeholder screens or mark as "coming soon"; reduce nav to working 5.
- Delete dead DigikalaSearchService if unused.
- Skip details fetch for Blocked sources to save requests.
- Remove globalSeen stateful field; require seenKeys param.
- Add DB table for scan results (ScanRun/ScanItem) + migration.

Medium:
- Add third source adapter.
- Normalization: brand synonyms expansion, unit conversion.
- ProductPage with image (add Ktor client image loader or Coil).
- ErrorCenterScreen with structured log.
- Alerts polling.

Low:
- Design system, font, MSI, hot reload, AGP 9 migration.

## 8. Test status

- desktopTest: 135 tests, 0 failures.
- android unit tests: 135, 0 failures.
- assembleDebug: green.
- desktopJar: green.
- packageDistribution: fails (WiX missing, environment).
# Remediation & Upgrade Spec — PRICE INTELLIGENCE

Machine-readable task list for an agent. Execute tasks in priority order. Each task has: ID, priority, files, action, acceptance criteria, verification command.

## P0 — Must fix (build/runtime correctness)

### T01: Remove globalSeen stateful dedup (DONE)
- Files: core/normalization/Validation.kt, ValidationTest.kt
- Status: done. validate(raw) uses raw.seenKeys. No global state.

### T02: Delete dead DigikalaSearchService (DONE)
- Status: done.

### T03: Skip details fetch for blocked sources (DONE)
- Files: core/search/ScanManager.kt
- Status: done. Sets detailsBlocked on 403.

### T04: Fix App.kt synthetic data (DONE)
- Status: done.

### T05: Normalizer ZWNJ (DONE)
- Status: done.

## P1 — High value

### T06: Add DB table for scan results
- Files: PriceIntelligence.sq, composeApp build (verifyMigrations), ScanManager.kt, new ScanResultRepository.kt
- Action: Add tables ScanRun(id, query, startedAt, status) and ScanItem(id, runId, sourceId, title, url, priceMinor, currency, thumbnailUrl). Write migration 2.sqm. Persist each scan in ScanManager via repository. Load last run on startup.
- Acceptance: After restart, last scan items visible.
- Verify: new desktopTest ScanPersistenceDbTest green.

### T07: Image loading in ProductPage
- Files: build.gradle.kts, libs.versions.toml, ui/SearchScreens.kt
- Action: Add coil3-compose dependency (io.coil-kt.coil3:coil-compose). Use AsyncImage in ProductPage when thumbnailUrl present. Ensure offline resolution works; if not, vendor jar.
- Acceptance: ProductPage shows image when url present.
- Verify: assembleDebug green.

### T08: ErrorCenterScreen with structured log
- Files: ui/Screens.kt (or new ErrorCenterScreen.kt), core/Logger.kt
- Action: Add in-memory ErrorLog (singleton) capturing connector errors with timestamp/source/message. ErrorCenterScreen lists them with copy button.
- Acceptance: Errors visible after failed scan.
- Verify: manual + unit test for ErrorLog.

### T09: Watchlist/Alerts functional
- Files: ui/Screens.kt, core/monitoring/*, DashboardService
- Action: WatchlistScreen reads watchlist table; add/remove via button. AlertsScreen shows triggered alerts.
- Acceptance: Add product to watchlist persists in DB.
- Verify: desktopTest.

## P2 — Medium

### T10: Third price source adapter
- Files: new connectors/<source>/<Source>Connector.kt, SearchService.kt defaultSearchService
- Action: Follow TechnolifeConnector pattern. Add to default services list. Add snapshot test.
- Acceptance: Search returns results from 3 sources.

### T11: Normalization improvements
- Files: core/normalization/Normalizer.kt
- Action: Expand brandAliases (technolife brands). Add unit conversion (Toman→Rial already). Add model synonym map.
- Acceptance: NormalizerTest still green + new cases.

### T12: S5 matching verification
- Requires owner: match_pairs.csv
- Action: Once provided, add test reading CSV and asserting MatchLevel.

### T13: SmartCartScreen
- Files: ui/Screens.kt, core/intelligence/SmartCart.kt
- Action: Multi-product cheapest comparison UI.

## P3 — Low / environment

### T14: Design system (S14.4)
- Files: ui/theme/*, new ui/designsystem/*
- Action: DESIGN_SYSTEM.md, Vazirmatn font (OFL file needed), 8 polished pages, accessibility.

### T15: WiX/MSI (environment)
- Action: Install WiX, run packageDistribution.

### T16: Hot reload (dependency)
- Action: Resolve composeHotReloadDevTools runtime 1.11.2.

### T17: AGP 9 KMP migration (ED-019)
- Files: androidApp build.gradle.kts
- Action: Migrate to AGP 9 KMP plugin.

## P4 — Docs

### T18: S14.5 acceptance doc
- Files: docs/testing/ACCEPTANCE_MVP.md, S14_REPORT.md
- Action: Page/action/service/test table.

### T19: Update PROJECT_STATUS.md metrics
- Action: Verified-E2E counts.

## Verification commands

- allTests: `JAVA_HOME=... ./gradlew :composeApp:allTests --no-daemon`
- android: `./gradlew :composeApp:assembleDebug --no-daemon`
- desktop jar: `./gradlew :composeApp:desktopJar --no-daemon`

## Constraints

- No synthetic data in production paths.
- Honest UA, robots.txt, rate limits.
- No secrets in repo.
- Small commits on feature branch, no merge to main without review.
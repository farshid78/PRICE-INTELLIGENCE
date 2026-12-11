# PROJECT_STATUS.md

## وضعیت کلی پروژه

- نام: PRICE INTELLIGENCE (قیمت‌یاب).
- فاز فعلی: S1 — ممیزی فقط‌خواندنی (شاخه docs/s1-audit). PHASE 00–14 پیش‌تر در main ادغام شده‌اند.
- کد محصول: ۱۵ فاز (00–14) نوشته شد و در `main` است.
- شاخه اصلی: `main`.
- آخرین بررسی: 2026-12-11.
- CI: GitHub Actions روی `main` سبز است (Android build + 65 تست، Desktop build + تست).

---

## وضعیت ماژول‌ها

| ماژول | وضعیت | توضیح |
|---|---|---|
| Repository baseline | Done | README.md + commit اولیه |
| Git sync با workspace | Done | مخزن clone و همگام شد |
| Engineering foundation | Done | فایل‌های حافظه و زیرساخت (PR #1) |
| Architecture docs | Done | ARCHITECTURE.md، COMPATIBILITY_MATRIX.md، MODULE_CONTRACTS.md (PHASE 01) |
| KMP foundation (Android + Desktop) | Done | composeApp module, App shell, theme, navigation, shared PriceCalculator (PHASE 02) |
| CI/CD | Done | ci.yml، ci-build-test.yml، release-build.yml |
| Database design | Done | SQLDelight schema (15 entities + catalog), repositories, mappers, driver factory, maintenance (PHASE 03) |
| Catalog & Taxonomy | Done | Domain entities, Normalizer, CategoryEngine, AttributeEngine, catalog schema (PHASE 04) |
| Connector Framework | Done | StoreConnector interface, status, models, errors, FakeConnector, Retry/RateLimiter/CircuitBreaker, tests (PHASE 05) |
| Store Integrations | Done | DigikalaConnector (public endpoint), parser regression test, feasibility doc (PHASE 06) |
| Product Matching | Done | Multi-stage matcher, MatchStatus, MatchDecisionLog, TextSimilarity, tests (PHASE 07) |
| Search & Comparison | Done | SearchEngine, ComparisonEngine, Freshness, UrlValidator, models, tests (PHASE 08) |
| Price Intelligence | Done | PriceStatsCalculator, DiscountAnalyzer, verdicts, tests (PHASE 09) |
| Monitoring & Alerts | Done | WatchlistItem, AlertEvaluator, AlertDeduplicator, JobManager, tests (PHASE 10) |
| UI & Product Integration | Done | 20 screens, theme (Deep Navy/Electric Blue/Teal), nav, loading/empty/error states (PHASE 11) |
| Advanced Intelligence | Done | DealRadar, SimilarProducts, SmartSearchParser, SellerIntelligence, SmartCart, MarketTrends, PriceForecast, tests (PHASE 12) |
| System Audit & QA | Done | Audit report, code/security/data quality review (PHASE 13) |
| Final Release | Done | CI/release workflows، release notes (PHASE 14). PR #16 merged. |
| Connectors (منابع قیمت) | Done | Digikala (endpoint عمومی) + FakeConnector |
| Testing strategy | Done | تست‌های unit در commonTest برای همه ماژول‌ها |
| Engineering tooling | Done | TOOLS_AND_SKILLS.md |
| Product: UI | Done | 20 صفحه Compose (PHASE 11) |
| Product: Backend/API | Done | Connector framework + Digikala (PHASE 05–06) |
| Product: Data storage | Done | SQLDelight schema (PHASE 03) |
| Product: Price matching | Done | ProductMatcher + PriceIntelligence (PHASE 07–09) |

---

## وضعیت‌های مجاز

- `Done`: کامل و قابل استفاده.
- `In progress`: در حال انجام.
- `Not started`: شروع نشده.
- `Blocked`: مسدود (دلیل در ستون توضیح).
- `Deprecated`: منسوخ.

---

## یادداشت‌ها

- تا زمانی که فاز Foundation کامل نشده، هیچ ماژول محصول شروع نمی‌شود.
- هر ماژول جدید باید در این جدول اضافه شود.
- تغییر وضعیت باید با commit و به‌روزرسانی `AGENT_STATE.md` همراه باشد.
- Skills مرتبط: `gheymat-project-audit` برای ممیزی جامع مخزن.

---

*آخرین به‌روزرسانی: 2026-12-11 (S1 audit)*

## یادداشت S1

- ممیزی فقط‌خواندنی انجام شد؛ هیچ کد محصولی تغییر نکرد.
- جزئیات در `docs/engineering/AUDIT_S1.md`.
- وضعیت ماژول‌ها در جدول بالا از گزارش قبلی است؛ بازبینی دقیق در S1+ انجام می‌شود.

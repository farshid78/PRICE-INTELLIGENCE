# PROJECT_STATUS.md

## وضعیت کلی پروژه

- نام: PRICE INTELLIGENCE (قیمت‌یاب).
- فاز فعلی: Foundation / آماده‌سازی زیرساخت مهندسی.
- کد محصول: هنوز شروع نشده است.
- شاخه اصلی: `main`.
- آخرین بررسی: 2026-12-10.

---

## وضعیت ماژول‌ها

| ماژول | وضعیت | توضیح |
|---|---|---|
| Repository baseline | Done | README.md + commit اولیه |
| Git sync با workspace | Done | مخزن clone و همگام شد |
| Engineering foundation | Done | فایل‌های حافظه و زیرساخت (PR #1) |
| Architecture docs | Done | ARCHITECTURE.md، COMPATIBILITY_MATRIX.md، MODULE_CONTRACTS.md (PHASE 01) |
| KMP foundation (Android + Desktop) | In progress | composeApp module, App shell, theme, navigation, shared PriceCalculator (PHASE 02) |
| CI/CD | In progress | .github/workflows/ci.yml (Android + Desktop) (PHASE 02) |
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
| Final Release | In progress | CI/release workflows, release notes (PHASE 14) |
| Connectors (منابع قیمت) | Not started | پوشه آماده، محتوا ندارد |
| Testing strategy | Not started | پوشه آماده، محتوا ندارد |
| Engineering tooling | Done | TOOLS_AND_SKILLS.md |
| CI/CD | Not started | تصمیم‌گیری نشده |
| Product: UI | Not started | — |
| Product: Backend/API | Not started | — |
| Product: Data storage | Not started | — |
| Product: Price matching | Not started | — |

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

*آخرین به‌روزرسانی: 2026-12-10*

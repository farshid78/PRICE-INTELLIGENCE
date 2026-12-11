# PROJECT_STATUS.md

## وضعیت کلی پروژه

- نام: PRICE INTELLIGENCE (قیمت‌یاب).
- فاز فعلی: S14 — بازسازی واقعی (شاخه feature/s14-reality-rebuild).
- کد محصول: S1–S13 انجام شد ولی بسیاری «Done» یعنی fixture-only بوده‌اند؛ S14 در حال اجرا.
- شاخه اصلی کار: `feature/s14-reality-rebuild` (backup: `backup/pre-s14-20261211`).
- آخرین بررسی: 2026-12-11.
- CI: GitHub Actions روی `main` سبز است (Android build + 133 تست، Desktop build + 133 تست).

---

## مقیاس وضعیت (S14)

- `Verified-E2E`: اجرای واقعی روی Desktop و Android با مدرک.
- `Fixture-only`: فقط تست واحد روی fixture سبز.
- `Broken`: اجرا شده و کار نمی‌کند.
- `Missing`: پیاده نشده.

## وضعیت ماژول‌ها (S14)

| ماژول | وضعیت | توضیح |
|---|---|---|
| Repository baseline | Verified-E2E | git clone + build سبز |
| Connector Framework | Fixture-only | FakeStoreConnector در commonTest |
| Digikala connector | Fixture-only | Search سبز روی fixture؛ real run سبز (2026-12-11) |
| Technolife connector | Fixture-only | snapshot سبز؛ real run سبز (2026-12-11) |
| Normalization | Fixture-only | 20 تست سبز |
| Validation | Fixture-only | 11 تست سبز |
| Matching (S5) | Missing | match_pairs.csv وجود ندارد |
| PriceComparison (S6) | Fixture-only | 10 تست سبز |
| ScanManager (S8a) | Fixture-only | 3 تست سبز |
| S8b DB persistence | Missing | ذخیره‌سازی نتایج انجام نشده |
| UI Search/Results | Broken | مالک: جست‌وجو چیزی پیدا نمی‌کند |
| UI Sources | Broken | — |
| Settings/ Dashboard | Broken | داشبورد از DB خالی می‌خواند |
| SQLDelight migration | Fixture-only | 1.sqm (no-op) |
| Logger | Fixture-only | ConsoleLogger + LogcatLogger |
| Desktop Hot Reload | Broken | وابستگی ناموجود (runtime 1.11.2) |
| AGP 9 KMP warning | Broken | نیاز به مهاجرت androidApp (ED-019 پیشنهادی) |

---

## وضعیت‌های مجاز

- `Verified-E2E`, `Fixture-only`, `Broken`, `Missing`.

---

## یادداشت‌ها

- Done قبلی = Fixture-only تا اثبات واقعی.
- Push ممنوع؛ مالک Push/PR را انجام می‌دهد.
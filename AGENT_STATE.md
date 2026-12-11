# AGENT_STATE.md

## قالب دائمی Checkpoint

این فایل برای ثبت وضعیت فعلی کار و ادامه کار پس از توقف (حتی پس از چند روز) استفاده می‌شود.
در پایان هر مرحله، یک Checkpoint جدید اضافه کن.

---

## وضعیت فعلی

### فاز
S14 — بازسازی واقعی (شاخه feature/s14-reality-rebuild).

### آخرین Checkpoint
- شناسه: CP-020
- تاریخ: 2026-12-11
- شاخه: feature/s14-reality-rebuild
- Commit: uncommitted (S14.0)
- خلاصه: S14.0: backup شاخه backup/pre-s14-20261211، PROJECT_STATUS با مقیاس جدید، AGENT_STATE هماهنگ شد.

### دستورهای Build/Test (از ci.yml)
- TEST_CMD: `./gradlew :composeApp:allTests --no-daemon`
- BUILD_DESKTOP_CMD: `.\gradlew.bat :composeApp:packageDistributionForCurrentOS --no-daemon`
- BUILD_ANDROID_CMD: `./gradlew :composeApp:assembleDebug --no-daemon`
- (CI Android: `./gradlew :composeApp:allTests :composeApp:assembleDebug --no-daemon`)

### اصلاحات بعد از merge (برای اولین Build سبز)
- CI: حذف workflow تکراری که با concurrency group یکسان اجرای دیگری را لغو می‌کرد؛ نصب SDK با sdkmanager از ANDROID_HOME؛ چشمی اجرایی `gradlew`.
- Gradle 9.6.0 و AGP 9.3.1: افزودن `android.builtInKotlin=false` و `android.newDsl=false` در gradle.properties.
- compileSdk به `release(37) { minorApiLevel = 1 }` تغییر کرد (پیش‌نیاز Compose MP 1.13).
- کد: Mappers با alias روی کلاس‌های تولیدشده، `priceIntelligenceQueries` در Repository، امضای `executeQuery`/`Schema.create` در SQLDelight 2.4، حذف icon از Manifest، اصلاح دو تست.

### کار انجام‌شده
- بررسی ساختار فعلی Repository (فقط README.md).
- خواندن README و تمام فایل‌های موجود.
- بررسی وضعیت Git و شاخه (main، تمیز).
- همگام‌سازی workspace با شاخه main.
- شناسایی ابزارها و Skills (نتیجه در docs/engineering/TOOLS_AND_SKILLS.md).
- ایجاد ساختار docs و زیرپوشه‌ها.
- ایجاد فایل‌های زیرساخت: AGENTS.md، AGENT_STATE.md، PROJECT_STATUS.md، WORK_QUEUE.md، ENGINEERING_DECISIONS.md، docs/MASTER_PROMPT.md، docs/engineering/TOOLS_AND_SKILLS.md.

### کار در حال انجام
- هیچ. همه فازها در `main` ادغام شدند.

### اقدام بعدی
1. بازبینی S8a توسط مالک.
2. S8b (دیتابیس) فقط پس از تأیید مالک.
3. قرار دادن match_pairs.csv توسط مالک برای S5 (Blocked).
4. قرار دادن پاسخ‌های واقعی جزئیات در fixtures/ توسط مالک (Blocked).

### مسدودکننده‌ها (Blockers)
- هیچ.

### یادداشت محیط
- OS: Windows 10/11 (Git Bash).
- Git: 2.56.0.
- Node: v26.3.0 / npm 12.2.2.
- Python: 3.14.7 (py)؛ pip 26.3.
- Bun: 1.4.2.
- Go: 1.26.3.
- pytest: 8.3.4.
- gh CLI: نصب نیست.
- Java: نصب نیست.
- .NET SDK: نصب نیست.
- Rust/Cargo: نصب نیست.
- pnpm/yarn: نصب نیست.

---

## Checkpoint Log

| # | تاریخ | شاخه | Commit | خلاصه |
|---|---|---|---|---|
| CP-001 | 2026-12-10 | chore/project-foundation | f803c7e | آماده‌سازی زیرساخت مهندسی و حافظه دائمی |
| CP-002 | 2026-12-10 | main | e24ed3c | PHASE 0 audit؛ PR #1 merged؛ main sync؛ MASTER_PROMPT کامل |
| CP-003 | 2026-12-10 | feat/phase-01-architecture | d6cdb6f | PHASE 01 معماری نهایی؛ ADRها؛ ماتریس سازگاری |
| CP-004 | 2026-12-10 | release/phase-14-final-release | c379da9 | PHASE 02..14 اجرا و PRهای #3..#16 ایجاد شد (بدون merge) |
| CP-005 | 2026-12-11 | main | 8d8cffe | merge PRهای #2..#16 به main؛ کل پروژه روی main قابل مشاهده است |
| CP-006 | 2026-12-11 | main | 1d3c59f | اولین Build و Test سبز در GitHub Actions (Android + Desktop، 65 تست) |
| CP-007 | 2026-12-11 | docs/s1-audit | 896a8b6 | S1 ممیزی فقط‌خواندنی: 130 تست سبز، Digikala Search واقعی موفق، JDK 17 نصب |
| CP-008 | 2026-12-11 | feature/s2-money | uncommitted | S2 پول: money path Long/ریال؛ 73+73 تست سبز; grep Double/Float خالی |
| CP-009 | 2026-12-11 | feature/s3-normalization | uncommitted | S3 نرمال‌سازی: Normalizer گسترش؛ 93+93 تست سبز |
| CP-010 | 2026-12-11 | feature/s4-validation | uncommitted | S4 اعتبارسنجی: Validation؛ 104+104 تست سبز |
| CP-011 | 2026-12-11 | feature/s6-compare | uncommitted | S6 مقایسه: PriceComparator؛ 114+114 تست سبز |
| CP-012 | 2026-12-11 | feature/s7-digikala | uncommitted | S7 Digikala: Search واقعی 20 نتیجه; snapshot سبز; details 403 Blocked |
| CP-013 | 2026-12-11 | feature/s8-scan | uncommitted | S8a ScanManager; 119+119 تست سبز; BUILD_DESKTOP WiX Blocked |
| CP-014 | 2026-12-11 | feature/s9-ui-search | uncommitted | S9 UI; 122+122 تست سبز; BUILD_DESKTOP WiX Blocked |
| CP-015 | 2026-12-11 | feature/s10-ui-sources | uncommitted | S10 UI; 128+128 تست سبز; BUILD_DESKTOP WiX Blocked |
| CP-016 | 2026-12-11 | feature/s11-settings-dashboard | uncommitted | S11; 129+129 تست سبز; BUILD_DESKTOP WiX Blocked |
| CP-017 | 2026-12-11 | feature/s12-source2 | uncommitted | S12 Technolife: snapshot سبز (20+30 نتیجه)، ثبت در defaultSourceService/defaultSearchService |
| CP-018 | 2026-12-11 | docs/s13-acceptance | uncommitted | S13 آزمون پذیرش MVP: docs/testing/ACCEPTANCE_MVP.md؛ TEST_CMD 132+132 سبز |

---

## قالب Checkpoint جدید

برای ثبت Checkpoint جدید، از قالب زیر استفاده کن:

```
### Checkpoint CP-XXX
- شناسه:
- تاریخ:
- شاخه:
- Commit:
- فاز:
- کار انجام‌شده:
  - ...
- کار در حال انجام:
  - ...
- اقدام بعدی:
  1. ...
- مسدودکننده‌ها:
  - ...
- یادداشت محیط:
  - ...
```

### قوانین به‌روزرسانی
1. هرگز Checkpoint قبلی را حذف نکن؛ فقط اضافه کن.
2. وضعیت فعلی را همیشه در بالای فایل نگه دار.
3. Commit hash را پس از commit واقعی پر کن.
4. اگر کار متوقف شد، "کار در حال انجام" و "اقدام بعدی" را کامل بنویس تا ادامه کار ممکن باشد.

### Checkpoint CP-019
- تاریخ: 2026-12-11
- شاخه: docs/s13-acceptance
- وضعیت: uncommitted changes (بسیاری فایل‌های feature)
- commit آخر: 896a8b6
- تست‌ها: 132+132 سبز
- تغییرات این دور: Technolife desktop engine → OkHttp، verifyMigrations، LogcatLogger، UA صادقانه، gradle version حذف، migration 1.sqm.

### Checkpoint CP-020
- تاریخ: 2026-12-11
- شاخه: feature/s14-reality-rebuild
- Commit: 4dfa74f
- خلاصه: S14.0-14.2: backup, PROJECT_STATUS با مقیاس جدید, docs contradictions fix, funnel diagnosis, fix globalSeen bug. E2E_RealSearchTest سبز (50 نتیجه).
- موانع: UI redesign و S14.3-14.5 باقی ماند.
- گام بعدی: S14.3 vertical slice (پالایش، صفحه کالا، اسکن، ذخیره).

### Checkpoint CP-021
- تاریخ: 2026-12-11
- شاخه: feature/s14-reality-rebuild
- خلاصه: رفع globalSeen stateful، حذف DigikalaSearchService مرده، skip details برای 403، ProductPage wired، Normalizer ZWNJ، FULL_AUDIT.md، jar+zip در ریشه.
- تست: allTests 135+135 سبز.

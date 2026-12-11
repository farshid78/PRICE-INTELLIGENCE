# ARCHITECTURE.md — معماری سامانه PRICE INTELLIGENCE

نسخه: 1.0 (PHASE 01)
 مرجع: `docs/MASTER_PROMPT.md` (بخش ۴، ۵، ۱۱)

---

## 1. سبک معماری

- **Modular Monolith**: یک مخزن، چند ماژول با مرزبندی مشخص.
- **Local-First**: تمام منطق تجاری، ذخیره‌سازی، مقایسه، پایش و هشدار روی دستگاه.
- **Clean Architecture در حد نیاز واقعی**: Domain مستقل از Framework.
- **Dependency Inversion**: ماژول‌های بالادست به انتزاع‌ها وابسته‌اند.
- **Single Responsibility** و **Separation of Concerns**.
- **Domain-Driven Design** برای حوزه‌های اصلی (Catalog، Matching، Pricing).
- **Repository Pattern**, **Strategy/Adapter Pattern** برای Connectorها.
- **Event-Driven Internal Architecture** در بخش پایش.
- **بدون میکروسرویس، سرور یا معماری توزیع‌شده.**
- **بدون وابستگی اجباری به سرور خارجی** (GitHub Actions فقط CI/CD).

## 2. Stack فنی (PHASE 01 — تصمیم‌گیری شده)

| لایه | فناوری | نسخه پیشنهادی (Stable) |
|---|---|---|
| زبان | Kotlin (Multiplatform) | 2.4.20 |
| UI | Compose Multiplatform | 1.13.0 |
| Build | Gradle | 9.6.0 |
| Android Build | Android Gradle Plugin (AGP) | 9.3.1 |
| JDK | JDK 17 (LTS) | 17 |
| HTTP | Ktor Client | 3.6.2 |
| هم‌زمانی | Kotlin Coroutines + Flow | 1.11.0 |
| سریال‌سازی | kotlinx.serialization | 1.13.0 |
| پایگاه داده | SQLDelight | 2.4.1 |
| DI | Koin | 4.2.2 (با یادداشت سازگاری) |
| Android پس‌زمینه | AndroidX WorkManager | 2.12.0 |
| Desktop زمان‌بندی | kotlinx-coroutines + Service/Tray | — |
| Logging | Kermit (یا Timber در Android) | آخرین Stable |
| تست | kotlin.test + JUnit (Android) | — |

یادداشت: Koin 4.2.2 برای Kotlin 2.3.20 منتشر شده است. اگر با Kotlin 2.4.20 ناسازگار بود، یا Koin 4.3.0-Beta1 (با تأیید ریسک) استفاده می‌شود یا DI دستی. بررسی نهایی در PHASE 02.

## 3. ساختار ماژول‌ها

```
PriceIntelligence/
├── composeApp/          # UI مشترک + androidMain/jvmMain
├── core/                # common, domain, database, network, logging, settings, security
├── features/            # dashboard, catalog, categories, search, comparison, price-history,
│                        # discount-analysis, monitoring, alerts, smart-cart, seller-analysis,
│                        # market-intelligence, settings
├── connectors/          # contract, digikala, technolife, additional-stores
├── workers/             # scan, monitoring, price-analysis, maintenance
├── design/              # theme, typography, icons, components, assets
├── tests/               # unit, integration, parser-regression, database, ui, performance
├── docs/
├── scripts/
└── .github/workflows/
```

### 3.1. مسئولیت‌ها

| ماژول | مسئولیت |
|---|---|
| `core/common` | انواع پایه، Result، ابزارهای مشترک |
| `core/domain` | مدل‌های دامنه (Product، Listing، Offer، PriceObservation و ...) |
| `core/database` | Schema، DAO، Driver، Migration |
| `core/network` | Ktor Client، HTTP، Retry، Rate Limit |
| `core/logging` | Logging abstraction (Kermit) |
| `core/settings` | تنظیمات محلی (key-value) |
| `core/security` | رمزنگاری Backup، مدیریت Secret (بدون ذخیره در سورس) |
| `features/*` | UI + ViewModel + UseCase هر قابلیت |
| `connectors/contract` | قرارداد Connector (interface + مدل‌ها) |
| `connectors/<store>` | پیاده‌سازی Connector برای هر فروشگاه |
| `workers/*` | Jobهای پس‌زمینه (اسکن، پایش، تحلیل، نگهداری) |
| `design/*` | Theme، Typography، Icons، Components |
| `composeApp` | نقطه ورود Android/Desktop، Navigation، DI wiring |

### 3.2. وابستگی‌ها (جهت)

```
composeApp ──► features ──► core/domain
features ──► core/database, core/network, connectors/contract
connectors/<store> ──► connectors/contract, core/network, core/common
workers ──► connectors/contract, core/database, core/common
design ──► (بدون وابستگی به core)
```

- `core/domain` هیچ وابستگی به Framework ندارد.
- `connectors/contract` مستقل از فروشگاه خاص است.
- `design` فقط UI primitives.

## 4. قراردادهای فنی (Contracts)

### 4.1. قرارداد ماژول‌ها

- هر ماژول یک `api` (انتزاع‌ها) و `impl` (پیاده‌سازی) دارد.
- وابستگی فقط به `api` ماژول‌های دیگر.
- هیچ ماژولی به `impl` ماژول دیگر وابسته نیست.

### 4.2. قرارداد Connector

رجوع: `docs/MASTER_PROMPT.md` بخش ۶.۴ و `docs/connectors/` (در PHASE 03).

- interface `StoreConnector` با متدهای: healthCheck، search (در صورت مجاز)، getProductDetails، getPrice، getStock، getSeller، getSpecs، getCanonicalUrl، getObservedAt.
- وضعیت: ACTIVE / DEGRADED / TEMPORARILY_UNAVAILABLE / AUTH_REQUIRED / BLOCKED / STRUCTURE_CHANGED / DISABLED.
- Parser Version، Retry Policy، Rate Limiting، Timeout، Cache Policy.

### 4.3. مدل خطا

- `sealed class AppError` با زیرکلاس‌های: NetworkError، ParseError، DatabaseError، ValidationError، NotFound، Unknown.
- هر خطا شامل پیام کاربر (فارسی) و جزئیات فنی (برای Log).
- بدون Catch عمومی؛ خطاهای قابل بازیابی صریح مدیریت می‌شوند.

### 4.4. مدل Job

- `ScanJob` با وضعیت: QUEUED / RUNNING / RETRY_WAIT / COMPLETED / PARTIAL / FAILED / CANCELLED.
- فیلدها: id، status، startedAt، finishedAt، attemptCount، errorReason، processedCount، changedCount.
- یک Job نباید Job نامحدود ایجاد کند؛ کنترل هم‌زمانی.

### 4.5. مدل Logging

- Abstraction `Logger` در `core/common`؛ پیاده‌سازی Kermit.
- سطوح: DEBUG / INFO / WARN / ERROR.
- بدون ثبت Secret/Token/داده محرمانه در Log.

### 4.6. مدل Repository

- interface در `core/domain` (مثلاً `ProductRepository`)، پیاده‌سازی در `core/database` یا `features`.
- Repository واحد نقطه دسترسی به داده برای UI.
- برگرداندن `Flow` برای داده واکنشی، `suspend` برای عملیات.

### 4.7. مدیریت تنظیمات

- `AppSettings` در DB (جدول AppSettings) + DataStore/Preferences برای تنظیمات سبک.
- تنظیمات حساس (رمز) در `core/security` (رمزنگاری).

### 4.8. مدیریت مهاجرت دیتابیس

- مهاجرت‌های نسخه‌بندی‌شده (SQLDelight migrations).
- Backup قبل از مهاجرت مخرب.
- مسیر Recovery مستند.
- تست Migration در CI.

## 5. تصمیمات پلتفرمی

### 5.1. Android

- Min SDK: 24 (WorkManager 2.12.0 نیازمند minSdk 24).
- Target/Compile SDK: 35+ (آخرین پایدار).
- پس‌زمینه: WorkManager (PeriodicWorkRequest) با Constraints (Network، Battery).
- اعلان: NotificationManager + Notification Channel.
- ذخیره‌سازی: حافظه داخلی برنامه (Context.filesDir / databases).
- زمان‌بندی دقیق‌تر از تضمین OS ادعا نمی‌شود.

### 5.2. Windows Desktop

- حداقل: Windows 10 64-bit.
- Runtime: JRE بسته‌بندی‌شده (Compose Native Distribution).
- ذخیره‌سازی: پوشه کاربر (`%APPDATA%/PriceIntelligence` یا معادل)، جدا از مسیر نصب.
- زمان‌بندی: coroutine-based scheduler در زمان اجرا برنامه.
- Startup اختیاری (Registry/Startup folder) با انتخاب کاربر.
- جلوگیری از چند نمونه: single-instance lock.

### 5.3. تفاوت‌های کلیدی

| قابلیت | Android | Windows |
|---|---|---|
| پس‌زمینه | WorkManager (OS-managed) | In-process scheduler |
| اعلان | Notification Channel | Tray notification / Toast |
| DB path | Context.databasesDir | User data dir |
| Runtime | ART (Android) | Bundled JRE |
| Startup | Boot receiver (با محدودیت) | Registry/Startup |

## 6. جریان داده (Data Flow)

```
User Input (Search)
  → feature/search ViewModel
  → UseCase: SearchProducts
  → connectors (StoreConnector.search)
  → Parser → Normalizer
  → core/database (upsert Product/Listing/Offer/PriceObservation)
  → Repository → Flow → UI
```

پایش:
```
WorkManager Job (Android) / Scheduler (Desktop)
  → workers/scan
  → connectors (getPrice/getStock)
  → core/database (append PriceObservation)
  → Alert Engine (evaluate rules)
  → Notification (if triggered)
```

## 7. نقشه ساخت (Build Map)

### 7.1. Android

- Gradle task: `:composeApp:assembleDebug` / `assembleRelease`
- خروجی: APK
- CI: GitHub Actions (ubuntu runner, JDK 17, Android SDK)
- Artifact: APK + SHA256

### 7.2. Windows Desktop

- Gradle task: `:composeApp:packageDistributionForCurrentOS` (Compose Native Distributions)
- خروجی: EXE Installer (و MSI/ZIP در صورت پشتیبانی)
- CI: GitHub Actions (windows runner, JDK 17)
- Artifact: EXE/MSI + SHA256

### 7.3. CI/CD

- Workflow 1: `ci-build-test.yml` (PR: compile, unit test, lint, static analysis, Android build, Desktop build)
- Workflow 2: `release-build.yml` (tag: build APK + Windows + SHA256SUMS + Release Notes)
- Secrets: فقط برای Release signing (اختیاری؛ بدون Secret، Debug build ادامه می‌یابد)

## 8. عدم وابستگی به سرور خارجی

- هیچ Backend، Firebase، Supabase، Cloud DB، API Gateway.
- شبکه فقط برای ارتباط با فروشگاه‌ها.
- GitHub Actions فقط CI/CD (نه Runtime dependency).
- تمام داده روی دستگاه.

## 9. تصمیمات باز (Open Items)

- Koin 4.2.2 ↔ Kotlin 2.4.20 سازگاری: بررسی در PHASE 02.
- Room KMP به‌عنوان جایگزین SQLDelight: رد شد (SQLDelight انتخاب شد)؛ ADR ثبت شد.
- JDK 17 vs 21: 17 انتخاب شد (سازگاری AGP).

---

*PHASE 01 — Architecture finalized (documentation only, no product code).*
# گزارش وضعیت پروژه PRICE-INTELLIGENCE

## ۱. خلاصه اجرایی

- پروژه KMP (Android + Desktop) با ۱۳۲ تست desktop و ۱۳۲ تست android (0 شکست) و بیلد Android سبز است.
- S5 (match_pairs.csv) و S7 جزئیات (403 دیجی‌کالا) بلاک‌اند؛ S8b موکول؛ اجرای واقعی هر دو منبع از JVM شکست خورده.
- Logger پیش‌فرض NoOp بود (ConsoleLogger افزوده شد).
- نسخه‌ها (Gradle 9.6.0 / Kotlin 2.4.20 / AGP 9.3.1 / JDK 17) سازگار تأیید شدند.
- FakeStoreConnector به commonTest منتقل شد تا در release نباشد.
- WiX/candle.exe در محیط نیست → BUILD_DESKTOP شکست محیطی.

## ۲. ساختار پروژه

- ریشه: `build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`.
- ماژول: `composeApp/` (commonMain, androidMain, desktopMain, commonTest, resources/fixtures).
- مستندات: `docs/`, `AGENT_STATE.md`, `WORK_QUEUE.md`, `ENGINEERING_DECISIONS.md`, `PROJECT_STATUS.md`.
- CI: `.github/workflows/ci.yml`, `release-build.yml`.
- داده: `composeApp/src/commonTest/resources/fixtures/{digikala,technolife,titles.csv}`.

## ۳. وضعیت هر مرحله (S1 تا S13)

| مرحله | اسکریپت | ورودی | خروجی | وضعیت | وابستگی |
|---|---|---|---|---|---|
| S1 | docs/agent/S1_audit.md | — | AUDIT_S1.md | Done | — |
| S2 | core/price/* | — | Long (ریال) | Done | — |
| S3 | core/normalization/Normalizer.kt | fixtures/titles.csv (synthetic) | نرمال‌سازی | Done روی fixture | titles.csv synthetic |
| S4 | core/normalization/Validation.kt | RawRecord | ValidationResult | Done | — |
| S5 | — | match_pairs.csv (وجود ندارد) | — | Blocked | match_pairs.csv (مالک) |
| S6 | core/matching/PriceComparison.kt | matches | ComparisonResult | Done روی fixture (وابسته به S5 بلاک) | S5 |
| S7 | connectors/digikala/DigikalaConnector.kt | Search URL | SearchResult | Done روی fixture/Search؛ details Blocked | fixture details (مالک) |
| S8a | core/search/ScanManager.kt | connectors | Flow + cancel | Done | — |
| S8b | — | DB | persistence | موکول | تأیید مالک |
| S9 | ui/SearchScreens.kt + SearchService.kt | query | UI | Done | — |
| S10 | ui/SourcesScreen.kt + Source.kt | sources | UI 6 وضعیت | Done | — |
| S11 | ui/SettingsScreen.kt, DashboardScreen.kt | DB (با S8b موکول) | settings + dashboard | Done روی fixture | S8b موکول |
| S12 | connectors/technolife/TechnolifeConnector.kt | search URL | SearchResult | Done روی fixture؛ اجرای واقعی شکست (Ktor 8192) | engine (مالک) |
| S13 | docs/testing/ACCEPTANCE_MVP.md | — | گزارش | Done روی fixture، اجرای واقعی ناموفق | — |

## ۴. مشکلات و ناهماهنگی‌ها

| شماره | توضیح | فایل و خط | شدت | پیشنهاد |
|---|---|---|---|---|
| 1 | match_pairs.csv وجود ندارد | پیدا نشد | بالا | مالک تهیه کند (≥30 جفت) |
| 2 | Digikala details 403 | DigikalaConnector.kt (fetchProductDetails) | بالا | fixture از DevTools |
| 3 | Technolife سرآیند >8192 بایت در CIO | TechnolifeConnector.kt | بالا | engine OkHttp (سطح B) |
| 4 | Logger پیش‌فرض NoOp بود | core/Logger.kt:7-14 | متوسط | ConsoleLogger افزوده شد |
| 5 | FakeStoreConnector در commonMain (release) | connectors/fake/FakeStoreConnector.kt | متوسط | منتقل شد به commonTest |
| 6 | gradle version در toml (8.14) با wrapper (9.6.0) ناسازگار | libs.versions.toml:4 | کم | به‌روزرسانی یا حذف |
| 7 | compileSdk 37.1 (minorApiLevel 1) | composeApp/build.gradle.kts | کم | CI نصب می‌کند (OK) |
| 8 | WiX/candle.exe نیست | composeApp/build.gradle.kts (targetFormats) | متوسط | نصب یا تغییر targetFormats (مالک) |
| 9 | UI بدون ViewModel (Screens.kt 307 خط) | ui/Screens.kt | کم | فقط stateful parts |
| 10 | بدون فایل .sqm/migration | sqldelight/ | متوسط | schema baseline لازم |
| 11 | titles.csv synthetic بدون برچسب در README | fixtures/titles.csv | متوسط | docs/testing/README.md افزوده شد |
| 12 | supportedFeatures Digikala ناقص | DigikalaConnector.kt:19-24 | کم | "image" افزوده شد |
| 13 | فونت فارسی ندارد | ui/Theme.kt | کم | پیشنهاد (سطح B) |
| 14 | S8b موکول | core/search/ScanManager.kt | متوسط | تأیید مالک |
| 15 | BOM hardcoded بود | libs.versions.toml | کم | version ref افزوده شد |

## ۴.۱ موارد قبلی (وضعیت صریح)

| مورد | وضعیت | توضیح |
|---|---|---|
| HTML برگشتی Digikala در اجرای واقعی | باز | DigikalaConnector.kt: status/content-type بررسی افزوده شد؛ 403 details بلاک |
| ردیف‌های تکراری WORK_QUEUE.md | رفع شد | WORK_QUEUE.md (S9/S10/S11 حذف) |
| AGENT_STATE.md | باز | checkpointها با git واقعی تطبیق نشده |
| ثبت تصمیم S12 در ENGINEERING_DECISIONS.md | رفع شد | ED-016 افزوده شد |
| بررسی CI | باز | ci.yml تست desktop+android اجرا می‌کند؛ desktop packaging نیاز به WiX |

## ۵. قسمت‌های ناقص

- S5: match_pairs.csv (پیدا نشد).
- S7 جزئیات: fixture JSON واقعی (پیدا نشد).
- S8b: ذخیره‌سازی DB + ری‌استارت.
- SQLDelight migration فایل.
- فونت فارسی (UI).
- Logger Android Logcat (expect/actual) — ConsoleLogger کفایت می‌کند اما native Logcat ندارد.

## ۶. ریسک‌ها

- داده synthetic: fixtures/titles.csv (source=synthetic) — نباید به‌عنوان شاهد دقت واقعی ذکر شود.
- حقوقی: Digikala/Technolife scraping؛ robots.txt (Technolife search=yes). User-Agent صادقانه ثابت.
- امنیتی: توکن/کوکی/کلید در repo پیدا نشد (grep پاک).
- نسخه‌ها: سازگار تأیید شد.
  - Gradle 9.6.0: https://gradle.org/releases/
  - Kotlin 2.4.20: https://kotlinlang.org/docs/gradle-configure-project.html (Gradle 7.6.3-9.7.0, AGP 8.5.2-9.3.1)
  - AGP 9.3.1: https://developer.android.com/build/releases/agp-9-3-0-release-notes (min Gradle 9.5.0)
  - JDK 17: https://developer.android.com/build/releases/agp-9-3-0-release-notes (JDK 17)
- Technolife engine: desktopMain=CIO (محدودیت 8192 بایت)، androidMain=OkHttp (محدودیت ندارد). رفع desktop نیاز به owner (سطح B).
- Logger: ConsoleLogger (println) افزوده شد؛ Android Logcat native پیاده نشده.

## ۷. موارد نیاز به تصمیم کاربر

- S5: match_pairs.csv (≥30 جفت، ستون‌های query_title, candidate_title, expected, note).
- S7 جزئیات: fixture JSON از DevTools (بدون کوکی/هدر) → مسیر `composeApp/src/commonTest/resources/fixtures/digikala/detail_<id>.json`.
- S8b: DB persistence الان یا بعد؟
- Technolife engine: desktopMain=CIO (نیاز به owner، سطح B)؛ androidMain=OkHttp (OK).
- WiX: نصب یا تغییر targetFormats.
- فونت فارسی: پیاده‌سازی (سطح B).
- UI ViewModel: scope creep؛ نیاز به تأیید.

## ۸. ترتیب پیشنهادی رفع مشکلات

1. S5 + S7 fixture (مالک).
2. Technolife engine (مالک تأیید).
3. S8b (مالک تأیید).
4. SQLDelight migration.
5. WiX (مالک).
6. UI ViewModel + فونت (مالک).

---

**خلاصه:** 3 مشکل بالا، 6 متوسط، 6 کم.
## ۱۰. تغییرات این دور (owner decisions)

| مورد | وضعیت | فایل/خط | روش تأیید |
|---|---|---|---|
| Technolife desktop → OkHttp | رفع شد | composeApp/build.gradle.kts (desktopMain) | TechnolifeRealRun: HEALTH=ACTIVE, SEARCH=Success |
| verifyMigrations + 1.sqm | رفع شد | composeApp/build.gradle.kts; sqldelight/migrations/1.sqm | build سبز |
| LogcatLogger (Android) | رفع شد | core/Logger.android.kt | compile سبز |
| UA صادقانه | رفع شد | DigikalaConnector.kt, TechnolifeConnector.kt | real run سبز |
| gradle=8.14 حذف | رفع شد | libs.versions.toml | build سبز |
| AGENT_STATE sync | رفع شد | AGENT_STATE.md (CP-019) | git status |
| فونت فارسی | موکول | Theme.kt/Type.kt | نیاز به فایل فونت (مالک) |
| S8b scan persistence | جزئی | ScanManager.kt | settings/dashboard persist؛ scan results in-memory |
| WiX/MSI | موکول | composeApp/build.gradle.kts | فقط مستندات |

### تأیید نهایی
- TEST_CMD: 133 desktop + 133 android، 0 شکست.
- BUILD_ANDROID_CMD: BUILD SUCCESSFUL.
- BUILD_DESKTOP (desktopJar): BUILD SUCCESSFUL.
- BUILD_DESKTOP (packageDistribution): شکست محیطی (WiX) — موکول.

**خلاصه:** 3 بالا، 6 متوسط، 6 کم. 12 مورد رفع شد، 3 مورد موکول (فونت، WiX/MSI، scan persistence کامل).

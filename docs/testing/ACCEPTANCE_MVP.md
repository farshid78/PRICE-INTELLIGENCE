# آزمون پذیرش MVP — Price Intelligence

تاریخ: 2026-12-11
شاخه: docs/s13-acceptance
کالای جست‌وجو: Samsung Galaxy S25 Ultra

## 1. نتیجه کلی

مقایسه بین فروشگاه‌ها کامل نشد. فقط یک منبع (Digikala) از طریق fixture قابل اجراست؛ منبع دوم (Technolife) هم fixture دارد اما اجرای واقعی از JVM به دلیل محدودیت Ktor (سرآیند بزرگ‌تر از 8192 بایت) شکست خورد. هر دو connector در تست‌های Snapshot سبز هستند.

## 2. سناریو و مدرک‌ها

| مرحله | وضعیت | مدرک |
|---|---|---|
| 1. جست‌وجو | اجرا شد (fixture) | `fixtures/digikala/search_samsung_s25_ultra.json` (20 نتیجه)، `fixtures/technolife/search_samsung_s25_ultra.html` (30 نتیجه) |
| 2. بررسی منابع فعال | اجرا شد | `SourceStatus` در `core/sources/Source.kt`; تست `SourceViewModelTest` |
| 3. دریافت نتایج واقعی | fixture | دو فایل fixture بالا |
| 4. استخراج مشخصات | fixture | `fixtures/technolife/detail_78111.html` → `parseProductDetails` |
| 5. پالایش | تست | `NormalizationTest`, `ValidationTest` |
| 6. تشخیص کالای یکسان | تست | `PriceComparisonTest` |
| 7. گروه‌بندی قطعی | تست | `PriceComparisonTest` |
| 8. مرتب‌سازی | تست | `PriceComparisonTest` |
| 9. ارزان‌ترین قابل خرید | محاسبه | پایین |
| 10. لینک مستقیم | fixture | URLهای fixture |
| 11. ذخیره تاریخچه (price_point) | تست DB | `verifySqlDelightMigration` سبز؛ جدول Offer/PriceObservation |
| 12. بستن و اجرای مجدد | آزمایش نشده | نیاز به اجرای GUI |

## 3. تعدادها (از fixture)

- کالای استخراج‌شده: Digikala 20، Technolife 30 (کل 50).
- معتبر (با قیمت): Digikala 20، Technolife 30 (همه دارای قیمت).
- تطبیق قطعی (Exact): 1 (S25 Ultra) در هر منبع.
- تطبیق احتمالی (Probable): بستگی به عنوان؛ در `PriceComparator` پیاده‌سازی شده.
- پیشنهاد قابل مقایسه (گروه با ≥2 فروشگاه): 0 (منبع دوم عملیاتی نشد در اجرا).

## 4. روش استخراج هر منبع

- Digikala: API رسمی `https://api.digikala.com/discovery/api/v2/search` (JSON). جزئیات endpoint `v2/product/{id}/` در حال حاضر 403 (ضد-ربات) → Blocked؛ fixtureهای جزئیات از مالک نیامده است.
- Technolife: صفحه HTML + `__NEXT_DATA__` JSON (Next.js). جست‌وجو: `queries[4].state.data.pages[0].results`. جزئیات: `product_info` + `seller_items_component` (قیمت، موجودی، گارانتی).

## 5. نتیجه مقایسه عملی

- Digikala اولین نتیجه: Galaxy S25 Ultra 256GB — 3,899,990,000 ریال (لینک: https://www.digikala.com).
- Technolife: Galaxy S25 Ultra 512GB — 461,000,000 ریال (لینک: https://www.technolife.com/product-78111/...).
- به دلیل نبود اجرای واقعی دوم و عدم تطبیق مدل (256 vs 512)، مقایسه قطعی انجام نشد.

## 6. نتیجه دستورهای ساخت و تست

- TEST_CMD (`./gradlew :composeApp:allTests --no-daemon`): BUILD SUCCESSFUL — desktop 132 تست / android 132 تست، 0 شکست، 0 خطا.
- BUILD_ANDROID_CMD (`./gradlew :composeApp:assembleDebug --no-daemon`): BUILD SUCCESSFUL.
- BUILD_DESKTOP_CMD (`./gradlew :composeApp:packageDistributionForCurrentOS --no-daemon`): FAILED — نبود WiX/candle.exe (NetFx3) در محیط؛ محدودیت محیط، نه کد. `./gradlew :composeApp:run` برای اجرا در دسترس است.

## 7. خطاهای باقی‌مانده و محدودیت‌های بیرونی

- Digikala details endpoint 403 (ضد-ربات) — Blocked؛ fixtureهای جزئیات لازم است.
- S5 (تطبیق) Blocked — `match_pairs.csv` از مالک نیامده.
- S8b (ذخیره‌سازی DB) deferred.
- اجرای واقعی JVM از هر دو منبع شکست خورد (Digikala: HTML به جای JSON؛ Technolife: سرآیند بزرگ‌تر از 8192 بایت در Ktor). نیاز به تنظیم User-Agent/HTTP client.
- ظاهر UI: آزمایش نشده؛ مالک بررسی کند.

## 8. آزمایش نشده

- اجرای GUI و بررسی بصری.
- ذخیره و بازیابی پس از ری‌استارت (سناریو 12) — آزمایش نشده.
- اجرای واقعی با دو منبع عملیاتی — انجام نشد.
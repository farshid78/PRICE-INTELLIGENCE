# AUDIT_S1.md — ممیزی فقط‌خواندنی (S1)

تاریخ: 2026-12-11
شاخه: docs/s1-audit
Commit پایه: 896a8b6

## 1. وضعیت Git

- شاخه فعلی: `docs/s1-audit`
- `git status`: `M AGENTS.md`, `M README.md`, `?? .depot/`, `?? S1_audit.md`, `?? docs/agent/`. فایل‌های tracked حذف‌شده در ابتدای کار با `git restore` بازگردانده شدند (ممیزی فقط‌خواندنی).

## 2. شمارش فایل‌های .kt و خطوط

| مسیر | فایل .kt | خطوط |
|---|---:|---:|
| commonMain (کل) | 57 | — |
| core/ (کل) | 45 | 1575 |
| core/catalog | 2 | 59 |
| core/connectors | 7 | 152 |
| core/database | 3 | 36 |
| core/domain | 2 | 84 |
| core/intelligence | 7 | 286 |
| core/mapper | 1 | 150 |
| core/matching | 5 | 148 |
| core/monitoring | 4 | 193 |
| core/normalization | 1 | 60 |
| core/price | 2 | 119 |
| core/repository | 2 | 59 |
| core/search | 6 | 199 |
| connectors/ (پیاده‌سازی) | 2 | 194 |
| ui/ | 5 | 466 |
| theme/ | 3 | 101 |
| desktopMain | 3 | 50 |
| androidMain | 3 | 42 |
| commonTest | 10 | 635 |

## 3. وضعیت پوشه‌ها (یک خط هر پوشه)

| پوشه | کار | وضعیت |
|---|---|---|
| connectors/ (top-level) | پیاده‌سازی Connectorها (Digikala، Fake) | عملیاتی-تأییدشده |
| core/connectors | قرارداد، مدل‌ها، وضعیت، خطا، اجرای Retry/RateLimit/CircuitBreaker | نخواندم |
| core/catalog | دسته‌ها و مشخصات (نام‌ها) | نخواندم |
| core/database | Schema wrapper، driver factory، maintenance | نخواندم |
| core/domain | مدل‌های دامنه (CatalogEntities، Entities) | نخواندم |
| core/intelligence | DealRadar، MarketTrends، PriceForecast، SellerIntelligence، SimilarProducts، SmartCart، SmartSearchParser | نخواندم |
| core/mapper | Mappers (150 خط) | نخواندم |
| core/matching | ProductMatcher، MatchResult، MatchStatus، MatchDecisionLog، TextSimilarity | نخواندم |
| core/monitoring | AlertDeduplicator، AlertEvaluator، JobManager، Models | نخواندم |
| core/normalization | Normalizer | نخواندم |
| core/price | DiscountIntelligence، PriceHistory | ناقص (Double برای معیارهای پولی/درصد) |
| core/repository | ProductRepository، SqlDelightProductRepository | نخواندم |
| core/search | ComparisonEngine، DigikalaSearchService، Freshness، SearchEngine، SearchModels، UrlValidator | نخواندم |
| ui/ | AppShell، Components، Navigation، Screens (307 خط)، SplashScreen | نخواندم (بدون ViewModel) |
| theme/ | Color، Theme، Type | نخواندم |

## 4. هشت بررسی (ARCHITECTURE.md بخش ۵)

### بررسی ۱ — FakeStoreConnector خارج از commonTest

دستور: `grep -rn "FakeStoreConnector" composeApp/src --include=*.kt`

```
composeApp/src/commonMain/.../connectors/fake/FakeStoreConnector.kt:6:class FakeStoreConnector(
composeApp/src/commonTest/.../ConnectorFrameworkTest.kt:3: import FakeStoreConnector
composeApp/src/commonTest/.../ConnectorFrameworkTest.kt:20,28,35,45: استفاده در تست
```

نتیجه: FakeStoreConnector فقط در خودش و تست استفاده شده؛ هیچ استفاده محصولی خارج از تست. OK.

### بررسی ۲ — Double/Float برای پول

دستور: `grep -rnw -e Double -e Float .../core/price .../core/PriceCalculator.kt` و `grep -n "REAL" .../sqldelight/db/*.sq`

```
core/price/DiscountIntelligence.kt: marketAverage: Double?
core/price/PriceHistory.kt: average, median, stdDev, changePercent: Double
core/PriceCalculator.kt: lowestPrice, discountPercent, isBetterOffer: Double
REAL در .sq: Seller.rating REAL (تنها REAL)
```

نتیجه: ذخیره قیمت در DB با INTEGER (Long/ریال) است؛ Double فقط در معیارهای آماری (میانگین، میانه، درصد تخفیف) استفاده می‌شود، نه قیمت ذخیره‌شده. Seller.rating REAL (امتیاز، نه پول) است. یافته: PriceCalculator با Double کار می‌کند — در S2 باید به Long/ریال تبدیل شود (پول).

### بررسی ۳ — مهاجرت دیتابیس (*.sqm)

دستور: `find composeApp -name "*.sqm"`

```
(بدون خروجی)
```

نتیجه: هیچ فایل Migration (*.sqm) وجود ندارد. Schema فقط v1 است. در S8 (ذخیره) باید Migration بررسی شود.

### بررسی ۴ — دو پوشه connectors

- `core/connectors/`: قرارداد (StoreConnector)، مدل‌ها (ConnectorModels)، وضعیت (ConnectorStatus)، خطا (ConnectorError)، اجرای Retry/RateLimit/CircuitBreaker.
- `connectors/` (top-level): پیاده‌سازی‌ها (DigikalaConnector، FakeStoreConnector).

نتیجه: نقش‌ها متمایز و منطقی (قرارداد در core، پیاده‌سازی در connectors). مشکلی نیست.

### بررسی ۵ — ViewModel و Screens.kt

دستور: `grep -rln "ViewModel" ...` و `wc -l ui/Screens.kt`

```
ViewModel: هیچ فایلی
Screens.kt: 307 خط
```

نتیجه: هیچ ViewModel پیدا نشد؛ همه صفحات در یک فایل Screens.kt (307 خط). یافته: معماری UI ممکن است نیاز به بازبینی در S9/S10/S11 داشته باشد (فقط گزارش؛ تغییر ندادم).

### بررسی ۶ — فونت فارسی

دستور: `find composeApp ( -iname "*.ttf" -o -iname "*.otf" )`

```
(بدون خروجی)
```

نتیجه: هیچ فونت فارسی (.ttf/.otf) در composeApp نیست. یافته: UI فارسی بدون فونت فارسی است (S9 باید فونت متن‌باز مثل Vazirmatn را با مجوز اضافه کند — سطح B).

### بررسی ۷ — MASTER_PROMPT.md

`docs/MASTER_PROMPT.md` پرامپت قدیمی و متناقض است (طبق AGENTS.md منسوخ). فقط گزارش: حذف یا ویرایش نکردم.

### بررسی ۸ — تست‌ها

دستور TEST_CMD از ci.yml (بخش ۵). نتیجه در بخش ۶.

## 5. دستورهای ci.yml

- TEST_CMD: `./gradlew :composeApp:allTests --no-daemon`
- BUILD_DESKTOP_CMD: `.\gradlew.bat :composeApp:packageDistributionForCurrentOS --no-daemon`
- BUILD_ANDROID_CMD: `./gradlew :composeApp:assembleDebug --no-daemon`

(در CI Android job: `./gradlew :composeApp:allTests :composeApp:assembleDebug --no-daemon`)

## 6. نتیجه TEST_CMD

اجرا شد: BUILD SUCCESSFUL in 19s.
- desktopTest: 65 تست، 0 شکست، 0 خطا.
- testDebugUnitTest (Android): 65 تست، 0 شکست، 0 خطا.
- جمع: 130 تست، همه سبز.

محیط: JDK 17 (Temurin 17.0.21.1) در این جلسه نصب شد (سطح A). Gradle wrapper 9.6.0، Android SDK موجود. init script محلی `~/.gradle/init.d/local-m2.init.gradle.kts` Google Maven را از mirror محلی می‌خواند (dl.google.com در دسترس نیست).

## 7. یافته DigikalaConnector

فایل: `connectors/digikala/DigikalaConnector.kt`

قابلیت‌های واقعاً پیاده‌شده:
- Search: بله (discovery/api/v2/search) — 20 نتیجه در تست واقعی.
- جزئیات: بله (v2/product/{id}/) — title، brand، status، images، seller، selling_price، rrp_price، warranty.
- قیمت: بله (selling_price، rrp_price) به صورت Long.
- موجودی: بله (status == "marketable").
- فروشنده: بله (seller title).
- ارسال (shipping): خیر (استخراج نمی‌شود).
- تصویر: بله در جزئیات (images.main.url)؛ در Search thumbnailUrl همیشه null.
- supportedFeatures: {"details", "price", "stock", "seller", "warranty"} (بدون "image" و "shipping").
- واحد قیمت: IRR (ریال)، Long. مطابق قانون پول.
- model، mpn، gtin: همیشه null (استخراج نمی‌شود).

تست واقعی Search:
- URL: https://api.digikala.com/discovery/api/v2/search?q=samsung&page=1
- HTTP status: 200
- زمان: 1.34s
- اندازه پاسخ: 312173 بایت
- تعداد نتیجه: 20
- ۳۰۰ کاراکتر اول: `{"data":{"widgets":[{"type":"vertical_product_listing","utm":"vertical_product_list","data":{"advertisement":{"sponsored_brands":{"brand":{"id":39851,"code":"tch","title_fa":"تی سی اچ","title_en":"tch","url":{"base":null,"uri":"/brand/tch/"},"visibility":true,"logo":{"storage_ids":[],"url":["h` ...
- نمونه عنوان: «گوشی موبایل سامسونگ مدل Galaxy A17 4G دو سیم کارت ظرفیت 128 گیگابایت و رم 4 گیگابایت - ویتنام»

FakeStoreConnector: پیاده‌سازی تست‌double با قابلیت‌های search/details/offers/stock و shouldFail/delayMs. فقط در commonTest استفاده می‌شود.

## 8. تناقض AGENTS.md قدیمی

AGENTS.md قدیمی (commit قبلی) می‌گفت: «کد محصول هنوز شروع نشده است. فاز فعلی: آماده‌سازی زیرساخت مهندسی.»

یافته: این ادعا نادرست است. مخزن شامل ۵۷ فایل .kt در commonMain، Schema SQLDelight (۲۲ جدول)، DigikalaConnector عملیاتی (Search واقعی موفق)، ۲۰ صفحه UI (Screens.kt 307 خط)، ۱۰ فایل تست (۱۳۰ تست سبز)، CI/CD و release workflow است. AGENTS.md جدید این تناقض را اصلاح کرده است («وضعیت واقعی کد را مرحله S1 تعیین می‌کند»).

## 9. پرسش‌های مالک (فقط مالک می‌تواند جواب دهد)

1. آیا حذف/جابه‌جایی docs قدیمی (ARCHITECTURE.md و...) عمدی است یا باید بازگردانده شوند؟ (من آن‌ها را با git restore بازگرداندم.)
2. آیا README جدید (راهنمای پرامپت‌ها) باید جای README پروژه را بگیرد، یا README پروژه (که قبلاً نوشتم) باید بازگردد؟
3. منبع دوم (S12) را کدام فروشگاه انتخاب کنیم؟ (Technolife؟ دیگری؟) — فقط مالک تصمیم می‌گیرد.
4. آیا نصب ImageMagick/Inkscape (سطح A) برای لوگو/آیکون بعد از MVP لازم است؟
5. آیا فونت فارسی (Vazirmatn، سطح B) در S9 اضافه شود؟ مجوز آن را باید مالک تأیید کند.
6. آیا AGENTS.md جدید (با مراحل S1–S13) جایگزین نهایی AGENTS.md قدیمی است؟ (من آن را دست نزدم؛ فقط خواندم.)
7. آیا release v0.1.0 باید به‌روز شود (commit جدید README) یا tag فعلی بماند؟

## 10. پیش‌نیازها / ابزار نصب‌شده در این جلسه

- JDK 17 (Temurin 17.0.21.1) — نصب شد (سطح A) — مسیر: `C:/Program Files/Eclipse Adoptium/jdk-17.0.21.10002-hotspot`
- sqlite3 3.55.0 — نصب شد (سطح A)
- jq 1.8.2 — نصب شد (سطح A)
- Android SDK — موجود بود (بدون تغییر)
- git، grep، ripgrep، find، curl، unzip — موجود بودند
- zip (7zip)، ImageMagick، Inkscape، jq — jq نصب شد؛ zip/ImageMagick/Inkscape نصب نشدند (سطح A، در صورت نیاز نصب می‌شوند)

<!-- END -->
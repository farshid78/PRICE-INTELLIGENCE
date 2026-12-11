# ARCHITECTURE — پروژه چیست، مخزن فعلی چیست، کد جدید کجا برود

> ساختار زیر از گزارش خودِ ایجنت گرفته شده و **تأییدنشده** است. نقش هر پوشه از روی نامش حدس زده شده.
> در ممیزی با `find` و خواندن فایل‌ها تأیید یا اصلاح کن. تا آن موقع هیچ فایلی را جابه‌جا یا rename نکن.

اختصار مسیر در این فایل:
`P = composeApp/src/commonMain/kotlin/com/farshid78/priceintelligence`

## ۱. پروژه چه کاری می‌کند

کاربر می‌نویسد: «Samsung Galaxy S25 Ultra 256GB 12GB».

1. برنامه از هر منبع فعال (الان Digikala) همین عبارت را جست‌وجو می‌کند و فهرست کالاها را می‌گیرد.
2. برای هر کالا جزئیات را می‌خواند: عنوان، قیمت، موجودی، فروشنده، مشخصات، لینک.
3. موارد نامعتبر (قیمت خراب، عنوان خالی، تکراری) را با ذکر دلیل رد می‌کند.
4. اعداد فارسی، نیم‌فاصله و نام برند را یکدست می‌کند و مشخصات (مدل، حافظه، RAM) را استخراج می‌کند.
5. هر کالا را با درخواست کاربر می‌سنجد: **Exact / Probable / Mismatch** + دلیل.
6. فقط Exactهای موجود را مرتب می‌کند؛ ارزان‌ترین بالا می‌آید، با لینک مستقیم.
7. قیمت را در دیتابیس محلی ذخیره می‌کند (برای تاریخچه).

همه‌چیز روی دستگاه اجرا می‌شود. سرور وجود ندارد.

## ۲. ساختار فعلی مخزن

```
.github/workflows/   ci.yml, release-build.yml
composeApp/src/
  androidMain/    MainActivity, Platform.android.kt, DatabaseDriverFactory.android.kt
  desktopMain/    Main.kt, Platform.jvm.kt, core/database/DatabaseDriverFactory.jvm.kt
  commonMain/
    kotlin/com/farshid78/priceintelligence/
      App.kt, Platform.kt
      ui/          AppShell, Components, Navigation, Screens, SplashScreen
      theme/       Color, Theme, Type
      connectors/  digikala/DigikalaConnector.kt, fake/FakeStoreConnector.kt
      core/        Logger, PriceCalculator, Result
                   catalog/ connectors/ database/ domain/ intelligence/ mapper/
                   matching/ monitoring/ normalization/ price/ repository/ search/
    sqldelight/db/ PriceIntelligence.sq, Catalog.sq
  commonTest/     ۱۰ فایل تست
docs/             MASTER_PROMPT.md, architecture/, connectors/, database/, engineering/, release/, testing/
ریشه:             AGENTS.md, AGENT_STATE.md, ENGINEERING_DECISIONS.md, PROJECT_STATUS.md, WORK_QUEUE.md
```

## ۳. نقش پوشه‌ها (از روی نام؛ ممیزی تأیید کند)

| پوشه | نقش احتمالی |
|---|---|
| `core/domain` | مدل‌ها و قراردادها |
| `core/catalog` | تعریف دسته‌ها و مشخصات هر دسته |
| `core/normalization` | استانداردسازی متن، برند، مشخصات |
| `core/matching` | Exact / Probable / Mismatch |
| `core/price`، `PriceCalculator.kt` | پول و محاسبه قیمت |
| `core/search` | هماهنگی جست‌وجو/اسکن |
| `core/database`، `core/repository`، `core/mapper` | دسترسی به دیتابیس و تبدیل داده |
| `core/connectors` و `connectors/` | **دو جای مشابه؛ ممیزی روشن کند کدام قرارداد است و کدام پیاده‌سازی** |
| `core/intelligence`، `core/monitoring` | نامشخص؛ ممیزی بخواند و بنویسد چه می‌کنند |
| `ui/Screens.kt` | احتمالاً همه صفحات در یک فایل |

## ۴. قواعد جا دادن کد

- پوشه یا پکیج سطح‌بالای جدید نساز. کد جدید را در نزدیک‌ترین پوشه موجود بگذار.
- فایل‌های موجود را در فاز MVP جابه‌جا نکن. فقط وقتی فایلی را به‌خاطر تغییر لازم لمس می‌کنی، همان را مرتب کن.
- `core/domain`، `core/matching`، `core/normalization`، `core/price`: Kotlin خالص. بدون HTTP، DB، UI، API پلتفرم.
- `ui` مستقیماً از `connectors` و `core/database` و `core/repository` ایمپورت نکند؛ فقط از طریق سرویس/UseCase.
- کد وابسته به پلتفرم فقط در `androidMain` / `desktopMain`.

بررسی با دستور (در ممیزی اجرا و خروجی چسبانده شود):
```
P=composeApp/src/commonMain/kotlin/com/farshid78/priceintelligence
grep -rnE "import .*\.(connectors|core\.database|core\.repository)" $P/ui
```

## ۵. مشکلات محتمل که ممیزی باید با دستور تأیید کند

| مشکل مشکوک | دستور بررسی |
|---|---|
| `FakeStoreConnector` در `commonMain` است و ممکن است به محصول وصل باشد | `grep -rn "FakeStoreConnector" composeApp/src --include=*.kt` ← هر استفاده بیرون از `commonTest` گزارش شود |
| قیمت با Double/Float | `grep -rnw -e Double -e Float $P/core/price $P/core/PriceCalculator.kt` و `grep -n "REAL" composeApp/src/commonMain/sqldelight/db/*.sq` |
| Migration دیتابیس دیده نمی‌شود | `find composeApp -name "*.sqm"` |
| دو پوشه connectors | بخوان و نقش هر کدام را بنویس |
| صفحات در یک فایل و ViewModel دیده نمی‌شود | `grep -rln "ViewModel" $P` و شمارش خطوط `ui/Screens.kt` |
| فونت فارسی دیده نمی‌شود | `find composeApp \( -iname "*.ttf" -o -iname "*.otf" \)` |
| `docs/MASTER_PROMPT.md` پرامپت قدیمی و متناقض است | فقط گزارش کن؛ حذف یا ویرایش نکن |
| تست‌ها پاس می‌شوند؟ | دستور تست را از `ci.yml` بخوان و همان را اجرا کن؛ خودت دستور حدس نزن |

## ۶. قراردادها

**اول موجود را بخوان.** `core/Result.kt` و قرارداد Connector در `core/connectors` احتمالاً معادل‌های زیر را دارند.
اگر دارند، همان را استفاده یا اصلاح کن. نوع موازی نساز. این‌ها فقط **رفتار هدف** هستند:

- نتیجه عملیات: `Success`، `Partial`، `Failure(stage, message)`، `Cancelled`.
- پول: `Long` به ریال. تبدیل به تومان فقط هنگام نمایش.
- Connector: `healthCheck()`، `search(query, page)`، `fetchDetails(url)`، و مجموعه قابلیت‌ها (قیمت، موجودی، مشخصات، فروشنده، ارسال، تصویر). فیلد پشتیبانی‌نشده `null` است، نه مقدار ساختگی.
- توابع خالص: `validate(raw)`، `normalize(raw)`، `match(query, candidate)` ← `{level, reason, comparedSpecs}`، `compare(matches)` ← `{exactSorted, probable, cheapestExact?}`.
- اسکن: جریان پیشرفت واقعی، لغو واقعی، خطای یک منبع کل کار را نمی‌کشد.

## ۷. داده‌ای که باید ذخیره شود

دو فایل `.sq` موجودند. جدول جدید یا ستون جدید فقط با Migration و فقط اگر داده زیر پوشش داده نشده:

- **منبع:** نام، آدرس، نوع، فعال/غیرفعال، اولویت، قابلیت‌ها، فاصله درخواست، timeout، وضعیت، آخرین بررسی.
- **اسکن و گزارش هر منبع:** شروع، پایان، تعداد صفحه/یافته/معتبر/ردشده، مرحله و متن خطا.
- **آگهی کالا:** منبع، شناسه در منبع، لینک، عنوان، قیمت (ریال، Long)، موجودی، فروشنده، ارسال، مشخصات، وضعیت اعتبار، دلیل رد، اولین و آخرین مشاهده. یکتا بر اساس (منبع، شناسه در منبع).
- **نتیجه تطبیق:** آگهی، سطح، دلیل، مشخصات مقایسه‌شده.
- **نقطه قیمت:** فقط وقتی قیمت یا موجودی تغییر کرد ردیف جدید؛ وگرنه فقط «آخرین مشاهده» به‌روز شود.
- **تنظیمات:** کلید/مقدار، ماندگار.

## ۸. هر بخش چه کند و کی تمام است

| بخش (پوشه موجود) | وظیفه | تمام یعنی |
|---|---|---|
| `core/price` | پول Long، تبدیل واحد برای نمایش | تست: بدون گرد کردن اشتباه و overflow |
| `core/normalization` | اعداد فارسی/عربی، نیم‌فاصله، برند | تست با عنوان‌های واقعی فارسی |
| validate (کنار normalization) | رد داده نامعتبر با دلیل | برای هر دلیل رد یک تست |
| `core/matching` | قانون سه‌سطحی طبق `PRODUCT.md` | عبور از `match_pairs.csv` (حداقل ۳۰ جفت، ساخته‌شده توسط مالک) |
| compare (کنار matching/price) | مرتب‌سازی Exact موجود، ارزان‌ترین | تست: Probable هرگز ارزان‌ترین نمی‌شود |
| `core/search` | اسکن، محدودیت نرخ، لغو، خطای جزئی | تست با Fake Connector: Timeout، لغو، شکست یک منبع |
| `connectors/digikala` | اتصال واقعی | تست با HTML ذخیره‌شده + یک اجرای واقعی ثبت‌شده |
| `core/repository` + `.sq` | ذخیره و خواندن | تست روی SQLite درون‌حافظه + Migration سالم |
| `ui/*` | نمایش داده واقعی | اجرای واقعی؛ بدون داده ثابت در UI |

محل Fixtureها برای تست‌ها: `composeApp/src/commonTest/resources/fixtures/` (`match_pairs.csv`، `html/<source>/`).

## ۹. صفحه ← داده

| صفحه | از کجا می‌خواند | نمایش |
|---|---|---|
| جست‌وجو | سرویس اسکن | ورودی کالا، انتخاب منابع، پیشرفت واقعی |
| نتایج/مقایسه | نتیجه مقایسه | Exact مرتب با لینک و دلیل؛ Probable جدا |
| منابع | منابع + تست اتصال/جست‌وجو | وضعیت واقعی هر منبع |
| تنظیمات | جدول تنظیمات | مقدارها ماندگار پس از ری‌استارت |
| داشبورد | شمارش از دیتابیس | فقط آمار واقعی |

صفحه جدید در فایل جدید زیر `ui/` بنویس. `Screens.kt` را یک‌جا بازنویسی نکن.

## ۱۰. ترتیب ساخت

مراحل S1 تا S13 در `AGENTS.md` (بخش «مراحل MVP») تعریف شده و پرامپت هر مرحله در `docs/agent/prompts/` است.

## ۱۱. داده مرجع در تست

محل پیشنهادی: `composeApp/src/commonTest/resources/fixtures/`. اگر خواندن فایل در `commonTest` ممکن نبود، داده را به‌صورت رشته‌های Kotlin در فایل تست بگذار یا از تست JVM (`desktopTest`) بخوان و این تصمیم را در `ENGINEERING_DECISIONS.md` ثبت کن.

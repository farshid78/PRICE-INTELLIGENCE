# PRICE INTELLIGENCE (قیمت‌یاب)

یک اپلیکیشن کامل و حرفه‌ای برای قیمت‌یابی و مقایسه کالاهای یکسان روی Kotlin Multiplatform — برای Android و دسکتاپ. داده‌ها روی دستگاه ذخیره می‌شوند (Local-First). جستجو و استخراج اطلاعات از منابع اینترنتی (در حال حاضر Digikala) انجام می‌شود.

## ویژگی‌ها

- جستجوی واقعی کالا از API discovery v2 Digikala
- ذخیره‌سازی محلی با SQLDelight (Product، Listing، Offer، PriceObservation و جداول مشابه)
- تطبیق کالای یکسان: تطبیق قطعی / احتمالی / غیرقابل مقایسه
- مقایسه قیمت همان کالا در منابع مختلف؛ مشخص کردن ارزان‌ترین پیشنهاد و لینک خرید
- داشبورد با شمارش منابع، کالاها، پایش‌ها و هشدارها
- مدیریت منابع، تنظیمات (ذخیره و بازیابی)، تاریخچه قیمت، مرکز اسکن و مدیریت خطا
- حالت روشن و تاریک و پشتیبانی فارسی (RTL)
- جستجوی با مدل، کد مدل، لینک کالا و فیلترها
- صفحات جانبی: تاریخچه قیمت، تحلیل تخفیف، جزئیات فروشنده، خریدها، رفع خطا و پشتیبان‌برداری

## تکنولوژی

- Kotlin 2.4.20، Compose Multiplatform 1.13.0، AGP 9.3.1
- Gradle 9.6 (wrapper)، JDK 17
- SQLDelight 2.4.1، Koin 4.2.2، Ktor 3.6.2

## شروع از source

پیش‌نیازها: JDK 17 و Android SDK.

```bash
./gradlew :composeApp:allTests :composeApp:assembleDebug --no-daemon --no-configuration-cache
```

## اجرا

- دسکتاپ: ZIP پرتابل را استخراج کنید و exe اجرا کنید.
- اندروید: از APK debug در ریلز یا خروجی assembleDebug نصب کنید.

## تست

- allTests: ۱۳۰ تست — ۶۵ تست desktop و ۶۵ تست android — بدون شکست.

## ریlease

- https://github.com/farshid78/PRICE-INTELLIGENCE/releases/tag/v0.1.0
- assets: composeApp-debug.apk (versionCode 2) و PriceIntelligence-portable.zip

## ساختار پروژه

- composeApp/src/commonMain — کد مشترک (رابط، منطق، mappers)
- composeApp/src/desktopMain — سمت دسکتاپ
- composeApp/src/androidMain — سمت اندروید
- schema SQLDelight در composeApp/src/commonMain/sqldelight

## محدودیت‌ها

- منبع real فقط Digikala است؛ منابع دیگر نیازمند Connector اختصاصی‌اند.

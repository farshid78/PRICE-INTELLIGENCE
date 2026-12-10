# COMPATIBILITY_MATRIX.md — ماتریس سازگاری فناوری‌ها

PHASE 01. منبع: مستندات رسمی Kotlin/Android/JetBrains (دسامبر ۲۰۲۶).

## 1. Stack پیشنهادی (Stable)

| فناوری | نسخه | وضعیت | یادداشت |
|---|---|---|---|
| Kotlin (KMP) | 2.4.20 | Stable | Compose 1.13.0 بر پایه ۲.۴.۲۰ |
| Compose Multiplatform | 1.13.0 | Stable (Android/iOS/Desktop) | Web = Beta |
| Gradle | 9.6.0 | Stable | در محدوده Kotlin 2.4.20 (7.6.3–9.7.0) |
| Android Gradle Plugin | 9.3.1 | Stable | در محدوده Kotlin 2.4.20 (8.5.2–9.3.1) |
| JDK | 17 (LTS) | Stable | سازگار با AGP 9.x |
| Ktor Client | 3.6.2 | Stable | |
| kotlinx.coroutines | 1.11.0 | Stable | |
| kotlinx.serialization | 1.13.0 | Stable | |
| SQLDelight | 2.4.1 | Stable | |
| Koin | 4.2.2 | Stable | هدف Kotlin 2.3.20؛ بررسی سازگاری با 2.4.20 در PHASE 02 |
| WorkManager (Android) | 2.12.0 | Stable | minSdk 24 |
| AndroidX (core) | آخرین Stable | Stable | |
| Kermit (Logging) | آخرین Stable | Stable | |

## 2. محدوده سازگاری Kotlin Multiplatform (رسمی)

| Kotlin KMP Plugin | Gradle | Android Gradle Plugin | Xcode |
|---|---|---|---|
| 2.4.20–2.4.21 | 7.6.3–9.7.0 | 8.5.2–9.3.1 | 26.4 |
| 2.5.0 | 8.14–9.8.1 | 8.8.2–9.4.1 | 27.0 |

منبع: kotlinlang.org/docs/multiplatform/multiplatform-compatibility-guide.html

## 3. پلتفرم‌های پشتیبانی‌شده

| پلتفرم | KMP Core | Compose Multiplatform |
|---|---|---|
| Android | Stable | Stable |
| iOS | Stable | Stable |
| Desktop (JVM/Windows) | Stable | Stable |
| Web (Wasm) | Beta | Beta |

پروژه فقط Android + Windows Desktop را هدف قرار می‌دهد (Web/iOS خارج از scope).

## 4. محدودیت‌ها

- WorkManager 2.12.0 → minSdk 24.
- Compose Desktop نیازمند JRE بسته‌بندی‌شده (Compose Native Distributions).
- SQLDelight نیازمند Driver جداگانه برای هر پلتفرم (AndroidSqliteDriver، JdbcSqliteDriver).
- Ktor Client نیازمند Engine جداگانه (OkHttp برای Android، CIO برای Desktop).

## 5. تصمیمات باز (Open Items)

- Koin 4.2.2 ↔ Kotlin 2.4.20: بررسی در PHASE 02 (نصب در ماژول تست).
- اگر ناسازگار بود: Koin 4.3.0-Beta1 (با تأیید ریسک) یا DI دستی.

---

*PHASE 01 — Compatibility matrix (documentation only).*
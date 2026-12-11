# ENGINEERING_DECISIONS.md

## فرمت هر تصمیم

```
### ED-XXX: عنوان
- تاریخ:
- زمینه:
- تصمیم:
- دلیل:
- پیامدها:
```

---

### ED-001: شاخه foundation با نام chore/project-foundation
- تاریخ: 2026-12-10
- زمینه: نیاز به جداسازی کار زیرساخت از main.
- تصمیم: ایجاد شاخه `chore/project-foundation` برای تغییرات زیرساخت.
- دلیل: جلوگیری از commit مستقیم روی main و امکان بررسی از طریق PR.
- پیامدها: PR به main بدون merge تا بررسی کاربر.

### ED-002: ساختار پوشه docs
- تاریخ: 2026-12-10
- زمینه: نیاز به مستندات معماری، دیتابیس، connectors، تست، مهندسی.
- تصمیم: ایجاد `docs/` با زیرپوشه‌های `architecture`, `database`, `connectors`, `testing`, `engineering`.
- دلیل: جداسازی موضوعی مستندات برای پیمایش آسان.
- پیامدها: زیرپوشه‌های خالی با `.gitkeep` نگهداری می‌شوند تا در Git باقی بمانند.

### ED-003: فایل‌های حافظه دائمی در ریشه
- تاریخ: 2026-12-10
- زمینه: نیاز به تداوم کار پس از توقف و checkpoint.
- تصمیم: نگهداری `AGENT_STATE.md`, `PROJECT_STATUS.md`, `WORK_QUEUE.md`, `ENGINEERING_DECISIONS.md` در ریشه مخزن.
- دلیل: دسترسی سریع و خواندن توسط هر عامل/انسان.
- پیامدها: هر عامل باید این فایل‌ها را در شروع کار بخواند.

### ED-004: عدم شروع کد محصول در این فاز
- تاریخ: 2026-12-10
- زمینه: درخواست کاربر برای آماده‌سازی زیرساخت قبل از محصول.
- تصمیم: هیچ کد محصول در این فاز نوشته نمی‌شود.
- دلیل: جلوگیری از تصمیمات ناپخته معماری.
- پیامدها: Stack فنی و معماری در فازهای بعدی تصمیم‌گیری می‌شوند.

### ED-005: عدم نصب ابزارهای اختیاری بدون تأیید
- تاریخ: 2026-12-10
- زمینه: ابزارهایی مانند gh CLI، Java، .NET، Rust نصب نیستند.
- تصمیم: نصب این ابزارها فقط پس از تأیید کاربر.
- دلیل: جلوگیری از تغییرات غیرضروری در محیط.
- پیامدها: در این فاز از GitHub API (credential manager) برای ایجاد PR استفاده می‌شود.

### ED-006: استفاده از Skills مختص پروژه (gheymat-*)
- تاریخ: 2026-12-10
- زمینه: حساب کاربری دارای Skills مختص قیمت‌یاب است.
- تصمیم: در کارهای مرتبط از Skills `gheymat-*` استفاده شود.
- دلیل: این Skills دانش تخصصی پروژه را دارند.
- پیامدها: لیست کامل در `docs/engineering/TOOLS_AND_SKILLS.md`.

---

### ED-008: انتخاب Kotlin Multiplatform + Compose Multiplatform
- تاریخ: 2026-12-10
- زمینه: نیاز به دو خروجی Android و Windows از یک مخزن و منطق مشترک.
- تصمیم: Kotlin Multiplatform + Compose Multiplatform.
- دلیل: پشتیبانی Stable برای Android و Desktop (JVM)؛ UI مشترک؛ اکوسیستم بالغ.
- پیامدها: ماژول‌های commonMain/androidMain/jvmMain؛ Version Catalog.

### ED-009: انتخاب SQLDelight بر Room KMP
- تاریخ: 2026-12-10
- زمینه: نیاز به پایگاه داده محلی چندسکویی (Android + JVM Desktop).
- تصمیم: SQLDelight 2.4.1 (SQL-first، .sq files، compile-time verification).
- دلیل: کنترل SQL، مهاجرت قابل تست، multiplatform driver، بدون KSP.
- پیامدها: Driver جداگانه برای هر پلتفرم؛ مهاجرت‌های SQL.
- جایگزین رد شده: Room KMP 2.8.5 (نیازمند KSP/annotation processing).

### ED-010: انتخاب Ktor Client برای HTTP
- تاریخ: 2026-12-10
- زمینه: نیاز به HTTP client چندسکویی.
- تصمیم: Ktor Client 3.6.2.
- دلیل: multiplatform، پشتیبانی از kotlinx.serialization، engine قابل تعویض.
- پیامدها: Engine جداگانه (OkHttp/CIO).

### ED-011: انتخاب Koin برای Dependency Injection
- تاریخ: 2026-12-10
- زمینه: نیاز به DI در KMP.
- تصمیم: Koin 4.2.2 (Stable).
- دلیل: KMP-native، ساده، بدون code generation.
- پیامدها: Koin 4.2.2 برای Kotlin 2.3.20 منتشر شده؛ سازگاری با Kotlin 2.4.20 در PHASE 02 بررسی می‌شود (در صورت ناسازگاری: Koin 4.3.0-Beta1 با تأیید ریسک یا DI دستی).

### ED-012: Modular Monolith + Local-First
- تاریخ: 2026-12-10
- زمینه: نیاز به معماری قابل توسعه بدون سرور.
- تصمیم: Modular Monolith + Local-First.
- دلیل: مرزبندی ماژول‌ها، بدون وابستگی به backend خارجی.
- پیامدها: تمام داده روی دستگاه؛ GitHub Actions فقط CI/CD.

### ED-013: JDK 17 و Gradle 9.6.0 / AGP 9.3.1
- تاریخ: 2026-12-10
- زمینه: سازگاری با Kotlin 2.4.20.
- تصمیم: JDK 17 (LTS)، Gradle 9.6.0، AGP 9.3.1 (در محدوده تست‌شده Kotlin 2.4.20).
- دلیل: سازگاری رسمی؛ JDK 17 پشتیبانی کامل AGP.
- پیامدها: minSdk 24 (WorkManager 2.12.0).

### ED-014: Android minSdk 24
- تاریخ: 2026-12-10
- زمینه: WorkManager 2.12.0 نیازمند minSdk 24.
- تصمیم: minSdk 24.
- دلیل: استفاده از WorkManager 2.12.0 Stable.
- پیامدها: دستگاه‌های Android < 7.0 پشتیبانی نمی‌شوند (مستند در سند سازگاری).

### ED-015: Desktop Scheduler (In-Process)
- تاریخ: 2026-12-10
- زمینه: نبود WorkManager در Desktop.
- تصمیم: scheduler مبتنی بر Coroutine در زمان اجرا برنامه.
- دلیل: سادگی، بدون وابستگی به OS scheduler.
- پیامدها: پایش فقط هنگام اجرای برنامه یا فعال بودن زمان‌بندی محلی.

---

### ED-007: پذیرش نقشه راه ۱۵ فاز و قانون اجرای فازها
- تاریخ: 2026-12-10
- زمینه: کاربر نقشه راه ۱۵ فاز (۰ تا ۱۴) و قانون اجرای فازها را ارائه کرد.
- تصمیم: نقشه راه و قوانین اجرای فازها به‌عنوان قانون پروژه در `AGENTS.md` (بخش ۱۲ و ۱۳) ثبت شد.
- دلیل: تضمین اجرای تک‌فازی، قابل بررسی و بدون شروع مجدد؛ حفظ قابلیت Compile در همه فازها.
- پیامدها: در هر نوبت فقط یک فاز اجرا می‌شود؛ فاز بعدی تا Merge فاز قبلی آغاز نمی‌شود؛ وضعیت ماژول‌ها در PROJECT_STATUS.md و نقطه ادامه در AGENT_STATE.md ثبت می‌شود.

---

*آخرین به‌روزرسانی: 2026-12-10*

### ED-016: منبع دوم Technolife
- تاریخ: 2026-12-11
- زمینه: نیاز به منبع دوم برای مقایسه بین فروشگاه‌ها.
- تصمیم: استفاده از Technolife (Next.js, __NEXT_DATA__) با robots.txt search=yes.
- دلیل: API رسمی ندارد؛ داده ساختاریافته در __NEXT_DATA__ قابل پارس است.
- پیامدها: ثبت در defaultSourceService/defaultSearchService؛ اجرای واقعی از JVM به دلیل محدودیت Ktor 8192 بایت شکست خورد.

### ED-017: Logger واقعی (Console)
- تاریخ: 2026-12-11
- زمینه: NoOpLogger ثبت گزارش را غیرفعال می‌کرد.
- تصمیم: افزودن ConsoleLogger (println) در commonMain.
- دلیل: ساده، بدون وابستگی جدید، روی Android به Logcat می‌رود.
- پیامدها: NoOpLogger همچنان موجود است برای تست/خاموش کردن.

### ED-018: نسخه‌ها (Gradle/Kotlin/AGP)
- تاریخ: 2026-12-11
- زمینه: بررسی سازگاری نسخه‌ها (قانون 6).
- تصمیم: حفظ Gradle 9.6.0 / Kotlin 2.4.20 / AGP 9.3.1 / JDK 17.
- دلیل: Kotlin docs تأیید می‌کند 2.4.20 با Gradle 7.6.3-9.7.0 و AGP 8.5.2-9.3.1 سازگار است؛ AGP 9.3.1 حداقل Gradle 9.5.0 می‌خواهد.
- پیامدها: تغییر نسخه بدون مدرک انجام نمی‌شود.

*آخرین به‌روزرسانی: 2026-12-11*

### ED-019: (پیشنهادی، اجرا نشده) مهاجرت به ماژول جدا androidApp
- تاریخ: 2026-12-11
- زمینه: AGP 9 هشدار می‌دهد org.jetbrains.kotlin.multiplatform با com.android.application در یک ماژول سازگار نیست (AGP 10 حذف می‌شود). پروژه با android.builtInKotlin=false و android.newDsl=false کار می‌کند.
- تصمیم (پیشنهادی): ایجاد ماژول جدا `androidApp` با پلاگین com.android.application؛ ماژول `composeApp` (KMP) از com.android.application به com.android.kotlin.multiplatform.library (یا حذف target اندروید) منتقل شود.
- تغییرات لازم:
  - settings.gradle.kts: include(":androidApp").
  - androidApp/build.gradle.kts: apply com.android.application؛ dependency روی composeApp.
  - composeApp: حذف androidTarget یا تغییر به library plugin؛ حذف androidMain source set? یا نگه‌داری به‌عنوان library.
  - SQLDelight: driver android در ماژول KMP یا androidApp.
  - CI: job android باید androidApp را build/test کند؛ desktop job بدون تغییر.
  - تست‌ها: commonTest در KMP باقی می‌ماند؛ androidTest در androidApp.
- ریسک‌ها: شکستن build، تغییر مسیر منابع، نیاز به تأیید مالک، کار بزرگ.
- وضعیت: پیشنهادی — منتظر تأیید مالک.

*آخرین به‌روزرسانی: 2026-12-11*

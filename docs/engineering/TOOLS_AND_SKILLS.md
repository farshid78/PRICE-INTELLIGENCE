# TOOLS_AND_SKILLS.md

## ابزارهای CLI (شناسایی شده در 2026-12-10)

| ابزار | نسخه | وضعیت | یادداشت |
|---|---|---|---|
| git | 2.56.0 | نصب شده | credential manager موجود |
| node | v26.3.0 | نصب شده | — |
| npm | 12.2.2 | نصب شده | — |
| python (py) | 3.14.7 | نصب شده | `python` placeholder است؛ از `py` استفاده کن |
| pip | 26.3 | نصب شده | — |
| pytest | 8.3.4 | نصب شده | — |
| bun | 1.4.2 | نصب شده | Freebuff Desktop bundled |
| go | 1.26.3 | نصب شده | — |
| curl | موجود | نصب شده | — |
| winget | 1.30.320 | نصب شده | برای نصب ابزارهای جدید |
| gh | — | نصب نشده | اختیاری؛ نیاز به تأیید برای نصب |
| java (JDK 17 Temurin) | 17.0.21.1 | نصب شده (2026-12-11، سطح A) | مسیر: C:/Program Files/Eclipse Adoptium/jdk-17.0.21.10002-hotspot |
| sqlite3 | 3.55.0 | نصب شده (2026-12-11، سطح A) | — |
| jq | 1.8.2 | نصب شده (2026-12-11، سطح A) | — |
| .NET SDK | — | نصب نشده | اختیاری؛ نیاز به تأیید |
| cargo/rust | — | نصب نشده | اختیاری؛ نیاز به تأیید |
| pnpm | — | نصب نشده | اختیاری؛ نیاز به تأیید |
| yarn | — | نصب نشده | اختیاری؛ نیاز به تأیید |

## Skills حساب کاربری (همه فعال)

### Skills عمومی

| Skill | وضعیت | کاربرد |
|---|---|---|
| skill-creator | فعال | ایجاد/ویرایش Skills |
| agent-browser | فعال | اتوماسیون مرورگر |
| find-skills | فعال | کشف Skills |
| frontend-design | فعال | طراحی UI متمایز |
| mcp-builder | فعال | ساخت MCP server |
| python-performance-optimization | فعال | بهینه‌سازی Python |
| web-design-guidelines | فعال | ممیزی UI/UX |

### Skills مختص پروژه (gheymat-*)

| Skill | وضعیت | کاربرد |
|---|---|---|
| gheymat-android-engineering | فعال | توسعه/عیب‌یابی Android |
| gheymat-github-actions-apk | فعال | CI/CD و APK/HTML artifact |
| gheymat-html-web | فعال | خروجی HTML/CSS/JS |
| gheymat-local-data-storage | فعال | DB/DAO/Repository/Cache |
| gheymat-persian-rtl-ui | فعال | UI فارسی/RTL |
| gheymat-price-source-adapters | فعال | Adapterهای منابع قیمت |
| gheymat-product-matching-pricing | فعال | تطبیق محصول و محاسبه قیمت |
| gheymat-project-audit | فعال | ممیزی جامع مخزن |
| gheymat-qa-debugging | فعال | QA و debugging |
| gheymat-security-performance | فعال | امنیت و کارایی |

## قوانین استفاده

1. قبل از استفاده از Skill، آن را با `cloud_read_skill` بخوان.
2. Skills ناشناخته را اجرا نکن.
3. برای نصب ابزار جدید، اجازه بگیر.
4. وضعیت ابزارها را در این فایل به‌روز نگه دار.

## یادداشت‌ها

- gh CLI نصب نیست؛ برای ایجاد PR از GitHub API (credential manager) استفاده می‌شود یا با تأیید کاربر نصب می‌شود.
- هیچ Secret یا Token در مخزن ذخیره نمی‌شود.

---

## طرح ابزار (S1 — مرحله S2 تا S13)

سطح A = نصب خودکار مجاز (انجام شد/موجود). سطح B = نیاز به تأیید مالک.

| مرحله | ابزار مورد نیاز | وضعیت | سطح |
|---|---|---|---|
| همه | JDK 17، Gradle wrapper، Android SDK | نصب‌شده | A |
| همه | git، grep/rg، find، curl | نصب‌شده | A |
| همه | sqlite3، jq | نصب‌شده | A |
| S7، S12 | کلاینت HTTP پروژه (Ktor)؛ curl/jq برای بررسی دستی | نصب‌شده | A |
| S7، S12 | Endpoint discovery (DevTools/HAR توسط مالک) | مالک | مالک |
| S8 | SQLDelight (موجود)، sqlite3 CLI، درایور SQLite درون‌حافظه | نصب‌شده | A |
| S9 | فونت فارسی (Vazirmatn) | نصب‌نشده | B (مجوز) |
| S9–S11 | آیکون vector drawable (SVG→XML) | نصب‌نشده | B |
| S9–S11 | Compose UI test | نصب‌نشده (بررسی وابستگی) | B |
| S9–S11 | بررسی بصری (مالک) | مالک | مالک |
| بعد از MVP | ImageMagick، Inkscape (تبدیل لوگو/آیکون) | نصب‌نشده | A |
| فاز ۹ | نمودار (Canvas؛ Koala Plot کاندید) | نصب‌نشده | B |
| فاز ۱۴ | GitHub Actions (موجود) | موجود | B |
| همه | Plugin/Skill/MCP جدید | — | B |

ابزارهای سطح A نصب‌نشده (در صورت نیاز): zip/7zip، ImageMagick، Inkscape. ابزارهای سطح B نیازمند تأیید مالک: فونت فارسی، آیکون، Compose UI test، وابستگی Gradle جدید، سرویس بیرونی.

*آخرین به‌روزرسانی: 2026-12-11 (S1 audit)*

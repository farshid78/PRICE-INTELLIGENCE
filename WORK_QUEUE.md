# WORK_QUEUE.md

## فرمت

| ID | اولویت | وضعیت | عنوان | یادداشت |
|---|---|---|---|---|

اولویت‌ها: P0 (فوری)، P1 (بالا)، P2 (متوسط)، P3 (پایین).
وضعیت‌ها: Todo، In progress، Done، Blocked.

---

## وضعیت فازها (نقشه راه ۱۵ فاز)

| # | فاز | وضعیت |
|---|---|---|
| 0 | فاز صفر — آماده‌سازی و ممیزی مخزن | Done (CP-002) |
| 1 | فاز ۱ — معماری نهایی و تصمیمات فنی | Done |
| 2 | فاز ۲ — زیرساخت چندسکویی و Build System | Done |
| 3 | فاز ۳ — پایگاه داده محلی و هسته دامنه | Done |
| 4 | فاز ۴ — کاتالوگ محصول و موتور Taxonomy | Done |
| 5 | فاز ۵ — چارچوب Connector فروشگاه‌ها | Done |
| 6 | فاز ۶ — اتصال واقعی به فروشگاه‌ها | Done |
| 7 | فاز ۷ — موتور تطبیق محصولات | Done |
| 8 | فاز ۸ — جست‌وجو و مقایسه هوشمند | Done |
| 9 | فاز ۹ — تاریخچه قیمت و هوش تخفیف | Done |
| 10 | فاز ۱۰ — پایش خودکار و موتور هشدار | Done |
| 11 | فاز ۱۱ — UI/UX و یکپارچه‌سازی محصول | Done |
| 12 | فاز ۱۲ — هوش پیشرفته بازار | Done |
| 13 | فاز ۱۳ — ممیزی جامع و تضمین کیفیت | Done |
| 14 | فاز ۱۴ — انتشار نهایی و توزیع | Done |

همه فازها در `main` ادغام شد (PRهای #2..#16). انتشار رسمی (Tag + GitHub Release) هنوز انجام نشده و منتظر تأیید کاربر است.

---

## وظایف

| ID | اولویت | وضعیت | عنوان | یادداشت |
|---|---|---|---|---|
| WQ-001 | P0 | Done | همگام‌سازی مخزن با workspace | clone از GitHub |
| WQ-002 | P0 | Done | آماده‌سازی زیرساخت مهندسی | فایل‌های حافظه و docs |
| WQ-003 | P0 | Done | بررسی Diff و اجرای تست‌ها | بدون تست خودکار در repo |
| WQ-004 | P0 | Done | ایجاد شاخه chore/project-foundation | — |
| WQ-005 | P0 | Done | Commit و Push تغییرات | commit f803c7e |
| WQ-006 | P0 | Done | ایجاد Pull Request به main | PR #1 OPEN |
| WQ-007 | P1 | Todo | تعریف scope محصول و نیازمندی‌ها | مستندسازی |
| WQ-008 | P1 | Todo | تصمیم‌گیری درباره stack فنی | Android/HTML/Web؟ |
| WQ-009 | P1 | Todo | طراحی معماری کلی | docs/architecture |
| WQ-010 | P1 | Todo | طراحی مدل داده و پایگاه داده | docs/database |
| WQ-011 | P2 | Todo | طراحی Connectorهای منابع قیمت | docs/connectors |
| WQ-012 | P2 | Todo | استراتژی تست | docs/testing |
| WQ-013 | P2 | Todo | راه‌اندازی CI/CD (GitHub Actions) | Skills: gheymat-github-actions-apk |
| WQ-014 | P3 | Todo | نصب gh CLI (در صورت نیاز) | نیاز به تأیید |
| WQ-015 | P3 | Todo | نصب Java/.NET/Rust (در صورت نیاز) | نیاز به تأیید |

---

## مراحل S2–S13 (از AGENTS.md)

| ID | اولویت | وضعیت | مرحله | یادداشت |
|---|---|---|---|---|
| WQ-S2 | P0 | Done | S2 پول (Long/ریال) | PriceCalculator/PriceHistory/DiscountIntelligence به Long/ریال؛ 12 تست جدید؛ grep خالی |
| WQ-S3 | P0 | Done | S3 نرمال‌سازی و استخراج مشخصات | Normalizer گسترش؛ extractSpecs/extractMobileSpecs؛ 20 تست جدید |
| WQ-S4 | P0 | Done | S4 اعتبارسنجی و حذف تکراری | Validation.kt؛ 6 دلیل + VALID؛ 11 تست جدید |
| WQ-S5 | P0 | Missing | S5 تطبیق Exact/Probable/Mismatch | match_pairs.csv وجود ندارد (مالک) |
| WQ-S6 | P0 | Done | S6 مقایسه و ارزان‌ترین | PriceComparison.kt؛ 10 تست جدید؛ MatchLevel/StockStatus |
| WQ-S7 | P0 | Blocked | S7 Digikala: Search تا قیمت + Snapshot | Search واقعی 20 نتیجه; snapshot سبز; details endpoint 403 Blocked (منتظر fixture مالک) |
| WQ-S8a | P0 | Done | S8a اسکن (ScanManager) | ScanManager.kt؛ Flow پیشرفت؛ 3 تست جدید |
| WQ-S8b | P0 | In progress | S8b دیتابیس (ذخیره‌سازی) | تأیید شده؛ settings/dashboard persist؛ scan results in-memory |
| WQ-S9 | P0 | Done | S9 UI جست‌وجو و نتایج | SearchScreens.kt؛ SearchViewModel + 3 تست |
| WQ-S10 | P0 | Done | S10 UI منابع | Source.kt + SourcesScreen.kt؛ 6 تست |
| WQ-S11 | P0 | Done | S11 تنظیمات و داشبورد | Settings.kt + DashboardService + 2 صفحه؛ 1 تست |
| WQ-S12 | P1 | Verified-E2E | S12 منبع دوم (Technolife) | real run سبز (HEALTH=ACTIVE, SEARCH=Success) |
| WQ-S13 | P1 | Done | S13 آزمون پذیرش MVP و گزارش | docs/testing/ACCEPTANCE_MVP.md; 132+132 تست سبز |

## کارهای کشف‌شده در S1

| ID | اولویت | وضعیت | عنوان | یادداشت |
|---|---|---|---|---|
| WQ-S1-01 | P1 | Done | PriceCalculator با Double کار می‌کند (قانون پول Long/ریال) | S2 حل شد |
| WQ-S1-02 | P2 | Todo | بدون فایل Migration (*.sqm) | S8 |
| WQ-S1-03 | P2 | Todo | بدون فونت فارسی (.ttf/.otf) در composeApp | S9 (سطح B) |
| WQ-S1-04 | P2 | Todo | بدون ViewModel؛ همه صفحات در Screens.kt (307 خط) | S9–S11 |
| WQ-S1-05 | P3 | Todo | DigikalaConnector: shipping و thumbnailUrl (search) و model/mpn/gtin استخراج نمی‌شود | S7 |
| WQ-S1-06 | P3 | Todo | supportedFeatures بدون "image" و "shipping" | S7 |

## قوانین

1. هر وظیفه باید ID مستقل داشته باشد.
2. اولویت و وضعیت را همیشه به‌روز کن.
3. وظایف انجام‌شده را حذف نکن؛ وضعیت را `Done` کن.
4. وظایف محصول فقط پس از تکمیل فاز Foundation شروع شوند.
5. Skills مرتبط برای هر وظیفه در ستون یادداشت قابل ذکر است.

---

*آخرین به‌روزرسانی: 2026-12-10*

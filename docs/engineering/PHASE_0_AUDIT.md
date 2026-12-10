# PHASE 0 — Repository & Environment Audit Report

تاریخ: 2026-12-10
شاخه فعلی: main (همگام با origin/main)
Commit HEAD: e24ed3c

---

## 1. Repository Audit

### 1.1. ساختار فایل‌ها

```
PRICE INTELLIGENCE/
├── .freebuff/                  (ignored, not tracked)
│   ├── .gitignore
│   └── project-id
├── AGENTS.md
├── AGENT_STATE.md
├── ENGINEERING_DECISIONS.md
├── PROJECT_STATUS.md
├── README.md                   ("# PRICE-INTELLIGENCE")
├── WORK_QUEUE.md
└── docs/
    ├── MASTER_PROMPT.md        (کامل — 1892 خط)
    ├── architecture/.gitkeep
    ├── connectors/.gitkeep
    ├── database/.gitkeep
    ├── engineering/
    │   ├── PHASE_0_AUDIT.md   (این فایل)
    │   └── TOOLS_AND_SKILLS.md
    └── testing/.gitkeep
```

- هیچ فایل Build/Gradle/Kotlin/Android/Windows وجود ندارد.
- هیچ node_modules یا .env وجود ندارد.
- هیچ تست خودکار وجود ندارد.
- `.freebuff/` در Git ردیابی نمی‌شود (ignored).
- هیچ `.gitignore` در ریشه وجود ندارد.

### 1.2. وضعیت Git

- Remote: https://github.com/farshid78/PRICE-INTELLIGENCE.git
- شاخه‌ها: `main`, `chore/project-foundation` (هر دو local و remote)
- HEAD main: e24ed3c "Update MASTER_PROMPT.md"
- PR #1: merged (merged=true, state=closed)
- تگ: هیچ
- Working tree: `AGENTS.md` modified (alignment edit), بقیه تمیز
- تغییرات ذخیره‌نشده: فقط AGENTS.md (غیرمخرب)

### 1.3. Commits (main)

1. 2600729 — Initial commit
2. f803c7e — chore: add project engineering foundation and persistent memory files
3. f89efe6 — docs: record checkpoint, PR #1, and completed foundation tasks
4. 6c75791 — docs: simplify checkpoint log commit reference
5. 71e1827 — Merge pull request #1 from farshid78/chore/project-foundation
6. e24ed3c — Update MASTER_PROMPT.md (full prompt committed)

### 1.4. مستندات موجود

- `README.md`: فقط "# PRICE-INTELLIGENCE" (حداقلی).
- `docs/MASTER_PROMPT.md`: کامل (1892 خط)، مرجع اصلی الزامات محصول و معماری.
- `AGENTS.md`, `AGENT_STATE.md`, `PROJECT_STATUS.md`, `WORK_QUEUE.md`, `ENGINEERING_DECISIONS.md`: حافظه دائمی.
- `docs/engineering/TOOLS_AND_SKILLS.md`: ابزارها و Skills.

---

## 2. Environment Audit

### 2.1. سیستم‌عامل

- OS: Windows 10/11 (Version 10.0.26300.9974)
- Architecture: x86_64 (amd64)
- Shell: Git Bash (MINGW64)

### 2.2. ابزارهای توسعه

| ابزار | نسخه | وضعیت |
|---|---|---|
| git | 2.56.0 | نصب شده |
| node | v26.3.0 | نصب شده |
| npm | 12.2.2 | نصب شده |
| python (python311) | 3.11.9 | نصب شده |
| py (launcher) | 3.14.7 | نصب شده |
| bun (Freebuff bundled) | 1.4.2 | نصب شده |
| go | 1.26.3 | نصب شده |
| winget | 1.30.320 | نصب شده |
| curl | موجود | نصب شده |
| gh | — | نصب نشده (اختیاری) |
| java / javac | — | نصب نشده |
| gradle | — | نصب نشده |
| kotlin compiler | — | نصب نشده |
| dotnet SDK | — | نصب نشده (فقط runtime) |
| rust / cargo | — | نصب نشده |
| make / gcc / g++ | — | نصب نشده |
| Android SDK / adb | — | نصب نشده |
| Android Studio / JetBrains IDE (Android) | — | نصب نشده |

### 2.3. متغیرهای محیطی

- `JAVA_HOME`: خالی
- `ANDROID_HOME` / `ANDROID_SDK_ROOT`: خالی
- `GRADLE_HOME` / `KOTLIN_HOME`: خالی
- `GOPATH`: C:\Users\Farshid\go
- `FREEBUFF_BUN`: C:/Users/Farshid/AppData/Local/Programs/@codebufffreebuff-desktop/resources/bun/bun.exe

### 2.4. IDE نصب‌شده

- PyCharm 2026.1.1 (فقط Python، نه Android/Kotlin).

---

## 3. Dependencies Audit

- هیچ وابستگی پروژه وجود ندارد (هیچ build file، Version Catalog یا manifest).
- هیچ package.json / requirements.txt / Cargo.toml / pom.xml / build.gradle وجود ندارد.
- Stack فنی (KMP + Compose Multiplatform) هنوز انتخاب/پیاده‌سازی نشده است (PHASE 1).
- هیچ Backend/Cloud/SaaS dependency وجود ندارد (مطابق قانون Local-First).

---

## 4. Freebuff Capabilities Audit

### 4.1. Skills حساب کاربری (فعال)

عمومی (7): skill-creator, agent-browser, find-skills, frontend-design, mcp-builder, python-performance-optimization, web-design-guidelines.

مختص پروژه (10): gheymat-android-engineering, gheymat-github-actions-apk, gheymat-html-web, gheymat-local-data-storage, gheymat-persian-rtl-ui, gheymat-price-source-adapters, gheymat-product-matching-pricing, gheymat-project-audit, gheymat-qa-debugging, gheymat-security-performance.

### 4.2. ابزارهای Freebuff

- فایل: read/write/str_replace/glob/list_directory/read_files.
- ترمینال: run_terminal_command, terminal (shared), process (background).
- Git/GitHub: از طریق terminal + GitHub REST API (gh CLI نصب نیست).
- Web: web_search, read_url, researcher_web.
- تصویر: generate_image, cloud_read_image.
- اسناد/ملک: cloud_read_document, cloud_read_skill, cloud_manage_skills.
- UI/Artifacts: load_tools + call_tool (artifacts, sites, templates, inline_visuals, preview).
- Integration: search_integration_tools, get_integration_tool_schemas, run_integration_tools.
- Apps: connect_integration (GitHub متصل: farshid78).
- Elevation: request_elevation.
- Preview: preview (browser panel).

### 4.3. محدودیت‌های Freebuff/محیط

- اجرای Android/Windows Build در این محیط ممکن نیست (Java/Gradle/Android SDK نصب نیست).
- Build باید در GitHub Actions یا محیط دیگر انجام شود.
- هیچ Secret/Token در مخزن ذخیره نمی‌شود.

---

## 5. محدودیت‌های کلیدی (PHASE 0)

1. عدم وجود Java/Gradle/Android SDK → PHASE 1 (KMP setup) نیازمند نصب یا CI.
2. عدم وجود Android Studio → توسعه Android نیازمند نصب یا CI.
3. README حداقلی → باید در فازهای بعدی تکمیل شود.
4. هیچ تست خودکار → باید در PHASE 1+ ایجاد شود.
5. Stack فنی هنوز تصمیم‌گیری نشده (WQ-008).
6. gh CLI نصب نیست → PRها از طریق REST API.

---

## 6. Execution Map (PHASE 0 خروجی)

- [x] Repository شناسایی شد.
- [x] Git بررسی شد (main همگام با origin/main).
- [x] فایل‌های فعلی بررسی شدند.
- [x] نسخه‌های ابزارها بررسی شدند.
- [x] محیط Build بررسی شد (Java/Gradle/Android SDK غایب).
- [x] Skills و Plugins شناسایی شدند.
- [x] محدودیت‌های محیط ثبت شدند.
- [x] وضعیت Android/Windows Build بررسی شد (امکان local build نیست).
- [x] ساختار پروژه فعلی ارزیابی شد (فقط docs/foundation).
- [x] مستندات استمرار کار موجود است.
- [x] معماری نهایی در MASTER_PROMPT.md مستند شد (مرجع اصلی).
- [x] Work Queue موجود است (WQ-001..WQ-015).
- [ ] PHASE 1: شروع کد محصول (نیازمند تصمیم کاربر برای نصب ابزارها / CI).

---

## 7. اقدام بعدی (Next Exact Action)

1. کاربر تصمیم بگیرد: نصب Java/Gradle/Android SDK به‌صورت محلی یا استفاده از GitHub Actions برای Build.
2. تعریف scope محصول و Stack فنی (WQ-007, WQ-008).
3. شروع PHASE 1 — Architecture Foundation (KMP + Compose Multiplatform) با مرجع MASTER_PROMPT.md.

---

## 10. ریسک‌های فنی، حقوقی و اجرایی (دریافت اطلاعات از فروشگاه‌ها)

### 10.1. ریسک‌های فنی
- تغییر ساختار HTML/JSON فروشگاه → STRUCTURE_CHANGED / DEGRADED.
- محدودیت نرخ (Rate Limit) و Timeout → Retry Policy + Rate Limiting + Timeout.
- داده ناقص یا نامعتبر (قیمت صفر، کالا بدون شناسه) → رد در Normalizer، ثبت Data Quality Status.
- ابهام ریال/تومان → ثبت واحد اصلی پول، بدون فرض صفر.
- ناپایداری سایت‌های پویا (JS rendering) → ارزیابی جداگانه روش مناسب.
- رشد ذخیره‌سازی (Price History append-only) → Index، Cleanup Policy، تست حجم.
- هم‌زمانی نوشتن در DB → Transaction + Concurrency Test.

### 10.2. ریسک‌های حقوقی
- شرایط استفاده (ToS) فروشگاه‌ها → فقط روش‌های مجاز (API رسمی، فید محصولات، داده عمومی مجاز).
- robots.txt و محدودیت‌های دسترسی → رعایت سیاست‌ها.
- حق تکثیر تصاویر/توضیحات محصول → ذکر منبع داده، بدون توزیع مجدد غیرمجاز.
- ممنوعیت دور زدن CAPTCHA/احراز هویت/ضدربات → رعایت کامل (قانون 3.4/6.4).
- جمع‌آوری داده شخصی → Local-First، بدون Telemetry اجباری.

### 10.3. ریسک‌های اجرایی
- خرابی یک فروشگاه نباید کل برنامه را متوقف کند (Connector مستقل + Health Status).
- محدودیت‌های Android (WorkManager، باتری، پس‌زمینه) → زمان‌بندی واقع‌بینانه، بدون وعده اسکن مداوم.
- Windows: چند نمونه متناقض → جلوگیری؛ مسیر داده پایدار (نه پوشه نصب).
- GitHub Actions: Secrets برای Signing؛ بدون Secret ساخت Debug ادامه یابد.
- کمبود ابزار محلی (Java/Gradle/Android SDK) → Build در CI یا نصب با تأیید کاربر.

---

*این گزارش در PHASE 0 تهیه شد. هیچ تغییر مخربی انجام نشد.*
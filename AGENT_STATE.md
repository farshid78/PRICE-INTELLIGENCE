# AGENT_STATE.md

## قالب دائمی Checkpoint

این فایل برای ثبت وضعیت فعلی کار و ادامه کار پس از توقف (حتی پس از چند روز) استفاده می‌شود.
در پایان هر مرحله، یک Checkpoint جدید اضافه کن.

---

## وضعیت فعلی

### فاز
PHASE 01 — Final Architecture & Engineering Decisions (در حال انجام).

### آخرین Checkpoint
- شناسه: CP-003
- تاریخ: 2026-12-10
- شاخه: feat/phase-01-architecture
- Commit: (pending)
- Pull Request: (pending)
- خلاصه: PHASE 01 — معماری نهایی و تصمیمات فنی. اسناد ARCHITECTURE، COMPATIBILITY_MATRIX، MODULE_CONTRACTS ایجاد شد؛ ADRهای ED-008..ED-015 ثبت شد.

### کار انجام‌شده
- بررسی ساختار فعلی Repository (فقط README.md).
- خواندن README و تمام فایل‌های موجود.
- بررسی وضعیت Git و شاخه (main، تمیز).
- همگام‌سازی workspace با شاخه main.
- شناسایی ابزارها و Skills (نتیجه در docs/engineering/TOOLS_AND_SKILLS.md).
- ایجاد ساختار docs و زیرپوشه‌ها.
- ایجاد فایل‌های زیرساخت: AGENTS.md، AGENT_STATE.md، PROJECT_STATUS.md، WORK_QUEUE.md، ENGINEERING_DECISIONS.md، docs/MASTER_PROMPT.md، docs/engineering/TOOLS_AND_SKILLS.md.

### کار در حال انجام
- هیچ (فاز Foundation تکمیل شد؛ PR #1 در انتظار بررسی کاربر).

### اقدام بعدی
1. بررسی PR #1 توسط کاربر.
2. در صورت تأیید، merge به main.
3. شروع فاز بعدی: تعریف scope و معماری محصول (WQ-007).

### مسدودکننده‌ها (Blockers)
- هیچ.

### یادداشت محیط
- OS: Windows 10/11 (Git Bash).
- Git: 2.56.0.
- Node: v26.3.0 / npm 12.2.2.
- Python: 3.14.7 (py)؛ pip 26.3.
- Bun: 1.4.2.
- Go: 1.26.3.
- pytest: 8.3.4.
- gh CLI: نصب نیست.
- Java: نصب نیست.
- .NET SDK: نصب نیست.
- Rust/Cargo: نصب نیست.
- pnpm/yarn: نصب نیست.

---

## Checkpoint Log

| # | تاریخ | شاخه | Commit | خلاصه |
|---|---|---|---|---|
| CP-001 | 2026-12-10 | chore/project-foundation | f803c7e | آماده‌سازی زیرساخت مهندسی و حافظه دائمی |
| CP-002 | 2026-12-10 | main | e24ed3c | PHASE 0 audit؛ PR #1 merged؛ main sync؛ MASTER_PROMPT کامل |
| CP-003 | 2026-12-10 | feat/phase-01-architecture | (pending) | PHASE 01 معماری نهایی؛ ADRها؛ ماتریس سازگاری |

---

## قالب Checkpoint جدید

برای ثبت Checkpoint جدید، از قالب زیر استفاده کن:

```
### Checkpoint CP-XXX
- شناسه:
- تاریخ:
- شاخه:
- Commit:
- فاز:
- کار انجام‌شده:
  - ...
- کار در حال انجام:
  - ...
- اقدام بعدی:
  1. ...
- مسدودکننده‌ها:
  - ...
- یادداشت محیط:
  - ...
```

### قوانین به‌روزرسانی
1. هرگز Checkpoint قبلی را حذف نکن؛ فقط اضافه کن.
2. وضعیت فعلی را همیشه در بالای فایل نگه دار.
3. Commit hash را پس از commit واقعی پر کن.
4. اگر کار متوقف شد، "کار در حال انجام" و "اقدام بعدی" را کامل بنویس تا ادامه کار ممکن باشد.

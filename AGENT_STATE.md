# AGENT_STATE.md

## قالب دائمی Checkpoint

این فایل برای ثبت وضعیت فعلی کار و ادامه کار پس از توقف (حتی پس از چند روز) استفاده می‌شود.
در پایان هر مرحله، یک Checkpoint جدید اضافه کن.

---

## وضعیت فعلی

### فاز
PHASE 00 تا PHASE 14 — تمام شد و در `main` ادغام شد.

### آخرین Checkpoint
- شناسه: CP-005
- تاریخ: 2026-12-11
- شاخه: main
- Commit: 8d8cffe (merge PR #16)
- Pull Request: #2..#16 همه merged
- خلاصه: همه ۱۵ PR فازها به ترتیب در `main` ادغام شد. `main` داخل ریموت ۱۰۷ فایل دارد و شامل کل کد ۱۵ فاز است.

### کار انجام‌شده
- بررسی ساختار فعلی Repository (فقط README.md).
- خواندن README و تمام فایل‌های موجود.
- بررسی وضعیت Git و شاخه (main، تمیز).
- همگام‌سازی workspace با شاخه main.
- شناسایی ابزارها و Skills (نتیجه در docs/engineering/TOOLS_AND_SKILLS.md).
- ایجاد ساختار docs و زیرپوشه‌ها.
- ایجاد فایل‌های زیرساخت: AGENTS.md، AGENT_STATE.md، PROJECT_STATUS.md، WORK_QUEUE.md، ENGINEERING_DECISIONS.md، docs/MASTER_PROMPT.md، docs/engineering/TOOLS_AND_SKILLS.md.

### کار در حال انجام
- هیچ. همه فازها در `main` ادغام شدند.

### اقدام بعدی
1. بررسی نتیجه اجرای CI روی `main` (workflow: CI Build & Test).
2. تصمیم درباره انتشار رسمی (Tag + GitHub Release).
3. ادامه کار محصول روی `main`.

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
| CP-003 | 2026-12-10 | feat/phase-01-architecture | d6cdb6f | PHASE 01 معماری نهایی؛ ADRها؛ ماتریس سازگاری |
| CP-004 | 2026-12-10 | release/phase-14-final-release | c379da9 | PHASE 02..14 اجرا و PRهای #3..#16 ایجاد شد (بدون merge) |
| CP-005 | 2026-12-11 | main | 8d8cffe | merge PRهای #2..#16 به main؛ کل پروژه روی main قابل مشاهده است |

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

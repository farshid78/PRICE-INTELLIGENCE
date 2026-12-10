# AGENT_STATE.md

## قالب دائمی Checkpoint

این فایل برای ثبت وضعیت فعلی کار و ادامه کار پس از توقف (حتی پس از چند روز) استفاده می‌شود.
در پایان هر مرحله، یک Checkpoint جدید اضافه کن.

---

## وضعیت فعلی

### فاز
Foundation / آماده‌سازی زیرساخت مهندسی (بدون کد محصول).

### آخرین Checkpoint
- شناسه: CP-001
- تاریخ: 2026-12-10
- شاخه: chore/project-foundation (در حال ایجاد)
- Commit: (پس از commit پر می‌شود)
- خلاصه: همگام‌سازی مخزن با workspace و ایجاد فایل‌های زیرساخت مهندسی.

### کار انجام‌شده
- بررسی ساختار فعلی Repository (فقط README.md).
- خواندن README و تمام فایل‌های موجود.
- بررسی وضعیت Git و شاخه (main، تمیز).
- همگام‌سازی workspace با شاخه main.
- شناسایی ابزارها و Skills (نتیجه در docs/engineering/TOOLS_AND_SKILLS.md).
- ایجاد ساختار docs و زیرپوشه‌ها.
- ایجاد فایل‌های زیرساخت: AGENTS.md، AGENT_STATE.md، PROJECT_STATUS.md، WORK_QUEUE.md، ENGINEERING_DECISIONS.md، docs/MASTER_PROMPT.md، docs/engineering/TOOLS_AND_SKILLS.md.

### کار در حال انجام
- تکمیل فایل‌های زیرساخت و ثبت Checkpoint.
- ایجاد شاخه `chore/project-foundation`، commit و push.
- ایجاد Pull Request به `main`.

### اقدام بعدی
1. بررسی Diff.
2. اجرای تست‌های قابل اجرا (در صورت وجود).
3. ایجاد شاخه `chore/project-foundation`.
4. Commit تغییرات.
5. Push شاخه.
6. ایجاد Pull Request به `main` (بدون merge).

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
| CP-001 | 2026-12-10 | chore/project-foundation | (pending) | آماده‌سازی زیرساخت مهندسی و حافظه دائمی |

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

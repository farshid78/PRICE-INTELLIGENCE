# WORK_QUEUE.md

## فرمت

| ID | اولویت | وضعیت | عنوان | یادداشت |
|---|---|---|---|---|

اولویت‌ها: P0 (فوری)، P1 (بالا)، P2 (متوسط)، P3 (پایین).
وضعیت‌ها: Todo، In progress، Done، Blocked.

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

## قوانین

1. هر وظیفه باید ID مستقل داشته باشد.
2. اولویت و وضعیت را همیشه به‌روز کن.
3. وظایف انجام‌شده را حذف نکن؛ وضعیت را `Done` کن.
4. وظایف محصول فقط پس از تکمیل فاز Foundation شروع شوند.
5. Skills مرتبط برای هر وظیفه در ستون یادداشت قابل ذکر است.

---

*آخرین به‌روزرسانی: 2026-12-10*

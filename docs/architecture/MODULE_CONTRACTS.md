# MODULE_CONTRACTS.md — قراردادهای ماژول‌ها

PHASE 01. جزئیات پیاده‌سازی در PHASE 02+.

## 1. قرارداد ماژول‌ها (Module Contract)

- هر ماژول `api` (انتزاع‌ها) و `impl` (پیاده‌سازی) دارد.
- وابستگی فقط به `api` ماژول‌های دیگر.
- هیچ ماژولی به `impl` ماژول دیگر وابسته نیست.
- ماژول‌ها از طریق Koin به هم متصل می‌شوند.

## 2. قرارداد Connector (StoreConnector)

```kotlin
interface StoreConnector {
    val storeId: String
    val connectorVersion: String
    suspend fun healthCheck(): ConnectorStatus
    suspend fun search(query: String): Result<List<SearchResult>>
    suspend fun getProductDetails(url: String): Result<ProductDetails>
    suspend fun getPrice(listingId: String): Result<PriceResult>
    suspend fun getStock(listingId: String): Result<StockResult>
    // ...
}
```

- وضعیت: ACTIVE / DEGRADED / TEMPORARILY_UNAVAILABLE / AUTH_REQUIRED / BLOCKED / STRUCTURE_CHANGED / DISABLED.
- اگر استخراج شکست خورد، اطلاعات ساختگی تولید نمی‌شود.
- هر فروشگاه به‌صورت مستقل فعال/غیرفعال می‌شود.

## 3. مدل خطا (AppError)

```kotlin
sealed class AppError {
    data class NetworkError(val cause: Throwable) : AppError()
    data class ParseError(val message: String) : AppError()
    data class DatabaseError(val cause: Throwable) : AppError()
    data class ValidationError(val field: String) : AppError()
    data class NotFound(val id: String) : AppError()
    data class Unknown(val cause: Throwable) : AppError()
}
```

- هر خطا شامل پیام کاربر (فارسی) و جزئیات فنی (Log).
- بدون Catch عمومی؛ خطاهای قابل بازیابی صریح.

## 4. مدل Job (ScanJob)

- وضعیت: QUEUED / RUNNING / RETRY_WAIT / COMPLETED / PARTIAL / FAILED / CANCELLED.
- فیلدها: id، status، startedAt، finishedAt، attemptCount، errorReason، processedCount، changedCount.
- یک Job نباید Job نامحدود ایجاد کند.

## 5. مدل Logging (Logger)

- Abstraction `Logger` در `core/common`؛ پیاده‌سازی Kermit.
- سطوح: DEBUG / INFO / WARN / ERROR.
- بدون ثبت Secret/Token/داده محرمانه.

## 6. مدل Repository

- interface در `core/domain` (مثلاً `ProductRepository`).
- پیاده‌سازی در `core/database` یا `features`.
- برگرداندن `Flow` برای داده واکنشی، `suspend` برای عملیات.
- Repository واحد نقطه دسترسی به داده برای UI.

## 7. مدیریت تنظیمات (AppSettings)

- `AppSettings` در DB (جدول AppSettings) + Preferences برای تنظیمات سبک.
- تنظیمات حساس در `core/security` (رمزنگاری).

## 8. مدیریت مهاجرت دیتابیس

- مهاجرت‌های نسخه‌بندی‌شده (SQLDelight migrations).
- Backup قبل از مهاجرت مخرب.
- مسیر Recovery مستند.
- تست Migration در CI.

---

*PHASE 01 — Module contracts (documentation only).*
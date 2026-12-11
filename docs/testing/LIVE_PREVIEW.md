# Live Preview (Desktop)

## نتیجه اجرای واقعی

- دستور `.\gradlew.bat :composeApp:hotRunJvm` → تسک پیدا نشد (نام درست `hotRunDesktop` است).
- دستور `.\gradlew.bat :composeApp:hotRunDesktop` → شکست: `Could not resolve all files for configuration ':composeApp:composeHotReloadDevTools'` (org.jetbrains.compose.hot-reload:hot-reload-devtools:1.3.0 requires androidx.compose.runtime:runtime:1.11.2 و ...) — وابستگی در مخازن موجود نیست.
- دستور `.\gradlew.bat :composeApp:desktopRun` → شکست: "No main class specified and classpath is not an executable jar" (carrier task برای IDE؛ main class از CLI قابل تنظیم نیست).
- دستور `.\gradlew.bat :composeApp:run` → تسک پیدا نشد.

## دستورات

- Hot reload (در صورت رفع وابستگی): `.\gradlew.bat :composeApp:hotRunDesktop`
- جایگزین (IDE): باز کردن پروژه در IntelliJ/Android Studio و اجرای `desktopRun` یا `MainKt`.
- بسته‌بندی دسکتاپ (بدون hot reload): `.\gradlew.bat :composeApp:desktopJar` (سبز).

## شرایط

- Hot reload نیاز به JetBrains Runtime (JBR) و JDK حداکثر 21 دارد؛ پروژه JDK 17 استفاده می‌کند.
- Compose Multiplatform: 1.13.0 (libs.versions.toml).
- Hot reload پلاگین صریح اعمال نشده؛ از پلاگین org.jetbrains.compose (1.13.0) آمده است.
## هشدار مسیر

- مسیر پروژه مالک: `C:\Users\Farshid\Desktop\PRICE INTELLIGENCE` (با فاصله). نسخه دیگر `StudioProjects\PRICE-INTELLIGENCE` دیده شده؛ فقط یک نسخه را اجرا کن.
- فاصله در نام پوشه ممکن است برخی اسکریپت‌ها را بشکند؛ از Gradle Wrapper استفاده کن.

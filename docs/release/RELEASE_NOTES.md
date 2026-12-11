# Price Intelligence — Release Notes (Draft)

Version: 0.1.0

## Summary
Local-first price comparison for Iranian stores. Android + Windows desktop.

## Artifacts
- Android: Debug APK, Release APK (signed if secrets present).
- Windows: EXE installer (bundled runtime, no manual Java install).
- Portable ZIP: if supported by build.
- SHA256SUMS.txt

## Known Limitations
- Digikala connector uses public endpoint (unofficial); may break if API changes.
- Technolife connector not yet implemented.
- Image/Barcode search deferred.
- Backup/Restore UI stub only.
- Build not verified locally (network constraints); CI must verify.
- Windows code signing: not signed (no certificate). SmartScreen may warn.
- Android release signing: requires GitHub Secrets (ANDROID_KEYSTORE_BASE64, etc.). Without them, unsigned release APK.

## Verification Required Before Official Release
- Install APK on device, run, check DB path, search, compare, alerts.
- Install EXE on Windows, run, check data dir, search, compare.
- Run full test suite in CI.
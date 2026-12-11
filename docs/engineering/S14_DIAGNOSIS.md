# S14 Diagnosis

## Funnel (real search "Samsung Galaxy S25 Ultra", desktop)
- Digikala: 20 raw → 20 valid (after fix globalSeen) → 20 items.
- Technolife: 30 raw → 30 valid → 30 items.
- Total: 50 items (E2E_RealSearchTest green).

## Root cause found
- Validator.validate(SearchResult) and ScanManager used stateful globalSeen; second scan rejected all as DUPLICATE. Fixed by using emptySet() (file: Validation.kt, ScanManager.kt).
- Digikala details endpoint 403: scan falls back to search result data (no crash).
- Technolife desktop engine CIO 8192 limit: fixed by switching to OkHttp.

## Rejected suspects
- Normalizer did not delete results (normalizeText preserves title).
- Network: real search returned 50 items.
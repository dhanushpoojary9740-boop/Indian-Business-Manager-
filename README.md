# Bharat Tycoon Pro — Native Kotlin Indian Business & Conglomerate Simulator

**Bharat Tycoon Pro** is a realistic Indian business, corporate governance, supply-chain, and accounting simulation built **100% natively in Kotlin & Jetpack Compose**.

## Key Architecture
- **UI:** Jetpack Compose + Material 3 Dark Fintech Executive Terminal
- **Engines:** `BusinessEngine`, `AccountingEngine`, `ObligationScheduler`, `IndustryOperationsEngine`, `SupplyChainEngine`, `EconomyEngine`, `CorporateManager`, `FinanceManager`, `VentureManager`, `TreasuryManager`, `SaveManager`, `SaveMigrationEngine`
- **Persistence:** 3-slot CRC32-verified rotating saves with timestamp ordering (`savedAtMillis`) and sequential `v1 -> v11` schema migrations
- **Release Signing:** Package ID `com.dhanush.bharatvyaparpro` with monotonic `versionCode` (`100 + github.run_number`) using `MAFIA_*` keystore secrets.

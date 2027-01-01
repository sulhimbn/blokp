# Test Gap Analysis — com.example.iurankomplek (Android)

## 1. Feature Map (source + mock API)

**Activities:** MainActivity (user list/search/filter), MenuActivity, DashboardActivity, PaymentActivity, LaporanActivity, TransactionHistoryActivity, VendorManagementActivity, WorkOrderDetailActivity, CommunicationActivity.

**Fragments:** AnnouncementsFragment, CommunityFragment, MessagesFragment, VendorCommunication/Database/Performance, WorkOrderManagement.

**ViewModels:** UserViewModel, PaymentViewModel, FinancialViewModel, VendorViewModel, Dashboard/Announcement/Community/Message.

**Repositories:** UserRepository(Impl), PemanfaatanRepository(Impl), VendorRepository(Impl), TransactionRepository, BaseRepository.

**Data/network:** ApiService (GET users, GET pemanfaatan), ApiConfig, SecurityConfig, NetworkUtils, CacheManager, SecurityManager, ErrorHandler, DataValidator, FinancialCalculator, WebhookSecurityUtil, PaymentService + Mock/RealPaymentGateway, WebhookReceiver, MockPaymentGateway, Receipt/ReceiptGenerator, UserSessionManager, Room TransactionDao/Database/Converters.

**Export:** ReportExporter (CSV/PDF), ExportFormat.

**Mock API (mock-api/app.py):** GET /data/.../ (users default), /users (users.json), /pemanfaatan (pemanfaatan.json). No payment/webhook/vendor/workorder endpoints.

## 2. Existing tests inventory

Unit (app/src/test): ExampleUnitTest (tautological), FinancialCalculatorTest (10 tests, solid), FinancialViewModelTest, DataModelTest, ValidatedDataItemTest, PemanfaatanAdapterTest, UserAdapterTest, VendorAdapterTest, VendorModelTest, VendorViewModelTest, UserRepositoryImplTest, PemanfaatanRepositoryImplTest, VendorRepositoryImplTest, UserViewModelTest, UserSessionManagerTest, ConvertersTest, CacheManagerTest, DataValidatorTest, ErrorHandlerTest, SecurityManagerTest, WebhookSecurityUtilTest, PaymentProcessingTest, PaymentApiTest, EventBusTest, Network* tests, ApiConfig/Integration, LaporanActivityCalculationTest (5 tests; some tautological "does not affect"), MainActivityTest.

Instrumented (androidTest): ExampleInstrumentedTest (tautological package name), MainActivityEspressoTest.

Weak/tautological: ExampleUnitTest, ExampleInstrumentedTest, some MainActivityTest/Laporan "does not affect" assertions; tests likely assert constants rather than behavior.

## 3. Coverage gaps (critical paths)

1. Login/session lifecycle (UserSessionManager) — partial unit tests only; no E2E login → session persistence → logout.
2. Payment creation/validation — PaymentActivity UI untested; amount validation, method selection, status flow.
3. Webhook signature + idempotency/duplicate handling — WebhookSecurityUtil unit only; WebhookReceiver integration + duplicate event not tested.
4. Financial calculations (iuran totals, rekap, *3 multiplier in LaporanActivity) — unit exists but no E2E verifying displayed totals.
5. CSV/PDF export — ReportExporter not tested (file creation, formatting, permissions).
6. Transaction persistence (Room) — TransactionDao/Converters unit only; no DB integration/instrumented.
7. Vendor/work order flows — fragments/adapters unit but no E2E create/update/status.
8. Error handling/offline — NetworkUtils/ErrorHandler unit; no UI offline states.
9. Intents/deep links — none tested.
10. User list pagination/search/filter — adapter tests only; no UI.

## 4. E2E/UI test matrix (Espresso unless noted)

- Screen: MainActivity (user list). Precondition: mock API users.json. Actions: launch, scroll, search "name". Expected: rv_users populated, item name displayed. IDs: rv_users, searchInput, item_name. Missing: stable list item text IDs? itemEmail exists.
- Screen: PaymentActivity. Precondition: logged-in session. Data: none. Actions: enter amount, select spinner, click btn_pay. Expected: status text, transaction persisted. IDs: et_amount, spinner_payment_method, btn_pay, tvPaymentStatus. Missing: amount validation error text id.
- Screen: LaporanActivity. Precondition: pemanfaatan loaded. Actions: open. Expected: totals displayed (tvTotalCollected etc). IDs: rv_laporan, tvTotalCollected, tvTotalDue, tvTotalExpenses.
- Screen: TransactionHistoryActivity. Precondition: saved transactions. Actions: open, scroll. Expected: list. IDs: rv_transaction_history, item fields.
- Screen: VendorManagementActivity. IDs: vendorRecyclerView, searchFilterView. Missing: add vendor button id.
- Screen: WorkOrderDetailActivity. IDs: workOrder* fields. Missing: status change button.
- Deep links: none defined in manifest? Check intent-filters.

## 5. Recommended smallest high-value automated tests

Files to add:
- app/src/androidTest/.../PaymentActivityEspressoTest.kt — testPaymentValidAmountShowsSuccess, testPaymentEmptyAmountShowsError.
- app/src/androidTest/.../LaporanActivityEspressoTest.kt — testTotalsDisplayed.
- app/src/test/.../ReportExporterTest.kt — testCsvExportCreatesFile.
- app/src/test/.../WebhookReceiverTest.kt — testDuplicateWebhookIgnored, testInvalidSignatureRejected.
- app/src/test/.../TransactionDaoTest.kt (instrumented) — testInsertAndQuery.
- app/src/androidTest/.../MainActivitySearchEspressoTest.kt — testSearchFiltersList.
- app/src/test/.../UserSessionManagerTest additions — testSessionExpiry.

Top 8 gaps:
1. Payment flow UI untested
2. Webhook idempotency untested
3. Export (CSV/PDF) untested
4. Room transaction persistence untested
5. Laporan totals UI unverified
6. Session lifecycle E2E missing
7. Vendor/work order flows untested
8. Offline/error UI states untested

E2E flows: Login→Dashboard→Payment→History; Dashboard→Laporan totals; MainActivity search; Vendor→WorkOrder detail; Export report.

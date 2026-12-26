# Changelog

## 0.7.0

Follows the API contract 0.7.0 (128 operations): workspaces.

### Added

- `workspaces()`: `create` (optional `Idempotency-Key`), `list`, `iterate` (filter by `externalId`), `get`, `update`, `updateFields` (sends `null`, to remove `monthlyLimit`) and `usage`. Creating needs a paid plan and returns a workspace, never an API key.
- `Corvo-Workspace` header: `Corvo.builder().workspaceId(id)`, `corvo.withWorkspace(id)` and `withoutWorkspace()`. Sent only on the operations that declare it.
- Webhooks: `WebhookEventEnvelope` (the event body, with `workspaceId`) and `WebhookDelivery.workspaceId`.
- `QuotaStatus.shared`; the `reason` `workspace_limit_reached`; the credit transaction `source` `shared`.
- Error codes `ERROR_WORKSPACE_*` and `ERROR_ACCOUNT_DELETION_PENDING` arrive in `CorvoApiError.code()` like any other.
- The API now limits requests to 300 per minute per key and workspace, and 1200 per minute per key.

### Compatibility

- Additive: `QuotaStatus` and `WebhookDelivery` keep a constructor with the previous arguments. Record deconstruction patterns over them would need the new components.
- Without a workspace, requests are the same as in 0.6.0, apart from the version in `User-Agent: corvo-nfse-java/0.7.0`.

## 0.6.0

Follows the API contract 0.6.0 (123 operations), including its 0.5.0 changes and the unreleased ones of 2026-12-25.

### Added

- 12 operations. Office mode: `certificates().listOffice`, `uploadOffice`, `replaceOffice`, `removeOffice`, `companies().createBatch`, `settings().get` and `update`. NF-e marketplaces: `nfeMarketplaces().list`, `save`, `remove`. MEI limit: `meiLimit().get` and `setManualRevenue`.
- `companies().list` and `iterate` filter by `proxyStatus`; `companies().updateFields(id, map)` sends `null` values (`certificateId`, `openingDate`).
- NF-e: `indPres` and `intermediary` (`NfeInvoiceParams.withIndPres`, `withIntermediary`).
- Service export: `ForeignTrade` on `InvoiceCreateParams.Service` and `ServiceSnapshot`; customer address `number`, `district`, `complement`, `cityCode`.
- New fields: `Company` (`certificateId`, `dpsSeries`, `openingDate`, `proxyStatus`, `proxyCheckedAt`, `proxyLastError`), `Certificate.purpose`, `CnpjProfile.openingDate`, `Invoice` (`certificate`, `authorizedBy`, `warnings`), `NfeAccepted.warnings`, `NfeValidation.warnings`, `InvoiceSummary` (`customerName`, `description`, `itemCount`, `scheduledFor`, `portalFlag`, `errorCode`, `errorMessage`), `SavedCustomer` (`id`, `foreign`), service tax profiles (`approximateTaxRates`, `pisCofinsCst`), `IntegrationOperationDetail.remembersCustomer`, `SetDpsSequence.series`, `openingDate` and `dpsSeries` on company creation.
- `SchemaCoverageTest`: every schema property of the contract has a field.

### Fixed

- `error.matches()` is filled for `ERROR_EXTERNAL_ID_AMBIGUOUS`, the code the contract declares (only the code without prefix was recognized).

### Compatibility

- Records that gained components keep a constructor with the previous arguments. Record deconstruction patterns over them would need the new components.
- `Certificate.companyId` is `null` for an office certificate and `SavedCustomer.taxId` for a customer abroad.
- `User-Agent: corvo-nfse-java/0.6.0`.

## 0.4.0

Follows the API contract 0.4.0 (111 operations, `openapi.json`): NF-e (model 55) and NFC-e (model 65) next to the NFS-e, plus the other additions of the contract. Additive: no public method was removed or renamed.

### Final contract

The test `openapi.json` is the final 0.4.0 contract. On `getByExternalId`, a `409 EXTERNAL_ID_AMBIGUOUS` now fills `error.matches()` with the notes that share the reference (`id`, `type`, `status`, `createdAt`); `error.details()` stays for field-level problems.

### Added

- 17 operations. NF-e and NFC-e on `invoices()`: `createNfe`, `createNfce` (`createProduct` by type), `validate` (dry-run, optional XML), `getDocument` and `getByExternalId` (invoice union by `type`, `InvoiceDocument`), `cancelNfe`, `correct` (correction letter, CC-e), `resubmit`, `discard`, `sync`, `numberGaps`, `createInutilization`, `listInutilizations`. Company: `companies().getNfeSettings` (with `check=sefaz`) and `updateNfeSettings`. DPS numbering: `dpsSequence().check` and `confirm`. Integrations: `operations().listPending`, `get`, `ignore`, `resolve`.
- Models: `NfeInvoiceParams` and `NfceInvoiceParams` (items with ncm, cfop, csosn, pCredSN, discount, freight, insurance, other; recipient with taxId, indIeDest and address; payments with tPag, amount and card), `Nfe` (with `NfeItemResult`, `NfeTotals`, `NfeError`, `NfeEvent`), `NfeAccepted` (also the off-line NFC-e answer with `qrCode`, `xmlUrl`, `pdfUrl`), `NfeCreateResult` (note or schedule), `NfeSettings`, `NfeReadiness`, `NfeValidation`, `NfeInutilization`, `NfeNumberGap`, `NfeTimelineEntry`, `InvoiceSummary`, `OverviewNfeItem`, `DpsNumberingCheck`, `IntegrationOperationDetail` and more.
- Tax preview of products: `invoices().calculateProducts(ProductCalculateParams)` returns `ProductCalculation` (approximate taxes, CSOSN 101 credit, `warnings` with `code` and `message`). The final contract declares this answer as `ProductCalculation`, and `calculateProducts` returns exactly that.
- Lists: `invoices().list(InvoiceListFilter)` (adds `origin`), `listNfe` (type `nfe` or `nfce`), `listAll` (`type=all`) and their `iterate` versions; `externalId` works for every type. `invoices().nfeEvents(id)` reads the NF-e timeline (no pagination).
- `schedules().list(..., type, ...)` and `listRuns(id, type, ...)`; `serviceFavorites().list(companyId, kind)` and product favorites (`CreateServiceFavorite.product`); saved customers carry `address`, `indIeDest` and `stateRegistration`; `webhooks().deliveries().list(...)` filters by `invoiceId`, `documentId`, `eventType` and `status`; `invoices().sendEmail(id, email, regenerateLink, key)`; `invoices().pdf(id, layout)`.
- `WebhookEvent`: the 42 event types of the contract as constants (`nfe.document.*`, `nfce.document.*`, `nfe.inutilization.*`, contingency).
- New fields: `Invoice.type`, `Schedule.type`, `CnpjProfile.cnae`, `secondaryCnaes`, `suggestedServiceCode`, `QuotaStatus.avulsoBalance`, `PortalStatus.authorities` and `connection`, `IntegrationProvider.webhookEvents`, `IntegrationOperation.provider`, `connectionId`, `environment`, `WebhookDelivery.invoiceId` and `documentId`.

### Changed

- Output records got new components, so a `new Invoice(...)`, `new Schedule(...)`, `new SavedCustomer(...)`, `new CnpjProfile(...)`, `new QuotaStatus(...)`, `new PortalStatus(...)`, `new IntegrationProvider(...)`, `new IntegrationOperation(...)`, `new ServiceFavorite(...)` or `new WebhookDelivery(...)` written by hand needs the new arguments (reading an answer is not affected). Input records keep their old constructors (`UpdateCustomer`, `CreateServiceFavorite`, `RequestInvoiceEmail`).
- `invoices().get(id)` still returns `Invoice`: for an NF-e or NFC-e use `getDocument` or `getNfe`. `InvoiceOverview.recentInvoices` keeps the type `List<Invoice>`: an NF-e line fills only the fields it shares (`id`, `type`, `status`, `companyId`, `environment`, `externalId`, `accessKey`).
- `invoices().cancel` is for the NFS-e; `cancelNfe` is for the NF-e and NFC-e.
- `User-Agent: corvo-nfse-java/0.4.0`.
- `OperationCoverageTest` now checks 111 operations against contract 0.4.0.

## 0.3.0

Follows the API contract 0.3.0 (94 operations, `openapi.json`).

### Breaking

- `invoices().create(...)` returns `Result<InvoiceCreateResult>`: `SCHEDULE` and the new `RECURRING` answer with a schedule, not an invoice (`isSchedule()`, `schedule()`, `invoice()`).
- Plan slugs are now `free`, `solo`, `equipe`, `empresa`, `escala` (and `self-hosted`); `developer`, `growth`, `scale` and `volume` are gone. Treat the slug as an open string.
- `CreditBalance`: `overageUnits`, `overageAmountCents` and `tenantId` removed; `planRemaining` and `avulsoBalance` added; `balance` and the amounts are integers.
- `BillingPlanResponse`: `usage.overage_units` and `usage.overage_amount_cents` removed; `usage.avulso_balance`, `subscription.stripe_portal_available`, `stripe_subscription` and `pix_subscription` added. A workspace without a plan answers 404 `NO_PLAN_ASSIGNED`.
- `Invoice`, `Company`, `CreditTransaction`, `InvoiceEvent`, `Webhook`, `WebhookWithSecret` follow the contract exactly (for example `Invoice` loses `documentKeyVersion`, `Company` loses `deletedAt`, numbers that the contract types as `number` are `Double`).
- `webhooks().remove`, `webhooks().test` and `deliveries().retry` return `Deleted`, `WebhookTestResult` and `WebhookRetried` (the nested `DeletedResult`, `SentResult` and `RetryResult` are gone).
- A test key can no longer reach live webhooks (`Webhook.environment`); webhook URLs on private networks are refused by the API.

### Added

- Public `plans().list(limit, cursor, cycle)` and `plans().get(slug, cycle)` (`plans_list`, `plans_get`, no API key); they return `PlanPrice` (`monthlyEquivalentCents`, `chargeTotalCents`; replaces `PlanQuote`).
- 51 operations: `cnpj()`, `customers()`, `serviceFavorites()`, `accountantPackage()`, `invoicePackage()`, `dpsSequence()`, `fiscalProfiles()`, `serviceTaxProfiles()`, `schedules()`, `imports()` (multipart upload, template and errors CSV), `integrations()`, `fiscalPortal()`, `invoices().substitute/overview/review`, `credits().previewPurchase` (now `GET /credits/purchase/preview`).
- `invoices().list(...)` filter `customerTaxId`; `invoices().sendEmail(id, email, key)` to another address.
- Invoice request fields `purchaseOrder`, `notes`, foreign customer, `options.recurrence` (`Options.recurring`); response fields `portalFlag`, `substitutesInvoiceId`, `substitutionDescription`; event type `nfse.invoice.taker_rejected`.
- `User-Agent: corvo-nfse-java/0.3.0`; `Version` class.
- `Map` and `JsonNode` request bodies keep `null` values (to clear fields); records still drop them.
- `OperationCoverageTest` checks every operationId of the vendored `openapi.json` against the SDK.

### Changed

- `PackageSummary.total` is a decimal string (`"1234.50"`), not a number.
- `Invoice.nfseNumber`, `Invoice.dpsNumber` and `DpsSequence.lastNumber` are `Long` (int64).
- Fields the contract marks nullable (company trade name, address, municipal registration, default service code and tax rates; invoice `emailStatus`, `lastEmailStatus`, `cancellationReason`, `portalFlag`; `calculate` blocks `classification`, `applicability`, `calculation`) may be `null`; `InvoiceBatchSummary.Error.details` is a list of issues or an object.
- `invoices().sendEmail` and `imports().emit` send no body when they have no parameters.
- The company `taxId` is not accepted on update (the CNPJ is immutable); `CompanyUpdateParams` never had it.
- Binary downloads send `Accept: */*`.

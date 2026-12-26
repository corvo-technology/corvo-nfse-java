package technology.corvo.nfse.resources;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import technology.corvo.nfse.transport.DownloadedFile;
import technology.corvo.nfse.transport.HttpMethod;
import technology.corvo.nfse.transport.HttpTransport;
import technology.corvo.nfse.transport.Result;
import technology.corvo.nfse.transport.UnwrapMode;
import technology.corvo.nfse.types.Invoice;
import technology.corvo.nfse.types.InvoiceDocument;
import technology.corvo.nfse.types.InvoiceListFilter;
import technology.corvo.nfse.types.InvoiceSummary;
import technology.corvo.nfse.types.InutilizeParams;
import technology.corvo.nfse.types.Nfe;
import technology.corvo.nfse.types.NfeAccepted;
import technology.corvo.nfse.types.NfeCreateResult;
import technology.corvo.nfse.types.NfeEvent;
import technology.corvo.nfse.types.NfeInutilization;
import technology.corvo.nfse.types.NfeInvoiceParams;
import technology.corvo.nfse.types.NfeNumberGap;
import technology.corvo.nfse.types.NfeTimelineEntry;
import technology.corvo.nfse.types.NfeValidation;
import technology.corvo.nfse.types.ProductCalculateParams;
import technology.corvo.nfse.types.ProductCalculation;
import technology.corvo.nfse.types.ProductInvoiceParams;
import technology.corvo.nfse.types.InvoiceBatchItem;
import technology.corvo.nfse.types.InvoiceBatchSummary;
import technology.corvo.nfse.types.InvoiceCalculation;
import technology.corvo.nfse.types.InvoiceCancelParams;
import technology.corvo.nfse.types.InvoiceCreateParams;
import technology.corvo.nfse.types.InvoiceCreateResult;
import technology.corvo.nfse.types.InvoiceOverview;
import technology.corvo.nfse.types.InvoiceReviewResult;
import technology.corvo.nfse.types.RequestInvoiceEmail;
import technology.corvo.nfse.types.ReviewInvoices;
import technology.corvo.nfse.types.Schedule;
import technology.corvo.nfse.types.SubstituteInvoice;
import technology.corvo.nfse.types.InvoiceDownloadUrl;
import technology.corvo.nfse.types.InvoiceEmailResult;
import technology.corvo.nfse.types.InvoiceEvent;
import technology.corvo.nfse.types.Paginated;

/**
 * Invoice operations. The methods without a type are for the NFS-e; {@code createNfe}, {@code createNfce},
 * {@code getDocument}, {@code listNfe}... cover the NF-e (model 55) and the NFC-e (model 65), which share the
 * routes of {@code /invoices} and are told apart by {@code type}.
 */
public final class InvoicesResource {

	private static final String BASE = "/invoices";

	private final HttpTransport http;

	public InvoicesResource(HttpTransport http) {
		this.http = http;
	}

	/**
	 * Issues an invoice, or schedules one. Safe to retry with the same {@code idempotencyKey} without
	 * double-issuing. With {@code options.type} {@code IMMEDIATE} (default) the answer is {@code 202}
	 * with the invoice queued; with {@code SCHEDULE} or {@code RECURRING} it is {@code 202} with the
	 * schedule (see {@link InvoiceCreateResult#isSchedule()}).
	 */
	public CompletableFuture<Result<InvoiceCreateResult>> create(InvoiceCreateParams params, String idempotencyKey) {
		boolean scheduled =
				params != null
						&& params.options() != null
						&& ("SCHEDULE".equals(params.options().type()) || "RECURRING".equals(params.options().type()));
		return http.request(
						HttpMethod.POST, BASE, params, null, idempotencyKey, UnwrapMode.DATA, JsonNode.class)
				.thenApply(
						res -> {
							if (res instanceof Result.Err<JsonNode> err) {
								return Result.<InvoiceCreateResult>err(err.error());
							}
							JsonNode data = ((Result.Ok<JsonNode>) res).data();
							if (data == null) {
								return Result.<InvoiceCreateResult>ok(null);
							}
							boolean isSchedule = scheduled || data.has("next_run_on") || data.has("anchor_on");
							if (isSchedule) {
								return Result.ok(
										new InvoiceCreateResult(null, http.mapper().convertValue(data, Schedule.class)));
							}
							return Result.ok(
									new InvoiceCreateResult(http.mapper().convertValue(data, Invoice.class), null));
						});
	}

	/** Convenience overload without an idempotency key. */
	public CompletableFuture<Result<InvoiceCreateResult>> create(InvoiceCreateParams params) {
		return create(params, null);
	}

	/**
	 * Issues 1 to 50 invoices in one call, for one company or several. Items are checked one by one:
	 * valid ones are saved together, invalid ones come back {@code rejected} and are not saved. Match
	 * {@code results[].index} to the item you sent, fix only the rejected ones and send them again. Set
	 * an {@code idempotencyKey} per item; the {@code Idempotency-Key} header is not used by this route.
	 */
	public CompletableFuture<Result<InvoiceBatchSummary>> createBatch(List<InvoiceBatchItem> items) {
		List<Map<String, Object>> invoices = new java.util.ArrayList<>();
		for (InvoiceBatchItem item : items) {
			Map<String, Object> entry =
					http.mapper().convertValue(item.invoice(), new TypeReference<LinkedHashMap<String, Object>>() {});
			if (item.idempotencyKey() != null) {
				entry.put("idempotencyKey", item.idempotencyKey());
			}
			invoices.add(entry);
		}
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("invoices", invoices);
		return http.request(
				HttpMethod.POST, BASE + "/batches", body, null, null, UnwrapMode.DATA,
				InvoiceBatchSummary.class);
	}

	/**
	 * Estimates the taxes of an invoice without issuing, storing or charging anything. A fiscal gap
	 * is not an error: the result has {@code status == "blocked"} with {@code blocking} and
	 * {@code pendingFields}.
	 */
	public CompletableFuture<Result<InvoiceCalculation>> calculate(InvoiceCreateParams params) {
		return http.request(
				HttpMethod.POST, BASE + "/calculate", params, null, null, UnwrapMode.DATA,
				InvoiceCalculation.class);
	}

	/** Fetches a single invoice by id. */
	public CompletableFuture<Result<Invoice>> get(String id) {
		return http.request(
				HttpMethod.GET, BASE + "/" + encode(id), null, null, null, UnwrapMode.DATA, Invoice.class);
	}

	/** Lists one page of invoices. */
	public CompletableFuture<Result<Paginated<Invoice>>> list(
			String companyId, String status, String from, String to, String externalId, Integer limit,
			String cursor) {
		return http.list(BASE, listQuery(companyId, status, from, to, externalId, limit, cursor),
				UnwrapMode.NONE, Invoice.class);
	}

	/** Lists one page of invoices, also filtered by the customer's CPF or CNPJ (digits). */
	public CompletableFuture<Result<Paginated<Invoice>>> list(
			String companyId, String status, String from, String to, String externalId, String customerTaxId,
			Integer limit, String cursor) {
		Map<String, Object> query = listQuery(companyId, status, from, to, externalId, limit, cursor);
		query.put("customerTaxId", customerTaxId);
		return http.list(BASE, query, UnwrapMode.NONE, Invoice.class);
	}

	/** Lists one page of invoices with no filters. */
	public CompletableFuture<Result<Paginated<Invoice>>> list() {
		return list(null, null, null, null, null, null, null);
	}

	/**
	 * Walks every page of invoices lazily.
	 *
	 * <p><b>Documented exception to the never-throw rule:</b> if fetching a page fails, a
	 * {@code CorvoApiError} is thrown from the stream.
	 */
	public Stream<Invoice> iterate(
			String companyId, String status, String from, String to, String externalId, Integer limit,
			String cursor) {
		return http.iterate(BASE, listQuery(companyId, status, from, to, externalId, limit, cursor),
				UnwrapMode.NONE, Invoice.class);
	}

	/** Walks every page of invoices of one customer lazily (same exception to the never-throw rule). */
	public Stream<Invoice> iterate(
			String companyId, String status, String from, String to, String externalId, String customerTaxId,
			Integer limit, String cursor) {
		Map<String, Object> query = listQuery(companyId, status, from, to, externalId, limit, cursor);
		query.put("customerTaxId", customerTaxId);
		return http.iterate(BASE, query, UnwrapMode.NONE, Invoice.class);
	}

	/** Lists one page of an invoice's status-transition events. */
	public CompletableFuture<Result<Paginated<InvoiceEvent>>> events(String id, Integer limit, String cursor) {
		return http.list(BASE + "/" + encode(id) + "/events", CompaniesResource.listQuery(limit, cursor),
				UnwrapMode.NONE, InvoiceEvent.class);
	}

	/** Downloads the invoice PDF (binary). */
	public CompletableFuture<Result<DownloadedFile>> pdf(String id) {
		return http.requestRaw(HttpMethod.GET, BASE + "/" + encode(id) + "/pdf", null);
	}

	/** Downloads the DANFCE of an NFC-e in the given {@code layout} ({@code 80mm}, the default, or {@code a4}). */
	public CompletableFuture<Result<DownloadedFile>> pdf(String id, String layout) {
		return http.requestRaw(HttpMethod.GET, BASE + "/" + encode(id) + "/pdf", Query.of("layout", layout));
	}

	/** Downloads the invoice XML (binary). */
	public CompletableFuture<Result<DownloadedFile>> xml(String id) {
		return http.requestRaw(HttpMethod.GET, BASE + "/" + encode(id) + "/xml", null);
	}

	/** Requests a presigned download URL ({@code format} is {@code "pdf"} or {@code "xml"}). */
	public CompletableFuture<Result<InvoiceDownloadUrl>> downloadUrl(String id, String format) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("format", format);
		return http.request(
				HttpMethod.POST, BASE + "/" + encode(id) + "/download-url", body, null, null,
				UnwrapMode.DATA, InvoiceDownloadUrl.class);
	}

	/**
	 * Cancels an invoice. A queued invoice is cancelled at once ({@code status = "cancelled"}); an
	 * authorized one moves to {@code cancelling} while the cancellation is processed, and a processing
	 * one stays {@code processing} with {@code cancellationRequestedAt} set. Call {@link #get} later:
	 * {@code cancelled} when done, or back to {@code authorized} with {@code lastErrorCode} when the
	 * cancellation was rejected.
	 */
	public CompletableFuture<Result<Invoice>> cancel(String id, InvoiceCancelParams params) {
		return http.request(
				HttpMethod.POST, BASE + "/" + encode(id) + "/cancel", params, null, null, UnwrapMode.DATA,
				Invoice.class);
	}

	/**
	 * Sends the invoice by email. {@code email} is another destination than the customer's address
	 * ({@code null} uses the customer's). The invoice must be authorized with its documents ready.
	 * Idempotent when {@code idempotencyKey} is set.
	 */
	public CompletableFuture<Result<InvoiceEmailResult>> sendEmail(String id, String email, String idempotencyKey) {
		return http.request(
				HttpMethod.POST, BASE + "/" + encode(id) + "/email", email == null ? null : new RequestInvoiceEmail(email), null,
				idempotencyKey, UnwrapMode.DATA, InvoiceEmailResult.class);
	}

	/**
	 * Sends the invoice by email, optionally replacing the download link of the note ({@code
	 * regenerateLink}: the link of the e-mails already sent stops working). Works for every type.
	 */
	public CompletableFuture<Result<InvoiceEmailResult>> sendEmail(
			String id, String email, boolean regenerateLink, String idempotencyKey) {
		return http.request(
				HttpMethod.POST, BASE + "/" + encode(id) + "/email", new RequestInvoiceEmail(email, regenerateLink),
				null, idempotencyKey, UnwrapMode.DATA, InvoiceEmailResult.class);
	}

	/** Sends the invoice to the customer by email. Idempotent when {@code idempotencyKey} is set. */
	public CompletableFuture<Result<InvoiceEmailResult>> sendEmail(String id, String idempotencyKey) {
		return sendEmail(id, null, idempotencyKey);
	}

	/** Convenience overload without an idempotency key. */
	public CompletableFuture<Result<InvoiceEmailResult>> sendEmail(String id) {
		return sendEmail(id, null, null);
	}

	/**
	 * Replaces an authorized invoice with a corrected one: only {@code description} (why), {@code
	 * service.description}, {@code purchaseOrder} and {@code notes} can change. Answers {@code 202} with
	 * the new invoice. Idempotent when {@code idempotencyKey} is set.
	 */
	public CompletableFuture<Result<Invoice>> substitute(
			String id, SubstituteInvoice params, String idempotencyKey) {
		return http.request(
				HttpMethod.POST, BASE + "/" + encode(id) + "/substitute", params, null, idempotencyKey,
				UnwrapMode.DATA, Invoice.class);
	}

	/** Convenience overload without an idempotency key. */
	public CompletableFuture<Result<Invoice>> substitute(String id, SubstituteInvoice params) {
		return substitute(id, params, null);
	}

	/** Counters, daily activity and the latest invoices. {@code period} is {@code 7d} (default) or {@code 30d}. */
	public CompletableFuture<Result<InvoiceOverview>> overview(String period) {
		return http.request(
				HttpMethod.GET, BASE + "/overview", null, Query.of("period", period), null, UnwrapMode.DATA,
				InvoiceOverview.class);
	}

	/**
	 * Resolves invoices in {@code manual_review} (up to 100). {@code action} is {@code retry} (send again
	 * with the same DPS, never issues twice) or {@code discard} (reject, only after the portal confirms
	 * the DPS was never registered).
	 */
	public CompletableFuture<Result<InvoiceReviewResult>> review(String action, List<String> invoiceIds) {
		return http.request(
				HttpMethod.POST, BASE + "/review", new ReviewInvoices(action, invoiceIds), null, null,
				UnwrapMode.DATA, InvoiceReviewResult.class);
	}

	// ---- NF-e and NFC-e ------------------------------------------------------------------------

	/**
	 * Issues an NF-e (model 55). Safe to retry with the same {@code idempotencyKey} (the answer then has
	 * {@code replayed = true}). Answers {@code 202} with the note queued, or a schedule when {@code
	 * options} schedules it. Test mode only until production is turned on ({@code NFE_PRODUCTION_DISABLED}).
	 */
	public CompletableFuture<Result<NfeCreateResult>> createNfe(NfeInvoiceParams params, String idempotencyKey) {
		return createProduct(params, idempotencyKey);
	}

	/**
	 * Issues an NFC-e (model 65). With {@code contingency = "offline"} the answer is {@code 201} and has the
	 * {@code qrCode}, {@code xmlUrl} and {@code pdfUrl} at once. Safe to retry with the same {@code
	 * idempotencyKey}.
	 */
	public CompletableFuture<Result<NfeCreateResult>> createNfce(
			technology.corvo.nfse.types.NfceInvoiceParams params, String idempotencyKey) {
		return createProduct(params, idempotencyKey);
	}

	/** Issues an NF-e or NFC-e, by the {@code type} of the params. */
	public CompletableFuture<Result<NfeCreateResult>> createProduct(
			ProductInvoiceParams params, String idempotencyKey) {
		return http.request(
						HttpMethod.POST, BASE, params, null, idempotencyKey, UnwrapMode.DATA, JsonNode.class)
				.thenApply(
						res -> {
							if (res instanceof Result.Err<JsonNode> err) {
								return Result.<NfeCreateResult>err(err.error());
							}
							JsonNode data = ((Result.Ok<JsonNode>) res).data();
							if (data == null) {
								return Result.<NfeCreateResult>ok(null);
							}
							if (data.has("next_run_on") || data.has("anchor_on")) {
								return Result.ok(
										new NfeCreateResult(null, http.mapper().convertValue(data, Schedule.class)));
							}
							return Result.ok(
									new NfeCreateResult(http.mapper().convertValue(data, NfeAccepted.class), null));
						});
	}

	/**
	 * Dry-run of an NF-e or NFC-e: builds and validates the note without sending, storing or charging
	 * anything. A problem is a {@code 422} error with the fields; {@code includeXml} adds the preview XML.
	 */
	public CompletableFuture<Result<NfeValidation>> validate(ProductInvoiceParams params, boolean includeXml) {
		return http.request(
				HttpMethod.POST, BASE + "/validate", params, includeXml ? Query.of("includeXml", true) : null, null,
				UnwrapMode.DATA, NfeValidation.class);
	}

	/** Dry-run without the XML. */
	public CompletableFuture<Result<NfeValidation>> validate(ProductInvoiceParams params) {
		return validate(params, false);
	}

	/**
	 * Tax preview of an NF-e or NFC-e: approximate taxes (IBPT), the Simples credit of CSOSN 101 and warnings.
	 * Issues, stores and charges nothing. Corvo does not calculate taxes: you inform CFOP, NCM and CSOSN.
	 */
	public CompletableFuture<Result<ProductCalculation>> calculateProducts(ProductCalculateParams params) {
		return http.request(
				HttpMethod.POST, BASE + "/calculate", params, null, null, UnwrapMode.DATA, ProductCalculation.class);
	}

	/** Fetches an invoice of any type by id; the result is told apart by {@code type}. */
	public CompletableFuture<Result<InvoiceDocument>> getDocument(String id) {
		return http.request(
						HttpMethod.GET, BASE + "/" + encode(id), null, null, null, UnwrapMode.DATA, JsonNode.class)
				.thenApply(res -> toDocument(res));
	}

	/**
	 * Fetches an invoice of any type by your own reference ({@code externalId}), exact match. Answers {@code 404}
	 * when there is none and {@code 409 ERROR_EXTERNAL_ID_AMBIGUOUS} when more than one note has it (then use
	 * {@code list} with the {@code externalId} filter).
	 */
	public CompletableFuture<Result<InvoiceDocument>> getByExternalId(String externalId) {
		return http.request(
						HttpMethod.GET, BASE + "/external/" + encode(externalId), null, null, null, UnwrapMode.DATA,
						JsonNode.class)
				.thenApply(res -> toDocument(res));
	}

	/** Fetches an NF-e or NFC-e by id (the {@code fiscalEvents} of an NF-e come with it). */
	public CompletableFuture<Result<Nfe>> getNfe(String id) {
		return http.request(
				HttpMethod.GET, BASE + "/" + encode(id), null, null, null, UnwrapMode.DATA, Nfe.class);
	}

	/** Lists one page of NFS-e with the filters of {@code filter} (including {@code origin}). */
	public CompletableFuture<Result<Paginated<Invoice>>> list(InvoiceListFilter filter) {
		return http.list(BASE, filterQuery(filter, null), UnwrapMode.NONE, Invoice.class);
	}

	/** Walks every page of NFS-e with the filters of {@code filter} (same exception to the never-throw rule). */
	public Stream<Invoice> iterate(InvoiceListFilter filter) {
		return http.iterate(BASE, filterQuery(filter, null), UnwrapMode.NONE, Invoice.class);
	}

	/**
	 * Lists one page of NF-e ({@code type = "nfe"}, the default here) or NFC-e ({@code filter.type() =
	 * "nfce"}). Filters: {@code companyId}, {@code status}, {@code externalId}.
	 */
	public CompletableFuture<Result<Paginated<Nfe>>> listNfe(InvoiceListFilter filter) {
		return http.list(BASE, filterQuery(filter, "nfe"), UnwrapMode.NONE, Nfe.class);
	}

	/** Walks every page of NF-e or NFC-e (same exception to the never-throw rule). */
	public Stream<Nfe> iterateNfe(InvoiceListFilter filter) {
		return http.iterate(BASE, filterQuery(filter, "nfe"), UnwrapMode.NONE, Nfe.class);
	}

	/** Lists NFS-e, NF-e and NFC-e together ({@code type=all}) in one summary shape. */
	public CompletableFuture<Result<Paginated<InvoiceSummary>>> listAll(InvoiceListFilter filter) {
		return http.list(BASE, filterQuery(filter, "all"), UnwrapMode.NONE, InvoiceSummary.class);
	}

	/** Walks every page of {@code type=all} summaries (same exception to the never-throw rule). */
	public Stream<InvoiceSummary> iterateAll(InvoiceListFilter filter) {
		return http.iterate(BASE, filterQuery(filter, "all"), UnwrapMode.NONE, InvoiceSummary.class);
	}

	/**
	 * Cancels an NF-e or NFC-e. {@code justification} has 15 to 255 characters. A NFC-e can be cancelled
	 * within 30 minutes of the authorization. The note moves to {@code cancelling}; follow it with {@code
	 * getNfe} or the {@code nfe.document.cancelled} webhook.
	 */
	public CompletableFuture<Result<Nfe>> cancelNfe(String id, String justification) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("justification", justification);
		return http.request(
				HttpMethod.POST, BASE + "/" + encode(id) + "/cancel", body, null, null, UnwrapMode.DATA, Nfe.class);
	}

	/**
	 * Sends a correction letter (CC-e) for an authorized NF-e: {@code correction} has 15 to 1000 characters and
	 * cannot change values, taxes, the parties or the dates. Answers {@code 202} with the event {@code
	 * pending}; the result comes by the {@code nfe.document.corrected} webhook. A NFC-e has no correction
	 * letter ({@code INVOICE_OPERATION_NOT_SUPPORTED}).
	 */
	public CompletableFuture<Result<NfeEvent>> correct(String id, String correction) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("correction", correction);
		return http.request(
				HttpMethod.POST, BASE + "/" + encode(id) + "/corrections", body, null, null, UnwrapMode.DATA,
				NfeEvent.class);
	}

	/**
	 * Corrects and sends a rejected NF-e again: the body replaces the content, keeps the number and draws a
	 * new key. Answers {@code 202} ({@code 200} with {@code replayed} when the same body was sent before).
	 */
	public CompletableFuture<Result<NfeAccepted>> resubmit(String id, NfeInvoiceParams params) {
		return http.request(
				HttpMethod.PUT, BASE + "/" + encode(id), params, null, null, UnwrapMode.DATA, NfeAccepted.class);
	}

	/** Gives up a rejected NF-e. The number it held can then be voided with {@code createInutilization}. */
	public CompletableFuture<Result<Nfe>> discard(String id) {
		return http.request(
				HttpMethod.POST, BASE + "/" + encode(id) + "/discard", null, null, null, UnwrapMode.DATA, Nfe.class);
	}

	/** Asks the SEFAZ about the NF-e by its key and brings the note up to date. */
	public CompletableFuture<Result<Nfe>> sync(String id) {
		return http.request(
				HttpMethod.POST, BASE + "/" + encode(id) + "/sync", null, null, null, UnwrapMode.DATA, Nfe.class);
	}

	/** The timeline of an NF-e or NFC-e (status moves and correction letters), oldest first; no pagination. */
	public CompletableFuture<Result<List<NfeTimelineEntry>>> nfeEvents(String id) {
		return http.requestList(
				HttpMethod.GET, BASE + "/" + encode(id) + "/events", null, null, NfeTimelineEntry.class);
	}

	/** The holes in the numbering of NF-e ({@code type = "nfe"}) or NFC-e ({@code "nfce"}); {@code companyId} may be {@code null}. */
	public CompletableFuture<Result<List<NfeNumberGap>>> numberGaps(String type, String companyId) {
		return http.requestList(
				HttpMethod.GET, BASE + "/number-gaps", null, Query.of("type", type, "companyId", companyId),
				NfeNumberGap.class);
	}

	/**
	 * Voids a range of numbers that will never be used. Answers {@code 202} with the request {@code pending};
	 * the result comes by the {@code nfe.inutilization.completed} or {@code .rejected} webhook. Idempotent
	 * when {@code idempotencyKey} is set.
	 */
	public CompletableFuture<Result<NfeInutilization>> createInutilization(
			InutilizeParams params, String idempotencyKey) {
		return http.request(
				HttpMethod.POST, BASE + "/inutilizations", params, null, idempotencyKey, UnwrapMode.DATA,
				NfeInutilization.class);
	}

	/** Lists one page of inutilization requests of {@code type} ({@code nfe} or {@code nfce}), newest first. */
	public CompletableFuture<Result<Paginated<NfeInutilization>>> listInutilizations(
			String type, String companyId, String status, Integer limit, String cursor) {
		return http.list(
				BASE + "/inutilizations",
				Query.of("type", type, "companyId", companyId, "status", status, "limit", limit, "cursor", cursor),
				UnwrapMode.NONE, NfeInutilization.class);
	}

	private Result<InvoiceDocument> toDocument(Result<JsonNode> res) {
		if (res instanceof Result.Err<JsonNode> err) {
			return Result.err(err.error());
		}
		JsonNode data = ((Result.Ok<JsonNode>) res).data();
		if (data == null) {
			return Result.ok(null);
		}
		String type = data.path("type").asText(null);
		if ("nfe".equals(type) || "nfce".equals(type)) {
			return Result.ok(new InvoiceDocument(type, null, http.mapper().convertValue(data, Nfe.class)));
		}
		return Result.ok(
				new InvoiceDocument(type == null ? "nfse" : type, http.mapper().convertValue(data, Invoice.class), null));
	}

	private static Map<String, Object> filterQuery(InvoiceListFilter filter, String defaultType) {
		InvoiceListFilter f = filter == null ? InvoiceListFilter.none() : filter;
		Map<String, Object> query = listQuery(f.companyId(), f.status(), f.from(), f.to(), f.externalId(), f.limit(), f.cursor());
		query.put("customerTaxId", f.customerTaxId());
		query.put("origin", f.origin());
		String type = f.type() != null ? f.type() : defaultType;
		query.put("type", type);
		return query;
	}

	private static Map<String, Object> listQuery(
			String companyId, String status, String from, String to, String externalId, Integer limit,
			String cursor) {
		Map<String, Object> query = new LinkedHashMap<>();
		query.put("companyId", companyId);
		query.put("status", status);
		query.put("from", from);
		query.put("to", to);
		query.put("externalId", externalId);
		query.put("limit", limit);
		query.put("cursor", cursor);
		return query;
	}

	private static String encode(String value) {
		return CompaniesResource.encode(value);
	}
}

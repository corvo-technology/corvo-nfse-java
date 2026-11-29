package technology.corvo.nfse.resources;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.Test;
import technology.corvo.nfse.Corvo;
import technology.corvo.nfse.TestHarness;
import technology.corvo.nfse.error.CorvoApiError;
import technology.corvo.nfse.transport.Result;
import technology.corvo.nfse.types.*;
import technology.corvo.nfse.webhooks.WebhookEvent;

/** NF-e, NFC-e and the other operations added in contract 0.4.0. */
class NfeResourcesTest extends TestHarness {

	private static final ObjectMapper JSON = new ObjectMapper();
	private static final String ID = "11111111-1111-1111-1111-111111111111";

	private Corvo corvo() {
		return Corvo.builder().apiKey(API_KEY).baseUrl(server.url("/").toString()).build();
	}

	private <T> T await(CompletableFuture<Result<T>> f) throws Exception {
		Result<T> result = f.get(5, TimeUnit.SECONDS);
		assertThat(result).isInstanceOf(Result.Ok.class);
		return ((Result.Ok<T>) result).data();
	}

	private static NfeInvoiceParams nfe() {
		NfeItem item = NfeItem.of("SKU1", "Camiseta", "61091000", "5102", "UN", 2, 10.5)
				.withTax(NfeItemTax.withCredit(1.25))
				.withDiscount(1);
		return NfeInvoiceParams.of(
						ID,
						NfeRecipient.nonContributor("12345678909", "Maria da Silva",
								new NfeAddress("Rua das Flores", "10", "Centro", "01001000", "3550308", "Sao Paulo", "SP")),
						List.of(item),
						List.of(new NfePayment("03", 20.0, new NfeCard(1, "01", "12345678000195", "A1"))))
				.withExternalId("pedido-1");
	}

	private JsonNode body(RecordedRequest request) throws Exception {
		return JSON.readTree(request.getBody().readUtf8());
	}

	@Test
	void createNfeSendsTypeNfeTheItemsAndTheIdempotencyKey() throws Exception {
		enqueueJson(202, "{\"data\":{\"type\":\"nfe\",\"id\":\"" + ID + "\",\"status\":\"queued\"}}");
		NfeCreateResult result = await(corvo().invoices().createNfe(nfe(), "key-1"));
		assertThat(result.isSchedule()).isFalse();
		assertThat(result.accepted().id()).isEqualTo(ID);
		assertThat(result.accepted().status()).isEqualTo("queued");
		RecordedRequest request = takeRequest();
		assertThat(request.getMethod()).isEqualTo("POST");
		assertThat(request.getPath()).isEqualTo("/v1/invoices");
		assertThat(request.getHeader("Idempotency-Key")).isEqualTo("key-1");
		JsonNode sent = body(request);
		assertThat(sent.get("type").asText()).isEqualTo("nfe");
		assertThat(sent.get("companyId").asText()).isEqualTo(ID);
		assertThat(sent.get("recipient").get("indIeDest").asInt()).isEqualTo(9);
		assertThat(sent.get("recipient").get("address").get("cityCode").asText()).isEqualTo("3550308");
		JsonNode item = sent.get("items").get(0);
		assertThat(item.get("ncm").asText()).isEqualTo("61091000");
		assertThat(item.get("cfop").asText()).isEqualTo("5102");
		assertThat(item.get("discount").asDouble()).isEqualTo(1.0);
		assertThat(item.get("tax").get("csosn").asText()).isEqualTo("101");
		assertThat(item.get("tax").get("pCredSN").asDouble()).isEqualTo(1.25);
		assertThat(item.has("freight")).isFalse();
		JsonNode payment = sent.get("payments").get(0);
		assertThat(payment.get("tPag").asText()).isEqualTo("03");
		assertThat(payment.get("card").get("tpIntegra").asInt()).isEqualTo(1);
		assertThat(sent.has("natOp")).isFalse();
	}

	@Test
	void createNfceOfflineReturnsTheQrCodeAndTheDownloadPaths() throws Exception {
		enqueueJson(201, "{\"data\":{\"type\":\"nfce\",\"id\":\"" + ID + "\",\"status\":\"contingency_pending\","
				+ "\"accessKey\":\"" + "3".repeat(44) + "\",\"qrCode\":\"https://qr\","
				+ "\"xmlUrl\":\"/v1/invoices/x/xml\",\"pdfUrl\":\"/v1/invoices/x/pdf\"}}");
		NfceInvoiceParams params = NfceInvoiceParams.of(ID, List.of(NfeItem.of("1", "Agua", "22021000", "5102", "UN", 1, 5)),
				List.of(NfePayment.of("01", 5))).withOfflineContingency();
		NfeCreateResult result = await(corvo().invoices().createNfce(params, "key-2"));
		assertThat(result.accepted().status()).isEqualTo("contingency_pending");
		assertThat(result.accepted().qrCode()).isEqualTo("https://qr");
		assertThat(result.accepted().pdfUrl()).isEqualTo("/v1/invoices/x/pdf");
		JsonNode sent = body(takeRequest());
		assertThat(sent.get("type").asText()).isEqualTo("nfce");
		assertThat(sent.get("contingency").asText()).isEqualTo("offline");
		assertThat(sent.has("recipient")).isFalse();
	}

	@Test
	void createNfeScheduledAnswersTheSchedule() throws Exception {
		enqueueJson(202, "{\"data\":{\"id\":\"s1\",\"kind\":\"once\",\"type\":\"nfe\",\"next_run_on\":\"2026-12-01\"}}");
		NfeInvoiceParams params = new NfeInvoiceParams(ID, null, null, nfe().recipient(), nfe().items(),
				nfe().payments(), null, null, null, null, null, "2026-12-01",
				new NfeInvoiceParams.Options("SCHEDULE", null));
		NfeCreateResult result = await(corvo().invoices().createNfe(params, "key-3"));
		assertThat(result.isSchedule()).isTrue();
		assertThat(result.schedule().type()).isEqualTo("nfe");
		assertThat(body(takeRequest()).get("options").get("type").asText()).isEqualTo("SCHEDULE");
	}

	@Test
	void validateAsksForTheXmlOnlyWhenWanted() throws Exception {
		enqueueJson(200, "{\"data\":{\"valid\":true,\"accessKeyPreview\":\"" + "1".repeat(44) + "\",\"xml\":\"<NFe/>\"}}");
		enqueueJson(200, "{\"data\":{\"valid\":true,\"accessKeyPreview\":\"" + "1".repeat(44) + "\"}}");
		NfeValidation withXml = await(corvo().invoices().validate(nfe(), true));
		assertThat(withXml.xml()).isEqualTo("<NFe/>");
		assertThat(takeRequest().getRequestUrl().queryParameter("includeXml")).isEqualTo("true");
		assertThat(await(corvo().invoices().validate(nfe())).xml()).isNull();
		assertThat(takeRequest().getRequestUrl().queryParameter("includeXml")).isNull();
	}

	@Test
	void validationProblemsComeBackAsErr() throws Exception {
		enqueueJson(422, "{\"statusCode\":422,\"code\":\"ERROR_PCRED_SN_REQUIRED\",\"message\":\"pCredSN\","
				+ "\"requestId\":\"r1\"}");
		Result<NfeValidation> result = corvo().invoices().validate(nfe()).get(5, TimeUnit.SECONDS);
		CorvoApiError error = ((Result.Err<NfeValidation>) result).error();
		assertThat(error.status()).isEqualTo(422);
		assertThat(error.code()).isEqualTo("ERROR_PCRED_SN_REQUIRED");
	}

	@Test
	void calculateProductsParsesTheTaxPreview() throws Exception {
		enqueueJson(200, "{\"data\":{\"items\":[{\"nItem\":1,\"vProd\":\"20.00\",\"vTotTrib\":\"5.60\","
				+ "\"icmsSn\":{\"csosn\":\"101\",\"pCredSN\":\"1.2500\",\"vCredICMSSN\":\"0.25\"},"
				+ "\"approximateTaxes\":{\"federal\":\"2.00\",\"state\":\"3.60\",\"municipal\":\"0.00\","
				+ "\"total\":\"5.60\",\"percent\":\"28.00\",\"source\":\"IBPT\",\"version\":\"TEST.1\"},"
				+ "\"ibsCbs\":null,\"warnings\":[{\"code\":\"CSOSN_101_NON_CONTRIBUTOR\",\"message\":\"m\"}]}],"
				+ "\"totals\":{\"vProd\":\"20.00\",\"vTotTrib\":\"5.60\",\"vTotTribPercent\":\"28.00\","
				+ "\"vCredICMSSN\":\"0.25\",\"ibsCbs\":null},\"warnings\":[]}}");
		ProductCalculation calc = await(corvo().invoices().calculateProducts(
				ProductCalculateParams.nfe(ID, List.of(CalculateItem.of("61091000", "5102", 2, 10)
						.withTax(NfeItemTax.csosn("101")))).withRecipient(new CalculateRecipient(9, "SP"))));
		assertThat(calc.items().get(0).approximateTaxes().percent()).isEqualTo("28.00");
		assertThat(calc.items().get(0).icmsSn().vCredICMSSN()).isEqualTo("0.25");
		assertThat(calc.items().get(0).warnings().get(0).code()).isEqualTo("CSOSN_101_NON_CONTRIBUTOR");
		assertThat(calc.totals().vCredICMSSN()).isEqualTo("0.25");
		JsonNode sent = body(takeRequest());
		assertThat(sent.get("type").asText()).isEqualTo("nfe");
		assertThat(sent.get("recipient").get("indIeDest").asInt()).isEqualTo(9);
		assertThat(sent.get("items").get(0).get("tax").get("csosn").asText()).isEqualTo("101");
	}

	private static final String NFE_JSON = "{\"type\":\"nfe\",\"id\":\"" + ID + "\",\"companyId\":\"c1\","
			+ "\"environment\":\"test\",\"model\":55,\"status\":\"authorized\",\"series\":1,\"number\":12,"
			+ "\"accessKey\":\"" + "4".repeat(44) + "\",\"cStat\":\"100\",\"xMotivo\":\"Autorizado\",\"natOp\":\"Venda\","
			+ "\"recipient\":{\"taxId\":\"12345678909\",\"name\":\"Maria\",\"indIeDest\":9,\"address\":{\"city\":\"SP\"}},"
			+ "\"items\":[{\"nItem\":1,\"code\":\"SKU1\",\"ncm\":\"61091000\",\"cfop\":\"5102\",\"quantity\":\"2.0000\","
			+ "\"unitPrice\":\"10.00\",\"total\":\"20.00\",\"tax\":{\"csosn\":\"102\"},"
			+ "\"fiscal\":{\"vTotTrib\":\"5.60\"}}],"
			+ "\"totals\":{\"vProd\":\"20.00\",\"vDesc\":\"0.00\",\"vFrete\":\"0.00\",\"vSeg\":\"0.00\","
			+ "\"vOutro\":\"0.00\",\"vNF\":\"20.00\"},\"payment\":{\"payments\":[{\"tPag\":\"17\",\"amount\":\"20.00\"}]},"
			+ "\"documentsReady\":true,\"stage\":\"completed\",\"emissionType\":1,"
			+ "\"lastError\":{\"type\":\"validation\",\"code\":\"225\",\"message\":\"m\",\"hint\":\"h\"},"
			+ "\"fiscalEvents\":[{\"id\":\"e1\",\"documentId\":\"" + ID + "\",\"type\":\"correction\","
			+ "\"tpEvento\":\"110110\",\"sequence\":1,\"status\":\"registered\",\"text\":\"t\"}],"
			+ "\"attempt\":1,\"createdAt\":\"2026-11-27T10:00:00Z\"}";

	@Test
	void getDocumentTellsNfseNfeAndNfceApart() throws Exception {
		enqueueJson(200, "{\"data\":" + NFE_JSON + "}");
		enqueueJson(200, "{\"data\":{\"type\":\"nfce\",\"id\":\"n2\",\"model\":65,\"status\":\"authorized\",\"recipient\":null,"
				+ "\"qrCode\":\"q\",\"urlChave\":\"u\"}}");
		enqueueJson(200, "{\"data\":{\"id\":\"i1\",\"status\":\"authorized\",\"nfseNumber\":7}}");
		InvoiceDocument nfe = await(corvo().invoices().getDocument(ID));
		assertThat(nfe.isNfe()).isTrue();
		assertThat(nfe.type()).isEqualTo("nfe");
		assertThat(nfe.nfe().number()).isEqualTo(12L);
		assertThat(nfe.nfe().cStat()).isEqualTo("100");
		assertThat(nfe.nfe().recipient().indIeDest()).isEqualTo(9);
		assertThat(nfe.nfe().items().get(0).fiscal()).containsEntry("vTotTrib", "5.60");
		assertThat(nfe.nfe().items().get(0).quantity()).isEqualTo("2.0000");
		assertThat(nfe.nfe().totals().vNF()).isEqualTo("20.00");
		assertThat(nfe.nfe().lastError().hint()).isEqualTo("h");
		assertThat(nfe.nfe().fiscalEvents().get(0).tpEvento()).isEqualTo("110110");
		assertThat(nfe.nfe().emissionType()).isEqualTo(1);
		InvoiceDocument nfce = await(corvo().invoices().getDocument("n2"));
		assertThat(nfce.nfe().model()).isEqualTo(65);
		assertThat(nfce.nfe().recipient()).isNull();
		assertThat(nfce.nfe().qrCode()).isEqualTo("q");
		InvoiceDocument nfse = await(corvo().invoices().getDocument("i1"));
		assertThat(nfse.isNfse()).isTrue();
		assertThat(nfse.type()).isEqualTo("nfse");
		assertThat(nfse.nfse().nfseNumber()).isEqualTo(7L);
	}

	@Test
	void getByExternalIdEncodesTheValueAndKeepsTheErrors() throws Exception {
		enqueueJson(200, "{\"data\":" + NFE_JSON + "}");
		enqueueJson(409, "{\"statusCode\":409,\"code\":\"EXTERNAL_ID_AMBIGUOUS\",\"message\":\"two\",\"details\":["
						+ "{\"id\":\"d_1\",\"type\":\"nfe\",\"status\":\"homologada\",\"createdAt\":\"2026-11-01T10:00:00.000Z\"},"
						+ "{\"id\":\"d_2\",\"type\":\"nfse\",\"status\":\"authorized\",\"createdAt\":\"2026-11-02T10:00:00.000Z\"}]}");
		enqueueJson(404, "{\"statusCode\":404,\"code\":\"ERROR_NOT_FOUND\",\"message\":\"none\"}");
		assertThat(await(corvo().invoices().getByExternalId("pedido/1 a")).isNfe()).isTrue();
		assertThat(takeRequest().getPath()).isEqualTo("/v1/invoices/external/pedido%2F1%20a");
		Result<InvoiceDocument> ambiguous = corvo().invoices().getByExternalId("x").get(5, TimeUnit.SECONDS);
		CorvoApiError ambiguousError = ((Result.Err<InvoiceDocument>) ambiguous).error();
		assertThat(ambiguousError.code()).isEqualTo("EXTERNAL_ID_AMBIGUOUS");
		assertThat(ambiguousError.details()).isEmpty();
		assertThat(ambiguousError.matches())
				.containsExactly(
						new CorvoApiError.Match("d_1", "nfe", "homologada", "2026-11-01T10:00:00.000Z"),
						new CorvoApiError.Match("d_2", "nfse", "authorized", "2026-11-02T10:00:00.000Z"));
		Result<InvoiceDocument> missing = corvo().invoices().getByExternalId("y").get(5, TimeUnit.SECONDS);
		assertThat(((Result.Err<InvoiceDocument>) missing).error().status()).isEqualTo(404);
	}

	@Test
	void listNfeListAllAndTheNfseFilterSendTheTypeAndTheExternalId() throws Exception {
		String page = "\"pagination\":{\"limit\":50,\"hasMore\":false,\"nextCursor\":null}";
		enqueueJson(200, "{\"data\":[" + NFE_JSON + "]," + page + "}");
		enqueueJson(200, "{\"data\":[{\"id\":\"a\",\"type\":\"nfce\",\"status\":\"authorized\",\"number\":3,\"amount\":\"150.00\"}]," + page + "}");
		enqueueJson(200, "{\"data\":[]," + page + "}");
		Paginated<Nfe> nfes = await(corvo().invoices().listNfe(
				InvoiceListFilter.none().withCompanyId(ID).withStatus("authorized").withExternalId("pedido-1")));
		assertThat(nfes.data()).hasSize(1);
		RecordedRequest first = takeRequest();
		assertThat(first.getRequestUrl().queryParameter("type")).isEqualTo("nfe");
		assertThat(first.getRequestUrl().queryParameter("externalId")).isEqualTo("pedido-1");
		assertThat(first.getRequestUrl().queryParameter("companyId")).isEqualTo(ID);
		Paginated<InvoiceSummary> all = await(corvo().invoices().listAll(InvoiceListFilter.none().withLimit(5)));
		assertThat(all.data().get(0).type()).isEqualTo("nfce");
		assertThat(all.data().get(0).amount()).isEqualTo("150.00");
		RecordedRequest second = takeRequest();
		assertThat(second.getRequestUrl().queryParameter("type")).isEqualTo("all");
		assertThat(second.getRequestUrl().queryParameter("limit")).isEqualTo("5");
		await(corvo().invoices().list(InvoiceListFilter.none().withOrigin("api").withExternalId("e1")));
		RecordedRequest third = takeRequest();
		assertThat(third.getRequestUrl().queryParameter("origin")).isEqualTo("api");
		assertThat(third.getRequestUrl().queryParameter("type")).isNull();
	}

	@Test
	void cancelNfeSendsTheJustification() throws Exception {
		enqueueJson(202, "{\"data\":" + NFE_JSON.replace("\"authorized\"", "\"cancelling\"") + "}");
		Nfe note = await(corvo().invoices().cancelNfe(ID, "Pedido cancelado pelo cliente antes da entrega"));
		assertThat(note.status()).isEqualTo("cancelling");
		RecordedRequest request = takeRequest();
		assertThat(request.getPath()).isEqualTo("/v1/invoices/" + ID + "/cancel");
		assertThat(body(request).get("justification").asText()).startsWith("Pedido cancelado");
	}

	@Test
	void correctionLetterDiscardSyncAndResubmit() throws Exception {
		enqueueJson(202, "{\"data\":{\"id\":\"e1\",\"documentId\":\"" + ID + "\",\"type\":\"correction\",\"tpEvento\":\"110110\","
				+ "\"sequence\":2,\"status\":\"pending\",\"text\":\"Corrigir o endereco\"}}");
		enqueueJson(200, "{\"data\":" + NFE_JSON.replace("\"authorized\"", "\"discarded\"") + "}");
		enqueueJson(200, "{\"data\":" + NFE_JSON + "}");
		enqueueJson(202, "{\"data\":{\"type\":\"nfe\",\"id\":\"" + ID + "\",\"status\":\"queued\"}}");
		NfeEvent event = await(corvo().invoices().correct(ID, "Corrigir o endereco de entrega para Rua das Flores, 20"));
		assertThat(event.sequence()).isEqualTo(2);
		assertThat(event.status()).isEqualTo("pending");
		RecordedRequest correction = takeRequest();
		assertThat(correction.getPath()).isEqualTo("/v1/invoices/" + ID + "/corrections");
		assertThat(body(correction).get("correction").asText()).contains("Rua das Flores");
		assertThat(await(corvo().invoices().discard(ID)).status()).isEqualTo("discarded");
		assertThat(takeRequest().getPath()).isEqualTo("/v1/invoices/" + ID + "/discard");
		assertThat(await(corvo().invoices().sync(ID)).status()).isEqualTo("authorized");
		assertThat(takeRequest().getPath()).isEqualTo("/v1/invoices/" + ID + "/sync");
		NfeAccepted again = await(corvo().invoices().resubmit(ID, nfe()));
		assertThat(again.status()).isEqualTo("queued");
		RecordedRequest put = takeRequest();
		assertThat(put.getMethod()).isEqualTo("PUT");
		assertThat(body(put).get("type").asText()).isEqualTo("nfe");
	}

	@Test
	void nfeTimelineHasNoPagination() throws Exception {
		enqueueJson(200, "{\"data\":[{\"kind\":\"status\",\"at\":\"2026-11-27T10:00:00Z\",\"status\":\"authorized\","
				+ "\"from\":\"processing\",\"cStat\":\"100\"},{\"kind\":\"event\",\"at\":\"2026-11-27T11:00:00Z\","
				+ "\"status\":\"registered\",\"tpEvento\":\"110110\",\"sequence\":1,\"text\":\"t\"}]}");
		List<NfeTimelineEntry> timeline = await(corvo().invoices().nfeEvents(ID));
		assertThat(timeline).extracting(NfeTimelineEntry::kind).containsExactly("status", "event");
		assertThat(timeline.get(1).sequence()).isEqualTo(1);
	}

	@Test
	void inutilizationNumberGapsAndTheirList() throws Exception {
		String inut = "{\"id\":\"u1\",\"companyId\":\"c1\",\"environment\":\"test\",\"model\":55,\"series\":1,"
				+ "\"start\":10,\"end\":12,\"justification\":\"j\",\"status\":\"pending\"}";
		enqueueJson(202, "{\"data\":" + inut + "}");
		enqueueJson(200, "{\"data\":[{\"companyId\":\"c1\",\"series\":1,\"start\":4,\"end\":4}]}");
		enqueueJson(200, "{\"data\":[" + inut + "],\"pagination\":{\"limit\":50,\"hasMore\":false,\"nextCursor\":null}}");
		NfeInutilization created = await(corvo().invoices().createInutilization(
				InutilizeParams.nfce(ID, 1, 10, 12, "Numeracao pulada por falha do sistema"), "key-9"));
		assertThat(created.start()).isEqualTo(10L);
		RecordedRequest post = takeRequest();
		assertThat(post.getHeader("Idempotency-Key")).isEqualTo("key-9");
		JsonNode sent = body(post);
		assertThat(sent.get("type").asText()).isEqualTo("nfce");
		assertThat(sent.get("end").asLong()).isEqualTo(12L);
		List<NfeNumberGap> gaps = await(corvo().invoices().numberGaps("nfe", null));
		assertThat(gaps.get(0).start()).isEqualTo(4L);
		assertThat(takeRequest().getRequestUrl().queryParameter("type")).isEqualTo("nfe");
		Paginated<NfeInutilization> list = await(corvo().invoices().listInutilizations("nfe", ID, "pending", 10, null));
		assertThat(list.data().get(0).status()).isEqualTo("pending");
		assertThat(takeRequest().getRequestUrl().queryParameter("status")).isEqualTo("pending");
	}

	@Test
	void nfeSettingsAreReadWithTheSefazCheckAndUpdated() throws Exception {
		String settings = "{\"data\":{\"companyId\":\"c1\",\"stateRegistration\":\"110042490114\",\"crt\":1,"
				+ "\"defaultSeries\":1,\"nfceDefaultSeries\":1,\"nfceAutoOffline\":false,\"defaultNatOp\":\"Venda\","
				+ "\"defaultCsosn\":\"102\",\"pCredSN\":1.25,\"defaultOrigin\":0,\"defaultPisCst\":\"49\","
				+ "\"defaultCofinsCst\":\"49\",\"enabledAt\":null,\"missing\":[\"address_zip\"],\"registrationWarning\":null,"
				+ "\"readiness\":{\"companyId\":\"c1\",\"ready\":false,\"status\":\"not_enabled\",\"message\":\"m\","
				+ "\"registrations\":[{\"stateRegistration\":\"1\",\"enabled\":false}],\"missing\":[]}}}";
		enqueueJson(200, settings);
		enqueueJson(200, settings);
		enqueueJson(200, settings);
		NfeSettings got = await(corvo().companies().getNfeSettings(ID, true));
		assertThat(got.pCredSN()).isEqualTo(1.25);
		assertThat(got.missing()).containsExactly("address_zip");
		assertThat(got.readiness().status()).isEqualTo("not_enabled");
		assertThat(got.readiness().registrations().get(0).enabled()).isFalse();
		RecordedRequest get = takeRequest();
		assertThat(get.getPath()).isEqualTo("/v1/companies/" + ID + "/nfe-settings?check=sefaz");
		await(corvo().companies().getNfeSettings(ID));
		assertThat(takeRequest().getRequestUrl().queryParameter("check")).isNull();
		await(corvo().companies().updateNfeSettings(ID, UpdateNfeSettings.ofStateRegistration("110042490114").withCredit(1.25)));
		RecordedRequest put = takeRequest();
		assertThat(put.getMethod()).isEqualTo("PUT");
		JsonNode sent = body(put);
		assertThat(sent.get("stateRegistration").asText()).isEqualTo("110042490114");
		assertThat(sent.get("pCredSN").asDouble()).isEqualTo(1.25);
		assertThat(sent.has("crt")).isFalse();
	}

	@Test
	void dpsNumberingCheckAndConfirm() throws Exception {
		enqueueJson(200, "{\"data\":{\"series\":\"00001\",\"nextNumber\":5,\"usedNumbers\":[5,6],\"suggestedNext\":7,"
				+ "\"moreMayBeUsed\":false,\"checkedAt\":\"2026-11-27T10:00:00Z\"}}");
		enqueueJson(200, "{\"data\":{\"lastNumber\":6,\"series\":\"00001\"}}");
		enqueueJson(200, "{\"data\":{\"lastNumber\":6,\"series\":\"00001\"}}");
		DpsNumberingCheck check = await(corvo().dpsSequence().check(ID));
		assertThat(check.usedNumbers()).containsExactly(5L, 6L);
		assertThat(check.suggestedNext()).isEqualTo(7L);
		assertThat(takeRequest().getPath()).isEqualTo("/v1/companies/" + ID + "/dps-sequence/check");
		assertThat(await(corvo().dpsSequence().confirm(ID, 6L)).lastNumber()).isEqualTo(6L);
		assertThat(body(takeRequest()).get("lastNumber").asLong()).isEqualTo(6L);
		await(corvo().dpsSequence().confirm(ID, null));
		assertThat(takeRequest().getBody().size()).isZero();
	}

	@Test
	void integrationOperationsPendingDetailIgnoreAndResolve() throws Exception {
		enqueueJson(200, "{\"data\":[{\"id\":\"o1\",\"provider\":\"woovi\",\"connectionId\":\"k1\",\"environment\":\"test\","
				+ "\"fiscalStatus\":\"blocked\",\"customer\":{\"taxId\":null,\"address\":{\"city\":\"SP\"}}}]}");
		enqueueJson(200, "{\"data\":{\"id\":\"o1\",\"provider\":\"woovi\",\"fiscalStatus\":\"blocked\","
				+ "\"service\":{\"code\":\"010101\",\"description\":\"d\"},\"lastError\":null,\"sendEmail\":true}}");
		enqueueJson(200, "{\"data\":{\"id\":\"o1\",\"fiscalStatus\":\"none\"}}");
		enqueueJson(200, "{\"data\":{\"operation\":{\"id\":\"o1\",\"fiscalStatus\":\"submitted\"},"
				+ "\"outcome\":{\"operationId\":\"o1\",\"state\":\"issued\"}}}");
		List<IntegrationOperation> pending = await(corvo().integrations().operations().listPending("test", 20));
		assertThat(pending.get(0).provider()).isEqualTo("woovi");
		assertThat(pending.get(0).customer().address().city()).isEqualTo("SP");
		RecordedRequest list = takeRequest();
		assertThat(list.getRequestUrl().queryParameter("environment")).isEqualTo("test");
		IntegrationOperationDetail detail = await(corvo().integrations().operations().get("o1"));
		assertThat(detail.service().code()).isEqualTo("010101");
		assertThat(detail.sendEmail()).isTrue();
		takeRequest();
		await(corvo().integrations().operations().ignore("o1", "venda de teste"));
		RecordedRequest ignore = takeRequest();
		assertThat(ignore.getPath()).isEqualTo("/v1/integrations/operations/o1/ignore");
		assertThat(body(ignore).get("reason").asText()).isEqualTo("venda de teste");
		IntegrationOperationResolved resolved = await(corvo().integrations().operations().resolve("o1",
				new ResolveOperation(SaleCustomer.ofTaxId("12345678909"), new SaleService("010101", null), true)));
		assertThat(resolved.outcome().state()).isEqualTo("issued");
		assertThat(resolved.operation().fiscalStatus()).isEqualTo("submitted");
		JsonNode sent = body(takeRequest());
		assertThat(sent.get("customer").get("taxId").asText()).isEqualTo("12345678909");
		assertThat(sent.get("sendEmail").asBoolean()).isTrue();
	}

	@Test
	void productFavoritesAndSavedCustomersCarryTheNfeFields() throws Exception {
		enqueueJson(200, "{\"data\":[{\"id\":\"f1\",\"kind\":\"product\",\"label\":\"Camiseta\",\"ncm\":\"61091000\","
				+ "\"cfop\":\"5102\",\"csosn\":\"102\",\"unit\":\"UN\",\"unitPrice\":49.9,\"origin\":0}]}");
		enqueueJson(201, "{\"data\":{\"id\":\"f2\",\"kind\":\"product\"}}");
		enqueueJson(200, "{\"data\":{\"taxId\":\"12345678909\",\"name\":\"Maria\",\"indIeDest\":9,"
				+ "\"stateRegistration\":null,\"address\":{\"street\":\"Rua\",\"number\":\"1\",\"district\":\"Centro\","
				+ "\"zip\":\"01001000\",\"cityCode\":\"3550308\",\"city\":\"SP\",\"state\":\"SP\"}}}");
		List<ServiceFavorite> products = await(corvo().serviceFavorites().list(ID, "product"));
		assertThat(products.get(0).unitPrice()).isEqualTo(49.9);
		assertThat(products.get(0).ncm()).isEqualTo("61091000");
		assertThat(takeRequest().getRequestUrl().queryParameter("kind")).isEqualTo("product");
		await(corvo().serviceFavorites().create(ID,
				CreateServiceFavorite.product("Camiseta", "Camiseta branca", "SKU1", "61091000", "5102", "UN", 49.9)));
		JsonNode sent = body(takeRequest());
		assertThat(sent.get("kind").asText()).isEqualTo("product");
		assertThat(sent.get("unitPrice").asDouble()).isEqualTo(49.9);
		assertThat(sent.has("serviceCode")).isFalse();
		SavedCustomer customer = await(corvo().customers().update("12345678909",
				new UpdateCustomer(null, null, new SavedCustomerAddress("Rua", "1", "Centro", "01001000", "3550308", "SP", "SP", null), 9, null)));
		assertThat(customer.indIeDest()).isEqualTo(9);
		assertThat(customer.address().cityCode()).isEqualTo("3550308");
		assertThat(body(takeRequest()).get("address").get("district").asText()).isEqualTo("Centro");
	}

	@Test
	void schedulesFilterByTypeAndWebhookDeliveriesByDocument() throws Exception {
		String page = "\"pagination\":{\"limit\":50,\"hasMore\":false,\"nextCursor\":null}";
		enqueueJson(200, "{\"data\":[{\"id\":\"s1\",\"type\":\"nfe\"}]," + page + "}");
		enqueueJson(200, "{\"data\":[]," + page + "}");
		enqueueJson(200, "{\"data\":[{\"id\":\"d1\",\"eventType\":\"nfe.document.authorized\",\"documentId\":\"" + ID + "\"}],"
				+ page + "}");
		Paginated<Schedule> schedules = await(corvo().schedules().list("active", null, "nfe", 10, null));
		assertThat(schedules.data().get(0).type()).isEqualTo("nfe");
		assertThat(takeRequest().getRequestUrl().queryParameter("type")).isEqualTo("nfe");
		await(corvo().schedules().listRuns("s1", "nfe", 10, null));
		assertThat(takeRequest().getRequestUrl().queryParameter("type")).isEqualTo("nfe");
		Paginated<WebhookDelivery> deliveries = await(corvo().webhooks().deliveries()
				.list(0.5, "test", null, ID, WebhookEvent.NFE_AUTHORIZED, "failed", 10, null));
		assertThat(deliveries.data().get(0).documentId()).isEqualTo(ID);
		RecordedRequest request = takeRequest();
		assertThat(request.getRequestUrl().queryParameter("document_id")).isEqualTo(ID);
		assertThat(request.getRequestUrl().queryParameter("event_type")).isEqualTo("nfe.document.authorized");
		assertThat(request.getRequestUrl().queryParameter("status")).isEqualTo("failed");
		assertThat(request.getRequestUrl().queryParameter("hours")).isEqualTo("0.5");
	}

	@Test
	void sendEmailCanReplaceTheLinkAndPdfTakesALayout() throws Exception {
		enqueueJson(200, "{\"data\":{\"status\":\"queued\"}}");
		server.enqueue(new okhttp3.mockwebserver.MockResponse().setHeader("Content-Type", "application/pdf").setBody("PDF"));
		await(corvo().invoices().sendEmail(ID, "outro@example.com", true, "key-1"));
		JsonNode sent = body(takeRequest());
		assertThat(sent.get("regenerateLink").asBoolean()).isTrue();
		assertThat(sent.get("email").asText()).isEqualTo("outro@example.com");
		await(corvo().invoices().pdf(ID, "a4"));
		assertThat(takeRequest().getRequestUrl().queryParameter("layout")).isEqualTo("a4");
	}

	@Test
	void cnpjLookupAndPortalStatusCarryTheNewFields() throws Exception {
		enqueueJson(200, "{\"data\":{\"legalName\":\"ACME\",\"cnae\":{\"code\":\"9602501\",\"description\":\"Cabeleireiros\"},"
				+ "\"secondaryCnaes\":[{\"code\":\"9602502\",\"description\":\"x\"}],"
				+ "\"suggestedServiceCode\":{\"code\":\"060101\",\"description\":\"Barbearia\"}}}");
		enqueueJson(200, "{\"data\":{\"environment\":\"test\",\"available\":true,\"since\":null,\"retryAt\":null,"
				+ "\"authorities\":[{\"authority\":\"nfe-sp-2\",\"available\":true,\"since\":null,\"retryAt\":null}],"
				+ "\"connection\":{\"state\":\"ok\",\"since\":null,\"ourSide\":false,\"authorities\":[]}}}");
		CnpjProfile profile = await(corvo().cnpj().lookup("12345678000195"));
		assertThat(profile.cnae().code()).isEqualTo("9602501");
		assertThat(profile.suggestedServiceCode().code()).isEqualTo("060101");
		assertThat(profile.secondaryCnaes()).hasSize(1);
		PortalStatus portal = await(corvo().fiscalPortal().status());
		assertThat(portal.authorities().get(0).authority()).isEqualTo("nfe-sp-2");
		assertThat(portal.connection().state()).isEqualTo("ok");
	}

	@Test
	void webhookEventConstantsMatchTheContract() throws Exception {
		JsonNode spec;
		try (var in = getClass().getResourceAsStream("/openapi.json")) {
			spec = JSON.readTree(in);
		}
		List<String> contract = new java.util.ArrayList<>();
		spec.at("/components/schemas/WebhookEventType/enum").forEach(e -> contract.add(e.asText()));
		assertThat(WebhookEvent.ALL).containsExactlyInAnyOrderElementsOf(contract).hasSize(42);
	}

	@Test
	void theInvoiceOverviewKeepsNfseAndNfeLines() throws Exception {
		enqueueJson(200, "{\"data\":{\"period\":\"7d\",\"counts\":{\"authorized\":2,\"rejected\":0,\"processing\":0},"
				+ "\"dailyActivity\":[],\"recentInvoices\":[{\"id\":\"i1\",\"type\":\"nfse\",\"status\":\"authorized\"},"
				+ "{\"id\":\"n1\",\"type\":\"nfe\",\"status\":\"authorized\",\"recipientName\":\"Maria\"}]}}");
		InvoiceOverview overview = await(corvo().invoices().overview("7d"));
		assertThat(overview.recentInvoices()).extracting(Invoice::type).containsExactly("nfse", "nfe");
		Map<String, Object> unused = Map.of();
		assertThat(unused).isEmpty();
	}
}

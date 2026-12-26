package technology.corvo.nfse.resources;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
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

/** Operations and fields added in contracts 0.5.0, 0.6.0 and after. All data is fictitious. */
class Contract060ResourcesTest extends TestHarness {

	private static final String ID = "11111111-1111-1111-1111-111111111111";
	private static final String OTHER = "22222222-2222-2222-2222-222222222222";
	private static final ObjectMapper JSON = new ObjectMapper();

	private static final String PROXY =
			"{\"id\":\"cert_1\",\"purpose\":\"proxy\",\"status\":\"active\",\"holderName\":\"Escritorio Exemplo\","
					+ "\"holderKind\":\"cnpj\",\"companiesCount\":3}";
	private static final String MARKETPLACE =
			"{\"id\":\"mk_1\",\"companyId\":\"c\",\"name\":\"Loja\",\"cnpj\":\"11222333000181\",\"storeId\":\"seller-1\"}";
	private static final String MEI =
			"{\"applicable\":true,\"year\":2026,\"limit\":81000,\"status\":\"near\",\"revenue\":{\"total\":70000,"
					+ "\"corvo\":60000,\"portal\":0,\"manual\":10000}}";
	private static final String SETTINGS =
			"{\"proxyMode\":true,\"defaultDpsSeries\":null,\"effectiveDefaultDpsSeries\":\"2\","
					+ "\"proxyModeAvailable\":true}";

	private Corvo corvo() {
		return Corvo.builder().apiKey(API_KEY).baseUrl(server.url("/").toString()).build();
	}

	private <T> T ok(CompletableFuture<Result<T>> future) throws Exception {
		Result<T> result = future.get(5, TimeUnit.SECONDS);
		assertThat(result).isInstanceOf(Result.Ok.class);
		return ((Result.Ok<T>) result).data();
	}

	/** Enqueues an API error and checks that the call hands it back. */
	private <T> void assertError(int status, String code, CompletableFuture<Result<T>> future) throws Exception {
		Result<T> result = future.get(5, TimeUnit.SECONDS);
		assertThat(result).isInstanceOf(Result.Err.class);
		CorvoApiError error = ((Result.Err<T>) result).error();
		assertThat(error.status()).isEqualTo(status);
		assertThat(error.code()).isEqualTo(code);
		takeRequest();
	}

	private void enqueueError(int status, String code) {
		enqueueJson(status, "{\"statusCode\":" + status + ",\"code\":\"" + code + "\",\"message\":\"x\"}");
	}

	private void enqueueData(int status, String data) {
		enqueueJson(status, "{\"data\":" + data + "}");
	}

	private void enqueuePage(String item) {
		enqueueJson(200, "{\"data\":[" + item + "],\"pagination\":{\"limit\":10,\"hasMore\":false,\"nextCursor\":null}}");
	}

	private RecordedRequest assertRequest(String method, String path) throws Exception {
		RecordedRequest request = takeRequest();
		assertThat(request.getMethod()).isEqualTo(method);
		assertThat(request.getPath()).isEqualTo(path);
		return request;
	}

	private static JsonNode body(RecordedRequest request) throws Exception {
		return JSON.readTree(request.getBody().readUtf8());
	}

	private static JsonNode json(String text) throws Exception {
		return JSON.readTree(text);
	}

	@Test
	void listOfficeCertificates() throws Exception {
		enqueuePage(PROXY);
		assertThat(ok(corvo().certificates().listOffice(10, "c1")).data().get(0).companiesCount()).isEqualTo(3);
		assertRequest("GET", "/v1/certificates?limit=10&cursor=c1");

		enqueueError(403, "ERROR_PERMISSION_DENIED");
		assertError(403, "ERROR_PERMISSION_DENIED", corvo().certificates().listOffice(null, null));
	}

	@Test
	void uploadOfficeCertificate() throws Exception {
		enqueueData(201, PROXY);
		assertThat(ok(corvo().certificates().uploadOffice(new byte[] {1}, "senha-ficticia", null)).holderKind())
				.isEqualTo("cnpj");
		String sent = assertRequest("POST", "/v1/certificates").getBody().readUtf8();
		assertThat(sent).contains("filename=\"certificate.p12\"").contains("name=\"password\"").contains("senha-ficticia");

		enqueueError(409, "ERROR_CERTIFICATE_ALREADY_EXISTS");
		assertError(409, "ERROR_CERTIFICATE_ALREADY_EXISTS",
				corvo().certificates().uploadOffice(new byte[] {1}, "x", "a.p12"));
	}

	@Test
	void replaceOfficeCertificate() throws Exception {
		enqueueData(200, PROXY.replace("}", ",\"movedCompanies\":2,\"holderChanged\":false}"));
		ReplacedProxyCertificate replaced =
				ok(corvo().certificates().replaceOffice("cert_0", new byte[] {1}, "x", "novo.p12"));
		assertThat(replaced.movedCompanies()).isEqualTo(2);
		assertThat(replaced.holderChanged()).isFalse();
		RecordedRequest request = assertRequest("POST", "/v1/certificates/cert_0/replace");
		assertThat(request.getHeader("Content-Type")).startsWith("multipart/form-data; boundary=");
		assertThat(request.getBody().readUtf8()).contains("filename=\"novo.p12\"");

		enqueueError(404, "ERROR_CERTIFICATE_NOT_FOUND");
		assertError(404, "ERROR_CERTIFICATE_NOT_FOUND",
				corvo().certificates().replaceOffice("cert_0", new byte[] {1}, "x", null));
	}

	@Test
	void removeOfficeCertificate() throws Exception {
		enqueueJson(204, "");
		assertThat(ok(corvo().certificates().removeOffice("cert_1"))).isNull();
		assertRequest("DELETE", "/v1/certificates/cert_1");

		enqueueError(409, "ERROR_CERTIFICATE_IN_USE");
		assertError(409, "ERROR_CERTIFICATE_IN_USE", corvo().certificates().removeOffice("cert_1"));
	}

	@Test
	void createCompaniesInBatch() throws Exception {
		enqueueData(200, "{\"results\":[{\"cnpj\":\"11222333000181\",\"status\":\"error\",\"code\":\"ERROR_NEW_CODE\","
				+ "\"message\":\"x\"}],\"created\":0,\"exists\":0,\"errors\":1}");
		CompanyBatchResult result = ok(corvo().companies().createBatch(new CreateCompaniesBatch(
				List.of(CompanyBatchItem.of("11222333000181")), OTHER)));
		assertThat(result.results().get(0).code()).isEqualTo("ERROR_NEW_CODE");
		assertThat(body(assertRequest("POST", "/v1/companies/batch"))).isEqualTo(
				json("{\"items\":[{\"cnpj\":\"11222333000181\"}],\"certificateId\":\"" + OTHER + "\"}"));

		enqueueError(422, "ERROR_PROXY_MODE_DISABLED");
		assertError(422, "ERROR_PROXY_MODE_DISABLED",
				corvo().companies().createBatch(new CreateCompaniesBatch(List.of(), null)));
	}

	@Test
	void listAndIterateCompaniesByProxyStatus() throws Exception {
		String company = "{\"id\":\"" + ID + "\",\"proxyStatus\":\"problem\",\"dpsSeries\":\"2\",\"certificateId\":null}";
		enqueuePage(company);
		Company first = ok(corvo().companies().list(10, null, "problem")).data().get(0);
		assertThat(first.proxyStatus()).isEqualTo("problem");
		assertThat(first.dpsSeries()).isEqualTo("2");
		assertRequest("GET", "/v1/companies?limit=10&proxyStatus=problem");

		enqueuePage(company);
		assertThat(corvo().companies().iterate(null, null, "problem").toList()).hasSize(1);
		assertRequest("GET", "/v1/companies?proxyStatus=problem");

		enqueueError(400, "ERROR_VALIDATION");
		assertError(400, "ERROR_VALIDATION", corvo().companies().list(null, null, "nope"));
	}

	@Test
	void updateFieldsKeepsNulls() throws Exception {
		Map<String, Object> patch = new HashMap<>();
		patch.put("certificateId", null);
		enqueueData(200, "{\"id\":\"" + ID + "\"}");
		ok(corvo().companies().updateFields(ID, patch));
		assertThat(body(assertRequest("PATCH", "/v1/companies/" + ID))).isEqualTo(json("{\"certificateId\":null}"));

		enqueueError(422, "ERROR_CERTIFICATE_DETACH_NOT_ALLOWED");
		assertError(422, "ERROR_CERTIFICATE_DETACH_NOT_ALLOWED", corvo().companies().updateFields(ID, patch));
	}

	@Test
	void meiLimit() throws Exception {
		enqueueData(200, MEI);
		MeiLimit limit = ok(corvo().meiLimit().get(ID));
		assertThat(limit.revenue().manual()).isEqualTo(10000.0);
		assertThat(limit.status()).isEqualTo("near");
		assertRequest("GET", "/v1/companies/" + ID + "/mei-limit");

		enqueueData(200, "{\"applicable\":false,\"year\":2025}");
		assertThat(ok(corvo().meiLimit().get(ID, 2025)).limit()).isNull();
		assertRequest("GET", "/v1/companies/" + ID + "/mei-limit?year=2025");

		enqueueData(200, MEI);
		ok(corvo().meiLimit().setManualRevenue(ID, new SetMeiManualRevenue(2026, 10000.0)));
		assertThat(body(assertRequest("PUT", "/v1/companies/" + ID + "/mei-limit/manual-revenue")))
				.isEqualTo(json("{\"year\":2026,\"amount\":10000.0}"));

		enqueueError(404, "ERROR_COMPANY_NOT_FOUND");
		assertError(404, "ERROR_COMPANY_NOT_FOUND", corvo().meiLimit().get(ID));
		enqueueError(400, "ERROR_VALIDATION");
		assertError(400, "ERROR_VALIDATION",
				corvo().meiLimit().setManualRevenue(ID, new SetMeiManualRevenue(1, -1.0)));
	}

	@Test
	void nfeMarketplaces() throws Exception {
		String base = "/v1/companies/" + ID + "/nfe-marketplaces";
		enqueueData(200, "[" + MARKETPLACE + "]");
		NfeMarketplace saved = ok(corvo().nfeMarketplaces().list(ID)).get(0);
		assertThat(saved.toIntermediary()).isEqualTo(new NfeIntermediary("11222333000181", "seller-1"));
		assertRequest("GET", base);

		enqueueData(201, MARKETPLACE);
		assertThat(ok(corvo().nfeMarketplaces().save(ID, new SaveNfeMarketplace("Loja", "11222333000181", "seller-1")))
				.id()).isEqualTo("mk_1");
		assertThat(body(assertRequest("POST", base))).isEqualTo(
				json("{\"name\":\"Loja\",\"cnpj\":\"11222333000181\",\"storeId\":\"seller-1\"}"));

		enqueueData(200, "{\"deleted\":true}");
		assertThat(ok(corvo().nfeMarketplaces().remove(ID, "mk_1")).deleted()).isTrue();
		assertRequest("DELETE", base + "/mk_1");

		enqueueError(404, "ERROR_COMPANY_NOT_FOUND");
		assertError(404, "ERROR_COMPANY_NOT_FOUND", corvo().nfeMarketplaces().list(ID));
		enqueueError(409, "ERROR_MARKETPLACES_LIMIT");
		assertError(409, "ERROR_MARKETPLACES_LIMIT",
				corvo().nfeMarketplaces().save(ID, new SaveNfeMarketplace("a", "b", "cd")));
		enqueueError(404, "ERROR_MARKETPLACE_NOT_FOUND");
		assertError(404, "ERROR_MARKETPLACE_NOT_FOUND", corvo().nfeMarketplaces().remove(ID, "x"));
	}

	@Test
	void settings() throws Exception {
		enqueueData(200, SETTINGS);
		Settings settings = ok(corvo().settings().get());
		assertThat(settings.proxyMode()).isTrue();
		assertThat(settings.defaultDpsSeries()).isNull();
		assertRequest("GET", "/v1/settings");

		enqueueData(200, SETTINGS);
		ok(corvo().settings().update(new UpdateTenantSettings(true, null)));
		assertThat(body(assertRequest("PATCH", "/v1/settings"))).isEqualTo(json("{\"proxyMode\":true}"));

		Map<String, Object> patch = new HashMap<>();
		patch.put("defaultDpsSeries", null);
		enqueueData(200, SETTINGS);
		ok(corvo().settings().update(patch));
		assertThat(body(assertRequest("PATCH", "/v1/settings"))).isEqualTo(json("{\"defaultDpsSeries\":null}"));

		enqueueError(403, "ERROR_PERMISSION_DENIED");
		assertError(403, "ERROR_PERMISSION_DENIED", corvo().settings().get());
		enqueueError(409, "ERROR_PROXY_MODE_IN_USE");
		assertError(409, "ERROR_PROXY_MODE_IN_USE", corvo().settings().update(new UpdateTenantSettings(false, null)));
	}

	@Test
	void nfeSaleOnAMarketplaceAndMeiWarnings() throws Exception {
		NfeInvoiceParams nfe = NfeInvoiceParams.of(ID,
						NfeRecipient.nonContributor("12345678909", "Maria da Silva",
								new NfeAddress("Rua das Flores", "10", "Centro", "01001000", "3550308", "Sao Paulo", "SP")),
						List.of(NfeItem.of("SKU1", "Camiseta", "61091000", "5102", "UN", 2, 10)),
						List.of(NfePayment.of("17", 20)))
				.withIntermediary(new NfeIntermediary("11222333000181", "seller-1"))
				.withIndPres(2);
		enqueueData(202, "{\"type\":\"nfe\",\"id\":\"" + ID + "\",\"status\":\"queued\",\"warnings\":"
				+ "[{\"code\":\"MEI_LIMIT_EXCEEDED\",\"message\":\"x\"}]}");
		NfeAccepted accepted = ok(corvo().invoices().createNfe(nfe, "key-1")).accepted();
		assertThat(accepted.warnings().get(0).code()).isEqualTo("MEI_LIMIT_EXCEEDED");
		JsonNode sent = body(assertRequest("POST", "/v1/invoices"));
		assertThat(sent.get("indPres").asInt()).isEqualTo(2);
		assertThat(sent.get("intermediary")).isEqualTo(json("{\"cnpj\":\"11222333000181\",\"id\":\"seller-1\"}"));
	}

	@Test
	void foreignCustomerWithForeignTradeAndTheNewInvoiceFields() throws Exception {
		ForeignTrade trade = ForeignTrade.of("1", "0", "USD", 100, "01", "01", "1");
		InvoiceCreateParams params = InvoiceCreateParams.of(
						null, InvoiceCreateParams.Service.ofDescription("Consultoria").withForeignTrade(trade), 500,
						"2026-12-25")
				.withCompanyId(ID);
		enqueueData(202, "{\"id\":\"" + ID + "\",\"certificate\":{\"id\":\"cert_1\"},\"authorizedBy\":"
				+ "{\"type\":\"a_new_type\",\"label\":\"Integracao\"},\"serviceSnapshot\":{\"foreignTrade\":"
				+ "{\"currency\":\"USD\",\"aNewField\":1}}}");
		Invoice invoice = ok(corvo().invoices().create(params)).invoice();
		assertThat(invoice.certificate().id()).isEqualTo("cert_1");
		assertThat(invoice.authorizedBy().type()).isEqualTo("a_new_type");
		assertThat(invoice.serviceSnapshot().foreignTrade().currency()).isEqualTo("USD");
		assertThat(body(assertRequest("POST", "/v1/invoices")).at("/service/foreignTrade/supportMechanismTaker").asText())
				.isEqualTo("01");
	}

	@Test
	void customerAbroadIsReadById() throws Exception {
		enqueueData(200, "{\"id\":\"" + OTHER + "\",\"taxId\":null,\"name\":\"Example Inc\",\"foreign\":"
				+ "{\"country\":\"US\",\"noTaxIdReason\":\"exempt\"}}");
		SavedCustomer customer = ok(corvo().customers().get(OTHER));
		assertThat(customer.taxId()).isNull();
		assertThat(customer.foreign().country()).isEqualTo("US");
		assertRequest("GET", "/v1/customers/" + OTHER);
	}

	@Test
	void theSeriesAloneCanBeSet() throws Exception {
		enqueueData(200, "{}");
		ok(corvo().dpsSequence().set(ID, SetDpsSequence.ofSeries("2")));
		assertThat(body(assertRequest("PUT", "/v1/companies/" + ID + "/dps-sequence")))
				.isEqualTo(json("{\"series\":\"2\"}"));
	}

	@Test
	void ambiguousExternalIdWithTheErrorPrefixFillsTheMatches() throws Exception {
		enqueueJson(409, "{\"code\":\"ERROR_EXTERNAL_ID_AMBIGUOUS\",\"message\":\"x\",\"details\":[{\"id\":\"" + ID
				+ "\",\"type\":\"nfe\"}]}");
		Result<InvoiceDocument> result = corvo().invoices().getByExternalId("pedido-1").get(5, TimeUnit.SECONDS);
		CorvoApiError error = ((Result.Err<InvoiceDocument>) result).error();
		assertThat(error.matches()).extracting(CorvoApiError.Match::id).containsExactly(ID);
		assertThat(error.details()).isEmpty();
	}
}

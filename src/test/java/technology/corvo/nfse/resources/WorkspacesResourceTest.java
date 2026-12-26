package technology.corvo.nfse.resources;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.Dispatcher;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.Test;
import technology.corvo.nfse.Corvo;
import technology.corvo.nfse.TestHarness;
import technology.corvo.nfse.error.CorvoApiError;
import technology.corvo.nfse.transport.Result;
import technology.corvo.nfse.types.CreateWorkspace;
import technology.corvo.nfse.types.QuotaStatus;
import technology.corvo.nfse.types.UpdateWorkspace;
import technology.corvo.nfse.types.WebhookDelivery;
import technology.corvo.nfse.types.WebhookEventEnvelope;
import technology.corvo.nfse.types.Workspace;
import technology.corvo.nfse.types.WorkspaceUsageReport;

/** The {@code workspaces()} resource and the {@code Corvo-Workspace} header. Fictitious data only. */
class WorkspacesResourceTest extends TestHarness {

	private static final String HEADER = "Corvo-Workspace";
	private static final String WS_A = "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa";
	private static final String WS_B = "bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb";
	private static final ObjectMapper JSON = new ObjectMapper();
	private static final String WORKSPACE = "{\"id\":\"" + WS_A + "\",\"name\":\"Cliente Exemplo\","
			+ "\"externalId\":\"cliente-1\",\"monthlyLimit\":50,\"used\":3,\"remaining\":47,"
			+ "\"createdAt\":\"2026-12-25T12:00:00Z\"}";

	private Corvo.Builder builder() {
		return Corvo.builder().apiKey(API_KEY).baseUrl(server.url("/").toString());
	}

	private static <T> T ok(CompletableFuture<Result<T>> future) throws Exception {
		Result<T> result = future.get(5, TimeUnit.SECONDS);
		assertThat(result).isInstanceOf(Result.Ok.class);
		return ((Result.Ok<T>) result).data();
	}

	private void enqueueData(int status, String data) {
		enqueueJson(status, "{\"data\":" + data + "}");
	}

	private void enqueuePage(String items, String nextCursor) {
		enqueueJson(200, "{\"data\":[" + items + "],\"pagination\":{\"limit\":1,\"hasMore\":"
				+ (nextCursor != null) + ",\"nextCursor\":"
				+ (nextCursor == null ? "null" : "\"" + nextCursor + "\"") + "}}");
	}

	private RecordedRequest assertRequest(String method, String path, String workspace) throws Exception {
		RecordedRequest request = takeRequest();
		assertThat(request.getMethod()).isEqualTo(method);
		assertThat(request.getPath()).isEqualTo(path);
		assertThat(request.getHeader("x-api-key")).isEqualTo(API_KEY);
		assertThat(request.getHeaders().values(HEADER))
				.isEqualTo(workspace == null ? List.of() : List.of(workspace));
		return request;
	}

	private static JsonNode body(RecordedRequest request) throws Exception {
		return JSON.readTree(request.getBody().readUtf8());
	}

	@Test
	void createSendsTheBodyAndTheOptionalIdempotencyKey() throws Exception {
		enqueueData(201, WORKSPACE);
		enqueueData(200, WORKSPACE);
		Corvo corvo = builder().workspaceId(WS_B).build();

		Workspace created = ok(corvo.workspaces().create(
				CreateWorkspace.of("Cliente Exemplo").withExternalId("cliente-1").withMonthlyLimit(50), "criar-1"));
		assertThat(created.id()).isEqualTo(WS_A);
		assertThat(created.remaining()).isEqualTo(47);
		RecordedRequest first = assertRequest("POST", "/v1/workspaces", null);
		assertThat(first.getHeader("Idempotency-Key")).isEqualTo("criar-1");
		assertThat(first.getHeader("Content-Type")).isEqualTo("application/json");
		assertThat(body(first)).isEqualTo(JSON.readTree(
				"{\"name\":\"Cliente Exemplo\",\"externalId\":\"cliente-1\",\"monthlyLimit\":50}"));

		ok(corvo.workspaces().create(CreateWorkspace.of("Cliente Exemplo")));
		RecordedRequest second = assertRequest("POST", "/v1/workspaces", null);
		assertThat(second.getHeader("Idempotency-Key")).isNull();
		assertThat(body(second)).isEqualTo(JSON.readTree("{\"name\":\"Cliente Exemplo\"}"));
	}

	@Test
	void listIterateGetAndUsageNeverSendTheHeader() throws Exception {
		Corvo corvo = builder().workspaceId(WS_B).build().withWorkspace(WS_A);

		enqueuePage(WORKSPACE, null);
		assertThat(ok(corvo.workspaces().list(10, "c1", "cliente 1")).data()).hasSize(1);
		assertRequest("GET", "/v1/workspaces?limit=10&cursor=c1&externalId=cliente+1", null);

		enqueuePage(WORKSPACE, null);
		ok(corvo.workspaces().list(null, null));
		assertRequest("GET", "/v1/workspaces", null);

		enqueuePage(WORKSPACE, "p2");
		enqueuePage(WORKSPACE, null);
		assertThat(corvo.workspaces().iterate(1, null)).hasSize(2);
		assertRequest("GET", "/v1/workspaces?limit=1", null);
		assertRequest("GET", "/v1/workspaces?limit=1&cursor=p2", null);

		enqueueData(200, WORKSPACE);
		assertThat(ok(corvo.workspaces().get(WS_A)).externalId()).isEqualTo("cliente-1");
		assertRequest("GET", "/v1/workspaces/" + WS_A, null);

		enqueueData(200, "{\"periodStart\":\"2026-12-01T00:00:00Z\",\"periodEnd\":\"2027-01-01T00:00:00Z\","
				+ "\"included\":null,\"used\":3,\"remaining\":null,\"workspaces\":[{\"id\":\"" + WS_A
				+ "\",\"name\":\"Cliente Exemplo\",\"externalId\":null,\"monthlyLimit\":null,\"used\":3,"
				+ "\"remaining\":null,\"isPrincipal\":false}]}");
		WorkspaceUsageReport usage = ok(corvo.workspaces().usage());
		assertThat(usage.included()).isNull();
		assertThat(usage.workspaces().get(0).used()).isEqualTo(3);
		assertThat(usage.workspaces().get(0).isPrincipal()).isFalse();
		assertRequest("GET", "/v1/workspaces/usage", null);
	}

	@Test
	void patchLeavesAbsentFieldsOutAndSendsAnExplicitNull() throws Exception {
		Corvo corvo = builder().workspaceId(WS_B).build();

		enqueueData(200, WORKSPACE);
		ok(corvo.workspaces().update(WS_A, UpdateWorkspace.none().withName("Novo nome")));
		RecordedRequest absent = assertRequest("PATCH", "/v1/workspaces/" + WS_A, null);
		assertThat(absent.getBody().readUtf8()).isEqualTo("{\"name\":\"Novo nome\"}");

		enqueueData(200, WORKSPACE);
		ok(corvo.workspaces().update(WS_A, UpdateWorkspace.none().withExternalId("cliente-2").withMonthlyLimit(10)));
		assertThat(body(assertRequest("PATCH", "/v1/workspaces/" + WS_A, null)))
				.isEqualTo(JSON.readTree("{\"externalId\":\"cliente-2\",\"monthlyLimit\":10}"));

		enqueueData(200, WORKSPACE);
		ok(corvo.workspaces().updateFields(WS_A, Collections.singletonMap("monthlyLimit", null)));
		RecordedRequest cleared = assertRequest("PATCH", "/v1/workspaces/" + WS_A, null);
		assertThat(cleared.getBody().readUtf8()).isEqualTo("{\"monthlyLimit\":null}");
	}

	@Test
	void headerFromClientDerivedClientOverrideAndAbsent() throws Exception {
		Corvo plain = builder().build();
		Corvo withDefault = builder().workspaceId(WS_A).build();

		Corvo derived = plain.withWorkspace(WS_B);
		Corvo overridden = withDefault.withWorkspace(WS_B);
		record Case(Corvo corvo, String expected) {}
		for (Case c : List.of(
				new Case(plain, null),
				new Case(withDefault, WS_A),
				new Case(derived, WS_B),
				new Case(plain, null),
				new Case(overridden, WS_B),
				new Case(withDefault, WS_A),
				new Case(withDefault.withoutWorkspace(), null))) {
			enqueueData(200, "{}");
			ok(c.corvo().companies().get("c1"));
			assertRequest("GET", "/v1/companies/c1", c.expected());
		}
	}

	@Test
	void publicRoutesNeverSendTheHeader() throws Exception {
		Corvo corvo = builder().workspaceId(WS_A).build();
		record Call(String path, java.util.function.Supplier<CompletableFuture<?>> run) {}
		for (Call call : List.of(
				new Call("/v1/health/live", () -> corvo.health().live()),
				new Call("/v1/health/ready", () -> corvo.health().ready()),
				new Call("/v1/plans", () -> corvo.plans().list(null, null)),
				new Call("/v1/plans/solo", () -> corvo.plans().get("solo")),
				new Call("/v1/plans/quote?volume=10", () -> corvo.plans().quote(10)))) {
			enqueueJson(200, "{}");
			call.run().get().get(5, TimeUnit.SECONDS);
			assertRequest("GET", call.path(), null);
		}
	}

	@Test
	void paginationAndDownloadsKeepTheWorkspace() throws Exception {
		Corvo corvo = builder().build().withWorkspace(WS_A);
		enqueuePage("{}", "p2");
		enqueuePage("{}", null);
		assertThat(corvo.companies().iterate(1, null)).hasSize(2);
		assertRequest("GET", "/v1/companies?limit=1", WS_A);
		assertRequest("GET", "/v1/companies?limit=1&cursor=p2", WS_A);

		server.enqueue(new MockResponse().setHeader("Content-Type", "application/pdf").setBody("pdf"));
		ok(corvo.invoices().pdf("i1"));
		assertRequest("GET", "/v1/invoices/i1/pdf", WS_A);
	}

	@Test
	void aRetryByTheCallerKeepsTheWorkspaceAndTheIdempotencyKey() throws Exception {
		Corvo corvo = builder().build().withWorkspace(WS_A);
		enqueueJson(503, "{\"statusCode\":503,\"code\":\"ERROR_SERVER_BUSY\",\"message\":\"x\"}");
		enqueueData(202, "{}");
		var params = technology.corvo.nfse.types.InvoiceCreateParams.of(
				null, technology.corvo.nfse.types.InvoiceCreateParams.Service.ofDescription("Consultoria"), 10.0,
				"2026-12-25").withCompanyId("c1");

		assertThat(corvo.invoices().create(params, "pedido-1").get(5, TimeUnit.SECONDS).isErr()).isTrue();
		ok(corvo.invoices().create(params, "pedido-1"));

		for (int i = 0; i < 2; i++) {
			assertThat(assertRequest("POST", "/v1/invoices", WS_A).getHeader("Idempotency-Key"))
					.isEqualTo("pedido-1");
		}
	}

	@Test
	void concurrentCallsForDifferentWorkspacesDoNotMix() throws Exception {
		List<RecordedRequest> seen = Collections.synchronizedList(new ArrayList<>());
		server.setDispatcher(new Dispatcher() {
			@Override
			public MockResponse dispatch(RecordedRequest request) {
				seen.add(request);
				return new MockResponse().setBody("{\"data\":{}}");
			}
		});
		Corvo root = builder().build();
		ExecutorService pool = Executors.newFixedThreadPool(8);
		try {
			List<CompletableFuture<?>> calls = new ArrayList<>();
			for (int i = 0; i < 80; i++) {
				String workspace = UUID.randomUUID().toString();
				// the company id repeats the workspace so that the server can match them
				calls.add(CompletableFuture
						.supplyAsync(() -> root.withWorkspace(workspace).companies().get(workspace), pool)
						.thenCompose(call -> call));
			}
			CompletableFuture.allOf(calls.toArray(CompletableFuture[]::new)).get(30, TimeUnit.SECONDS);
		} finally {
			pool.shutdown();
		}
		assertThat(seen).hasSize(80);
		for (RecordedRequest request : seen) {
			assertThat(request.getPath()).isEqualTo("/v1/companies/" + request.getHeader(HEADER));
		}
	}

	@Test
	void aWorkspaceIdThatIsNotAUuidIsRefusedBeforeAnyRequest() {
		Corvo corvo = builder().build();
		for (String bad : new String[] {null, "", "  ", "cliente-1", WS_A + "\r\nX-Other: 1"}) {
			assertThatThrownBy(() -> corvo.withWorkspace(bad)).isInstanceOf(IllegalArgumentException.class);
		}
		assertThatThrownBy(() -> builder().workspaceId("").build()).isInstanceOf(IllegalArgumentException.class);
		assertThat(server.getRequestCount()).isZero();
	}

	@Test
	void workspaceErrorCodesReachTheCaller() throws Exception {
		Map<String, Integer> codes = Map.of(
				"ERROR_WORKSPACE_NOT_FOUND", 404,
				"ERROR_WORKSPACE_KEY_NOT_ALLOWED", 403,
				"ERROR_WORKSPACE_HEADER_NOT_ALLOWED", 400,
				"ERROR_WORKSPACE_PLAN_REQUIRED", 403,
				"ERROR_WORKSPACE_PLAN_SHARED", 403,
				"ERROR_WORKSPACE_EXTERNAL_ID_TAKEN", 409,
				"ERROR_WORKSPACE_PENDING_DELETION", 409,
				"ERROR_WORKSPACE_SHARING_UNAVAILABLE", 400,
				"ERROR_ACCOUNT_DELETION_PENDING", 409);
		Corvo corvo = builder().build();
		for (var code : codes.entrySet()) {
			enqueueJson(code.getValue(), "{\"statusCode\":" + code.getValue() + ",\"code\":\"" + code.getKey()
					+ "\",\"message\":\"x\",\"requestId\":\"req-1\"}");
			Result<Workspace> result = corvo.workspaces().get(WS_A).get(5, TimeUnit.SECONDS);
			CorvoApiError error = ((Result.Err<Workspace>) result).error();
			assertThat(error.code()).isEqualTo(code.getKey());
			assertThat(error.status()).isEqualTo(code.getValue());
			assertThat(error.requestId()).isEqualTo("req-1");
			takeRequest();
		}
	}

	@Test
	void newFieldsAreRead() throws Exception {
		Corvo corvo = builder().build();
		enqueueData(200, "{\"reason\":\"workspace_limit_reached\",\"shared\":true}");
		QuotaStatus quota = ok(corvo.billing().usage());
		assertThat(quota.shared()).isTrue();
		assertThat(quota.reason()).isEqualTo("workspace_limit_reached");

		enqueuePage("{\"id\":\"d1\",\"workspaceId\":\"" + WS_A + "\",\"payload\":{\"workspaceId\":\""
				+ WS_A + "\"}}", null);
		WebhookDelivery delivery =
				ok(corvo.webhooks().deliveries().list(24, "test", 1, null)).data().get(0);
		assertThat(delivery.workspaceId()).isEqualTo(WS_A);

		WebhookEventEnvelope event = JSON.readValue(
				"{\"id\":\"e1\",\"type\":\"nfse.invoice.authorized\",\"environment\":\"test\","
						+ "\"createdAt\":\"2026-12-25T12:00:00Z\",\"data\":{},\"workspaceId\":\"" + WS_A
						+ "\",\"later\":1}",
				WebhookEventEnvelope.class);
		assertThat(event.workspaceId()).isEqualTo(WS_A);
		assertThat(JSON.readValue("{\"id\":\"e0\"}", WebhookEventEnvelope.class).workspaceId()).isNull();
	}
}

package technology.corvo.nfse.resources;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import technology.corvo.nfse.transport.HttpMethod;
import technology.corvo.nfse.transport.HttpTransport;
import technology.corvo.nfse.transport.Result;
import technology.corvo.nfse.transport.UnwrapMode;
import technology.corvo.nfse.types.Company;
import technology.corvo.nfse.types.CompanyBatchResult;
import technology.corvo.nfse.types.CompanyCreateParams;
import technology.corvo.nfse.types.CompanyUpdateParams;
import technology.corvo.nfse.types.CreateCompaniesBatch;
import technology.corvo.nfse.types.NfeSettings;
import technology.corvo.nfse.types.Paginated;
import technology.corvo.nfse.types.UpdateNfeSettings;

/** Companies (emitters) operations. */
public final class CompaniesResource {

	private static final String BASE = "/companies";

	private final HttpTransport http;

	public CompaniesResource(HttpTransport http) {
		this.http = http;
	}

	/** Creates a company. */
	public CompletableFuture<Result<Company>> create(CompanyCreateParams params) {
		return http.request(HttpMethod.POST, BASE, params, null, null, UnwrapMode.DATA, Company.class);
	}

	/** Fetches a single company by id. */
	public CompletableFuture<Result<Company>> get(String id) {
		return http.request(
				HttpMethod.GET, BASE + "/" + encode(id), null, null, null, UnwrapMode.DATA, Company.class);
	}

	/** Updates a company; only non-null fields of {@code params} are sent. */
	public CompletableFuture<Result<Company>> update(String id, CompanyUpdateParams params) {
		return http.request(
				HttpMethod.PATCH, BASE + "/" + encode(id), params, null, null, UnwrapMode.DATA, Company.class);
	}

	/**
	 * Same with a raw body that keeps {@code null} values: {@code "certificateId": null} detaches the office
	 * certificate and {@code "openingDate": null} removes the date.
	 */
	public CompletableFuture<Result<Company>> updateFields(String id, Map<String, Object> patch) {
		return http.request(
				HttpMethod.PATCH, BASE + "/" + encode(id), patch, null, null, UnwrapMode.DATA, Company.class);
	}

	/**
	 * Registers up to 100 companies from their CNPJ (office mode only); each row of the answer says
	 * whether it was created, already existed or failed.
	 */
	public CompletableFuture<Result<CompanyBatchResult>> createBatch(CreateCompaniesBatch params) {
		return http.request(
				HttpMethod.POST, BASE + "/batch", params, null, null, UnwrapMode.DATA, CompanyBatchResult.class);
	}

	/** Deletes a company. 204 responses yield {@code Ok(null)}. */
	public CompletableFuture<Result<Void>> remove(String id) {
		return http.request(
				HttpMethod.DELETE, BASE + "/" + encode(id), null, null, null, UnwrapMode.DATA, Void.class);
	}

	/** Lists one page of companies. */
	public CompletableFuture<Result<Paginated<Company>>> list(Integer limit, String cursor) {
		return http.list(BASE, listQuery(limit, cursor), UnwrapMode.DATA, Company.class);
	}

	/**
	 * Walks every page of companies lazily.
	 *
	 * <p><b>Documented exception to the never-throw rule:</b> if fetching a page fails, a
	 * {@code CorvoApiError} is thrown from the stream.
	 */
	public Stream<Company> iterate(Integer limit, String cursor) {
		return http.iterate(BASE, listQuery(limit, cursor), UnwrapMode.DATA, Company.class);
	}

	/**
	 * Lists one page of companies with a power-of-attorney status of the office mode: {@code ok}, {@code
	 * problem} or {@code unknown}.
	 */
	public CompletableFuture<Result<Paginated<Company>>> list(Integer limit, String cursor, String proxyStatus) {
		Map<String, Object> query = listQuery(limit, cursor);
		query.put("proxyStatus", proxyStatus);
		return http.list(BASE, query, UnwrapMode.DATA, Company.class);
	}

	/** Walks every page of companies of one {@code proxyStatus} (same exception to the never-throw rule). */
	public Stream<Company> iterate(Integer limit, String cursor, String proxyStatus) {
		Map<String, Object> query = listQuery(limit, cursor);
		query.put("proxyStatus", proxyStatus);
		return http.iterate(BASE, query, UnwrapMode.DATA, Company.class);
	}

	/**
	 * The NF-e/NFC-e settings of a company and {@code missing}, what it still lacks to issue. {@code readiness}
	 * is the last answer kept; use {@link #getNfeSettings(String, boolean)} to ask the SEFAZ now.
	 */
	public CompletableFuture<Result<NfeSettings>> getNfeSettings(String id) {
		return getNfeSettings(id, false);
	}

	/**
	 * Same, and with {@code checkSefaz} asks the SEFAZ "Consulta Cadastro" now (which state registrations the
	 * CNPJ has and whether they are enabled); the answer is reused for 1 minute per company.
	 */
	public CompletableFuture<Result<NfeSettings>> getNfeSettings(String id, boolean checkSefaz) {
		return http.request(
				HttpMethod.GET, BASE + "/" + encode(id) + "/nfe-settings", null,
				checkSefaz ? Query.of("check", "sefaz") : null, null, UnwrapMode.DATA, NfeSettings.class);
	}

	/**
	 * Sets the NF-e/NFC-e settings (state registration, series, Simples defaults, {@code pCredSN}); only
	 * non-null fields are sent. {@code registrationWarning} in the answer says the IE just saved will be refused.
	 */
	public CompletableFuture<Result<NfeSettings>> updateNfeSettings(String id, UpdateNfeSettings params) {
		return http.request(
				HttpMethod.PUT, BASE + "/" + encode(id) + "/nfe-settings", params, null, null, UnwrapMode.DATA,
				NfeSettings.class);
	}

	/** Same with a raw body that keeps {@code null} values ({@code "pCredSN": null} clears the credit rate). */
	public CompletableFuture<Result<NfeSettings>> updateNfeSettings(String id, Map<String, Object> patch) {
		return http.request(
				HttpMethod.PUT, BASE + "/" + encode(id) + "/nfe-settings", patch, null, null, UnwrapMode.DATA,
				NfeSettings.class);
	}

	static Map<String, Object> listQuery(Integer limit, String cursor) {
		Map<String, Object> query = new LinkedHashMap<>();
		query.put("limit", limit);
		query.put("cursor", cursor);
		return query;
	}

	static String encode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
	}
}

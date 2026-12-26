package technology.corvo.nfse.resources;

import java.util.concurrent.CompletableFuture;
import technology.corvo.nfse.transport.HttpMethod;
import technology.corvo.nfse.transport.HttpTransport;
import technology.corvo.nfse.transport.Result;
import technology.corvo.nfse.transport.UnwrapMode;
import technology.corvo.nfse.types.MeiLimit;
import technology.corvo.nfse.types.SetMeiManualRevenue;

/** Yearly revenue limit of a MEI company. */
public final class MeiLimitResource {

	private final HttpTransport http;

	public MeiLimitResource(HttpTransport http) {
		this.http = http;
	}

	/** The limit of the current year. */
	public CompletableFuture<Result<MeiLimit>> get(String companyId) {
		return get(companyId, null);
	}

	/** The limit of {@code year} ({@code null}: the current one). */
	public CompletableFuture<Result<MeiLimit>> get(String companyId, Integer year) {
		return http.request(
				HttpMethod.GET, path(companyId), null, Query.of("year", year), null, UnwrapMode.DATA,
				MeiLimit.class);
	}

	/** Sets the revenue billed outside Corvo in a year and answers the limit again. */
	public CompletableFuture<Result<MeiLimit>> setManualRevenue(String companyId, SetMeiManualRevenue params) {
		return http.request(
				HttpMethod.PUT, path(companyId) + "/manual-revenue", params, null, null, UnwrapMode.DATA,
				MeiLimit.class);
	}

	private static String path(String companyId) {
		return "/companies/" + CompaniesResource.encode(companyId) + "/mei-limit";
	}
}

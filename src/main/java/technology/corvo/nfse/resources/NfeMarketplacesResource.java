package technology.corvo.nfse.resources;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import technology.corvo.nfse.transport.HttpMethod;
import technology.corvo.nfse.transport.HttpTransport;
import technology.corvo.nfse.transport.Result;
import technology.corvo.nfse.transport.UnwrapMode;
import technology.corvo.nfse.types.Deleted;
import technology.corvo.nfse.types.NfeMarketplace;
import technology.corvo.nfse.types.SaveNfeMarketplace;

/** Marketplaces a company sells on (the NF-e {@code intermediary}), up to 30 per company. */
public final class NfeMarketplacesResource {

	private final HttpTransport http;

	public NfeMarketplacesResource(HttpTransport http) {
		this.http = http;
	}

	/** Lists the marketplaces of a company. */
	public CompletableFuture<Result<List<NfeMarketplace>>> list(String companyId) {
		return http.requestList(HttpMethod.GET, base(companyId), null, null, NfeMarketplace.class);
	}

	/** Saves a marketplace; the same CNPJ updates the saved one. */
	public CompletableFuture<Result<NfeMarketplace>> save(String companyId, SaveNfeMarketplace params) {
		return http.request(
				HttpMethod.POST, base(companyId), params, null, null, UnwrapMode.DATA, NfeMarketplace.class);
	}

	/** Removes a marketplace. */
	public CompletableFuture<Result<Deleted>> remove(String companyId, String marketplaceId) {
		return http.request(
				HttpMethod.DELETE, base(companyId) + "/" + CompaniesResource.encode(marketplaceId), null, null,
				null, UnwrapMode.DATA, Deleted.class);
	}

	private static String base(String companyId) {
		return "/companies/" + CompaniesResource.encode(companyId) + "/nfe-marketplaces";
	}
}

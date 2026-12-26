package technology.corvo.nfse.resources;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import technology.corvo.nfse.transport.HttpMethod;
import technology.corvo.nfse.transport.HttpTransport;
import technology.corvo.nfse.transport.Result;
import technology.corvo.nfse.transport.UnwrapMode;
import technology.corvo.nfse.types.Settings;
import technology.corvo.nfse.types.UpdateTenantSettings;

/** Settings of the office mode. */
public final class SettingsResource {

	private final HttpTransport http;

	public SettingsResource(HttpTransport http) {
		this.http = http;
	}

	/** Reads the settings. */
	public CompletableFuture<Result<Settings>> get() {
		return http.request(HttpMethod.GET, "/settings", null, null, null, UnwrapMode.DATA, Settings.class);
	}

	/** Changes the settings; only non-null fields are sent. */
	public CompletableFuture<Result<Settings>> update(UpdateTenantSettings params) {
		return http.request(HttpMethod.PATCH, "/settings", params, null, null, UnwrapMode.DATA, Settings.class);
	}

	/** Same with a raw body that keeps {@code null} values ({@code "defaultDpsSeries": null}). */
	public CompletableFuture<Result<Settings>> update(Map<String, Object> patch) {
		return http.request(HttpMethod.PATCH, "/settings", patch, null, null, UnwrapMode.DATA, Settings.class);
	}
}

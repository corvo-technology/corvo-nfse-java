package technology.corvo.nfse;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.Locale;
import technology.corvo.nfse.resources.AccountantPackageResource;
import technology.corvo.nfse.resources.BillingResource;
import technology.corvo.nfse.resources.CertificatesResource;
import technology.corvo.nfse.resources.CompaniesResource;
import technology.corvo.nfse.resources.CreditsResource;
import technology.corvo.nfse.resources.HealthResource;
import technology.corvo.nfse.resources.CnpjResource;
import technology.corvo.nfse.resources.CustomersResource;
import technology.corvo.nfse.resources.ServiceFavoritesResource;
import technology.corvo.nfse.resources.InvoicePackageResource;
import technology.corvo.nfse.resources.DpsSequenceResource;
import technology.corvo.nfse.resources.FiscalProfilesResource;
import technology.corvo.nfse.resources.ServiceTaxProfilesResource;
import technology.corvo.nfse.resources.SchedulesResource;
import technology.corvo.nfse.resources.ImportsResource;
import technology.corvo.nfse.resources.IntegrationsResource;
import technology.corvo.nfse.resources.FiscalPortalResource;
import technology.corvo.nfse.resources.InvoicesResource;
import technology.corvo.nfse.resources.PlansResource;
import technology.corvo.nfse.resources.SettingsResource;
import technology.corvo.nfse.resources.NfeMarketplacesResource;
import technology.corvo.nfse.resources.MeiLimitResource;
import technology.corvo.nfse.resources.WebhooksResource;
import technology.corvo.nfse.resources.WorkspacesResource;
import technology.corvo.nfse.transport.HttpTransport;

/**
 * Entry point for the Corvo NFS-e API.
 *
 * <pre>{@code
 * Corvo corvo = Corvo.builder()
 *     .apiKey("corvo_test_xxx")            // or set CORVO_API_KEY
 *     .baseUrl("https://api.corvo.tech")   // default; or set CORVO_BASE_URL
 *     .build();
 *
 * Result<Paginated<Company>> result = corvo.companies().list(10, null).join();
 * }</pre>
 *
 * <p>Construction validates its configuration and throws {@link IllegalArgumentException} on
 * misuse (missing API key, {@code http://} on a public host, unparseable base URL). Once built,
 * no API, network, or timeout failure throws — results arrive as {@code Result.Ok}/{@code Result.Err}.
 */
public final class Corvo {

	public static final String DEFAULT_BASE_URL = "https://api.corvo.tech";
	public static final String DEFAULT_PREFIX = "v1";

	private final CompaniesResource companies;
	private final CertificatesResource certificates;
	private final InvoicesResource invoices;
	private final WebhooksResource webhooks;
	private final CreditsResource credits;
	private final BillingResource billing;
	private final PlansResource plans;
	private final HealthResource health;
	private final CnpjResource cnpj;
	private final CustomersResource customers;
	private final ServiceFavoritesResource serviceFavorites;
	private final AccountantPackageResource accountantPackage;
	private final InvoicePackageResource invoicePackage;
	private final DpsSequenceResource dpsSequence;
	private final FiscalProfilesResource fiscalProfiles;
	private final ServiceTaxProfilesResource serviceTaxProfiles;
	private final SchedulesResource schedules;
	private final ImportsResource imports;
	private final IntegrationsResource integrations;
	private final FiscalPortalResource fiscalPortal;

	private final MeiLimitResource meiLimit;
	private final SettingsResource settings;
	private final NfeMarketplacesResource nfeMarketplaces;

	private final WorkspacesResource workspaces;
	private final HttpTransport http;

	private Corvo(HttpTransport http) {
		this.http = http;
		this.workspaces = new WorkspacesResource(http);
		this.companies = new CompaniesResource(http);
		this.certificates = new CertificatesResource(http);
		this.invoices = new InvoicesResource(http);
		this.webhooks = new WebhooksResource(http);
		this.credits = new CreditsResource(http);
		this.billing = new BillingResource(http);
		this.plans = new PlansResource(http);
		this.health = new HealthResource(http);
		this.cnpj = new CnpjResource(http);
		this.customers = new CustomersResource(http);
		this.serviceFavorites = new ServiceFavoritesResource(http);
		this.accountantPackage = new AccountantPackageResource(http);
		this.invoicePackage = new InvoicePackageResource(http);
		this.dpsSequence = new DpsSequenceResource(http);
		this.fiscalProfiles = new FiscalProfilesResource(http);
		this.serviceTaxProfiles = new ServiceTaxProfilesResource(http);
		this.schedules = new SchedulesResource(http);
		this.imports = new ImportsResource(http);
		this.integrations = new IntegrationsResource(http);
		this.fiscalPortal = new FiscalPortalResource(http);
		this.settings = new SettingsResource(http);
		this.nfeMarketplaces = new NfeMarketplacesResource(http);
		this.meiLimit = new MeiLimitResource(http);
	}

	/**
	 * A client bound to one workspace: every call that accepts {@code Corvo-Workspace} sends this id,
	 * replacing the builder's default. It is cheap (the HTTP client and the key are shared), immutable and
	 * thread-safe, and this client is not changed, so it also serves as the per-call form:
	 * {@code corvo.withWorkspace(id).invoices().create(params, key)}. {@code workspaces()} and the public
	 * {@code plans()} and {@code health()} never send the header.
	 *
	 * @throws IllegalArgumentException when {@code workspaceId} is {@code null} or not a UUID, so that a
	 *     missing id never turns into a call on the key's own workspace; see {@link #withoutWorkspace()}
	 */
	public Corvo withWorkspace(String workspaceId) {
		if (workspaceId == null) {
			throw new IllegalArgumentException("Corvo: workspaceId must be a UUID");
		}
		return new Corvo(http.withWorkspace(workspaceId));
	}

	/** A client that sends no {@code Corvo-Workspace}: its calls are about the workspace of the key. */
	public Corvo withoutWorkspace() {
		return new Corvo(http.withWorkspace(null));
	}

	/** Workspaces that use your plan: create, list, iterate, get, update, updateFields, usage. */
	public WorkspacesResource workspaces() {
		return workspaces;
	}

	/** Companies (emitters): create, createBatch, get, update, updateFields, remove, list, iterate. */
	public CompaniesResource companies() {
		return companies;
	}

	/** Fiscal certificates: upload, list, remove; office: listOffice, uploadOffice, replaceOffice, removeOffice. */
	public CertificatesResource certificates() {
		return certificates;
	}

	/** Invoices: create, createBatch, calculate, get, list, iterate, events, pdf, xml, downloadUrl, cancel, sendEmail, substitute, overview, review. */
	public InvoicesResource invoices() {
		return invoices;
	}

	/** Webhooks: list, create, remove, test, and the {@code deliveries()} sub-resource. */
	public WebhooksResource webhooks() {
		return webhooks;
	}

	/** Credits: balance, plans, history, iterateHistory, previewPurchase. */
	public CreditsResource credits() {
		return credits;
	}

	/** Billing: plan, usage. */
	public BillingResource billing() {
		return billing;
	}

	/** Plans: list, get, quote (the public price catalog). */
	public PlansResource plans() {
		return plans;
	}

	/** Health: live, ready (public endpoints). */
	public HealthResource health() {
		return health;
	}

	/** CNPJ registry lookup. */
	public CnpjResource cnpj() {
		return cnpj;
	}

	/** Saved customers: search, iterate, get, update, remove. */
	public CustomersResource customers() {
		return customers;
	}

	/** Favorite services of a company: list, create, remove. */
	public ServiceFavoritesResource serviceFavorites() {
		return serviceFavorites;
	}

	/** Monthly package for the accountant: get, update, send, listSends. */
	public AccountantPackageResource accountantPackage() {
		return accountantPackage;
	}

	/** Monthly invoice ZIP: summary, download. */
	public InvoicePackageResource invoicePackage() {
		return invoicePackage;
	}

	/** DPS numbering of a company: get, set. */
	public DpsSequenceResource dpsSequence() {
		return dpsSequence;
	}

	/** Fiscal profile of a company: list, upsert, approve. */
	public FiscalProfilesResource fiscalProfiles() {
		return fiscalProfiles;
	}

	/** Service tax profiles of a company: list, create, update, remove, approve. */
	public ServiceTaxProfilesResource serviceTaxProfiles() {
		return serviceTaxProfiles;
	}

	/** Scheduled and recurring invoices: list, get, update, pause, resume, cancel, listRuns. */
	public SchedulesResource schedules() {
		return schedules;
	}

	/** Spreadsheet imports: start, list, get, emit, rows, discard, template, errors. */
	public ImportsResource imports() {
		return imports;
	}

	/** Payment-platform integrations: providers, connections(), operations(). */
	public IntegrationsResource integrations() {
		return integrations;
	}

	/** Status of the national NFS-e portal. */
	public FiscalPortalResource fiscalPortal() {
		return fiscalPortal;
	}

	/** Yearly MEI limit of a company: get, setManualRevenue. */
	public MeiLimitResource meiLimit() {
		return meiLimit;
	}

	/** Marketplaces of a company: list, save, remove. */
	public NfeMarketplacesResource nfeMarketplaces() {
		return nfeMarketplaces;
	}

	/** Office-mode settings: get, update. */
	public SettingsResource settings() {
		return settings;
	}

	public static Builder builder() {
		return new Builder();
	}

	/** Fluent builder for {@link Corvo}. */
	public static final class Builder {

		private String apiKey;
		private String baseUrl;
		private String prefix = DEFAULT_PREFIX;
		private Duration timeout = HttpTransport.DEFAULT_TIMEOUT;
		private boolean allowInsecureHttp;
		private String workspaceId;

		private Builder() {}

		/** API key ({@code corvo_test_}/{@code corvo_live_} + 40 hex). Falls back to {@code CORVO_API_KEY}. */
		public Builder apiKey(String apiKey) {
			this.apiKey = apiKey;
			return this;
		}

		/** Base URL of the Corvo API. Falls back to {@code CORVO_BASE_URL}, then the public default. */
		public Builder baseUrl(String baseUrl) {
			this.baseUrl = baseUrl;
			return this;
		}

		/** API prefix; default {@code v1}. */
		public Builder prefix(String prefix) {
			this.prefix = prefix;
			return this;
		}

		/** Per-request timeout; default 30s. */
		public Builder timeout(Duration timeout) {
			this.timeout = timeout;
			return this;
		}

		/** Allow {@code http://} on public hosts (loopback/private hosts are always allowed). */
		public Builder allowInsecureHttp(boolean allowInsecureHttp) {
			this.allowInsecureHttp = allowInsecureHttp;
			return this;
		}

		/**
		 * Default workspace of every call that accepts the {@code Corvo-Workspace} header. {@code null}
		 * (the default) sends none, which means the workspace of the key. {@code build()} rejects a value
		 * that is not a UUID.
		 */
		public Builder workspaceId(String workspaceId) {
			this.workspaceId = workspaceId;
			return this;
		}

		public Corvo build() {
			String effectiveApiKey = firstNonEmpty(apiKey, System.getenv("CORVO_API_KEY"));
			if (effectiveApiKey == null) {
				throw new IllegalArgumentException(
						"Corvo: apiKey is required — pass apiKey or set CORVO_API_KEY");
			}
			String effectiveBaseUrl = firstNonEmpty(baseUrl, System.getenv("CORVO_BASE_URL"), DEFAULT_BASE_URL);
			validateBaseUrl(effectiveBaseUrl, allowInsecureHttp);
			HttpTransport http =
					new HttpTransport(effectiveApiKey, effectiveBaseUrl, prefix, timeout);
			return new Corvo(workspaceId == null ? http : http.withWorkspace(workspaceId));
		}

		private static void validateBaseUrl(String baseUrl, boolean allowInsecureHttp) {
			URI uri;
			try {
				uri = new URI(baseUrl);
			} catch (URISyntaxException e) {
				throw new IllegalArgumentException("Corvo: invalid baseUrl: " + baseUrl, e);
			}
			String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
			if (!scheme.equals("http") && !scheme.equals("https")) {
				throw new IllegalArgumentException("Corvo: invalid baseUrl (must be http/https): " + baseUrl);
			}
			String host = uri.getHost() == null ? "" : uri.getHost();
			if (scheme.equals("http") && !allowInsecureHttp && !isPrivateHost(host)) {
				throw new IllegalArgumentException(
						"Corvo: http:// is only allowed for loopback/private hosts (got " + host
								+ "). Use https:// or pass allowInsecureHttp(true).");
			}
		}

		/**
		 * Mirrors the Node SDK's private-host check: loopback names, and RFC1918 / link-local
		 * IPv4 ranges.
		 */
		static boolean isPrivateHost(String hostname) {
			String host = hostname.toLowerCase(Locale.ROOT);
			if (host.equals("localhost")
					|| host.equals("[::1]")
					|| host.equals("::1")
					|| host.endsWith(".localhost")) {
				return true;
			}
			String[] parts = host.split("\\.", -1);
			if (parts.length != 4) {
				return false;
			}
			int a;
			int b;
			try {
				a = Integer.parseInt(parts[0]);
				b = Integer.parseInt(parts[1]);
				Integer.parseInt(parts[2]);
				Integer.parseInt(parts[3]);
			} catch (NumberFormatException e) {
				return false;
			}
			return a == 127
					|| a == 10
					|| a == 0
					|| (a == 192 && b == 168)
					|| (a == 172 && b >= 16 && b <= 31)
					|| (a == 169 && b == 254);
		}

		private static String firstNonEmpty(String... values) {
			for (String value : values) {
				if (value != null && !value.isEmpty()) {
					return value;
				}
			}
			return null;
		}
	}
}

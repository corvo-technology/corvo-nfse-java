package technology.corvo.nfse.resources;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import technology.corvo.nfse.transport.HttpMethod;
import technology.corvo.nfse.transport.HttpTransport;
import technology.corvo.nfse.transport.Result;
import technology.corvo.nfse.transport.UnwrapMode;
import technology.corvo.nfse.types.CreateWorkspace;
import technology.corvo.nfse.types.Paginated;
import technology.corvo.nfse.types.UpdateWorkspace;
import technology.corvo.nfse.types.Workspace;
import technology.corvo.nfse.types.WorkspaceUsageReport;

/**
 * Workspaces that use your plan, one for each company or client of your system. These calls need a
 * {@code full_access} key and never send {@code Corvo-Workspace}, even on a client bound to a workspace.
 * Failures carry the API code, for example {@code ERROR_WORKSPACE_PLAN_REQUIRED}.
 */
public final class WorkspacesResource {

	private static final String BASE = "/workspaces";

	private final HttpTransport http;

	public WorkspacesResource(HttpTransport http) {
		this.http = http;
	}

	/**
	 * Creates a workspace. Needs an active paid plan, with a test key too. No API key is created. The same
	 * {@code externalId} again answers with the existing workspace, unchanged.
	 */
	public CompletableFuture<Result<Workspace>> create(CreateWorkspace params) {
		return create(params, null);
	}

	/** Same, with an {@code Idempotency-Key}: the same value again answers with the workspace it created. */
	public CompletableFuture<Result<Workspace>> create(CreateWorkspace params, String idempotencyKey) {
		return http.request(
				HttpMethod.POST, BASE, params, null, idempotencyKey, UnwrapMode.DATA, Workspace.class);
	}

	/** Lists one page of workspaces, newest first; the workspace of the plan itself is not listed. */
	public CompletableFuture<Result<Paginated<Workspace>>> list(Integer limit, String cursor) {
		return list(limit, cursor, null);
	}

	/** Same, only the workspace with this {@code externalId} when it is not {@code null}. */
	public CompletableFuture<Result<Paginated<Workspace>>> list(Integer limit, String cursor, String externalId) {
		return http.list(BASE, listQueryBy(limit, cursor, externalId), UnwrapMode.DATA, Workspace.class);
	}

	/**
	 * Walks every page of workspaces lazily.
	 *
	 * <p><b>Documented exception to the never-throw rule:</b> if fetching a page fails, a
	 * {@code CorvoApiError} is thrown from the stream.
	 */
	public Stream<Workspace> iterate(Integer limit, String cursor) {
		return iterate(limit, cursor, null);
	}

	/** Walks every page of the workspaces with one {@code externalId} (same exception to the never-throw rule). */
	public Stream<Workspace> iterate(Integer limit, String cursor, String externalId) {
		return http.iterate(BASE, listQueryBy(limit, cursor, externalId), UnwrapMode.DATA, Workspace.class);
	}

	/** Fetches a single workspace by id. */
	public CompletableFuture<Result<Workspace>> get(String id) {
		return http.request(
				HttpMethod.GET, BASE + "/" + CompaniesResource.encode(id), null, null, null, UnwrapMode.DATA,
				Workspace.class);
	}

	/** Changes a workspace; only non-null fields of {@code params} are sent, the others stay unchanged. */
	public CompletableFuture<Result<Workspace>> update(String id, UpdateWorkspace params) {
		return http.request(
				HttpMethod.PATCH, BASE + "/" + CompaniesResource.encode(id), params, null, null, UnwrapMode.DATA,
				Workspace.class);
	}

	/**
	 * Same with a raw body that keeps {@code null} values: {@code "monthlyLimit": null} removes the limit, and a
	 * key that is absent stays unchanged.
	 */
	public CompletableFuture<Result<Workspace>> updateFields(String id, Map<String, Object> patch) {
		return http.request(
				HttpMethod.PATCH, BASE + "/" + CompaniesResource.encode(id), patch, null, null, UnwrapMode.DATA,
				Workspace.class);
	}

	/** Notes used in the billing period, by the plan and by each workspace. */
	public CompletableFuture<Result<WorkspaceUsageReport>> usage() {
		return http.request(
				HttpMethod.GET, BASE + "/usage", null, null, null, UnwrapMode.DATA, WorkspaceUsageReport.class);
	}

	private static Map<String, Object> listQueryBy(Integer limit, String cursor, String externalId) {
		Map<String, Object> query = CompaniesResource.listQuery(limit, cursor);
		query.put("externalId", externalId);
		return query;
	}
}

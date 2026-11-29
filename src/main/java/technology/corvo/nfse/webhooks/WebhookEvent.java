package technology.corvo.nfse.webhooks;

import java.util.List;

/**
 * The event types of the contract (contract 0.4.0), for {@code WebhookCreateParams.events} and for telling
 * deliveries apart. The list can grow: treat an unknown {@code eventType} as an event you do not handle.
 */
public final class WebhookEvent {

	private WebhookEvent() {}

	// NFS-e
	public static final String NFSE_AUTHORIZED = "nfse.invoice.authorized";
	public static final String NFSE_REJECTED = "nfse.invoice.rejected";
	public static final String NFSE_FAILED = "nfse.invoice.failed";
	public static final String NFSE_RECONCILIATION_REQUIRED = "nfse.invoice.reconciliation_required";
	public static final String NFSE_MANUAL_REVIEW = "nfse.invoice.manual_review";
	public static final String NFSE_DOCUMENTS_READY = "nfse.invoice.documents_ready";
	public static final String NFSE_EMAIL_SENT = "nfse.invoice.email_sent";
	public static final String NFSE_EMAIL_FAILED = "nfse.invoice.email_failed";
	public static final String NFSE_FISCAL_DISCREPANCY = "nfse.invoice.fiscal_discrepancy";
	public static final String NFSE_CANCELLED = "nfse.invoice.cancelled";
	public static final String NFSE_CANCELLATION_REJECTED = "nfse.invoice.cancellation_rejected";
	public static final String NFSE_TAKER_REJECTED = "nfse.invoice.taker_rejected";

	// NF-e
	public static final String NFE_AUTHORIZED = "nfe.document.authorized";
	public static final String NFE_REJECTED = "nfe.document.rejected";
	public static final String NFE_DENIED = "nfe.document.denied";
	public static final String NFE_FAILED = "nfe.document.failed";
	public static final String NFE_RECONCILIATION_REQUIRED = "nfe.document.reconciliation_required";
	public static final String NFE_MANUAL_REVIEW = "nfe.document.manual_review";
	public static final String NFE_DOCUMENTS_READY = "nfe.document.documents_ready";
	public static final String NFE_EMAIL_SENT = "nfe.document.email_sent";
	public static final String NFE_EMAIL_FAILED = "nfe.document.email_failed";
	public static final String NFE_CANCELLED = "nfe.document.cancelled";
	public static final String NFE_CANCELLATION_REJECTED = "nfe.document.cancellation_rejected";
	public static final String NFE_CORRECTED = "nfe.document.corrected";
	public static final String NFE_INUTILIZATION_COMPLETED = "nfe.inutilization.completed";
	public static final String NFE_INUTILIZATION_REJECTED = "nfe.inutilization.rejected";
	public static final String NFE_CONTINGENCY_ENTERED = "nfe.contingency.entered";
	public static final String NFE_CONTINGENCY_EXITED = "nfe.contingency.exited";

	// NFC-e
	public static final String NFCE_AUTHORIZED = "nfce.document.authorized";
	public static final String NFCE_REJECTED = "nfce.document.rejected";
	public static final String NFCE_DENIED = "nfce.document.denied";
	public static final String NFCE_FAILED = "nfce.document.failed";
	public static final String NFCE_RECONCILIATION_REQUIRED = "nfce.document.reconciliation_required";
	public static final String NFCE_MANUAL_REVIEW = "nfce.document.manual_review";
	public static final String NFCE_DOCUMENTS_READY = "nfce.document.documents_ready";
	public static final String NFCE_EMAIL_SENT = "nfce.document.email_sent";
	public static final String NFCE_EMAIL_FAILED = "nfce.document.email_failed";
	public static final String NFCE_CANCELLED = "nfce.document.cancelled";
	public static final String NFCE_CANCELLATION_REJECTED = "nfce.document.cancellation_rejected";
	public static final String NFCE_INUTILIZATION_COMPLETED = "nfce.inutilization.completed";
	public static final String NFCE_INUTILIZATION_REJECTED = "nfce.inutilization.rejected";
	public static final String NFCE_CONTINGENCY_DEADLINE_NEAR = "nfce.contingency.deadline_near";

	/** Every event type of the contract. */
	public static final List<String> ALL = List.of(
		NFSE_AUTHORIZED, NFSE_REJECTED, NFSE_FAILED, NFSE_RECONCILIATION_REQUIRED, NFSE_MANUAL_REVIEW,
		NFSE_DOCUMENTS_READY, NFSE_EMAIL_SENT, NFSE_EMAIL_FAILED, NFSE_FISCAL_DISCREPANCY, NFSE_CANCELLED,
		NFSE_CANCELLATION_REJECTED, NFSE_TAKER_REJECTED,
		NFE_AUTHORIZED, NFE_REJECTED, NFE_DENIED, NFE_FAILED, NFE_RECONCILIATION_REQUIRED, NFE_MANUAL_REVIEW,
		NFE_DOCUMENTS_READY, NFE_EMAIL_SENT, NFE_EMAIL_FAILED, NFE_CANCELLED, NFE_CANCELLATION_REJECTED,
		NFE_CORRECTED, NFE_INUTILIZATION_COMPLETED, NFE_INUTILIZATION_REJECTED,
		NFCE_AUTHORIZED, NFCE_REJECTED, NFCE_DENIED, NFCE_FAILED, NFCE_RECONCILIATION_REQUIRED,
		NFCE_MANUAL_REVIEW, NFCE_DOCUMENTS_READY, NFCE_EMAIL_SENT, NFCE_EMAIL_FAILED, NFCE_CANCELLED,
		NFCE_CANCELLATION_REJECTED, NFCE_INUTILIZATION_COMPLETED, NFCE_INUTILIZATION_REJECTED,
		NFCE_CONTINGENCY_DEADLINE_NEAR, NFE_CONTINGENCY_ENTERED, NFE_CONTINGENCY_EXITED);
}

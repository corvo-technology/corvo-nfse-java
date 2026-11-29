package technology.corvo.nfse.types;

import java.util.List;
import java.util.Map;

/**
 * An NF-e (model 55) or NFC-e (model 65), as {@code GET /invoices/{id}} answers it. {@code type} is {@code
 * nfe} or {@code nfce}. {@code fiscalEvents} (cancellation and correction letters) only comes on the
 * single-note read of an NF-e; {@code emissionType}, {@code qrCode} and {@code urlChave} depend on the
 * type. {@code recipient} is {@code null} on an NFC-e sold to an unidentified consumer.
 */
public record Nfe(
	String type,
	String id,
	String companyId,
	String environment,
	Integer model,
	String status,
	Integer series,
	Long number,
	String accessKey,
	String issuedAt,
	String authorizedAt,
	String protocol,
	String cStat,
	String xMotivo,
	String natOp,
	NfeRecipient recipient,
	List<NfeItemResult> items,
	NfeTotals totals,
	Map<String, Object> payment,
	String additionalInfo,
	String externalId,
	String cancelReason,
	String cancelRequestedAt,
	Boolean documentsReady,
	String documentsReadyAt,
	String documentsStatus,
	String stage,
	String emailStatus,
	String emailSentAt,
	Integer attempt,
	NfeError lastError,
	String nextCheckAt,
	String contingencyAt,
	String contingencyDeadlineAt,
	String contingencyReason,
	Integer emissionType,
	String qrCode,
	String urlChave,
	List<NfeEvent> fiscalEvents,
	String createdAt,
	String updatedAt) {}

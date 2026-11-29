package technology.corvo.nfse.types;

/**
 * A request to void a range of numbers. {@code status} is {@code pending}, {@code homologada} (the SEFAZ
 * voided the range) or {@code rejected} (the range is free for a new request). {@code replayed} is set
 * when the same {@code Idempotency-Key} and body had already created it.
 */
public record NfeInutilization(
	String id,
	String companyId,
	String environment,
	Integer model,
	Integer series,
	Long start,
	Long end,
	String justification,
	String status,
	String protocol,
	String cStat,
	String xMotivo,
	Boolean replayed,
	String createdAt,
	String updatedAt) {}

package technology.corvo.nfse.types;

/**
 * A fiscal event of an NF-e: a cancellation ({@code tpEvento} 110111) or a correction letter (CC-e,
 * 110110). {@code status} is {@code pending}, {@code pending_check} (the SEFAZ did not answer; Corvo checks
 * by the key), {@code registered} or {@code rejected}. {@code sequence} is {@code nSeqEvento}.
 */
public record NfeEvent(
	String id,
	String documentId,
	String type,
	String tpEvento,
	Integer sequence,
	String status,
	String text,
	String protocol,
	String cStat,
	String xMotivo,
	String createdAt,
	String updatedAt) {}

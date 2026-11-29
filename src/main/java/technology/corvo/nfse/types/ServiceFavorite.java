package technology.corvo.nfse.types;

/**
 * A favorite: a {@code service} fills the NFS-e ({@code serviceCode}, {@code municipalityCode}); a
 * {@code product} fills the NF-e and NFC-e items ({@code code}, {@code ncm}, {@code cfop}, {@code csosn}...).
 */
public record ServiceFavorite(
	Integer amountCents,
	String cest,
	String cfop,
	String code,
	String companyId,
	String createdAt,
	String csosn,
	String description,
	String gtin,
	String id,
	String kind,
	String label,
	String municipalityCode,
	String ncm,
	Integer origin,
	String serviceCode,
	String tenantId,
	String unit,
	Double unitPrice) {}

package technology.corvo.nfse.types;

import java.util.Map;

public record ServiceSnapshot(
	String code,
	String description,
	Map<String, String> fiscal,
	ForeignTrade foreignTrade,
	String municipalityCode,
	String notes,
	String purchaseOrder,
	String serviceProfileId) {

	/** The components before contract 0.6.0; kept so callers of the previous constructor still compile. */
	public ServiceSnapshot(
			String code,
			String description,
			Map<String, String> fiscal,
			String municipalityCode,
			String notes,
			String purchaseOrder,
			String serviceProfileId) {
		this(
				code,
				description,
				fiscal,
				null,
				municipalityCode,
				notes,
				purchaseOrder,
				serviceProfileId);
	}
}

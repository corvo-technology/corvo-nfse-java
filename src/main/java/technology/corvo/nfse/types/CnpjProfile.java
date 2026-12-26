package technology.corvo.nfse.types;

import java.util.List;

/**
 * Empty text means the registry did not say. {@code suggestedServiceCode} is only a suggestion (confirm it
 * before using it) and is {@code null} when no code is a sure match.
 */
public record CnpjProfile(
	Boolean active,
	PostalAddress address,
	Activity cnae,
	String legalName,
	Boolean mei,
	String municipalityCode,
	String openingDate,
	List<Activity> secondaryCnaes,
	Boolean simples,
	String situation,
	SuggestedServiceCode suggestedServiceCode,
	String tradeName) {

	/** The components before contract 0.6.0; kept so callers of the previous constructor still compile. */
	public CnpjProfile(
			Boolean active,
			PostalAddress address,
			Activity cnae,
			String legalName,
			Boolean mei,
			String municipalityCode,
			List<Activity> secondaryCnaes,
			Boolean simples,
			String situation,
			SuggestedServiceCode suggestedServiceCode,
			String tradeName) {
		this(
				active,
				address,
				cnae,
				legalName,
				mei,
				municipalityCode,
				null,
				secondaryCnaes,
				simples,
				situation,
				suggestedServiceCode,
				tradeName);
	}

	/** An activity (CNAE, 7 digits). */
	public record Activity(String code, String description) {}

	/** A default service code (cTribNac) that fits the main activity. */
	public record SuggestedServiceCode(String code, String description) {}
}

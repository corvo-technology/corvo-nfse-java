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
	List<Activity> secondaryCnaes,
	Boolean simples,
	String situation,
	SuggestedServiceCode suggestedServiceCode,
	String tradeName) {

	/** An activity (CNAE, 7 digits). */
	public record Activity(String code, String description) {}

	/** A default service code (cTribNac) that fits the main activity. */
	public record SuggestedServiceCode(String code, String description) {}
}

package technology.corvo.nfse.types;

/**
 * The revenue billed outside Corvo in {@code year}, in BRL.
 */
public record SetMeiManualRevenue(
		Integer year,
		Double amount) {}

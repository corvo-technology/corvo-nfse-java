package technology.corvo.nfse.types;

/**
 * Approximate tax load in percent (Lei 12.741/2012, e.g. IBPT), as decimal texts. {@code federal} and
 * {@code municipal} are required.
 */
public record ApproximateTaxRates(
		String federal,
		String municipal,
		String state) {}

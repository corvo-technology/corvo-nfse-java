package technology.corvo.nfse.types;

/**
 * Both fields are optional: {@code series} (1 to 99999) only changes before the first DPS number is reserved.
 */
public record SetDpsSequence(
	Double lastNumber,
	String series) {

	/** The components before contract 0.6.0; kept so callers of the previous constructor still compile. */
	public SetDpsSequence(
			Double lastNumber) {
		this(
				lastNumber,
				null);
	}

	/** Changes only the series. */
	public static SetDpsSequence ofSeries(String series) {
		return new SetDpsSequence(null, series);
	}
}

package technology.corvo.nfse.types;

/**
 * Input for {@code invoices().createInutilization}: voids the numbers {@code start} to {@code end} of a
 * series that will never be used.
 *
 * @param type {@code "nfe"} (model 55) or {@code "nfce"} (model 65)
 * @param justification 15 to 255 characters
 */
public record InutilizeParams(
	String type, String companyId, Integer series, Long start, Long end, String justification) {

	public static InutilizeParams nfe(String companyId, int series, long start, long end, String justification) {
		return new InutilizeParams("nfe", companyId, series, start, end, justification);
	}

	public static InutilizeParams nfce(String companyId, int series, long start, long end, String justification) {
		return new InutilizeParams("nfce", companyId, series, start, end, justification);
	}
}

package technology.corvo.nfse.types;

/**
 * Input for {@code companies().updateNfeSettings}; {@code null} fields are not sent (use the {@code Map}
 * overload to send {@code "pCredSN": null} and clear it).
 *
 * @param stateRegistration the IE of the company; left out, Corvo uses the one the SEFAZ has for the CNPJ
 * @param crt {@code 1} Simples Nacional or {@code 4} MEI; leave it out to follow the tax regime
 * @param defaultCsosn {@code 102}, {@code 101} (needs {@code pCredSN}), {@code 400} or {@code 500}
 * @param pCredSN credit rate of the Simples Nacional in percent; required to issue with CSOSN 101
 */
public record UpdateNfeSettings(
	String stateRegistration,
	Integer crt,
	Integer defaultSeries,
	Integer nfceDefaultSeries,
	String defaultNatOp,
	String defaultCsosn,
	Double pCredSN,
	Integer defaultOrigin,
	String defaultPisCst,
	String defaultCofinsCst) {

	public static UpdateNfeSettings ofStateRegistration(String stateRegistration) {
		return new UpdateNfeSettings(stateRegistration, null, null, null, null, null, null, null, null, null);
	}

	public UpdateNfeSettings withCredit(double pCredSN) {
		return new UpdateNfeSettings(
			stateRegistration, crt, defaultSeries, nfceDefaultSeries, defaultNatOp, defaultCsosn, pCredSN,
			defaultOrigin, defaultPisCst, defaultCofinsCst);
	}
}

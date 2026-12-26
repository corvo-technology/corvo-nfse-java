package technology.corvo.nfse.types;

/**
 * Input for {@code companies.create}.
 *
 * @param taxId the CNPJ
 * @param municipalityCode IBGE code of the company's city (7 digits)
 * @param municipalReg stored, but only sent on the invoice when {@code sendMunicipalReg} is true
 * @param sendMunicipalReg default false: turn it on only if the city registered the company in the
 *     national registry
 * @param defaultServiceCode national service code (6 digits) used when an invoice omits {@code
 *     service.code}
 * @param taxRegime {@code "MEI"} or {@code "Simples Nacional"}: the only regimes Corvo serves
 * @param simplesRate required for {@code Simples Nacional}, ignored for {@code MEI}: effective total
 *     rate (%) of your DAS, as in the PGDAS-D, e.g. {@code "6.54"}
 * @param simplesIssRate {@code Simples Nacional} only: effective ISS rate (%) of your bracket (1.80
 *     to 5.00), needed when a customer withholds ISS
 */
public record CompanyCreateParams(
		String legalName,
		String taxId,
		String taxRegime,
		String municipalityCode,
		String tradeName,
		String municipalReg,
		Boolean sendMunicipalReg,
		String defaultServiceCode,
		Boolean simpleNational,
		String specialRegime,
		String simplesRate,
		String simplesIssRate,
		CompanyAddressInput address,
		String openingDate,
		String dpsSeries) {

	/** Without {@code openingDate} and {@code dpsSeries}; kept so callers of the previous constructor still compile. */
	public CompanyCreateParams(
			String legalName,
			String taxId,
			String taxRegime,
			String municipalityCode,
			String tradeName,
			String municipalReg,
			Boolean sendMunicipalReg,
			String defaultServiceCode,
			Boolean simpleNational,
			String specialRegime,
			String simplesRate,
			String simplesIssRate,
			CompanyAddressInput address) {
		this(
				legalName, taxId, taxRegime, municipalityCode, tradeName, municipalReg, sendMunicipalReg,
				defaultServiceCode, simpleNational, specialRegime, simplesRate, simplesIssRate, address, null, null);
	}

	/** Without the Simples rates; kept so existing callers of the previous constructor still compile. */
	public CompanyCreateParams(
			String legalName,
			String taxId,
			String taxRegime,
			String municipalityCode,
			String tradeName,
			String municipalReg,
			Boolean sendMunicipalReg,
			String defaultServiceCode,
			Boolean simpleNational,
			String specialRegime,
			CompanyAddressInput address) {
		this(
				legalName, taxId, taxRegime, municipalityCode, tradeName, municipalReg, sendMunicipalReg,
				defaultServiceCode, simpleNational, specialRegime, null, null, address);
	}

	public static CompanyCreateParams of(
			String legalName, String taxId, String taxRegime, String municipalityCode) {
		return new CompanyCreateParams(
				legalName, taxId, taxRegime, municipalityCode, null, null, null, null, null, null, null, null, null);
	}

	public CompanyCreateParams withDefaultServiceCode(String defaultServiceCode) {
		return new CompanyCreateParams(
				legalName, taxId, taxRegime, municipalityCode, tradeName, municipalReg, sendMunicipalReg,
				defaultServiceCode, simpleNational, specialRegime, simplesRate, simplesIssRate, address,
				openingDate, dpsSeries);
	}

	/** Required for {@code Simples Nacional}: the effective DAS rate (%), e.g. {@code "6.54"}. */
	public CompanyCreateParams withSimplesRate(String simplesRate) {
		return new CompanyCreateParams(
				legalName, taxId, taxRegime, municipalityCode, tradeName, municipalReg, sendMunicipalReg,
				defaultServiceCode, simpleNational, specialRegime, simplesRate, simplesIssRate, address,
				openingDate, dpsSeries);
	}

	public CompanyCreateParams withSimplesIssRate(String simplesIssRate) {
		return new CompanyCreateParams(
				legalName, taxId, taxRegime, municipalityCode, tradeName, municipalReg, sendMunicipalReg,
				defaultServiceCode, simpleNational, specialRegime, simplesRate, simplesIssRate, address,
				openingDate, dpsSeries);
	}

	/** Date the CNPJ opened, {@code YYYY-MM-DD}; sizes the MEI limit of the first year. */
	public CompanyCreateParams withOpeningDate(String openingDate) {
		return new CompanyCreateParams(
				legalName, taxId, taxRegime, municipalityCode, tradeName, municipalReg, sendMunicipalReg,
				defaultServiceCode, simpleNational, specialRegime, simplesRate, simplesIssRate, address,
				openingDate, dpsSeries);
	}

	/** DPS series the company starts with, 1 to 99999. */
	public CompanyCreateParams withDpsSeries(String dpsSeries) {
		return new CompanyCreateParams(
				legalName, taxId, taxRegime, municipalityCode, tradeName, municipalReg, sendMunicipalReg,
				defaultServiceCode, simpleNational, specialRegime, simplesRate, simplesIssRate, address,
				openingDate, dpsSeries);
	}
}

package technology.corvo.nfse.types;

import java.util.List;
import java.util.Map;

public record UpdateServiceTaxProfile(
	ApproximateTaxRates approximateTaxRates,
	String catalogVersion,
	String classCode,
	String classificationSource,
	String cst,
	String effectiveFrom,
	String effectiveUntil,
	String incidenceMunicipalityCode,
	String issRate,
	String issTaxation,
	Boolean issWithholdingDefault,
	String municipalServiceCode,
	String name,
	String nbsCode,
	String operationIndicator,
	String operationNature,
	String pisCofinsCst,
	List<String> regimeApplicability,
	String serviceCode,
	String withholdingPolicy,
	Map<String, String> withholdingRates) {

	/** The components before contract 0.6.0; kept so callers of the previous constructor still compile. */
	public UpdateServiceTaxProfile(
			String catalogVersion,
			String classCode,
			String classificationSource,
			String cst,
			String effectiveFrom,
			String effectiveUntil,
			String incidenceMunicipalityCode,
			String issRate,
			String issTaxation,
			Boolean issWithholdingDefault,
			String municipalServiceCode,
			String name,
			String nbsCode,
			String operationIndicator,
			String operationNature,
			List<String> regimeApplicability,
			String serviceCode,
			String withholdingPolicy,
			Map<String, String> withholdingRates) {
		this(
				null,
				catalogVersion,
				classCode,
				classificationSource,
				cst,
				effectiveFrom,
				effectiveUntil,
				incidenceMunicipalityCode,
				issRate,
				issTaxation,
				issWithholdingDefault,
				municipalServiceCode,
				name,
				nbsCode,
				operationIndicator,
				operationNature,
				null,
				regimeApplicability,
				serviceCode,
				withholdingPolicy,
				withholdingRates);
	}
}

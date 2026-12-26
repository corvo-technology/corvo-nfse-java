package technology.corvo.nfse.types;

import java.util.List;

/**
 * The answer of {@code companies().createBatch}: one row per CNPJ.
 */
public record CompanyBatchResult(
		List<Row> results,
		Integer created,
		Integer exists,
		Integer errors) {

	/** {@code status} is {@code created}, {@code exists} or {@code error} (then {@code code} and {@code message}). */
	public record Row(String cnpj, String status, String companyId, String code, String message) {}
}

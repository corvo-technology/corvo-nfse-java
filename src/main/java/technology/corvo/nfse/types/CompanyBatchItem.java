package technology.corvo.nfse.types;

/**
 * One row of {@code companies().createBatch}. {@code regime} and {@code aliquota} may be {@code null}.
 */
public record CompanyBatchItem(
		String cnpj,
		String aliquota,
		String regime) {

	public static CompanyBatchItem of(String cnpj) {
		return new CompanyBatchItem(cnpj, null, null);
	}
}

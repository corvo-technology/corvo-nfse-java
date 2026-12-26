package technology.corvo.nfse.types;

/**
 * Filters of {@code invoices().list(filter)}, {@code listNfe} and {@code listAll}; every field is optional.
 *
 * @param type {@code nfse} (default), {@code nfe}, {@code nfce} or {@code all}; the methods set it for you
 * @param externalId your own reference, exact match, for every type (it is not unique)
 * @param customerTaxId only invoices of this customer (CPF, or CNPJ, which may be alphanumeric, without
 *     punctuation); NFS-e only
 * @param origin {@code dashboard}, {@code api}, {@code integration}, {@code schedule} or {@code import};
 *     {@code dashboard} and {@code api} are NFS-e only, the others also work with {@code type=all}
 * @param status only this state (the NFS-e or the NF-e vocabulary, depending on {@code type})
 * @param from competence date on or after (ISO 8601)
 * @param to competence date on or before (ISO 8601)
 */
public record InvoiceListFilter(
	String type,
	String companyId,
	String status,
	String from,
	String to,
	String externalId,
	String customerTaxId,
	String origin,
	Integer limit,
	String cursor) {

	/** No filters. */
	public static InvoiceListFilter none() {
		return new InvoiceListFilter(null, null, null, null, null, null, null, null, null, null);
	}

	public InvoiceListFilter withType(String type) {
		return new InvoiceListFilter(type, companyId, status, from, to, externalId, customerTaxId, origin, limit, cursor);
	}

	public InvoiceListFilter withCompanyId(String companyId) {
		return new InvoiceListFilter(type, companyId, status, from, to, externalId, customerTaxId, origin, limit, cursor);
	}

	public InvoiceListFilter withStatus(String status) {
		return new InvoiceListFilter(type, companyId, status, from, to, externalId, customerTaxId, origin, limit, cursor);
	}

	public InvoiceListFilter withExternalId(String externalId) {
		return new InvoiceListFilter(type, companyId, status, from, to, externalId, customerTaxId, origin, limit, cursor);
	}

	public InvoiceListFilter withOrigin(String origin) {
		return new InvoiceListFilter(type, companyId, status, from, to, externalId, customerTaxId, origin, limit, cursor);
	}

	public InvoiceListFilter withLimit(Integer limit) {
		return new InvoiceListFilter(type, companyId, status, from, to, externalId, customerTaxId, origin, limit, cursor);
	}

	public InvoiceListFilter withCursor(String cursor) {
		return new InvoiceListFilter(type, companyId, status, from, to, externalId, customerTaxId, origin, limit, cursor);
	}
}

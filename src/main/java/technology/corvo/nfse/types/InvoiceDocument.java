package technology.corvo.nfse.types;

/**
 * An invoice of any type, as {@code GET /invoices/{id}} and {@code GET /invoices/external/{externalId}}
 * answer: the union is told apart by {@code type}. A document without a {@code type} is an NFS-e. Exactly
 * one of {@link #nfse()} and {@link #nfe()} is set; an NFC-e is an {@link Nfe} with {@code type = "nfce"}.
 */
public record InvoiceDocument(String type, Invoice nfse, Nfe nfe) {

	public boolean isNfse() {
		return nfse != null;
	}

	/** An NF-e or a NFC-e. */
	public boolean isNfe() {
		return nfe != null;
	}

	/** The id of the document, whatever its type. */
	public String id() {
		return nfse != null ? nfse.id() : nfe != null ? nfe.id() : null;
	}

	/** The status of the document, in the vocabulary of its type. */
	public String status() {
		return nfse != null ? nfse.status() : nfe != null ? nfe.status() : null;
	}
}

package technology.corvo.nfse.types;

/**
 * Who asked for an invoice: only the kind of requester and a label.
 */
public record InvoiceRequester(
		String type,
		String label) {}

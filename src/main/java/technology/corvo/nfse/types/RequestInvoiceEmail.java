package technology.corvo.nfse.types;

/**
 * Input for {@code invoices().sendEmail}.
 *
 * @param email send to this address instead of the customer's
 * @param regenerateLink replace the download link of the note: the link of the e-mails already sent stops
 *     working and this e-mail carries a new one
 */
public record RequestInvoiceEmail(
	String email,
	Boolean regenerateLink) {

	/** Only the address; kept so callers of the previous constructor still compile. */
	public RequestInvoiceEmail(String email) {
		this(email, null);
	}
}

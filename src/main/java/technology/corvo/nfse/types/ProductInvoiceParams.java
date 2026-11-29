package technology.corvo.nfse.types;

/** The body of an NF-e or NFC-e request: {@link NfeInvoiceParams} or {@link NfceInvoiceParams}. */
public interface ProductInvoiceParams {

	/** {@code "nfe"} or {@code "nfce"}: the discriminator of the request. */
	String type();
}

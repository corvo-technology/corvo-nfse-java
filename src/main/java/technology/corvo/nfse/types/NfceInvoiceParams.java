package technology.corvo.nfse.types;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Input for an NFC-e (model 65, sale to the final consumer) in {@code invoices().createNfce} and
 * {@code validate}. {@code type} is always {@code "nfce"}. Required: {@code companyId}, {@code items} and
 * {@code payments}; the recipient is optional.
 *
 * @param indPres buyer presence: {@code 1} in person (default), {@code 4} delivery (needs the consumer
 *     CPF/CNPJ, name and address), {@code 5} in person outside the issuer's establishment
 * @param contingency {@code "offline"} issues in off-line contingency ({@code tpEmis} 9): the NFC-e is
 *     numbered, signed and returned at once (status {@code contingency_pending}, with {@code qrCode},
 *     {@code xmlUrl} and {@code pdfUrl}) and Corvo transmits it within 24 hours
 */
public record NfceInvoiceParams(
	String companyId,
	String externalId,
	NfceRecipient recipient,
	List<NfeItem> items,
	List<NfePayment> payments,
	Double change,
	String additionalInfo,
	Boolean sendEmail,
	Integer indPres,
	String contingency) implements ProductInvoiceParams {

	/** {@code type = "nfce"}. */
	@Override
	@JsonProperty("type")
	public String type() {
		return "nfce";
	}

	public static NfceInvoiceParams of(String companyId, List<NfeItem> items, List<NfePayment> payments) {
		return new NfceInvoiceParams(companyId, null, null, items, payments, null, null, null, null, null);
	}

	public NfceInvoiceParams withExternalId(String externalId) {
		return new NfceInvoiceParams(
			companyId, externalId, recipient, items, payments, change, additionalInfo, sendEmail, indPres, contingency);
	}

	public NfceInvoiceParams withRecipient(NfceRecipient recipient) {
		return new NfceInvoiceParams(
			companyId, externalId, recipient, items, payments, change, additionalInfo, sendEmail, indPres, contingency);
	}

	public NfceInvoiceParams withOfflineContingency() {
		return new NfceInvoiceParams(
			companyId, externalId, recipient, items, payments, change, additionalInfo, sendEmail, indPres, "offline");
	}
}

package technology.corvo.nfse.types;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Input for an NF-e (model 55) in {@code invoices().createNfe}, {@code validate} and {@code
 * resubmit}. {@code type} is always {@code "nfe"}. Required: {@code companyId}, {@code recipient},
 * {@code items} (up to 990) and {@code payments}.
 *
 * @param natOp nature of the operation; defaults to the company's
 * @param change change ({@code vTroco}), up to 2 decimals
 * @param sendEmail send the XML and the DANFE to the recipient's e-mail once authorized (default true)
 * @param tpImp DANFE layout: {@code 1} portrait (default), {@code 2} landscape
 * @param finNfe purpose of the note; only {@code 1} (normal) exists
 * @param competenceDate only with {@code options.type} {@code SCHEDULE} or {@code RECURRING}: the day of
 *     the first run, from tomorrow on
 * @param options only to schedule; an NFC-e cannot be scheduled
 * @param indPres buyer presence: {@code 1} in person, {@code 2} internet, {@code 3} phone, {@code 4} delivery,
 *     {@code 5} in person outside the store, {@code 9} other; default {@code 2} with an intermediary, else 1
 * @param intermediary the marketplace of the sale; not allowed with {@code indPres} 5
 */
public record NfeInvoiceParams(
	String companyId,
	String externalId,
	String natOp,
	NfeRecipient recipient,
	List<NfeItem> items,
	List<NfePayment> payments,
	Double change,
	String additionalInfo,
	Boolean sendEmail,
	Integer tpImp,
	Integer finNfe,
	String competenceDate,
	Options options,
	Integer indPres,
	NfeIntermediary intermediary) implements ProductInvoiceParams {

	/** Without {@code indPres} and {@code intermediary}; kept so callers of the previous constructor still compile. */
	public NfeInvoiceParams(
		String companyId, String externalId, String natOp, NfeRecipient recipient, List<NfeItem> items,
		List<NfePayment> payments, Double change, String additionalInfo, Boolean sendEmail, Integer tpImp,
		Integer finNfe, String competenceDate, Options options) {
		this(
			companyId, externalId, natOp, recipient, items, payments, change, additionalInfo, sendEmail, tpImp,
			finNfe, competenceDate, options, null, null);
	}

	/** {@code type = "nfe"}. */
	@Override
	@JsonProperty("type")
	public String type() {
		return "nfe";
	}

	public static NfeInvoiceParams of(
		String companyId, NfeRecipient recipient, List<NfeItem> items, List<NfePayment> payments) {
		return new NfeInvoiceParams(
			companyId, null, null, recipient, items, payments, null, null, null, null, null, null, null);
	}

	public NfeInvoiceParams withExternalId(String externalId) {
		return new NfeInvoiceParams(
			companyId, externalId, natOp, recipient, items, payments, change, additionalInfo, sendEmail, tpImp,
			finNfe, competenceDate, options, indPres, intermediary);
	}

	public NfeInvoiceParams withNatOp(String natOp) {
		return new NfeInvoiceParams(
			companyId, externalId, natOp, recipient, items, payments, change, additionalInfo, sendEmail, tpImp,
			finNfe, competenceDate, options, indPres, intermediary);
	}

	public NfeInvoiceParams withAdditionalInfo(String additionalInfo) {
		return new NfeInvoiceParams(
			companyId, externalId, natOp, recipient, items, payments, change, additionalInfo, sendEmail, tpImp,
			finNfe, competenceDate, options, indPres, intermediary);
	}

	public NfeInvoiceParams withSendEmail(boolean sendEmail) {
		return new NfeInvoiceParams(
			companyId, externalId, natOp, recipient, items, payments, change, additionalInfo, sendEmail, tpImp,
			finNfe, competenceDate, options, indPres, intermediary);
	}

	public NfeInvoiceParams withIndPres(int indPres) {
		return new NfeInvoiceParams(
			companyId, externalId, natOp, recipient, items, payments, change, additionalInfo, sendEmail, tpImp,
			finNfe, competenceDate, options, indPres, intermediary);
	}

	/** A sale on a third-party platform. */
	public NfeInvoiceParams withIntermediary(NfeIntermediary intermediary) {
		return new NfeInvoiceParams(
			companyId, externalId, natOp, recipient, items, payments, change, additionalInfo, sendEmail, tpImp,
			finNfe, competenceDate, options, indPres, intermediary);
	}

	/** {@code type} is {@code SCHEDULE} (once) or {@code RECURRING} (needs {@code recurrence.frequency}). */
	public record Options(String type, RecurrenceOptions recurrence) {}
}

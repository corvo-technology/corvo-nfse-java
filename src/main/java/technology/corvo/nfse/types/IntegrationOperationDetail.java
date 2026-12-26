package technology.corvo.nfse.types;

import java.util.Map;

/** One sale, with the service its invoice would describe. */
public record IntegrationOperationDetail(
	String id,
	String connectionId,
	String provider,
	String environment,
	String operationKey,
	String commercialState,
	String fiscalStatus,
	String blockReason,
	Integer amountCents,
	String currency,
	Map<String, Object> customer,
	String paidAt,
	String invoiceId,
	String createdAt,
	String updatedAt,
	Service service,
	String lastError,
	Boolean sendEmail,
	Boolean remembersCustomer) {

	/** The components before contract 0.6.0; kept so callers of the previous constructor still compile. */
	public IntegrationOperationDetail(
			String id,
			String connectionId,
			String provider,
			String environment,
			String operationKey,
			String commercialState,
			String fiscalStatus,
			String blockReason,
			Integer amountCents,
			String currency,
			Map<String, Object> customer,
			String paidAt,
			String invoiceId,
			String createdAt,
			String updatedAt,
			Service service,
			String lastError,
			Boolean sendEmail) {
		this(
				id,
				connectionId,
				provider,
				environment,
				operationKey,
				commercialState,
				fiscalStatus,
				blockReason,
				amountCents,
				currency,
				customer,
				paidAt,
				invoiceId,
				createdAt,
				updatedAt,
				service,
				lastError,
				sendEmail,
				null);
	}

	public record Service(String code, String description) {}
}

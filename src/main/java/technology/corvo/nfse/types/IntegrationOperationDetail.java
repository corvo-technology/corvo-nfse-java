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
	Boolean sendEmail) {

	public record Service(String code, String description) {}
}

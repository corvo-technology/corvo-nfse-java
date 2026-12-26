package technology.corvo.nfse.contract;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * Field coverage: every schema of the vendored {@code openapi.json} is either modeled by a record of the SDK, with one
 * component per property, or listed here with the reason it is not.
 */
class SchemaCoverageTest {

	private static final String TYPES = "technology.corvo.nfse.types.";

	/** Schemas whose record has another name. */
	private static final Map<String, String> RENAMED = Map.ofEntries(
			Map.entry("ApiError", "technology.corvo.nfse.error.CorvoApiError"),
			Map.entry("WebhookEvent", "WebhookEventEnvelope"),
			Map.entry("CompanyAddress", "CompanyAddressInput"),
			Map.entry("CreateCompany", "CompanyCreateParams"),
			Map.entry("UpdateCompany", "CompanyUpdateParams"),
			Map.entry("CreateInvoice", "InvoiceCreateParams"),
			Map.entry("InvoiceCustomer", "InvoiceCreateParams$Customer"),
			Map.entry("InvoiceCustomerAddress", "InvoiceCreateParams$CustomerAddress"),
			Map.entry("InvoiceOptions", "InvoiceCreateParams$Options"),
			Map.entry("EmailOptions", "InvoiceCreateParams$Email"),
			Map.entry("CustomerAddress", "SavedCustomerAddress"),
			Map.entry("UpdateCompanyNfeSettings", "UpdateNfeSettings"),
			Map.entry("NfeRequest", "NfeInvoiceParams"),
			Map.entry("NfceRequest", "NfceInvoiceParams"),
			Map.entry("ProductCalculateRequest", "ProductCalculateParams"),
			Map.entry("CancelInvoice", "InvoiceCancelParams"),
			Map.entry("InutilizeNfe", "InutilizeParams"),
			Map.entry("CreateWebhookConfig", "WebhookCreateParams"),
			Map.entry("InvoiceBatch", "InvoiceBatchSummary"),
			Map.entry("InvoiceBatchResult", "InvoiceBatchSummary$Result"),
			Map.entry("InvoiceBatchError", "InvoiceBatchSummary$Error"),
			Map.entry("BillingPlan", "BillingPlanResponse"),
			Map.entry("Plan", "CreditPlan"),
			Map.entry("WebhookStats", "WebhookDeliveryStats"),
			Map.entry("CursorPagination", "Pagination"),
			Map.entry("NfcePayment", "NfePayment"),
			Map.entry("NfceCard", "NfeCard"),
			Map.entry("InvoiceEmailRequest", "InvoiceEmailResult"));

	/** Schemas without a record of their own. */
	private static final Set<String> NOT_MODELED = Set.of(
			// bodies built from method arguments
			"CancelNfe", "CorrectNfe", "CreateInvoiceBatch", "GetDownloadUrl",
			// an enum: WebhookEvent holds the constants
			"WebhookEventType",
			// parts of InvoiceCalculation and ProductCalculation, and the health answer: kept as maps or nested records
			"Applicability", "Blocking", "CalculatedTaxes", "CalculationMetadata", "CalculationTrace",
			"CalculationWarning", "Classification", "FiscalWarning", "Health", "PendingField", "TaxAmount",
			"WithholdingAmount",
			// discriminated unions of NfeRequest, NfceRequest and CreateInvoice plus "type"; NfeAccepted covers both
			"NfeInvoiceRequest", "NfceInvoiceRequest", "NfseInvoiceRequest", "NfceOfflineAccepted");

	/** Properties left out on purpose, as {@code Schema.property}. */
	private static final Set<String> SKIPPED = Set.of(
			// the preview only reads indIeDest (and state); the rest of the emission recipient is optional
			"CalculateRecipient.address", "CalculateRecipient.email", "CalculateRecipient.name",
			"CalculateRecipient.stateRegistration", "CalculateRecipient.taxId",
			// fields of the error body that CorvoApiError does not expose
			"ApiError.error", "ApiError.retryable", "ApiError.statusCode", "ApiError.type",
			// InvoiceBatchItem wraps an InvoiceCreateParams, checked as CreateInvoice
			"InvoiceBatchItem.amount", "InvoiceBatchItem.companyId", "InvoiceBatchItem.companyTaxId",
			"InvoiceBatchItem.competenceDate", "InvoiceBatchItem.customer", "InvoiceBatchItem.deduction",
			"InvoiceBatchItem.discount", "InvoiceBatchItem.email", "InvoiceBatchItem.externalId",
			"InvoiceBatchItem.notes", "InvoiceBatchItem.options", "InvoiceBatchItem.purchaseOrder",
			"InvoiceBatchItem.service",
			// deprecated and ignored by the API
			"UpdateCompanyNfeSettings.nfceAutoOffline");

	private static JsonNode schemas() throws IOException {
		try (InputStream in = SchemaCoverageTest.class.getResourceAsStream("/openapi.json")) {
			return new ObjectMapper().readTree(in).path("components").path("schemas");
		}
	}

	@Test
	void everyPropertyOfEverySchemaHasAField() throws Exception {
		JsonNode schemas = schemas();
		List<String> missing = new ArrayList<>();
		for (var it = schemas.fieldNames(); it.hasNext(); ) {
			String name = it.next();
			if (NOT_MODELED.contains(name)) {
				continue;
			}
			String target = RENAMED.getOrDefault(name, name);
			Class<?> type;
			try {
				type = Class.forName(target.contains(".") ? target : TYPES + target);
			} catch (ClassNotFoundException e) {
				missing.add(name + " (no class)");
				continue;
			}
			Set<String> fields = fields(type);
			for (String property : properties(schemas, schemas.get(name))) {
				if (!fields.contains(property) && !SKIPPED.contains(name + "." + property)) {
					missing.add(name + "." + property);
				}
			}
		}
		assertThat(missing).isEmpty();
	}

	private static Set<String> properties(JsonNode schemas, JsonNode schema) {
		Set<String> names = new TreeSet<>();
		schema.path("properties").fieldNames().forEachRemaining(names::add);
		for (JsonNode part : schema.path("allOf")) {
			String ref = part.path("$ref").asText();
			names.addAll(properties(schemas,
					ref.isEmpty() ? part : schemas.get(ref.substring(ref.lastIndexOf('/') + 1))));
		}
		return names;
	}

	/** Record components by their JSON name; for the error class, its accessors. */
	private static Set<String> fields(Class<?> type) {
		Set<String> names = new TreeSet<>();
		if (!type.isRecord()) {
			for (var method : type.getMethods()) {
				names.add(method.getName().equals("getMessage") ? "message" : method.getName());
			}
			return names;
		}
		for (RecordComponent component : type.getRecordComponents()) {
			JsonProperty json = component.getAccessor().getAnnotation(JsonProperty.class);
			names.add(json == null ? component.getName() : json.value());
		}
		// a discriminator written by a method, as in NfeInvoiceParams
		for (var method : type.getDeclaredMethods()) {
			JsonProperty json = method.getAnnotation(JsonProperty.class);
			if (json != null) {
				names.add(json.value());
			}
		}
		return names;
	}
}

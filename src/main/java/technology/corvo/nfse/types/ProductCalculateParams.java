package technology.corvo.nfse.types;

import java.util.List;

/**
 * Input for {@code invoices().calculateProducts}: the tax preview of an NF-e or NFC-e, which issues,
 * stores and charges nothing.
 *
 * @param type {@code "nfe"} or {@code "nfce"}
 */
public record ProductCalculateParams(
	String type, String companyId, List<CalculateItem> items, CalculateRecipient recipient) {

	public static ProductCalculateParams nfe(String companyId, List<CalculateItem> items) {
		return new ProductCalculateParams("nfe", companyId, items, null);
	}

	public static ProductCalculateParams nfce(String companyId, List<CalculateItem> items) {
		return new ProductCalculateParams("nfce", companyId, items, null);
	}

	public ProductCalculateParams withRecipient(CalculateRecipient recipient) {
		return new ProductCalculateParams(type, companyId, items, recipient);
	}
}

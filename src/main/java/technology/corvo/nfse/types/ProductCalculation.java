package technology.corvo.nfse.types;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/**
 * The tax preview of an NF-e or NFC-e. Amounts are decimal strings. {@code vTotTrib} is {@code null} when
 * the NCM is not in the IBPT table (with a warning {@code IBPT_NCM_NOT_FOUND}); {@code ibsCbs} is {@code
 * null} while the note does not require the group.
 */
public record ProductCalculation(List<Item> items, Totals totals, List<NfeWarning> warnings) {

	public record Item(
		Integer nItem,
		String vProd,
		String vTotTrib,
		IcmsSn icmsSn,
		ApproximateTaxes approximateTaxes,
		JsonNode ibsCbs,
		List<NfeWarning> warnings) {}

	/** The Simples ICMS group. {@code pCredSN} and {@code vCredICMSSN} come with CSOSN 101. */
	public record IcmsSn(String csosn, String pCredSN, String vCredICMSSN) {}

	/** The approximate taxes of the item (Lei 12.741/2012), from the IBPT table. */
	public record ApproximateTaxes(
		String federal,
		String state,
		String municipal,
		String total,
		String percent,
		String source,
		String version) {}

	public record Totals(
		String vProd, String vTotTrib, String vTotTribPercent, String vCredICMSSN, JsonNode ibsCbs) {}
}

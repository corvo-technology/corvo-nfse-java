package technology.corvo.nfse.types;

import java.util.Map;

/**
 * An item of an issued note, with the amounts as 2-place strings. {@code fiscal} has what the fiscal
 * engine filled: {@code vTotTrib}, {@code approximateTaxes} (IBPT), {@code pCredSN} and {@code
 * vCredICMSSN} (CSOSN 101), {@code icms500}; {@code null} on a note issued before it.
 */
public record NfeItemResult(
	Integer nItem,
	String code,
	String gtin,
	String description,
	String ncm,
	String cest,
	String cfop,
	String unit,
	String quantity,
	String unitPrice,
	String total,
	String discount,
	String freight,
	String insurance,
	String other,
	Map<String, Object> tax,
	Map<String, Object> fiscal) {}

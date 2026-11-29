package technology.corvo.nfse.types;

/**
 * Card, PIX or other electronic payment data. The SEFAZ requires it with {@code tPag} 03, 04 and 17;
 * left out, Corvo sends {@code tpIntegra} 2 (not integrated).
 *
 * @param tpIntegra {@code 1} integrated with the sales system (needs {@code cnpj} and {@code cAut}),
 *     {@code 2} not integrated
 * @param tBand card brand, 2 digits
 * @param cnpj CNPJ of the payment institution
 * @param cAut authorization number
 */
public record NfeCard(Integer tpIntegra, String tBand, String cnpj, String cAut) {}

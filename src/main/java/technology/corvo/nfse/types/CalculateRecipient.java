package technology.corvo.nfse.types;

/**
 * Recipient of a tax preview. Only {@code indIeDest} matters (with CSOSN 101 and {@code 9} the answer
 * warns {@code CSOSN_101_NON_CONTRIBUTOR}); the rest is accepted so the same body as the emission works.
 */
public record CalculateRecipient(Integer indIeDest, String state) {}

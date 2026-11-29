package technology.corvo.nfse.types;

/**
 * A payment of an NF-e or NFC-e.
 *
 * @param tPag payment means (2 digits), for example {@code "01"} cash or {@code "17"} PIX
 * @param amount up to 2 decimals
 */
public record NfePayment(String tPag, Double amount, NfeCard card) {

	public static NfePayment of(String tPag, double amount) {
		return new NfePayment(tPag, amount, null);
	}
}

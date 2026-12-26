package technology.corvo.nfse.types;

/**
 * A platform a company sells on, saved to fill the NF-e {@code intermediary}.
 */
public record NfeMarketplace(
		String id,
		String companyId,
		String name,
		String cnpj,
		String storeId,
		String createdAt) {

	/** The {@code intermediary} of an NF-e sold on this platform. */
	public NfeIntermediary toIntermediary() {
		return new NfeIntermediary(cnpj, storeId);
	}
}

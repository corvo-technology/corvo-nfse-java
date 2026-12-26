package technology.corvo.nfse.types;

/**
 * The third-party platform (marketplace) an NF-e was sold on.
 *
 * @param cnpj CNPJ of the platform
 * @param id identifier of the seller on the platform
 */
public record NfeIntermediary(
		String cnpj,
		String id) {}

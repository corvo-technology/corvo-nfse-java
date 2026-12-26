package technology.corvo.nfse.types;

/**
 * An office (proxy) certificate, shared by several companies. {@code holderKind} is {@code cpf}, {@code cnpj}
 * or {@code unknown}.
 */
public record ProxyCertificate(
		String id,
		String purpose,
		String status,
		String serialNumber,
		String issuer,
		String validFrom,
		String validUntil,
		String holderName,
		String holderKind,
		Integer companiesCount,
		String createdAt) {}

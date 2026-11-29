package technology.corvo.nfse.types;

import java.util.List;

/**
 * The NF-e/NFC-e settings of a company. {@code missing} lists what it still lacks to issue ({@code
 * address_street}, {@code state_registration}, {@code crt}...). {@code nfceAutoOffline} is deprecated and
 * ignored. {@code registrationWarning} is set only by the update.
 */
public record NfeSettings(
	String companyId,
	String stateRegistration,
	Integer crt,
	Integer defaultSeries,
	Integer nfceDefaultSeries,
	Boolean nfceAutoOffline,
	String defaultNatOp,
	String defaultCsosn,
	Double pCredSN,
	Integer defaultOrigin,
	String defaultPisCst,
	String defaultCofinsCst,
	String enabledAt,
	List<String> missing,
	String registrationWarning,
	NfeReadiness readiness) {}

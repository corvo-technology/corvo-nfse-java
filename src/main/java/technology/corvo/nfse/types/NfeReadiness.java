package technology.corvo.nfse.types;

import java.util.List;

/**
 * Whether the company can issue NF-e/NFC-e. {@code status} is {@code ready}, {@code ie_suggested}, {@code
 * ie_choose}, {@code no_registration}, {@code not_enabled}, {@code not_credentialed}, {@code ie_mismatch},
 * {@code unavailable}, {@code sefaz_rejected}, {@code no_certificate} or {@code company_incomplete}.
 * {@code message} is a plain pt-BR sentence, ready to show.
 */
public record NfeReadiness(
	String companyId,
	Boolean ready,
	String status,
	String message,
	String stateRegistration,
	String suggestedStateRegistration,
	List<Registration> registrations,
	String sefazCStat,
	String sefazReason,
	List<String> missing,
	String checkedAt) {

	public record Registration(String stateRegistration, Boolean enabled) {}
}

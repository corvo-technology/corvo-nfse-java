package technology.corvo.nfse.types;

/**
 * Why a note is not authorized. {@code type} is {@code validation} (the SEFAZ rejected or denied it: fix
 * what {@code message} says), {@code communication} (the SEFAZ did not answer; Corvo checks by the key,
 * never send it again) or {@code configuration} (complete the company or the release). {@code code}
 * is the cStat of a rejection or a Corvo code.
 */
public record NfeError(String type, String code, String message, String hint) {}

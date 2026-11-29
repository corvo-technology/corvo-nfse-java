package technology.corvo.nfse.types;

/** A warning of a tax preview, for example {@code IBPT_NCM_NOT_FOUND} or {@code CSOSN_101_NON_CONTRIBUTOR}. */
public record NfeWarning(String code, String message) {}

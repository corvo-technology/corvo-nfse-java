package technology.corvo.nfse.types;

/**
 * The office-mode settings.
 */
public record Settings(
		Boolean proxyMode,
		String defaultDpsSeries,
		String effectiveDefaultDpsSeries,
		Boolean proxyModeAvailable) {}

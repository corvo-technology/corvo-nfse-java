package technology.corvo.nfse.types;

/**
 * Input for {@code settings().update}; {@code null} fields are not sent (use the {@code Map} overload to send
 * {@code "defaultDpsSeries": null}).
 */
public record UpdateTenantSettings(
		Boolean proxyMode,
		String defaultDpsSeries) {}

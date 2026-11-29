package technology.corvo.nfse.types;

/** Input for {@code integrations().operations().ignore}: why the sale needs no invoice (up to 200 characters). */
public record IgnoreOperation(String reason) {}

package technology.corvo.nfse.types;

/**
 * The answer of the dry-run {@code invoices().validate}: {@code valid} is always {@code true} (problems come
 * as a 422 error). {@code accessKeyPreview} is the key the next note would get (a real emission gets
 * another). {@code xml} is the preview XML, only with {@code includeXml}.
 */
public record NfeValidation(Boolean valid, String accessKeyPreview, String xml) {}

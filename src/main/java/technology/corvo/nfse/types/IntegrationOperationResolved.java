package technology.corvo.nfse.types;

/** The answer of {@code integrations().operations().resolve}: the sale and the outcome of issuing its invoice. */
public record IntegrationOperationResolved(IntegrationOperation operation, IntegrationOperationRetry outcome) {}

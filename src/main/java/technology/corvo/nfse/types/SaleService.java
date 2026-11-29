package technology.corvo.nfse.types;

/** The service of a sale: {@code code} is the national service code (6 digits). */
public record SaleService(String code, String description) {}

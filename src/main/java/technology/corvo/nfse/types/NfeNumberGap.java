package technology.corvo.nfse.types;

/** A hole in the numbering of a series. {@code end} is inclusive: a single number has {@code start == end}. */
public record NfeNumberGap(String companyId, Integer series, Long start, Long end) {}

package technology.corvo.nfse.types;

/** Input for {@code dpsSequence().confirm}: the last DPS number already used ({@code null} keeps the numbering). */
public record ConfirmDpsNumbering(Long lastNumber) {}

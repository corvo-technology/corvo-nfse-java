package technology.corvo.nfse.types;

import java.util.List;

/**
 * The DPS numbering of a company checked with the government. {@code usedNumbers} are numbers, from
 * {@code nextNumber} on, that the government already has; {@code suggestedNext} is the first number that is
 * free for sure; {@code moreMayBeUsed} is true when every number asked was used.
 */
public record DpsNumberingCheck(
	String series,
	Long nextNumber,
	List<Long> usedNumbers,
	Long suggestedNext,
	Boolean moreMayBeUsed,
	String checkedAt) {}

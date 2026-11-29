package technology.corvo.nfse.types;

/**
 * One entry of the timeline of an NF-e ({@code GET /invoices/{id}/events}). {@code kind} is {@code
 * status} (the note moved to {@code status}) or {@code event} (a correction letter, in its own {@code
 * status}). A cancellation is not a separate entry: the request is the {@code cancelling} entry
 * (justification in {@code text}).
 */
public record NfeTimelineEntry(
	String kind,
	String at,
	String status,
	String from,
	String tpEvento,
	Integer sequence,
	String eventId,
	String text,
	String cStat,
	String xMotivo) {}

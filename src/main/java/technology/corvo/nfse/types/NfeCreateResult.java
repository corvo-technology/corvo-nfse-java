package technology.corvo.nfse.types;

/**
 * What {@code invoices().createNfe} and {@code createNfce} answer: the {@link NfeAccepted} note (a repeated
 * {@code Idempotency-Key} answers the same note with {@code replayed = true}), or a {@link Schedule} when
 * an NF-e was scheduled with {@code options.type}. Exactly one of the two is set.
 */
public record NfeCreateResult(NfeAccepted accepted, Schedule schedule) {

	/** {@code true} when a schedule was created instead of a note. */
	public boolean isSchedule() {
		return schedule != null;
	}
}

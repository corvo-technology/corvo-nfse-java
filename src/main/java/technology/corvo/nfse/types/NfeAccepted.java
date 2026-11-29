package technology.corvo.nfse.types;

/**
 * The answer to issuing an NF-e or NFC-e: {@code 202} while queued, {@code 200} with {@code replayed}
 * when the same {@code Idempotency-Key} and body had already created it. A NFC-e issued in off-line
 * contingency answers {@code 201} and also carries {@code accessKey}, {@code qrCode}, {@code xmlUrl} and
 * {@code pdfUrl} (the contract's {@code NfceOfflineAccepted}); they are {@code null} otherwise.
 */
public record NfeAccepted(
	String type,
	String id,
	String status,
	Boolean replayed,
	String accessKey,
	String qrCode,
	String xmlUrl,
	String pdfUrl) {}

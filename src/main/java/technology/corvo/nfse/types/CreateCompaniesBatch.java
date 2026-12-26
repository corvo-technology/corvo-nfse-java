package technology.corvo.nfse.types;

import java.util.List;

/**
 * Input for {@code companies().createBatch}: 1 to 100 rows and, optionally, the office certificate they use.
 */
public record CreateCompaniesBatch(
		List<CompanyBatchItem> items,
		String certificateId) {}

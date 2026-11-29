package technology.corvo.nfse.types;

/** Input for {@code integrations().operations().resolve}: completes the customer and the service of a sale. */
public record ResolveOperation(SaleCustomer customer, SaleService service, Boolean sendEmail) {

	public static ResolveOperation of(SaleCustomer customer, SaleService service) {
		return new ResolveOperation(customer, service, null);
	}
}

package technology.corvo.nfse.types;

/**
 * Tax data of an item. Left out, the Simples defaults of the company apply (ICMSSN102, PIS/COFINS
 * CST 49). {@code csosn} is {@code 102}, {@code 101} (credit, needs {@code pCredSN}), {@code 400} or
 * {@code 500} (ICMS charged before by substitution; {@code pST}, {@code vBCSTRet}, {@code vICMSSTRet}
 * and {@code vICMSSubstituto} are informational).
 */
public record NfeItemTax(
	String csosn,
	Integer origin,
	String pisCst,
	String cofinsCst,
	Double pCredSN,
	Double vCredICMSSN,
	Double pST,
	Double vBCSTRet,
	Double vICMSSTRet,
	Double vICMSSubstituto) {

	public static NfeItemTax csosn(String csosn) {
		return new NfeItemTax(csosn, null, null, null, null, null, null, null, null, null);
	}

	/** CSOSN 101: the credit rate in percent. */
	public static NfeItemTax withCredit(double pCredSN) {
		return new NfeItemTax("101", null, null, null, pCredSN, null, null, null, null, null);
	}
}

package org.bashaer.bashaerfoundationcharity.pattern.strategy;

public class TaxExemptReceiptStrategy extends ReceiptTemplate {
    private static final String CHARITY_TAX_ID = "TAX-EXEMPT-501C3-BASHAER-99201";

    @Override
    protected String header() {
        return """
                ====================================================
                     OFFICIAL TAX-EXEMPT RECEIPT (501(c)(3))
                           BASHAER FOUNDATION CHARITY
                ====================================================
                Tax ID           : %s
                """.formatted(CHARITY_TAX_ID);
    }

    @Override
    protected String footer() {
        return """
                Tax Deductible   : YES (100% Claimable)
                ====================================================
                Note: Keep this certificate for annual tax filings.
                ====================================================
                """;
    }
}

package org.bashaer.bashaerfoundationcharity.pattern.strategy;

public class StandardReceiptStrategy extends ReceiptTemplate {
    @Override
    protected String header() {
        return """
                ========================================
                   BASHAER CHARITY - STANDARD RECEIPT
                ========================================
                """;
    }

    @Override
    protected String footer() {
        return "========================================\n";
    }
}

package org.bashaer.bashaerfoundationcharity.pattern.adapter;

// Adaptee: simulated bank cheque desk, cheques clear later
public class ChequeRegistry {
    public boolean registerCheque(int chequeNumber, double amount) {
        return chequeNumber > 0 && amount > 0;
    }
}

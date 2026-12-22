package org.bashaer.bashaerfoundationcharity.pattern.strategy;

public interface MessageStrategy {
    void send(String recipient, String text);
}

package org.bashaer.bashaerfoundationcharity.pattern.strategy;

// Simulated: prints instead of using a mail server
public class EmailStrategy implements MessageStrategy {
    @Override
    public void send(String recipient, String text) {
        if (!recipient.matches("\\S+@\\S+\\.\\S+")) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        System.out.println("[EMAIL to " + recipient + "] " + text);
    }
}

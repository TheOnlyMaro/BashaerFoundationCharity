package org.bashaer.bashaerfoundationcharity.pattern.strategy;

// Simulated: prints instead of using an SMS provider
public class SmsStrategy implements MessageStrategy {
    @Override
    public void send(String recipient, String text) {
        if (!recipient.matches("\\+?\\d{8,15}")) {
            throw new IllegalArgumentException("Invalid phone number.");
        }
        if (text.length() > 160) {
            throw new IllegalArgumentException("SMS is limited to 160 characters.");
        }
        System.out.println("[SMS to " + recipient + "] " + text);
    }
}

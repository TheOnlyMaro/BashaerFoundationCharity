package org.bashaer.bashaerfoundationcharity.pattern.strategy;

// Simulated: prints instead of using an SMS provider
public class SmsStrategy implements MessageStrategy {
    public static boolean isValid(String contact) {
        return contact.matches("\\+?\\d{8,15}");
    }

    @Override
    public void send(String recipient, String text) {
        if (!isValid(recipient)) {
            throw new IllegalArgumentException("Invalid phone number.");
        }
        if (text.length() > 160) {
            throw new IllegalArgumentException("SMS is limited to 160 characters.");
        }
        System.out.println("[SMS to " + recipient + "] " + text);
    }
}

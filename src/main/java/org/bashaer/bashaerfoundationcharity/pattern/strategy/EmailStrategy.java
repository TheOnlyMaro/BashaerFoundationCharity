package org.bashaer.bashaerfoundationcharity.pattern.strategy;

// Simulated: prints instead of using a mail server
public class EmailStrategy implements MessageStrategy {
    public static boolean isValid(String contact) {
        return contact.matches("\\S+@\\S+\\.\\S+");
    }

    @Override
    public void send(String recipient, String text) {
        if (!isValid(recipient)) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        System.out.println("[EMAIL to " + recipient + "] " + text);
    }
}

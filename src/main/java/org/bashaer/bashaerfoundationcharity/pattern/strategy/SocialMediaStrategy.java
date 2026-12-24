package org.bashaer.bashaerfoundationcharity.pattern.strategy;

// Simulated public post, the recipient is the page name
public class SocialMediaStrategy implements MessageStrategy {
    @Override
    public void send(String recipient, String text) {
        if (!recipient.matches("[\\p{L}\\d._]+")) {
            throw new IllegalArgumentException("Page name can only have letters, numbers, dots and underscores.");
        }
        if (text.length() > 280) {
            throw new IllegalArgumentException("Posts are limited to 280 characters.");
        }
        System.out.println("[POST on " + recipient + "] " + text);
    }
}

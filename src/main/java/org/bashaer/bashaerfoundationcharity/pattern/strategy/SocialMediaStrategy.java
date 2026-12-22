package org.bashaer.bashaerfoundationcharity.pattern.strategy;

// Simulated public post, the recipient is the page name
public class SocialMediaStrategy implements MessageStrategy {
    @Override
    public void send(String recipient, String text) {
        System.out.println("[POST on " + recipient + "] " + text);
    }
}

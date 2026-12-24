package org.bashaer.bashaerfoundationcharity.model;

public record TicketType(int id, String name, double price) {
    @Override
    public String toString() { return name + String.format(" ($%.2f)", price); }
}

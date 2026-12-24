package org.bashaer.bashaerfoundationcharity.pattern.state;

// Every transition is refused unless a concrete state allows it
public abstract class EventState {
    public abstract String getName();

    public EventState activate() { return refuse("activate"); }
    public EventState complete() { return refuse("complete"); }
    public EventState cancel() { return refuse("cancel"); }

    public boolean isRegistrationOpen() { return false; }
    public boolean isCheckInOpen() { return false; }

    private EventState refuse(String action) {
        throw new IllegalStateException("Cannot " + action + " an event that is " + getName() + ".");
    }
}

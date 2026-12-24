package org.bashaer.bashaerfoundationcharity.pattern.state;

public class UpcomingState extends EventState {
    @Override
    public String getName() { return "Upcoming"; }

    @Override
    public EventState activate() { return new ActiveState(); }

    @Override
    public EventState cancel() { return new CancelledState(); }

    @Override
    public boolean isRegistrationOpen() { return true; }
}

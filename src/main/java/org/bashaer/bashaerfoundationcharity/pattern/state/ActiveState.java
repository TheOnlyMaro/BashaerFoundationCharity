package org.bashaer.bashaerfoundationcharity.pattern.state;

public class ActiveState extends EventState {
    @Override
    public String getName() { return "Active"; }

    @Override
    public EventState complete() { return new CompletedState(); }

    @Override
    public EventState cancel() { return new CancelledState(); }

    @Override
    public boolean isRegistrationOpen() { return true; }

    @Override
    public boolean isCheckInOpen() { return true; }
}

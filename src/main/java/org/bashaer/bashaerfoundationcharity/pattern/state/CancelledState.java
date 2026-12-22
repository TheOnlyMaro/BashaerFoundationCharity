package org.bashaer.bashaerfoundationcharity.pattern.state;

// Final state: no transitions allowed
public class CancelledState extends EventState {
    @Override
    public String getName() { return "Cancelled"; }
}

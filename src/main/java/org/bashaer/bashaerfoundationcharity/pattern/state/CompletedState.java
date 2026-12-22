package org.bashaer.bashaerfoundationcharity.pattern.state;

// Final state: no transitions allowed
public class CompletedState extends EventState {
    @Override
    public String getName() { return "Completed"; }
}

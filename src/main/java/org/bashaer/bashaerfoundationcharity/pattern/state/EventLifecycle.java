package org.bashaer.bashaerfoundationcharity.pattern.state;

// Context: holds the current state and delegates each status change to it
public class EventLifecycle {
    private EventState state;

    public EventLifecycle(String status) {
        state = switch (status) {
            case "Active" -> new ActiveState();
            case "Completed" -> new CompletedState();
            case "Cancelled" -> new CancelledState();
            default -> new UpcomingState();
        };
    }

    public void changeTo(String newStatus) {
        state = switch (newStatus) {
            case "Active" -> state.activate();
            case "Completed" -> state.complete();
            case "Cancelled" -> state.cancel();
            default -> throw new IllegalArgumentException("Unknown status: " + newStatus);
        };
    }

    public boolean isRegistrationOpen() { return state.isRegistrationOpen(); }
    public boolean isCheckInOpen() { return state.isCheckInOpen(); }

    public String getStatus() { return state.getName(); }
}

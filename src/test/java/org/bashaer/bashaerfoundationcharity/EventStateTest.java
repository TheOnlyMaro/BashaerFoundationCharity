package org.bashaer.bashaerfoundationcharity;

import org.bashaer.bashaerfoundationcharity.pattern.state.EventLifecycle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EventStateTest {

    @Test
    public void testNormalLifecycle() {
        EventLifecycle event = new EventLifecycle("Upcoming");
        event.changeTo("Active");
        event.changeTo("Completed");
        assertEquals("Completed", event.getStatus());
    }

    @Test
    public void testForbiddenTransitions() {
        assertThrows(IllegalStateException.class, () -> new EventLifecycle("Upcoming").changeTo("Completed"));
        assertThrows(IllegalStateException.class, () -> new EventLifecycle("Completed").changeTo("Active"));
        assertThrows(IllegalStateException.class, () -> new EventLifecycle("Cancelled").changeTo("Active"));
    }
}

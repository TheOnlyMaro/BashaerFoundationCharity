package org.bashaer.bashaerfoundationcharity.pattern.command;

public interface AdminCommand {
    void execute();
    String getDescription(); // shown in the admin action log

    // Returns false if the command cannot be undone
    default boolean undo() { return false; }
}

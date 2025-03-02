package ui.commands;

import ui.Page;

/**
 * Handles closing the editor with :q
 */
class QuitCommandHandler implements CommandHandler {
    static final int ARG_COUNT = 0;
    static final String COMMAND_PREFIX = "q";

    /**
     * EFFECTS: Produces the amount of arguments the command handler consumes
     */
    public int getArgCount() {
        return ARG_COUNT;
    }

    /**
     * EFFECTS: Produces a usage hint for the command this handles
     */
    public String getUsageHint() {
        return COMMAND_PREFIX;
    }

    /**
     * EFFECTS: Produces the prefix for thsi command
     */
    public String getCommandPrefix() {
        return COMMAND_PREFIX;
    }

    /**
     * REQUIRES: Args to be the same length as arg count
     * EFFECTS: Executes the command
     */
    public void executeCommand(
            String[] args,
            Page page) {
        System.exit(0);
    }
}

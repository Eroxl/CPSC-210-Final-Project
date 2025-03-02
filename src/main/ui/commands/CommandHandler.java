package ui.commands;

import ui.Page;

/**
 * Handles a command in the editor
 */
interface CommandHandler {
    /**
     * EFFECTS: Produces the amount of arguments the command handler consumes
     */
    public int getArgCount();

    /**
     * EFFECTS: Produces a usage hint for the command this handles
     */
    public String getUsageHint();

    /**
     * EFFECTS: Produces the prefix for thsi command
     */
    public String getCommandPrefix();

    /**
     * REQUIRES: Args to be the same length as arg count
     * EFFECTS: Executes the command
     */
    public void executeCommand(String[] args, Page page);
}

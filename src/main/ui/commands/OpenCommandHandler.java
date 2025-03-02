
package ui.commands;

import ui.Page;
import persistence.JsonDeserializer;

/**
 * Handles opening a file using :e in the editor
 */
class OpenCommandHandler implements CommandHandler {
    static final int ARG_COUNT = 1;
    static final String COMMAND_PREFIX = "e";
    static final String PATH_PREFIX = "./data/";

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
        return COMMAND_PREFIX + " <fileName>";
    }

    /**
     * EFFECTS: Produces the prefix for thsi command
     */
    public String getCommandPrefix() {
        return COMMAND_PREFIX;
    }

    /**
     * REQUIRES: Args to be the same length as arg count
     * MODIFIES: Page
     * EFFECTS: Executes the command
     */
    public void executeCommand(
            String[] args,
            Page page) {
        String filePath = args[0];

        JsonDeserializer<Page> deserializer = new JsonDeserializer<>(PATH_PREFIX + filePath,
                Page.class, page);

        deserializer.readFromFile();
    }
}

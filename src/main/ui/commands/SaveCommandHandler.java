package ui.commands;

import ui.Page;

import persistence.JsonSerializer;

/**
 * Handles saving the editors state to a file with :w
 */
class SaveCommandHandler implements CommandHandler {
    static final int ARG_COUNT = 1;
    static final String COMMAND_PREFIX = "w";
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
     * EFFECTS: Executes the command
     */
    public void executeCommand(
            String[] args,
            Page page) {
        String filePath = args[0];

        JsonSerializer serializer = new JsonSerializer(PATH_PREFIX + filePath);

        serializer.writeToFile(page);
        serializer.close();
    }
}

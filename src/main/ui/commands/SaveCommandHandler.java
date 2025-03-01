package ui.commands;

import ui.Page;

import persistence.JsonSerializer;

class SaveCommandHandler implements CommandHandler {
    static final int ARG_COUNT = 1;
    static final String COMMAND_PREFIX = "w";
    static final String PATH_PREFIX = "./data/";

    public int getArgCount() {
        return ARG_COUNT;
    }

    public String getUsageHint() {
        return COMMAND_PREFIX + " <fileName>";
    }

    public String getCommandPrefix() {
        return COMMAND_PREFIX;
    }

    public void executeCommand(
            String[] args,
            Page page) {
        String filePath = args[0];

        JsonSerializer serializer = new JsonSerializer(PATH_PREFIX + filePath);

        serializer.writeToFile(page);
        serializer.close();
    }
}

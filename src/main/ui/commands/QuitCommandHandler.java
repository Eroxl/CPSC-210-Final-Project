package ui.commands;

import ui.Page;

class QuitCommandHandler implements CommandHandler {
    static final int ARG_COUNT = 0;
    static final String COMMAND_PREFIX = "q";

    public int getArgCount() {
        return ARG_COUNT;
    }

    public String getUsageHint() {
        return COMMAND_PREFIX;
    }

    public String getCommandPrefix() {
        return COMMAND_PREFIX;
    }

    public void executeCommand(
            String[] args,
            Page page) {
        System.exit(0);
    }
}

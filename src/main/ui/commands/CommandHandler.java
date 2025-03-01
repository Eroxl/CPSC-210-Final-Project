package ui.commands;

import ui.Page;

interface CommandHandler {
    public int getArgCount();

    public String getUsageHint();

    public String getCommandPrefix();

    public void executeCommand(String[] args, Page page);
}

package ui.commands;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;

import ui.TextStyle;
import ui.GlobalPageConfig;
import ui.Page;
import ui.Renderer;
import model.Selection;

public class CommandRunner {
    static final TextStyle COMMAND_STYLE = new TextStyle.TextStyleBuilder()
            .setColor(Color.WHITE)
            .setFontSize(12)
            .build();
    static final TextStyle ERROR_STYLE = new TextStyle.TextStyleBuilder()
            .setColor(Color.RED)
            .setFontSize(12)
            .build();

    String content;
    String error;
    ArrayList<CommandHandler> commandHandlers;
    Page page;

    public CommandRunner(Page page) {
        this.page = page;

        content = "";
        error = "";
        commandHandlers = new ArrayList<>();

        commandHandlers.add(new QuitCommandHandler());
        commandHandlers.add(new SaveCommandHandler());
        commandHandlers.add(new OpenCommandHandler());
    }

    public void clearInput() {
        content = "";
        error = "";
    }

    public void deleteCharacter() {
        if (content.length() <= 0) {
            return;
        }

        content = content.substring(0, content.length() - 1);
    }

    public void addInput(String text) {
        content += text;
        error = "";
    }

    boolean findCommandToExecute(
            String commandPrefix,
            String[] commandArguments) {
        for (CommandHandler commandHandler : commandHandlers) {
            boolean isCorrectCommand = commandHandler.getCommandPrefix().equals(commandPrefix);

            if (!isCorrectCommand) {
                continue;
            }

            boolean isCorrectArgLength = commandHandler.getArgCount() == commandArguments.length;

            if (!isCorrectArgLength) {
                error = commandHandler.getUsageHint();

                break;
            }

            commandHandler.executeCommand(
                    commandArguments,
                    page);

            return true;
        }

        return false;
    }

    public boolean execute() {
        String[] tokenizedCommands = content.split(" ");
        String commandPrefix = tokenizedCommands[0];

        boolean hasArguments = tokenizedCommands.length > 1;

        int start = hasArguments ? 1 : 0;
        int end = hasArguments ? tokenizedCommands.length : 0;

        String[] commandArguments = Arrays.copyOfRange(
                tokenizedCommands,
                start,
                end);

        boolean executedCommand = findCommandToExecute(commandPrefix, commandArguments);

        if (error.length() > 0) {
            return executedCommand;
        }

        content = "";

        return executedCommand;
    }

    public void render() {
        Renderer renderer = GlobalPageConfig.getInstance().getRenderer();

        renderer.drawCaret(
                new Selection(
                        0,
                        1_000),
                false,
                0);

        if (error.length() > 0) {
            renderer.drawText(
                    "Usage: " + error,
                    ERROR_STYLE);

            return;
        }

        renderer.drawText(
                ":" + content,
                COMMAND_STYLE);
    }
}

package ui.commands;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;

import ui.TextStyle;
import ui.GlobalPageConfig;
import ui.Page;
import ui.Renderer;
import model.Selection;

/**
 * Finds and runs `CommandHandler`s in the editor
 */
public class CommandRunner {
    static final TextStyle COMMAND_STYLE = new TextStyle.TextStyleBuilder()
            .setColor(Color.WHITE)
            .setBackgroundColor(Color.GRAY)
            .setFontSize(12)
            .build();
    static final TextStyle ERROR_STYLE = new TextStyle.TextStyleBuilder()
            .setColor(Color.RED)
            .setBackgroundColor(Color.GRAY)
            .setFontSize(12)
            .build();

    String content;
    String error;
    ArrayList<CommandHandler> commandHandlers;
    Page page;

    /**
     * EFFECTS: Produces a new command runner for the given page
     */
    public CommandRunner(Page page) {
        this.page = page;

        content = "";
        error = "";
        commandHandlers = new ArrayList<>();

        commandHandlers.add(new QuitCommandHandler());
        commandHandlers.add(new SaveCommandHandler());
        commandHandlers.add(new OpenCommandHandler());
    }

    /**
     * MODIFIES: this
     * EFFECTS: Clears the command and error buffers
     */
    public void clearInput() {
        content = "";
        error = "";
    }

    /**
     * MODIFIES: this
     * EFFECTS: Removes a single character from the command buffer
     */
    public void deleteCharacter() {
        if (content.length() <= 0) {
            return;
        }

        content = content.substring(0, content.length() - 1);
    }

    /**
     * MODIFIES: this
     * EFFECTS: Adds a string to the command buffer and resets the error
     */
    public void addInput(String text) {
        content += text;
        error = "";
    }

    /**
     * MODIFIES: this page
     * EFFECTS: Compares a command prefix and arguments for a matching command,
     * produces true if one is executed
     */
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

    /**
     * MODIFIES: this page
     * EFFECTS: Attempts to execute a command
     */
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

    /**
     * MODIFIES: this page
     * EFFECTS: Draws the command buffer to the screen
     */
    public void render() {
        Renderer renderer = GlobalPageConfig.getInstance().getRenderer();

        renderer.openSection();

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

        renderer.closeSection();
    }
}

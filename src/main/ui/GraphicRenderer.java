package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

import model.Selection;
import ui.graphics.TextWithCaret;

/**
 * Handles the rendering of objects to the screen
 */
public class GraphicRenderer implements Renderer {
    static final String DEFAULT_FONT = UIManager.getLookAndFeelDefaults().getFont("Label.font").getName();

    JFrame frame;
    JPanel currentText;
    List<JPanel> sections;
    boolean inCommandBuffer;

    /**
     * EFFECTS: Construct a new renderer and prepares the screen
     */
    public GraphicRenderer() {
        inCommandBuffer = false;

        frame = new JFrame("Markdown Editor");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setSize(1200, 700);
        frame.getContentPane().setBackground(new Color(40, 44, 52));
        frame.setVisible(true);

        sections = new ArrayList<>();
    }

    /**
     * MODIFIES: this
     * EFFECTS: Adds the caret to the currrent output
     */
    public void drawCaret(Selection selection, boolean isBlockCaret, int offset) {
        inCommandBuffer = selection.getRow() >= 100 || selection.getColumn() >= 100;

        JPanel section = inCommandBuffer
                ? sections.getLast()
                : sections.get(selection.getRow());

        int column = selection.getColumn();

        int charCount = 0;

        for (Component component : section.getComponents()) {
            if (!(component instanceof TextWithCaret textComponent)) {
                continue;
            }

            textComponent.hideCaret();

            String text = textComponent.getText();
            int textLength = text.length();

            if (charCount + textLength >= column) {
                int localIndex = inCommandBuffer ? textLength - 1 : column - charCount;

                textComponent.setCaret(Math.min(localIndex, textLength), isBlockCaret);
                textComponent.showCaret();

                break;
            }

            charCount += textLength;
        }
    }

    /**
     * MODIFIES: this
     * EFFECTS: Opens a section of text
     */
    public void openSection() {
        currentText = new JPanel();
        currentText.setLayout(new BoxLayout(currentText, BoxLayout.X_AXIS));
        currentText.setAlignmentX(Component.LEFT_ALIGNMENT);
        currentText.setBackground(new Color(40, 44, 52));
        currentText.setBorder(new EmptyBorder(2, 0, 2, 0));
    }

    /**
     * MODIFIES: this
     * EFFECTS: Closes a section of text
     */
    public void closeSection() {
        sections.add(currentText);
    }

    public Font getFont(TextStyle style) {
        return new Font(
                DEFAULT_FONT,
                style.fontStyle == "bold"
                        ? Font.BOLD
                        : style.fontStyle == "italic"
                                ? Font.ITALIC
                                : Font.PLAIN,
                style.fontSize);
    }

    /**
     * MODIFIES: this
     * EFFECTS: Add styled text to the output
     */
    public void drawText(String text, TextStyle style) {
        TextWithCaret textLabel = new TextWithCaret();
        textLabel.setBackground(style.backgroundColor);
        textLabel.setForeground(style.color);
        textLabel.setFont(getFont(style));

        textLabel.setText(text);
        textLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        currentText.add(textLabel);
    }

    /**
     * MODIFIES: this
     * EFFECTS: Writes the output to the screen
     */
    public void flush() {
        frame.getContentPane().removeAll();

        JPanel panel = new JPanel();
        for (int i = 0; i < sections.size(); i++) {
            JPanel section = sections.get(i);

            if (inCommandBuffer && i == (sections.size() - 1)) {
                panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
                panel.add(Box.createVerticalGlue());

                drawCaret(new Selection(100, i), false, 0);
            }

            panel.add(section);
        }

        panel.setBackground(new Color(40, 44, 52));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.setMaximumSize(new Dimension(1000, Integer.MAX_VALUE));

        JPanel wrapperPanel = new JPanel();
        wrapperPanel.setBackground(new Color(40, 44, 52));
        wrapperPanel.setLayout(new BoxLayout(wrapperPanel, BoxLayout.Y_AXIS));

        wrapperPanel.add(panel);
        frame.add(wrapperPanel);

        frame.revalidate();
        frame.repaint();

        sections = new ArrayList<>();
    }
}

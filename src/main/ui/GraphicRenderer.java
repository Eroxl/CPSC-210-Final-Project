package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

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

    /**
     * EFFECTS: Construct a new renderer and reset the screen
     */
    public GraphicRenderer() {
        frame = new JFrame("Markdown Editor");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setSize(1200, 700);
        frame.getContentPane().setBackground(new Color(40, 44, 52));
        frame.setVisible(true);

        sections = new ArrayList<>();
    }

    public void drawCaret(Selection selection, boolean isBlockCaret, int offset) {
        JPanel section = sections.get(selection.getRow());

        if (section == null) {
            return;
        }

        Component[] components = section.getComponents();
        int column = selection.getColumn();

        int charCount = 0;
        for (Component component : components) {
            if (!(component instanceof TextWithCaret textComponent)) {
                continue;
            }
            textComponent.hideCaret();

            String text = textComponent.getText();
            int textLength = text.length();

            if (charCount + textLength >= column) {
                int localIndex = column - charCount;
                textComponent.setCaret(localIndex, isBlockCaret);
                textComponent.showCaret();

                break;
            }

            charCount += textLength;
        }
    }

    public void openSection() {
        currentText = new JPanel();
        currentText.setLayout(new BoxLayout(currentText, BoxLayout.X_AXIS));
        currentText.setAlignmentX(Component.LEFT_ALIGNMENT);
        currentText.setBackground(new Color(40, 44, 52));
        currentText.setBorder(new EmptyBorder(2, 0, 2, 0));
    }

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

    public void drawText(String text, TextStyle style) {
        TextWithCaret textLabel = new TextWithCaret();
        textLabel.setBackground(style.backgroundColor);
        textLabel.setForeground(style.color);
        textLabel.setFont(getFont(style));

        textLabel.setText(text);
        textLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        currentText.add(textLabel);
    }

    public void flush() {
        frame.getContentPane().removeAll();

        JPanel panel = new JPanel();
        for (JPanel section : sections) {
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

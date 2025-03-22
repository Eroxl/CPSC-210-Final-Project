package ui.graphics;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TextWithCaret extends JLabel {
    private int caretIndex = 0;

    private boolean hidden = true;
    private boolean caretVisible = true;
    private boolean isBlockCaret = false;

    private final Timer timer;

    public TextWithCaret() {
        super();
        setOpaque(false);

        timer = new Timer(500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                caretVisible = !caretVisible;
                repaint();
            }
        });
        timer.start();
    }

    void drawCaret(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int opacity = isBlockCaret ? 128 : 255;
        Color caretColor = new Color(getForeground().getRed(), getForeground().getGreen(),
                getForeground().getBlue(), opacity);
        g2.setColor(caretColor);

        String text = getText();
        FontMetrics fm = g2.getFontMetrics();

        String subText = text.substring(
                0,
                Math.max(0,
                        Math.min(caretIndex - (isBlockCaret ? 1 : 0), text.length())));
        int caretX = fm.stringWidth(subText) + getInsets().left;
        int caretY = getInsets().top + fm.getAscent();

        int caretHeight = fm.getAscent();

        if (isBlockCaret) {
            int charWidth = fm.charWidth(text.charAt(
                    Math.max(
                            0, Math.min(text.length() - 1, caretIndex - 1))));

            g2.fillRect(caretX, getInsets().top, charWidth, caretHeight + 10);
        } else {
            g2.drawLine(caretX, caretY - caretHeight, caretX, caretY);
        }

        g2.dispose();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (!caretVisible || hidden) {
            return;
        }

        drawCaret(g);
    }

    @Override
    public void setBackground(Color bg) {
        super.setBackground(bg);

        setOpaque(bg.getAlpha() > 0);
    }

    public void showCaret() {
        hidden = false;
    }

    public void hideCaret() {
        hidden = true;
    }

    public void setCaret(int index) {
        setCaret(index, false);
    }

    public void setCaret(int index, boolean isBlock) {
        isBlockCaret = isBlock;

        caretIndex = Math.max(0, Math.min(index, getText().length()));
        repaint();
    }
}

package ui.graphics;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;

public class Caret extends JComponent {
    private boolean visible = true;

    public Caret() {
        setPreferredSize(new Dimension(2, 20));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (visible) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setColor(getForeground());
            g2.drawLine(getWidth() / 2, 0, getWidth() / 2, getHeight());
            g2.dispose();
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(2, 20);
    }
}

package ui;

import javax.swing.*;
import java.awt.*;

public class RoundedPanel extends JPanel {
//  todo 圆角面板
    public RoundedPanel() {
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(0, 0, 0, 20));
        g2.fillRoundRect(6, 6, getWidth() - 12, getHeight() - 12, 25, 25);

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth() - 12, getHeight() - 12, 25, 25);

        g2.dispose();
        super.paintComponent(g);
    }
}
package ui;

import javax.swing.*;
import java.awt.*;

public class BackgroundPanel extends JPanel {
// todo  背景面板
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // 垂直线性渐变
        GradientPaint gp = new GradientPaint(
                0, 0,
                new Color(240, 244, 248),
                0, getHeight(),
                new Color(220, 230, 240));

        g2.setPaint(gp);
        g2.fillRect(0, 0, getWidth(), getHeight());
    }
}
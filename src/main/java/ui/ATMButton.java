package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ATMButton extends JButton {
//  todo 按钮配置
    private boolean pressed = false;
    private boolean hovered = false;
    private Color bg;
    private Color hoverBg;

    public ATMButton(String text, Color bg) {
        super(text);
        this.bg = bg;
        this.hoverBg = brighen(bg, 0.15f);

        setFont(ATMTheme.BUTTON_FONT);
        setForeground(Color.WHITE);

        setFocusPainted(false);    // 禁止按钮在获得焦点时绘制默认的焦点指示框（通常是一个虚线矩形）
        setContentAreaFilled(false); // 禁止按钮在绘制时填充其背景
        setBorderPainted(false);    // 禁止按钮在绘制时绘制边框

        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    private static Color brighen(Color c, float factor) {
        int r = Math.min(255, (int) (c.getRed()   * (1 + factor)));
        int g = Math.min(255, (int) (c.getGreen() * (1 + factor)));
        int b = Math.min(255, (int) (c.getBlue()  * (1 + factor)));
        return new Color(r, g, b);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int yOffset = pressed ? 3 : 0;

        if (!pressed) {
            g2.setColor(new Color(0, 0, 0, 40));
            g2.fillRoundRect(4, 6, w - 8, h - 10, 18, 18);
        }

        Color fill = (hovered && !pressed) ? hoverBg : bg;

        g2.setColor(fill);
        g2.fillRoundRect(2, 2 + yOffset, w - 4, h - 10, 18, 18);

        g2.setColor(new Color(255, 255, 255, 50));
        g2.fillRoundRect(4, 4 + yOffset, w - 8, 14, 14, 10);

        FontMetrics fm = g2.getFontMetrics();
        int x = (w - fm.stringWidth(getText())) / 2;
        int y = (h + fm.getAscent()) / 2 - 5 + yOffset;

        g2.setColor(getForeground());
        g2.setFont(getFont());
        g2.drawString(getText(), x, y);

        g2.dispose();
    }
}
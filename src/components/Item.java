package components;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Item {
    public double x, y;
    public double speed = 2.1;
    public int type; // 1: 武器(W), 2: 醫療(H), 3: 電池(E), 4: 護盾(S)
    private int ticks = 0;

    private static final Font ICON_FONT = new Font("Arial", Font.BOLD, 12);

    public Item(int x, int y, int type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public void update(int playerX, int playerY) {
        ticks++;
        double dx = (playerX + 10) - (x + 11);
        double dy = (playerY + 10) - (y + 11);
        double dist = Math.hypot(dx, dy);
        // 磁吸拾取範圍：靠近玩家時自動吸過來
        if (dist < 85 && dist > 1) {
            x += (dx / dist) * 5.2;
            y += (dy / dist) * 5.2;
        } else {
            y += speed;
        }
    }

    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        int ix = (int) x;
        int iy = (int) y;
        Color c;
        String label;
        if (type == 1) { c = new Color(255, 160, 30); label = "W"; }
        else if (type == 2) { c = new Color(60, 230, 110); label = "H"; }
        else if (type == 3) { c = new Color(50, 230, 255); label = "E"; }
        else { c = new Color(255, 230, 60); label = "S"; }

        int pulse = (int) (Math.sin(ticks * 0.18) * 3);
        g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 75));
        g2.fillOval(ix - 4 - pulse / 2, iy - 4 - pulse / 2, 30 + pulse, 30 + pulse);

        g2.setColor(new Color(15, 20, 35, 220));
        g2.fillOval(ix, iy, 22, 22);
        g2.setColor(c);
        g2.drawOval(ix, iy, 22, 22);
        g2.drawOval(ix + 1, iy + 1, 20, 20);

        g2.setFont(ICON_FONT);
        g2.setColor(Color.WHITE);
        g2.drawString(label, ix + 7, iy + 15);
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, 22, 22);
    }
}

package components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class EnemyBullet {
    public double x, y;
    public double vx, vy;
    public Color color;
    public boolean grazed = false;
    public int bouncesLeft = 0;

    public EnemyBullet(double x, double y, double vx, double vy, Color color) {
        this(x, y, vx, vy, color, 0);
    }

    public EnemyBullet(double x, double y, double vx, double vy, Color color, int bouncesLeft) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.color = color;
        this.bouncesLeft = bouncesLeft;
    }

    public EnemyBullet(double x, double y) {
        this(x, y, 0, 4.5, new Color(255, 100, 220), 0);
    }

    public void update(int panelW) {
        x += vx;
        y += vy;
        if (bouncesLeft > 0) {
            if (x < 4) {
                x = 4;
                vx = Math.abs(vx);
                bouncesLeft--;
                color = Color.CYAN;
            } else if (x > panelW - 14) {
                x = panelW - 14;
                vx = -Math.abs(vx);
                bouncesLeft--;
                color = Color.CYAN;
            }
        }
    }

    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        int ix = (int) x;
        int iy = (int) y;
        // 敵彈專用高對比危險圓球：暗色外框 + 亮色光環 + 純白核心（與玩家細長半透明雷射 100% 區分！）
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 85));
        g2.fillOval(ix - 3, iy - 3, 16, 16);
        g2.setColor(new Color(15, 0, 20, 210));
        g2.drawOval(ix - 1, iy - 1, 12, 12);
        g2.setColor(color);
        g2.fillOval(ix, iy, 10, 10);
        g2.setColor(Color.WHITE);
        g2.fillOval(ix + 2, iy + 2, 6, 6);
        if (bouncesLeft > 0) {
            g2.setColor(new Color(255, 255, 255, 200));
            g2.drawOval(ix - 2, iy - 2, 14, 14);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x + 2, (int) y + 2, 6, 6);
    }
}

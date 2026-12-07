package components;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class Companion {
    public double x, y;
    public int offsetX, offsetY;
    public int fireCooldown = 0;
    private double phase;

    public Companion(int offsetX, int offsetY) {
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.phase = Math.random() * Math.PI * 2;
    }

    public void update(int playerX, int playerY) {
        phase += 0.1;
        double targetX = playerX + offsetX;
        double targetY = playerY + offsetY + Math.sin(phase) * 3.5;
        // 柔和跟隨插值，讓僚機更有飛行慣性感
        this.x += (targetX - this.x) * 0.28;
        this.y += (targetY - this.y) * 0.28;

        if (fireCooldown > 0) {
            fireCooldown--;
        }
    }

    public void snapTo(int playerX, int playerY) {
        this.x = playerX + offsetX;
        this.y = playerY + offsetY;
    }

    public void draw(Graphics2D g2d, BufferedImage sprite) {
        int ix = (int) x;
        int iy = (int) y;
        // 底部青色推進光環
        g2d.setColor(new Color(0, 230, 255, 70));
        g2d.fillOval(ix - 4, iy - 4, 22, 22);

        if (sprite != null) {
            int sw = sprite.getWidth();
            int sh = sprite.getHeight();
            g2d.drawImage(sprite, ix + 7 - sw / 2, iy + 7 - sh / 2, null);
        } else {
            g2d.setColor(Color.CYAN);
            g2d.fillOval(ix, iy, 14, 14);
            g2d.setColor(Color.WHITE);
            g2d.drawOval(ix - 2, iy - 2, 18, 18);
        }
    }
}

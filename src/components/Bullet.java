package components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.HashSet;
import java.util.Set;

public class Bullet {
    public double x, y;
    public double vx, vy;
    public int damageBonus = 0;
    public int pierceLeft = 0;
    public boolean isParried = false;
    public boolean isHoming = false;
    public Color glowColor = new Color(255, 220, 60);
    private Set<Enemy> hitEnemies = null;

    public Bullet(double x, double y) {
        this(x, y, 0, -12.5, false, false, new Color(255, 210, 60));
    }

    public Bullet(double x, double y, double vx, double vy, boolean isParried, Color glowColor) {
        this(x, y, vx, vy, isParried, false, glowColor);
    }

    public Bullet(double x, double y, double vx, double vy, boolean isParried, boolean isHoming, Color glowColor) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.isParried = isParried;
        this.isHoming = isHoming;
        this.glowColor = glowColor;
        if (isParried) {
            this.damageBonus = 3;
        }
    }

    public boolean canHit(Enemy e) {
        return hitEnemies == null || !hitEnemies.contains(e);
    }

    public void markHit(Enemy e) {
        if (hitEnemies == null) hitEnemies = new HashSet<>(4);
        hitEnemies.add(e);
    }

    public Rectangle getBounds() {
        int r = (isParried || isHoming) ? 10 : 6;
        return new Rectangle((int) x - r / 2, (int) y - 6, r, 14);
    }

    public void update() {
        x += vx;
        y += vy;
    }

    public void steerToward(double tx, double ty) {
        if (!isHoming) return;
        double dx = tx - x;
        double dy = ty - y;
        double dist = Math.hypot(dx, dy);
        if (dist > 1) {
            double speed = Math.hypot(vx, vy);
            double desiredVx = (dx / dist) * speed;
            double desiredVy = (dy / dist) * speed;
            vx += (desiredVx - vx) * 0.14;
            vy += (desiredVy - vy) * 0.14;
        }
    }

    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        int ix = (int) x;
        int iy = (int) y;
        if (isParried) {
            g2.setColor(new Color(0, 255, 255, 110));
            g2.fillOval(ix - 8, iy - 10, 16, 20);
            g2.setColor(Color.CYAN);
            g2.fillOval(ix - 5, iy - 7, 10, 14);
            g2.setColor(Color.WHITE);
            g2.fillOval(ix - 2, iy - 4, 4, 8);
        } else if (isHoming) {
            g2.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 100));
            g2.fillOval(ix - 8, iy - 8, 16, 16);
            g2.setColor(glowColor);
            g2.fillOval(ix - 5, iy - 5, 10, 10);
            g2.setColor(Color.WHITE);
            g2.fillOval(ix - 2, iy - 2, 4, 4);
        } else {
            g2.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 95));
            g2.fillOval(ix - 5, iy - 8, 10, 18);
            g2.setColor(glowColor);
            g2.fillOval(ix - 3, iy - 6, 6, 14);
            g2.setColor(Color.WHITE);
            g2.fillOval(ix - 1, iy - 4, 2, 9);
        }
    }
}

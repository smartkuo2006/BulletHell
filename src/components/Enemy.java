package components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Enemy {
    public int x, y;
    public int type;
    public int startX;
    public int ticks = 0;

    public int hp;
    public int maxHp;
    public int hitFlash = 0;
    public int fireCooldown;

    public Enemy(int x, int y, int type, int hp) {
        this.x = x;
        this.y = y;
        this.startX = x;
        this.type = type;
        this.hp = hp;
        this.maxHp = hp;
        this.fireCooldown = 28 + (int) (Math.random() * 40);
    }

    public Enemy(int x, int y) {
        this(x, y, 0, 1);
    }

    public void update(int playerX, int playerY, int panelWidth, int level) {
        ticks++;
        if (hitFlash > 0) hitFlash--;
        if (fireCooldown > 0) fireCooldown--;

        int spdBoost = (level >= 3) ? 1 : 0;
        if (type == 0) {
            y += 3 + spdBoost;
        } else if (type == 1) {
            y += 2 + spdBoost;
            x = startX + (int) (Math.sin(ticks * 0.11) * 68);
        } else if (type == 2) {
            y += 2;
            int trackSpd = (level >= 3) ? 2 : 1;
            if (x < playerX - 4) x += trackSpd;
            else if (x > playerX + 4) x -= trackSpd;
        }

        int maxX = Math.max(20, panelWidth - 36);
        if (x < 12) x = 12;
        if (x > maxX) x = maxX;
    }

    public void draw(Graphics g) {
        if (hitFlash > 0) g.setColor(Color.WHITE);
        else if (type == 0) g.setColor(Color.PINK);
        else if (type == 1) g.setColor(Color.MAGENTA);
        else g.setColor(Color.RED);

        g.fillRect(x, y, 24, 24);
        drawHpBar(g);
    }

    public void drawHpBar(Graphics g) {
        if (maxHp > 1 && hp < maxHp) {
            g.setColor(new Color(20, 20, 30, 200));
            g.fillRect(x - 4, y - 10, 32, 5);
            g.setColor(new Color(255, 70, 70));
            int hpWidth = (int) (30 * ((double) Math.max(0, hp) / maxHp));
            g.fillRect(x - 3, y - 9, hpWidth, 3);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x - 4, y - 4, 32, 32);
    }
}

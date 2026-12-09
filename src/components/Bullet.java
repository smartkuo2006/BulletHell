package components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.util.HashSet;
import java.util.Set;

/**
 * 玩家子彈：
 * - 採用半透明細長雷射／方向箭頭造型（絕不畫成與敵彈混淆的圓球！），確保彈幕辨識度 100% 清晰。
 * - 追蹤彈加入壽命上限與更高轉向率，避免在畫面上無限繞圈堆疊遮擋視線。
 */
public class Bullet {
    public double x, y;
    public double vx, vy;
    public int damageBonus = 0;
    public int pierceLeft = 0;
    public int life = 110; // 追蹤彈最長存活時間（約 1.3~1.8 秒），防止永久繞圈塞爆畫面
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
        this.life = isHoming ? 72 : 120;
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
        int r = isHoming ? 9 : 6;
        return new Rectangle((int) x - r / 2, (int) y - 7, r, 15);
    }

    public void update() {
        x += vx;
        y += vy;
        life--;
    }

    public void steerToward(double tx, double ty) {
        if (!isHoming) return;
        double dx = tx - x;
        double dy = ty - y;
        double dist = Math.hypot(dx, dy);
        if (dist > 1) {
            double speed = Math.max(11.5, Math.hypot(vx, vy));
            double desiredVx = (dx / dist) * speed;
            double desiredVy = (dy / dist) * speed;
            // 提高追蹤轉向靈敏度，快速命中目標不繞大圈
            vx += (desiredVx - vx) * 0.28;
            vy += (desiredVy - vy) * 0.28;
        }
    }

    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        int ix = (int) x;
        int iy = (int) y;
        int r = glowColor.getRed(), gr = glowColor.getGreen(), b = glowColor.getBlue();

        if (isHoming) {
            // 細長半透明方向飛彈箭頭（與圓形敵彈徹底區分，絕不遮擋視線！）
            AffineTransform old = g2.getTransform();
            double ang = Math.atan2(vy, vx) + Math.PI / 2.0;
            g2.translate(x, y);
            g2.rotate(ang);

            // 淡尾跡線
            g2.setColor(new Color(r, gr, b, 65));
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawLine(0, 2, 0, 13);
            g2.setStroke(new BasicStroke(1f));

            // 細長小菱形飛彈頭（半透明不刺眼）
            int[] px = {0, 3, 0, -3};
            int[] py = {-7, 1, 5, 1};
            g2.setColor(new Color(r, gr, b, 135));
            g2.fillPolygon(px, py, 4);
            g2.setColor(new Color(255, 255, 255, 155));
            g2.fillRect(-1, -4, 2, 6);

            g2.setTransform(old);
        } else {
            // 玩家主砲：柔和半透明細長雷射針，不搶奪敵彈焦點
            g2.setColor(new Color(r, gr, b, 55));
            g2.fillRoundRect(ix - 3, iy - 9, 6, 18, 4, 4);
            g2.setColor(new Color(r, gr, b, 135));
            g2.fillRoundRect(ix - 2, iy - 7, 4, 14, 3, 3);
            g2.setColor(new Color(255, 255, 255, 165));
            g2.fillRect(ix - 1, iy - 5, 2, 10);
        }
    }
}

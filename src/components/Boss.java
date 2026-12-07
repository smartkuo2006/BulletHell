package components;

import core.ProgressionData;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Boss {
    public double x, y;
    public int hp;
    public int maxHp;
    public int variant; // 0~5 對應第 1~6 章專屬 Boss
    public String name;
    public boolean isEnraged = false;
    public boolean entering = true;
    public double angle = 0;
    public int ticks = 0;
    public int hitFlash = 0;

    // Ch 5 虛空神盾王座：再生相位護盾
    public int shieldHp = 0;
    public int shieldMaxHp = 0;
    public int shieldRegenCooldown = 0;

    // Ch 4 / Ch 6：紅線預警殲星雷射光束
    public int laserWarnTimer = 0;
    public int laserFireTimer = 0;
    public boolean twinLaser = false;
    public double laserLockX = 0;

    private final double centerX;
    private final double targetY = 64;

    public Boss(int panelWidth, int maxHp, int variant) {
        this.variant = Math.max(0, Math.min(ProgressionData.BOSS_NAMES.length - 1, variant));
        this.name = ProgressionData.BOSS_NAMES[this.variant];
        this.centerX = (panelWidth - 88) / 2.0;
        this.x = centerX;
        this.y = -115;
        this.maxHp = maxHp;
        this.hp = maxHp;
        if (this.variant == 4) {
            this.shieldMaxHp = Math.max(80, maxHp / 6);
            this.shieldHp = this.shieldMaxHp;
        }
    }

    public void update(int panelWidth) {
        ticks++;
        if (hitFlash > 0) hitFlash--;

        if (entering) {
            y += 2.6;
            if (y >= targetY) {
                y = targetY;
                entering = false;
            }
            return;
        }

        // 雷射發射中減慢移動，讓玩家有明確閃避走廊
        double range = Math.max(30, (panelWidth - 134) / 2.0);
        double speed = (laserFireTimer > 0) ? 0.008 : (isEnraged ? 0.034 : 0.022);
        x = centerX + Math.sin(ticks * speed) * range;
        y = targetY + Math.sin(ticks * 0.045) * 10.0;

        if (hp <= maxHp / 2) {
            isEnraged = true;
        }

        // Ch 5 神盾再生冷卻
        if (variant == 4 && shieldHp <= 0) {
            shieldRegenCooldown++;
            if (shieldRegenCooldown >= 420) {
                shieldHp = shieldMaxHp;
                shieldRegenCooldown = 0;
            }
        }
    }

    public boolean isLaserActive() {
        return laserFireTimer > 0;
    }

    public void draw(Graphics g) {
        int ix = (int) x;
        int iy = (int) y;
        g.setColor(hitFlash > 0 ? Color.WHITE : (isEnraged ? Color.RED : new Color(150, 0, 255)));
        g.fillOval(ix, iy, 88, 88);
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x + 4, (int) y + 4, 80, 80);
    }
}

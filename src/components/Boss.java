package components;

import core.ProgressionData;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Boss {
    public double x, y;
    public int hp;
    public int maxHp;
    public int variant; // 0~11 對應雙篇章 12 位獨立 Boss
    public String name;
    public boolean isEnraged = false;
    public boolean entering = true;
    public double angle = 0;
    public int ticks = 0;
    public int hitFlash = 0;

    // 再生相位護盾 (v4 虛空神盾王座 / v10 審判長艾琳)
    public int shieldHp = 0;
    public int shieldMaxHp = 0;
    public int shieldRegenCooldown = 0;

    // 垂直殲星雷射 (v3 / v5 / v9 / v11)
    public int laserWarnTimer = 0;
    public int laserFireTimer = 0;
    public boolean twinLaser = false;
    public double laserLockX = 0;

    // 橫向掃描雷射網 (v9 神經干擾殲星艦 / v11 永恆蒼穹 AETHER)
    public int hLaserWarnTimer = 0;
    public int hLaserFireTimer = 0;
    public double hLaserY = 380;

    // 高頻閃現突襲 (v6 高塔追獵者)
    public int blinkWarnTimer = 0;
    public double blinkTargetX = 0;
    public boolean customPosOverride = false;

    // 重力黑洞漩渦 (v7 白銀追獵航母 / v11 AETHER)
    public int vortexTimer = 0;
    public double vortexX = 210, vortexY = 310;

    // 雙翼幻影鏡像分身 (v10 審判長艾琳)
    public boolean cloneActive = false;
    public double cloneX = 0;

    private final double centerX;
    private final double targetY = 64;

    public Boss(int panelWidth, int maxHp, int variant) {
        this(panelWidth, maxHp, variant, ProgressionData.BOSS_NAMES[Math.max(0, Math.min(ProgressionData.BOSS_NAMES.length - 1, variant))]);
    }

    public Boss(int panelWidth, int maxHp, int variant, String customName) {
        this.variant = Math.max(0, Math.min(ProgressionData.BOSS_NAMES.length - 1, variant));
        this.name = (customName != null && !customName.isEmpty()) ? customName : ProgressionData.BOSS_NAMES[this.variant];
        this.centerX = (panelWidth - 88) / 2.0;
        this.x = centerX;
        this.y = -115;
        this.maxHp = maxHp;
        this.hp = maxHp;
        if (this.variant == 4 || this.variant == 10) {
            this.shieldMaxHp = Math.max(36, maxHp / 10);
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

        // 終章 AETHER 低血量鎖定中央展開星芒神殿陣
        if (variant == 11 && hp <= maxHp * 0.35) {
            x += (centerX - x) * 0.08;
            y = targetY + Math.sin(ticks * 0.06) * 8.0;
        } else if (!customPosOverride) {
            double range = Math.max(30, (panelWidth - 134) / 2.0);
            double speed = (laserFireTimer > 0 || hLaserFireTimer > 0) ? 0.008 : (isEnraged ? 0.034 : 0.022);
            x = centerX + Math.sin(ticks * speed) * range;
            y = targetY + Math.sin(ticks * 0.045) * 10.0;
        } else {
            // 閃現型 Boss 在瞬移後輕微漂浮
            y = targetY + Math.sin(ticks * 0.05) * 9.0;
        }

        if (hp <= maxHp / 2) isEnraged = true;

        // 審判長艾琳：血量低於 65% 開啟鏡像幻影分身
        if (variant == 10 && hp <= maxHp * 0.65) {
            cloneActive = true;
            cloneX = Math.max(12, Math.min(panelWidth - 100, (panelWidth - 88) - x));
        }

        // 相位護盾再生冷卻（13 秒再生一次）
        if ((variant == 4 || variant == 10) && shieldHp <= 0) {
            shieldRegenCooldown++;
            if (shieldRegenCooldown >= 780) {
                shieldHp = shieldMaxHp;
                shieldRegenCooldown = 0;
            }
        }
    }

    public boolean isLaserActive() { return laserFireTimer > 0; }
    public boolean isHLaserActive() { return hLaserFireTimer > 0; }

    public void draw(Graphics g) {
        int ix = (int) x, iy = (int) y;
        g.setColor(hitFlash > 0 ? Color.WHITE : (isEnraged ? Color.RED : new Color(150, 0, 255)));
        g.fillOval(ix, iy, 88, 88);
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x + 4, (int) y + 4, 80, 80);
    }
}

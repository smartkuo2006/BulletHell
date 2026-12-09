package core;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 圖片資源與快取管理器：
 * - 8 款戰機貼圖 + 預覽圖
 * - 6 位章節專屬 Boss 貼圖 + 受擊閃白圖
 * - 3 種敵機、僚機與預先縮放的無縫星空背景
 */
public class AssetManager {
    public static final int SKIN_COUNT = 12; // 8 款抽卡 + 4 款劇情專屬解鎖
    public static final int BOSS_COUNT = 12; // 雙篇章 12 位獨立外觀 Boss

    public BufferedImage[] skinSprites = new BufferedImage[SKIN_COUNT];
    public BufferedImage[] skinPreviews = new BufferedImage[SKIN_COUNT];
    public BufferedImage[] enemySprites = new BufferedImage[3];
    public BufferedImage[] bossSprites = new BufferedImage[BOSS_COUNT];
    public BufferedImage[] bossHitSprites = new BufferedImage[BOSS_COUNT];
    public BufferedImage droneSprite = null;

    private final BufferedImage[] rawBgs = new BufferedImage[3];
    public BufferedImage[] scaledBgs = new BufferedImage[3];
    private int cachedBgW = -1, cachedBgH = -1;

    public void loadAll(int targetW, int targetH) {
        for (int i = 0; i < SKIN_COUNT; i++) {
            String path = "assets/skin" + i + ".png";
            skinSprites[i] = loadTrimmedFit(path, 62, 62);
            skinPreviews[i] = loadTrimmedFit(path, 128, 128);
        }

        enemySprites[0] = loadTrimmedFit("assets/enemy.png", 44, 44);
        enemySprites[1] = loadTrimmedFit("assets/enemy1.png", 48, 48);
        enemySprites[2] = loadTrimmedFit("assets/enemy2.png", 52, 52);

        String[] bossPaths = {
            "assets/boss.png", "assets/boss2.png", "assets/boss3.png",
            "assets/boss4.png", "assets/boss5.png", "assets/boss6.png",
            "assets/boss7.png", "assets/boss8.png", "assets/boss9.png",
            "assets/boss10.png", "assets/boss11.png", "assets/boss12.png"
        };
        for (int i = 0; i < BOSS_COUNT; i++) {
            bossSprites[i] = loadTrimmedFit(bossPaths[i], 156, 156);
            if (bossSprites[i] == null) bossSprites[i] = bossSprites[0];
            if (bossSprites[i] != null) bossHitSprites[i] = createWhiteTint(bossSprites[i]);
        }

        droneSprite = loadTrimmedFit("assets/drone.png", 26, 26);

        rawBgs[0] = readQuiet("assets/bg1.png");
        rawBgs[1] = readQuiet("assets/bg2.png");
        rawBgs[2] = readQuiet("assets/bg3.png");
        ensureBackgroundSize(targetW, targetH);
    }

    public BufferedImage getBossSprite(int variant, boolean hitFlash) {
        int idx = Math.max(0, Math.min(BOSS_COUNT - 1, variant));
        return (hitFlash && bossHitSprites[idx] != null) ? bossHitSprites[idx] : bossSprites[idx];
    }

    public void ensureBackgroundSize(int w, int h) {
        if (w <= 0 || h <= 0) return;
        if (w == cachedBgW && h == cachedBgH) return;
        cachedBgW = w;
        cachedBgH = h;
        for (int i = 0; i < rawBgs.length; i++) {
            if (rawBgs[i] != null) {
                BufferedImage scaled = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2 = scaled.createGraphics();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(rawBgs[i], 0, 0, w, h, null);
                g2.setColor(new Color(0, 0, 10, 35));
                g2.fillRect(0, 0, w, h);
                g2.dispose();
                scaledBgs[i] = scaled;
            }
        }
    }

    public boolean hasBackgrounds() {
        return scaledBgs[0] != null && scaledBgs[1] != null && scaledBgs[2] != null;
    }

    private BufferedImage readQuiet(String path) {
        try {
            File f = new File(path);
            if (f.exists()) return ImageIO.read(f);
        } catch (Exception ignored) {
        }
        return null;
    }

    private BufferedImage loadTrimmedFit(String path, int maxW, int maxH) {
        BufferedImage raw = readQuiet(path);
        if (raw == null) return null;
        BufferedImage trimmed = trimTransparent(raw);
        double scale = Math.min((double) maxW / trimmed.getWidth(), (double) maxH / trimmed.getHeight());
        int nw = Math.max(1, (int) Math.round(trimmed.getWidth() * scale));
        int nh = Math.max(1, (int) Math.round(trimmed.getHeight() * scale));

        BufferedImage out = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.drawImage(trimmed, 0, 0, nw, nh, null);
        g2.dispose();
        return out;
    }

    private BufferedImage trimTransparent(BufferedImage img) {
        int w = img.getWidth(), h = img.getHeight();
        int minX = w, minY = h, maxX = -1, maxY = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int alpha = (img.getRGB(x, y) >>> 24) & 0xFF;
                if (alpha > 15) {
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                    if (x > maxX) maxX = x;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (maxX < minX || maxY < minY) return img;
        return img.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    private BufferedImage createWhiteTint(BufferedImage src) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a > 10) {
                    int r = Math.min(255, ((argb >> 16) & 0xFF) + 120);
                    int g = Math.min(255, ((argb >> 8) & 0xFF) + 120);
                    int b = Math.min(255, (argb & 0xFF) + 120);
                    out.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
                }
            }
        }
        return out;
    }
}

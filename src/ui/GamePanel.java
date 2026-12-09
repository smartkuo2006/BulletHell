package ui;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import components.Boss;
import components.Bullet;
import components.Companion;
import components.Enemy;
import components.EnemyBullet;
import components.Item;
import core.AssetManager;
import core.ProgressionData;
import core.SoundManager;
import core.StoryData;

public class GamePanel extends JPanel implements KeyListener, MouseListener, MouseMotionListener {

    public static final int PANEL_W = 420;
    public static final int PANEL_H = 660;
    public static final int SKIN_COUNT = AssetManager.SKIN_COUNT;

    enum State {
        MENU, INPUT_NAME, LEVEL_SELECT, STORY_INTRO, STORY_OUTRO,
        GACHA, GACHA_ANIM, UPGRADE_SHOP, ACHIEVEMENTS, SETTINGS,
        PLAYING, CHIP_SELECT, PAUSED, LEVEL_TRANSITION, GAMEOVER, WIN
    }
    State gameState = State.MENU;
    State settingsReturnState = State.LEVEL_SELECT;

    private final AssetManager assets = new AssetManager();
    private final SoundManager sound = new SoundManager();

    // 難度模式：0=休閒, 1=標準, 2=地獄
    int difficulty = 1;
    private static final String[] DIFF_NAMES = {"休閒模式", "標準模式", "地獄模式"};
    private static final Color[] DIFF_COLORS = {new Color(70, 225, 140), Color.CYAN, new Color(255, 75, 95)};

    // 操作設定：自動開火 & 滑鼠跟隨
    boolean autoFire = true;
    boolean mouseFollow = false;
    int mouseTargetX = PANEL_W / 2, mouseTargetY = PANEL_H - 130;
    boolean mouseInside = false;

    // 劇情篇章與對話狀態
    int selectedAct = 0; // 0 = 第一篇章 (Ch.1-6), 1 = 第二篇章 (Ch.7-12)
    StoryData.DialogueLine[] activeStory = null;
    String activeStoryTitle = "";
    String activeStorySub = "";
    Color activeStoryColor = Color.CYAN;
    int storyLineIdx = 0;
    int storyCharTick = 0;
    int storyFxTimer = 0;
    boolean storyOutroLeadsToWin = false;

    // 肉鴿三選一強化晶片（每局重置）
    int[] chipLevels = new int[ProgressionData.CHIPS.length];
    int[] offeredChips = new int[3];
    boolean midStageChipOffered = false;
    boolean chipLeadsToNextChapter = false;
    int shotCounter = 0;

    // 關卡評級 (0=未通關, 1=B, 2=A, 3=S) 與成就系統
    int[] chapterRanks = new int[StoryData.TOTAL_CHAPTERS];
    boolean[] achUnlocked = new boolean[ProgressionData.ACHIEVEMENTS.length];
    int totalGachaPulls = 0;
    int stageHitsTaken = 0;
    int lastClearRank = 0;
    int lastClearBonus = 0;
    String toastTitle = "";
    String toastSub = "";
    int toastTimer = 0;

    // 字型快取
    private static final Font FONT_TITLE = new Font("微軟正黑體", Font.BOLD, 30);
    private static final Font FONT_SUBTITLE = new Font("微軟正黑體", Font.BOLD, 21);
    private static final Font FONT_BTN = new Font("微軟正黑體", Font.BOLD, 16);
    private static final Font FONT_BTN_SM = new Font("微軟正黑體", Font.BOLD, 13);
    private static final Font FONT_BODY = new Font("微軟正黑體", Font.PLAIN, 15);
    private static final Font FONT_HUD = new Font("微軟正黑體", Font.BOLD, 12);
    private static final Font FONT_SMALL = new Font("微軟正黑體", Font.PLAIN, 12);
    private static final Font FONT_TINY = new Font("Arial", Font.BOLD, 11);
    private static final Font FONT_INPUT = new Font("Arial", Font.BOLD, 28);
    private static final Font FONT_POPUP = new Font("Arial", Font.BOLD, 13);

    // 12 款戰機設定（0~7 抽卡獲得，8~11 必須通關劇情解鎖！）
    public static final int GACHA_SKIN_COUNT = 8;
    private static final String[] SKIN_NAMES = {
        "蔚藍先鋒", "夜影匿蹤", "迷彩重砲", "赤焰鳳凰",
        "霓虹駭客", "極光冰翼", "虛空雷帝", "星穹聖翼",
        "破曉幻影・零號", "星火遺志・林澈", "白銀審判・艾琳", "永恆破曉・星穹"
    };
    // 0=R, 1=SR, 2=SSR, 3=UR, 4=SP(劇情限定), 5=EX(終章神話)
    private static final int[] SKIN_RARITY = {0, 0, 1, 1, 1, 2, 2, 3, 4, 4, 4, 5};
    private static final String[] RARITY_LABELS = {"R", "SR", "SSR", "UR", "SP", "EX"};
    private static final String[] SKIN_PERKS = {
        "均衡電漿彈，操作穩定",
        "高速青光彈｜移動速度 +10%",
        "黃金重砲彈｜金幣掉落 +20%",
        "烈焰散射彈｜開火範圍強化",
        "雙色霓虹雷射｜大招充能 +30%",
        "極光冰晶彈｜無敵護盾時間 +25%",
        "虛空雷霆彈｜基礎攻擊力 +1",
        "神聖追蹤星彈｜攻擊 +2＆自動追蹤",
        "雙軌穿透幻影砲｜穿透 +1、暴擊 +15%",
        "翡翠追蹤浮游砲｜擦彈回能 +50%",
        "三路審判金光砲｜無敵護盾 +40%",
        "終章神話彩虹主砲｜雙追蹤飛彈＆攻 +3"
    };
    private static final String[] STORY_UNLOCK_REQ = {
        "通關【第一篇章・第 6 話】揭開真相解鎖",
        "通關【第二篇章・第 10 話】繼承星火解鎖",
        "通關【第二篇章・第 11 話】擊敗艾琳解鎖",
        "通關【第二篇章・第 12 話】破曉終章解鎖"
    };
    int hangarTab = 0; // 0=抽卡戰機(8款), 1=劇情限定(4款)

    private static final String[] HORROR_WHISPERS = {
        "「它在盯著你……」",
        "「警告：無法辨識的異形脈動」",
        "「不要回頭……不要直視它的眼睛」",
        "「精神汙染指數突破臨界值」",
        "「它正在呼吸……無處可逃」",
        "「你聽見那個低語了嗎？」"
    };
    String playerName = "";
    double playerX = PANEL_W / 2.0 - 10, playerY = PANEL_H - 130;
    boolean up = false, down = false, left = false, right = false;
    boolean firing = false, focusing = false;
    int fireCooldown = 0;

    int dashCooldown = 0;
    int dashActiveTimer = 0;
    double dashVx = 0, dashVy = 0;

    int playerHp = 5, deathCount = 0, invincTimer = 0, score = 0;
    int hitScreenFlash = 0;
    int comboCount = 0, comboTimer = 0;
    boolean feverActive = false;
    int grazeCount = 0;
    int grazeHealCounter = 0;

    // 經濟與抽卡
    int coins = 500;
    int currentSkin = 0;
    boolean[] unlockedSkins = new boolean[SKIN_COUNT];
    int[] skinLevels = new int[SKIN_COUNT];
    int pityCounter = 0;
    String gachaResultText = "單抽 500｜十連 4500（必出 SR+，10 抽保底 SSR+）";

    static class PullOutcome {
        int skinId, rarity, newLevel;
        boolean isNew, refunded;
        PullOutcome(int skinId, int rarity, boolean isNew, boolean refunded, int newLevel) {
            this.skinId = skinId; this.rarity = rarity;
            this.isNew = isNew; this.refunded = refunded; this.newLevel = newLevel;
        }
    }
    ArrayList<PullOutcome> pullResults = new ArrayList<>();
    int gachaAnimTick = 0;
    int gachaBestRarity = 0;

    // 永久科技升級
    int lvlWeaponTime = 1, lvlShieldTime = 1, lvlMaxHp = 1, lvlSpeed = 1, lvlDrone = 1;
    int maxHpCapacity = 5, basePlayerSpeed = 5;

    // 背景捲動與動態星光
    int bgY = 0, bgSpeed = 2, currentBgIndex = 0;
    double[] starX = new double[45], starY = new double[45], starSpd = new double[45];

    static class Record implements Comparable<Record> {
        String name; int score;
        Record(String n, int s) { this.name = n; this.score = s; }
        public int compareTo(Record o) { return o.score - this.score; }
    }
    ArrayList<Record> leaderboard = new ArrayList<>();

    // 戰鬥變數
    int weaponLevel = 1, powerUpTimer = 0, shieldTimer = 0, energy = 0, maxEnergy = 100;
    int currentLevel = 1, targetKillsForBoss = 22;
    int killCountForDrop = 0, killCountForBoss = 0;
    int endlessBossWaves = 0, bossWarningTimer = 0;
    boolean bossWasEnraged = false;
    int transitionTimer = 0, shakeTimer = 0, uiTicks = 0;

    ArrayList<Companion> companions = new ArrayList<>();

    // 視覺特效類
    static class Particle {
        double x, y, vx, vy; int life, maxLife, size; Color color;
        Particle(double x, double y, Color color, double maxSpd) {
            this.x = x; this.y = y; this.color = color;
            double angle = Math.random() * Math.PI * 2;
            double speed = Math.random() * maxSpd + 1.2;
            this.vx = Math.cos(angle) * speed; this.vy = Math.sin(angle) * speed;
            this.maxLife = (int) (Math.random() * 20) + 14; this.life = maxLife;
            this.size = (int) (Math.random() * 4) + 3;
        }
        void update() { x += vx; y += vy; vx *= 0.95; vy *= 0.95; life--; }
        void draw(Graphics2D g2d) {
            int alpha = Math.max(0, Math.min(255, (int) (255.0 * life / maxLife)));
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
            g2d.fillOval((int) x, (int) y, size, size);
        }
    }

    static class Shockwave {
        double x, y, radius, maxRadius, speed; Color color; float stroke;
        Shockwave(double x, double y, double maxRadius, double speed, Color color, float stroke) {
            this.x = x; this.y = y; this.radius = 6; this.maxRadius = maxRadius;
            this.speed = speed; this.color = color; this.stroke = stroke;
        }
        boolean update() { radius += speed; return radius < maxRadius; }
        void draw(Graphics2D g2d) {
            int alpha = Math.max(0, Math.min(255, (int) (255.0 * (1.0 - radius / maxRadius))));
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
            g2d.setStroke(new BasicStroke(stroke));
            int r = (int) radius;
            g2d.drawOval((int) x - r, (int) y - r, r * 2, r * 2);
            g2d.setStroke(new BasicStroke(1f));
        }
    }

    static class Afterimage {
        double x, y; int life, maxLife; Color tint;
        Afterimage(double x, double y, Color tint) { this.x = x; this.y = y; this.tint = tint; this.maxLife = 12; this.life = maxLife; }
        boolean update() { life--; return life > 0; }
    }

    static class FloatingText {
        double x, y; String text; Color color; int life, maxLife;
        FloatingText(double x, double y, String text, Color color) {
            this.x = x; this.y = y; this.text = text; this.color = color; this.maxLife = 40; this.life = maxLife;
        }
        void update() { y -= 1.0; life--; }
        void draw(Graphics2D g2d) {
            int alpha = Math.max(0, Math.min(255, (int) (255.0 * life / maxLife)));
            g2d.setFont(FONT_POPUP);
            g2d.setColor(new Color(0, 0, 0, alpha / 2));
            g2d.drawString(text, (int) x + 1, (int) y + 1);
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
            g2d.drawString(text, (int) x, (int) y);
        }
    }

    ArrayList<Particle> particles = new ArrayList<>();
    ArrayList<Shockwave> shockwaves = new ArrayList<>();
    ArrayList<Afterimage> afterimages = new ArrayList<>();
    ArrayList<FloatingText> popups = new ArrayList<>();

    // UI 按鈕區域
    Rectangle[] btnDiff = {
        new Rectangle(24, 128, 118, 28),
        new Rectangle(151, 128, 118, 28),
        new Rectangle(278, 128, 118, 28)
    };
    Rectangle[] btnActs = {
        new Rectangle(24, 162, 180, 30),
        new Rectangle(216, 162, 180, 30)
    };
    Rectangle[] btnChapters = {
        new Rectangle(24, 198, 180, 58), new Rectangle(216, 198, 180, 58),
        new Rectangle(24, 262, 180, 58), new Rectangle(216, 262, 180, 58),
        new Rectangle(24, 326, 180, 58), new Rectangle(216, 326, 180, 58)
    };
    Rectangle btnEndless = new Rectangle(24, 392, 372, 40);
    Rectangle btnGoGacha = new Rectangle(24, 442, 180, 44);
    Rectangle btnGoUpgrade = new Rectangle(216, 442, 180, 44);
    Rectangle btnGoAch = new Rectangle(24, 496, 180, 40);
    Rectangle btnGoSettings = new Rectangle(216, 496, 180, 40);
    Rectangle btnStorySkip = new Rectangle(PANEL_W - 118, 22, 98, 30);

    // 肉鴿 3 選 1 卡片
    Rectangle[] btnChipCards = {
        new Rectangle(28, 170, 364, 112),
        new Rectangle(28, 298, 364, 112),
        new Rectangle(28, 426, 364, 112)
    };

    // 設定頁面控制項
    Rectangle sliderBgm = new Rectangle(60, 195, 300, 22);
    Rectangle sliderSfx = new Rectangle(60, 275, 300, 22);
    Rectangle btnToggleAuto = new Rectangle(60, 345, 300, 46);
    Rectangle btnToggleMouse = new Rectangle(60, 408, 300, 46);
    Rectangle btnSettingsBack = new Rectangle(110, 492, 200, 44);
    Rectangle btnAchBack = new Rectangle(110, 586, 200, 42);

    Rectangle btnUpgW = new Rectangle(40, 140, 340, 50);
    Rectangle btnUpgS = new Rectangle(40, 202, 340, 50);
    Rectangle btnUpgHp = new Rectangle(40, 264, 340, 50);
    Rectangle btnUpgSpeed = new Rectangle(40, 326, 340, 50);
    Rectangle btnUpgDrone = new Rectangle(40, 388, 340, 50);
    Rectangle btnUpgBack = new Rectangle(110, 465, 200, 44);

    Rectangle[] btnHangarTabs = {
        new Rectangle(20, 118, 186, 30),
        new Rectangle(214, 118, 186, 30)
    };
    Rectangle btnDraw1 = new Rectangle(24, 522, 178, 44);
    Rectangle btnDraw10 = new Rectangle(218, 522, 178, 44);
    Rectangle btnGachaBack = new Rectangle(115, 578, 190, 38);

    Rectangle btnMute = new Rectangle(PANEL_W - 44, PANEL_H - 42, 34, 32);

    int hoverChapter = -1, hoverChip = -1;
    boolean hoverEndless, hoverGoGacha, hoverGoUpgrade, hoverGoAch, hoverGoSettings;
    boolean hoverDraw1, hoverDraw10, hoverGachaBack;
    boolean hoverUpgW, hoverUpgS, hoverUpgHp, hoverUpgSpeed, hoverUpgDrone, hoverUpgBack;
    boolean draggingBgm = false, draggingSfx = false;

    // 定時十字星爆地雷（v8 審判稜鏡衛士 / v11 AETHER 專屬機制）
    static class StarMine {
        double x, y;
        int timer, maxTimer;
        StarMine(double x, double y, int fuse) { this.x = x; this.y = y; this.timer = fuse; this.maxTimer = fuse; }
    }

    ArrayList<Bullet> bullets = new ArrayList<>();
    ArrayList<Enemy> enemies = new ArrayList<>();
    ArrayList<Item> items = new ArrayList<>();
    ArrayList<EnemyBullet> enemyBullets = new ArrayList<>();
    ArrayList<StarMine> starMines = new ArrayList<>();
    Boss boss = null;
    Timer gameLoopTimer = null;

    public GamePanel() {
        setPreferredSize(new Dimension(PANEL_W, PANEL_H));
        setBackground(Color.BLACK);
        setDoubleBuffered(true);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);

        unlockedSkins[0] = true;
        skinLevels[0] = 1;

        for (int i = 0; i < starX.length; i++) {
            starX[i] = Math.random() * PANEL_W;
            starY[i] = Math.random() * PANEL_H;
            starSpd[i] = 1.5 + Math.random() * 4.5;
        }

        loadLeaderboard();
        assets.loadAll(PANEL_W, PANEL_H);
        sound.preloadAll();

        gameLoopTimer = new Timer(16, e -> {
            uiTicks++;
            if (toastTimer > 0) toastTimer--;
            int h = Math.max(PANEL_H, getHeight());
            int w = Math.max(PANEL_W, getWidth());
            assets.ensureBackgroundSize(w, h);

            if (gameState != State.PAUSED && gameState != State.CHIP_SELECT) {
                int spdMult = (feverActive && gameState == State.PLAYING) ? 2 : 1;
                bgY += bgSpeed * spdMult;
                if (bgY >= h) {
                    bgY = 0;
                    currentBgIndex = (currentBgIndex + 1) % 3;
                }
                double starMult = (gameState == State.GACHA_ANIM) ? 4.5 : (feverActive ? 2.6 : 1.0);
                for (int i = 0; i < starX.length; i++) {
                    starY[i] += starSpd[i] * starMult;
                    if (starY[i] > h) {
                        starY[i] = -10;
                        starX[i] = Math.random() * w;
                    }
                }
            }

            if (gameState == State.PLAYING) {
                updatePlaying(w, h);
            } else if (gameState == State.STORY_INTRO || gameState == State.STORY_OUTRO) {
                storyCharTick++;
                if (storyFxTimer > 0) storyFxTimer--;
            } else if (gameState == State.GACHA_ANIM) {
                updateGachaAnim(w, h);
            } else if (gameState == State.LEVEL_TRANSITION) {
                transitionTimer--;
                updateVfx();
                if (transitionTimer <= 0) {
                    openChipSelect(true);
                }
            }
            repaint();
        });
        gameLoopTimer.start();
    }

    // ==========================================
    // 成就解鎖與獎勵提示
    // ==========================================
    private void unlockAchievement(int id) {
        if (id < 0 || id >= achUnlocked.length || achUnlocked[id]) return;
        achUnlocked[id] = true;
        ProgressionData.AchievementDef def = ProgressionData.ACHIEVEMENTS[id];
        coins += def.rewardCoins;
        toastTitle = "★ 成就解鎖：" + def.title;
        toastSub = def.desc + "（+" + def.rewardCoins + " 幣）";
        toastTimer = 210;
        sound.playSfx("achievement.wav");
        savePlayerData();
    }

    private void unlockStorySkin(int skinId, int minLvl) {
        if (skinId < GACHA_SKIN_COUNT || skinId >= SKIN_COUNT) return;
        boolean newlyUnlocked = !unlockedSkins[skinId];
        unlockedSkins[skinId] = true;
        if (skinLevels[skinId] < minLvl) skinLevels[skinId] = minLvl;
        if (newlyUnlocked) {
            toastTitle = "★ 劇情限定戰機解鎖：" + SKIN_NAMES[skinId];
            toastSub = "已加入機庫【劇情限定】分頁（LV." + skinLevels[skinId] + "）！";
            toastTimer = 240;
            sound.playSfx("gacha_ssr.wav");
            checkSkinCountAchievement();
            savePlayerData();
        }
    }

    private void checkSkinCountAchievement() {
        int cnt = 0;
        for (boolean u : unlockedSkins) if (u) cnt++;
        if (cnt >= 4) unlockAchievement(ProgressionData.ACH_SKINS_4);
    }

    // ==========================================
    // 肉鴿三選一強化晶片
    // ==========================================
    private void openChipSelect(boolean nextChapterAfter) {
        chipLeadsToNextChapter = nextChapterAfter;
        List<Integer> pool = new ArrayList<>();
        for (int i = 0; i < ProgressionData.CHIPS.length; i++) {
            if (chipLevels[i] < 3) pool.add(i);
        }
        if (pool.size() < 3) {
            pool.clear();
            for (int i = 0; i < ProgressionData.CHIPS.length; i++) pool.add(i);
        }
        Collections.shuffle(pool);
        for (int i = 0; i < 3; i++) offeredChips[i] = pool.get(i);
        up = false; down = false; left = false; right = false; firing = false; focusing = false;
        gameState = State.CHIP_SELECT;
        sound.playSfx("chip_select.wav");
    }

    private void pickChip(int slotIdx) {
        if (slotIdx < 0 || slotIdx >= 3) return;
        int id = offeredChips[slotIdx];
        chipLevels[id] = Math.min(5, chipLevels[id] + 1);
        sound.playSfx("coin.wav");
        addPopup(playerX - 18, playerY - 22, "CHIP: " + ProgressionData.CHIPS[id].name + "!", ProgressionData.CHIPS[id].color);
        if (chipLeadsToNextChapter) {
            advanceToNextLevel();
        } else {
            gameState = State.PLAYING;
        }
    }

    // ==========================================
    // 抽卡動畫系統
    // ==========================================
    private void startGachaPull(int count) {
        int cost = (count == 10) ? 4500 : 500;
        if (coins < cost) {
            gachaResultText = "代幣不足 " + cost + "！快去戰鬥或領取成就獎勵！";
            sound.playSfx("hit.wav");
            repaint();
            return;
        }
        coins -= cost;
        totalGachaPulls += count;
        pullResults.clear();
        gachaBestRarity = 0;

        for (int i = 0; i < count; i++) {
            pityCounter++;
            boolean forceHigh = (pityCounter >= 10);
            boolean forceSR = (count == 10 && i == 9 && gachaBestRarity == 0);
            int skinId = rollSkin(forceHigh, forceSR);
            int rar = SKIN_RARITY[skinId];
            if (rar >= 2) pityCounter = 0;
            if (rar > gachaBestRarity) gachaBestRarity = rar;

            boolean isNew = !unlockedSkins[skinId];
            boolean refunded = false;
            if (skinLevels[skinId] < 5) {
                skinLevels[skinId]++;
                unlockedSkins[skinId] = true;
            } else {
                coins += (rar >= 2) ? 350 : 150;
                refunded = true;
            }
            pullResults.add(new PullOutcome(skinId, rar, isNew, refunded, skinLevels[skinId]));
        }

        if (totalGachaPulls >= 10) unlockAchievement(ProgressionData.ACH_GACHA_10);
        checkSkinCountAchievement();
        savePlayerData();

        gachaAnimTick = 0;
        particles.clear();
        shockwaves.clear();
        gameState = State.GACHA_ANIM;
        sound.playSfx("gacha_charge.wav");
    }

    private int rollSkin(boolean forceSsrOrUr, boolean forceSrPlus) {
        double r = Math.random();
        if (forceSsrOrUr) return (r < 0.22) ? 7 : (r < 0.61 ? 5 : 6);
        if (forceSrPlus) {
            if (r < 0.06) return 7;
            if (r < 0.28) return (Math.random() < 0.5 ? 5 : 6);
            return 2 + (int) (Math.random() * 3);
        }
        if (r < 0.04) return 7;
        if (r < 0.18) return (Math.random() < 0.5 ? 5 : 6);
        if (r < 0.55) return 2 + (int) (Math.random() * 3);
        return (Math.random() < 0.5 ? 0 : 1);
    }

    private void updateGachaAnim(int w, int h) {
        gachaAnimTick++;
        updateVfx();
        Color rarCol = getRarityColor(gachaBestRarity, uiTicks);
        if (gachaAnimTick < 54) {
            double p = gachaAnimTick / 54.0;
            double mx = w * (1.05 - 0.55 * p), my = h * (-0.05 + 0.53 * p);
            for (int i = 0; i < 4; i++) particles.add(new Particle(mx, my, rarCol, 3.5));
            if (gachaBestRarity >= 2) particles.add(new Particle(mx, my, Color.WHITE, 2.5));
        }
        if (gachaAnimTick == 54) {
            shakeTimer = 18;
            if (gachaBestRarity >= 2) sound.playSfx("gacha_ssr.wav");
            else sound.playSfx("gacha.wav");
            shockwaves.add(new Shockwave(w / 2.0, h * 0.48, 340, 14, rarCol, 6f));
            shockwaves.add(new Shockwave(w / 2.0, h * 0.48, 250, 9, Color.WHITE, 3f));
            int burst = (gachaBestRarity >= 2) ? 110 : 60;
            for (int i = 0; i < burst; i++) {
                Color pc = (gachaBestRarity == 3 && i % 2 == 0) ? getRainbowColor(i * 18) : rarCol;
                particles.add(new Particle(w / 2.0, h * 0.48, pc, 8.5));
            }
        }
        if (shakeTimer > 0) shakeTimer--;
    }

    // ==========================================
    // 戰鬥核心更新
    // ==========================================
    private void updatePlaying(int w, int h) {
        int skinBonusDmg = (currentSkin == 11) ? 3 : ((currentSkin == 7) ? 2 : ((currentSkin == 6 || currentSkin == 8 || currentSkin == 10) ? 1 : 0));
        int playerDamage = Math.max(1, skinLevels[currentSkin]) + 1 + skinBonusDmg;

        // 重力黑洞漩渦牽引（v7 白銀追獵航母 / v11 永恆蒼穹 AETHER）
        if (boss != null && boss.vortexTimer > 0 && dashActiveTimer <= 0) {
            double vdx = boss.vortexX - (playerX + 10);
            double vdy = boss.vortexY - (playerY + 10);
            double vdist = Math.hypot(vdx, vdy);
            if (vdist > 14 && vdist < 260) {
                double pull = 1.35 * (1.0 - vdist / 280.0) + 0.35;
                playerX += (vdx / vdist) * pull;
                playerY += (vdy / vdist) * pull;
            }
        }

        // 低血量心跳警告音效
        if (playerHp == 1 && uiTicks % 78 == 0) {
            sound.playSfx("low_hp.wav");
        }
        if (hitScreenFlash > 0) hitScreenFlash--;

        // 瞬移衝刺 & 移動（支援鍵盤 + 滑鼠跟隨模式）
        if (dashCooldown > 0) dashCooldown--;
        if (dashActiveTimer > 0) {
            dashActiveTimer--;
            playerX += dashVx;
            playerY += dashVy;
            afterimages.add(new Afterimage(playerX, playerY, getSkinBulletColor(currentSkin)));
        } else {
            double mx = 0, my = 0;
            if (up) my -= 1;
            if (down) my += 1;
            if (left) mx -= 1;
            if (right) mx += 1;
            boolean keyMoving = (mx != 0 || my != 0);
            double speedBonus = (currentSkin == 1) ? 1.12 : 1.0;
            double moveSpd = (focusing ? Math.max(2.2, basePlayerSpeed * 0.46) : basePlayerSpeed) * speedBonus;

            if (keyMoving) {
                if (mx != 0 && my != 0) { mx *= 0.70710678; my *= 0.70710678; }
                playerX += mx * moveSpd;
                playerY += my * moveSpd;
            } else if (mouseFollow && mouseInside) {
                double dx = (mouseTargetX - 10) - playerX;
                double dy = (mouseTargetY - 10) - playerY;
                double dist = Math.hypot(dx, dy);
                if (dist > 2.0) {
                    double step = Math.min(dist, moveSpd * 1.45);
                    playerX += (dx / dist) * step;
                    playerY += (dy / dist) * step;
                }
            }

            if (feverActive && uiTicks % 4 == 0 && (keyMoving || mouseFollow)) {
                afterimages.add(new Afterimage(playerX, playerY, getRainbowColor(uiTicks * 8)));
            }
        }

        if (playerX < 6) playerX = 6;
        else if (playerX > w - 26) playerX = w - 26;
        if (playerY < 10) playerY = 10;
        else if (playerY > h - 30) playerY = h - 30;

        // 射擊（自動開火或按住空白鍵）
        if (fireCooldown > 0) fireCooldown--;
        if ((firing || autoFire) && fireCooldown <= 0) {
            firePlayerBullets();
            int baseCd = (weaponLevel >= 2) ? 7 : 8;
            if (feverActive) baseCd -= 2;
            if (chipLevels[ProgressionData.CHIP_HASTE] > 0) baseCd -= Math.min(2, chipLevels[ProgressionData.CHIP_HASTE]);
            fireCooldown = Math.max(4, baseCd);
        }

        if (powerUpTimer > 0) { powerUpTimer--; if (powerUpTimer <= 0) weaponLevel = 1; }
        if (shieldTimer > 0) shieldTimer--;
        if (shakeTimer > 0) shakeTimer--;
        if (invincTimer > 0) invincTimer--;

        if (comboTimer > 0) {
            comboTimer--;
            if (comboTimer <= 0) { comboCount = 0; feverActive = false; }
        }

        // Boss 來襲警告倒數
        if (bossWarningTimer > 0) {
            bossWarningTimer--;
            if (bossWarningTimer == 0 && boss == null) {
                StoryData.ChapterInfo ch = StoryData.getChapter(currentLevel);
                int variant = (ch != null) ? ch.bossVariant : (endlessBossWaves % AssetManager.BOSS_COUNT);
                String bName = (ch != null) ? ch.bossTitle : ProgressionData.BOSS_NAMES[variant];
                boss = new Boss(w, getBossMaxHp(), variant, bName);
                bossWasEnraged = false;
                sound.playBgm((variant == 5 || currentLevel == 11) ? "bgm_final_boss.wav" : "boss_bgm.wav");
            }
        }

        // 僚機更新與射擊
        for (Companion cp : companions) {
            cp.update((int) playerX, (int) playerY);
            if (cp.fireCooldown <= 0) {
                bullets.add(new Bullet(cp.x + 7, cp.y, 0, -12.5, false, Color.CYAN));
                cp.fireCooldown = feverActive ? 18 : 25;
                sound.playSfx("shoot.wav");
            }
        }

        updateVfx();

        // 玩家子彈更新（含追蹤導向）
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet b = bullets.get(i);
            if (b.isHoming) {
                double bestD = 340, tx = -1, ty = -1;
                if (boss != null && !boss.entering) {
                    tx = boss.x + 44; ty = boss.y + 44;
                    bestD = Math.hypot(tx - b.x, ty - b.y);
                }
                for (Enemy en : enemies) {
                    double d = Math.hypot((en.x + 12) - b.x, (en.y + 12) - b.y);
                    if (d < bestD) { bestD = d; tx = en.x + 12; ty = en.y + 12; }
                }
                if (tx >= 0) b.steerToward(tx, ty);
            }
            b.update();
            if (b.life <= 0 || b.y < -25 || b.x < -25 || b.x > w + 25 || b.y > h + 25) bullets.remove(i);
        }

        // 敵機生成與編隊襲擊（Boss 登場後暫停一般雜魚刷怪，專心對決 Boss 彈幕！）
        int tier = getEffectiveTier();
        if (bossWarningTimer <= 0 && boss == null) {
            double[] tierSpawn = {0.020, 0.027, 0.035, 0.043, 0.050, 0.056};
            double spawnRate = (currentLevel == StoryData.ENDLESS_LEVEL)
                ? (0.052 + Math.min(score / 45000.0, 0.048)) * (score >= 45000 ? 1.3 : 1.0)
                : tierSpawn[Math.max(0, Math.min(5, tier - 1))];
            if (difficulty == 0) spawnRate *= 0.78;
            else if (difficulty == 2) spawnRate *= 1.25;

            if (Math.random() < spawnRate) {
                int rand = (int) (Math.random() * 100);
                int formChance = (tier == 1) ? 0 : (tier == 2 ? 10 : (tier <= 4 ? 18 : 25));
                if (difficulty == 2) formChance += 8;
                if (rand < formChance) {
                    spawnEnemyFormation(w);
                } else {
                    int eType = 0;
                    if (tier == 2 && rand >= 62) eType = 1;
                    else if (tier == 3) { if (rand < 40) eType = 1; else if (rand >= 78) eType = 2; }
                    else if (tier == 4) { if (rand < 42) eType = 1; else if (rand >= 68) eType = 2; }
                    else if (tier >= 5) { if (rand < 44) eType = 1; else if (rand >= 58) eType = 2; }
                    int spawnX = 20 + (int) (Math.random() * Math.max(10, w - 60));
                    enemies.add(new Enemy(spawnX, -24, eType, calcEnemyHp(eType)));
                }
            }
        }

        int tierForMove = (tier >= 5 || difficulty == 2) ? 3 : 1;
        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);
            enemy.update((int) playerX, (int) playerY, w, tierForMove);
            if (enemy.y > 16 && enemy.y < h - 180 && enemy.fireCooldown <= 0) fireEnemyBullets(enemy);
            if (enemy.y > h + 30) enemies.remove(i);
        }

        // 道具磁吸拾取
        Rectangle pickupBox = new Rectangle((int) playerX - 6, (int) playerY - 6, 32, 32);
        for (int i = items.size() - 1; i >= 0; i--) {
            Item item = items.get(i);
            item.update((int) playerX, (int) playerY);
            if (pickupBox.intersects(item.getBounds())) {
                sound.playSfx("coin.wav");
                shockwaves.add(new Shockwave(playerX + 10, playerY + 10, 48, 5, Color.WHITE, 2f));
                if (item.type == 1) {
                    weaponLevel = 2;
                    powerUpTimer = 480 + (lvlWeaponTime * 120);
                    addPopup(playerX - 10, playerY - 12, "WEAPON UP!", Color.ORANGE);
                } else if (item.type == 2) {
                    playerHp = Math.min(playerHp + 2, maxHpCapacity);
                    addPopup(playerX, playerY - 12, "HP +2", Color.GREEN);
                } else if (item.type == 3) {
                    energy = maxEnergy;
                    addPopup(playerX - 10, playerY - 12, "ULT READY!", Color.CYAN);
                } else if (item.type == 4) {
                    double shieldMult = (currentSkin == 10) ? 1.40 : (currentSkin == 5 ? 1.25 : 1.0);
                    shieldTimer = (int) ((240 + lvlShieldTime * 60) * shieldMult);
                    addPopup(playerX, playerY - 12, "SHIELD!", Color.YELLOW);
                }
                items.remove(i);
                continue;
            }
            if (item.y > h + 20) items.remove(i);
        }

        // Boss 更新與專屬機制 + 定時星爆地雷倒數
        if (boss != null) {
            boss.update(w);
            if (boss.isEnraged && !bossWasEnraged) {
                bossWasEnraged = true;
                shakeTimer = 28;
                sound.playSfx("horror_sting.wav");
                shockwaves.add(new Shockwave(boss.x + 44, boss.y + 44, 240, 12, Color.RED, 5f));
                addPopup(boss.x - 16, boss.y, "「看著我……」", new Color(255, 40, 75));
            }
            if (!boss.entering) updateBossPatterns(w, h);
        }

        // 定時星爆地雷引爆（v8 審判稜鏡衛士 / v11 AETHER）
        for (int i = starMines.size() - 1; i >= 0; i--) {
            StarMine m = starMines.get(i);
            m.timer--;
            if (m.timer <= 0) {
                sound.playSfx("boom.wav");
                shockwaves.add(new Shockwave(m.x, m.y, 46, 5.5, Color.ORANGE, 2.5f));
                spawnParticles((int) m.x, (int) m.y, Color.YELLOW, 12);
                int rays = 6;
                double base = Math.random() * Math.PI;
                for (int k = 0; k < rays; k++) {
                    double a = base + (2 * Math.PI * k / rays);
                    enemyBullets.add(new EnemyBullet(m.x - 5, m.y - 5, Math.cos(a) * 3.2, Math.sin(a) * 3.2, new Color(255, 190, 50), 0));
                }
                starMines.remove(i);
            }
        }

        // 敵彈移動（支援壁面反彈）與擦彈
        double pcx = playerX + 10, pcy = playerY + 10;
        for (int i = enemyBullets.size() - 1; i >= 0; i--) {
            EnemyBullet eb = enemyBullets.get(i);
            eb.update(w);
            if (!eb.grazed && invincTimer <= 0) {
                double d = Math.hypot((eb.x + 5) - pcx, (eb.y + 5) - pcy);
                if (d < 28 && d > 10) {
                    eb.grazed = true;
                    grazeCount++;
                    score += feverActive ? 50 : 25;
                    addEnergy(currentSkin == 9 ? 8 : 5);
                    sound.playSfx("graze.wav");
                    spawnParticles((int) pcx, (int) pcy, Color.CYAN, 4);
                    addPopup(pcx + 8, pcy - 10, "GRAZE!", Color.CYAN);
                    if (grazeCount >= 25) unlockAchievement(ProgressionData.ACH_GRAZE_25);

                    // 肉鴿晶片：擦彈奈米修復
                    if (chipLevels[ProgressionData.CHIP_GRAZE_HEAL] > 0) {
                        grazeHealCounter++;
                        int need = Math.max(5, 11 - chipLevels[ProgressionData.CHIP_GRAZE_HEAL]);
                        if (grazeHealCounter >= need) {
                            grazeHealCounter = 0;
                            if (playerHp < maxHpCapacity) {
                                playerHp++;
                                addPopup(pcx - 20, pcy - 22, "NANO HEAL +1!", Color.GREEN);
                                sound.playSfx("coin.wav");
                            }
                        }
                    }
                }
            }
            if (eb.y > h + 30 || eb.x < -40 || eb.x > w + 40 || eb.y < -40) enemyBullets.remove(i);
        }

        // 玩家子彈命中判定（含貫穿與暴擊晶片 + 破曉幻影暴擊被動）
        double critChance = chipLevels[ProgressionData.CHIP_CRIT] * 0.22 + (currentSkin == 8 ? 0.15 : 0.0);
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet b = bullets.get(i);
            boolean removeBullet = false;
            int baseDmg = playerDamage + b.damageBonus;

            for (int j = enemies.size() - 1; j >= 0; j--) {
                Enemy enemy = enemies.get(j);
                if (b.canHit(enemy) && b.getBounds().intersects(enemy.getBounds())) {
                    b.markHit(enemy);
                    boolean isCrit = critChance > 0 && Math.random() < critChance;
                    int dmg = isCrit ? baseDmg * 2 : baseDmg;
                    enemy.hp -= dmg;
                    enemy.hitFlash = 4;
                    if (isCrit) {
                        sound.playSfx("crit.wav");
                        addPopup(enemy.x, enemy.y - 8, "CRIT " + dmg + "!", Color.YELLOW);
                    }
                    spawnParticles((int) b.x, (int) b.y, isCrit ? Color.YELLOW : b.glowColor, 4);

                    if (enemy.hp <= 0) {
                        handleEnemyKilled(enemy);
                        enemies.remove(j);
                    }
                    if (b.pierceLeft > 0) {
                        b.pierceLeft--;
                    } else {
                        removeBullet = true;
                        break;
                    }
                }
            }

            if (!removeBullet && boss != null && !boss.entering && b.getBounds().intersects(boss.getBounds())) {
                boolean isCrit = critChance > 0 && Math.random() < critChance;
                int dmg = isCrit ? baseDmg * 2 : baseDmg;
                removeBullet = true;
                boss.hitFlash = 4;

                if (boss.shieldHp > 0) {
                    boss.shieldHp -= dmg;
                    spawnParticles((int) b.x, (int) b.y, Color.CYAN, 5);
                    if (boss.shieldHp <= 0) {
                        boss.shieldHp = 0;
                        sound.playSfx("shield_break.wav");
                        shockwaves.add(new Shockwave(boss.x + 44, boss.y + 44, 170, 12, Color.CYAN, 5f));
                        addPopup(boss.x, boss.y + 10, "SHIELD BROKEN!", Color.CYAN);
                        score += 300;
                    }
                } else {
                    boss.hp -= dmg;
                    score += (20 * dmg) * (feverActive ? 2 : 1);
                    coins += (currentSkin == 2) ? 3 : 2;
                    if (isCrit) {
                        sound.playSfx("crit.wav");
                        addPopup(b.x, b.y - 6, "CRIT!", Color.YELLOW);
                    }
                    spawnParticles((int) b.x, (int) b.y, isCrit ? Color.YELLOW : b.glowColor, 4);
                    if (boss.hp <= 0) handleBossDefeated();
                }
            }
            if (removeBullet) bullets.remove(i);
        }

        // 無盡模式 30,000 分成就檢查
        if (currentLevel == StoryData.ENDLESS_LEVEL && score >= 30000) {
            unlockAchievement(ProgressionData.ACH_ENDLESS_30K);
        }

        // 玩家核心判定框
        Rectangle playerBox = new Rectangle((int) playerX + 4, (int) playerY + 4, 12, 12);

        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);
            if (playerBox.intersects(enemy.getBounds())) {
                if (shieldTimer > 0 || dashActiveTimer > 0) {
                    enemy.hp = 0;
                    shakeTimer = 6;
                    if (chipLevels[ProgressionData.CHIP_THORNS] > 0) clearNearbyBullets(pcx, pcy, 150);
                    handleEnemyKilled(enemy);
                    enemies.remove(i);
                } else if (invincTimer <= 0) {
                    damagePlayer();
                    break;
                }
            }
        }

        if (shieldTimer <= 0 && invincTimer <= 0 && dashActiveTimer <= 0 && gameState == State.PLAYING) {
            boolean isHit = false;
            if (boss != null && !boss.entering && playerBox.intersects(boss.getBounds())) isHit = true;

            // Boss 殲星垂直 & 橫向雷射光束命中判定
            if (!isHit && boss != null && boss.isLaserActive()) {
                for (Rectangle beam : getBossLaserRects(h)) {
                    if (playerBox.intersects(beam)) { isHit = true; break; }
                }
            }
            if (!isHit && boss != null && boss.isHLaserActive()) {
                Rectangle hBeam = new Rectangle(0, (int) boss.hLaserY - 18, w, 36);
                if (playerBox.intersects(hBeam)) isHit = true;
            }

            if (!isHit) {
                for (int i = enemyBullets.size() - 1; i >= 0; i--) {
                    if (playerBox.intersects(enemyBullets.get(i).getBounds())) {
                        isHit = true;
                        enemyBullets.remove(i);
                        break;
                    }
                }
            }
            if (isHit) damagePlayer();
        }
    }

    private Rectangle[] getBossLaserRects(int h) {
        if (boss == null) return new Rectangle[0];
        int by = (int) boss.y + 68;
        if (boss.twinLaser) {
            int lx1 = (int) boss.laserLockX - 78;
            int lx2 = (int) boss.laserLockX + 42;
            return new Rectangle[]{new Rectangle(lx1, by, 36, h - by), new Rectangle(lx2, by, 36, h - by)};
        } else {
            int lx = (int) boss.laserLockX - 24;
            return new Rectangle[]{new Rectangle(lx, by, 48, h - by)};
        }
    }

    private void clearNearbyBullets(double cx, double cy, double radius) {
        for (int i = enemyBullets.size() - 1; i >= 0; i--) {
            EnemyBullet eb = enemyBullets.get(i);
            if (Math.hypot(eb.x - cx, eb.y - cy) <= radius) {
                spawnParticles((int) eb.x, (int) eb.y, Color.CYAN, 3);
                enemyBullets.remove(i);
            }
        }
        shockwaves.add(new Shockwave(cx, cy, radius, 10, Color.CYAN, 3f));
    }

    private void addEnergy(int amount) {
        double mult = 1.0 + (currentSkin == 4 ? 0.30 : 0.0) + chipLevels[ProgressionData.CHIP_OVERCHARGE] * 0.40;
        energy = Math.min(maxEnergy, energy + (int) Math.round(amount * mult));
    }

    /** 將 1~12 章映射為平滑的 1~6 強度階級，避免第二篇章數值溢位失控 */
    private int getEffectiveTier() {
        if (currentLevel == StoryData.ENDLESS_LEVEL) return 6;
        if (currentLevel <= 6) return Math.max(1, currentLevel);
        // 第二篇章 Ch.7~12 對應階級 3, 4, 4, 5, 5, 6
        int[] act2Tiers = {3, 4, 4, 5, 5, 6};
        return act2Tiers[Math.min(5, currentLevel - 7)];
    }

    private int calcEnemyHp(int eType) {
        int tier = getEffectiveTier();
        int base = (eType == 2) ? 3 : (eType == 1 ? 2 : 1);
        int lvBonus = Math.max(0, (tier - 1) / 2);
        int act2Bonus = (currentLevel >= 7 && currentLevel <= StoryData.TOTAL_CHAPTERS) ? 1 : 0;
        int endlessBonus = (currentLevel == StoryData.ENDLESS_LEVEL) ? (score / 10000 + endlessBossWaves * 2) : 0;
        int total = base + lvBonus + act2Bonus + endlessBonus;
        if (difficulty == 0) total = Math.max(1, (int) Math.round(total * 0.75));
        else if (difficulty == 2) total = (int) Math.ceil(total * 1.25);
        return total;
    }

    private void spawnEnemyFormation(int w) {
        int tier = getEffectiveTier();
        int pattern = (int) (Math.random() * 3);
        if (pattern == 0) {
            int cx = 80 + (int) (Math.random() * Math.max(40, w - 160));
            int count = (tier >= 5 || difficulty == 2) ? 5 : 3;
            int half = count / 2;
            for (int k = -half; k <= half; k++) enemies.add(new Enemy(cx + k * 36, -24 - Math.abs(k) * 26, 0, calcEnemyHp(0)));
        } else if (pattern == 1) {
            int hp1 = calcEnemyHp(1);
            enemies.add(new Enemy(75, -24, 1, hp1));
            enemies.add(new Enemy(w - 95, -24, 1, hp1));
            if (tier >= 4) enemies.add(new Enemy(w / 2 - 12, -55, 2, calcEnemyHp(2)));
        } else {
            int cx = 90 + (int) (Math.random() * Math.max(40, w - 180));
            int leadType = (tier >= 3) ? 2 : 1;
            enemies.add(new Enemy(cx, -24, leadType, calcEnemyHp(leadType)));
            enemies.add(new Enemy(cx - 42, -52, 0, calcEnemyHp(0)));
            enemies.add(new Enemy(cx + 42, -52, 0, calcEnemyHp(0)));
        }
    }

    private void fireEnemyBullets(Enemy enemy) {
        if (enemyBullets.size() >= 85) return; // 無盡高分模式防敵彈過度堆疊，維持彈幕可讀性
        int tier = getEffectiveTier();
        double ex = enemy.x + 10, ey = enemy.y + 18;
        double diffSpd = (difficulty == 0) ? 0.75 : (difficulty == 2 ? 1.22 : 1.0);
        double lvBoost = (currentLevel == StoryData.ENDLESS_LEVEL)
            ? (1.0 + Math.min(0.65, score / 55000.0)) : (0.78 + tier * 0.09);
        double spdMul = diffSpd * lvBoost;
        double dx = (playerX + 10) - ex, dy = (playerY + 10) - ey;
        double dist = Math.max(1.0, Math.hypot(dx, dy));

        if (enemy.type == 0) {
            double spd = 3.5 * spdMul;
            if (tier == 1 && difficulty < 2) {
                enemyBullets.add(new EnemyBullet(ex, ey, 0, spd, new Color(255, 165, 215)));
                enemy.fireCooldown = 130;
            } else if (tier >= 4 || difficulty == 2) {
                enemyBullets.add(new EnemyBullet(ex, ey, -0.75, spd, new Color(255, 130, 190)));
                enemyBullets.add(new EnemyBullet(ex, ey, 0.75, spd, new Color(255, 130, 190)));
                enemy.fireCooldown = (difficulty == 2) ? 68 : 84;
            } else {
                enemyBullets.add(new EnemyBullet(ex, ey, (dx / dist) * spd * 0.85, (dy / dist) * spd * 0.85, new Color(255, 160, 210)));
                enemy.fireCooldown = 92;
            }
        } else if (enemy.type == 1) {
            double spd = 3.7 * spdMul;
            int spread = (tier >= 5 || difficulty == 2) ? 2 : 1;
            for (int k = -spread; k <= spread; k++) {
                double ang = Math.PI / 2.0 + k * 0.28;
                enemyBullets.add(new EnemyBullet(ex, ey, Math.cos(ang) * spd, Math.sin(ang) * spd, new Color(255, 80, 235)));
            }
            enemy.fireCooldown = (difficulty == 0) ? 105 : (tier >= 5 ? 72 : 88);
        } else {
            double spd = 4.0 * spdMul;
            double baseAng = Math.atan2(dy, dx);
            int spread = (tier >= 5 || difficulty == 2) ? 2 : 1;
            for (int k = -spread; k <= spread; k++) {
                double a = baseAng + k * 0.22;
                enemyBullets.add(new EnemyBullet(ex, ey, Math.cos(a) * spd, Math.sin(a) * spd, new Color(255, 100, 50)));
            }
            enemy.fireCooldown = (difficulty == 0) ? 98 : (tier >= 5 ? 66 : 80);
        }
    }

    // 12 位 Boss 差異化專屬機制 + 多階段彈幕符卡
    private void updateBossPatterns(int w, int h) {
        int tier = getEffectiveTier();
        double cx = boss.x + 44, cy = boss.y + 44;
        double diffSpd = (difficulty == 0) ? 0.75 : (difficulty == 2 ? 1.22 : 1.0);
        double spdScale = diffSpd * (0.82 + tier * 0.08 + (currentLevel == StoryData.ENDLESS_LEVEL ? Math.min(0.4, score / 85000.0) : 0));
        boolean desperate = (boss.hp <= boss.maxHp * 0.22) && (boss.variant >= 4 || difficulty == 2);

        // v1 (Ch.2): 週期召喚護衛小怪
        if (boss.variant == 1 && boss.ticks % 220 == 120 && enemies.size() < 6) {
            enemies.add(new Enemy((int) Math.max(20, boss.x - 16), (int) boss.y + 40, 0, Math.max(1, calcEnemyHp(0))));
            enemies.add(new Enemy((int) Math.min(w - 40, boss.x + 84), (int) boss.y + 40, 0, Math.max(1, calcEnemyHp(0))));
            addPopup(boss.x, boss.y + 85, "SUMMON ESCORTS!", Color.CYAN);
        }

        // v6 (Ch.7 高塔追獵者): 高頻閃現突襲 + 落點 10 路星爆
        if (boss.variant == 6) {
            if (boss.blinkWarnTimer > 0) {
                boss.blinkWarnTimer--;
                if (boss.blinkWarnTimer == 0) {
                    boss.customPosOverride = true;
                    boss.x = boss.blinkTargetX;
                    sound.playSfx("dash.wav");
                    shockwaves.add(new Shockwave(boss.x + 44, boss.y + 44, 110, 9, Color.CYAN, 3.5f));
                    for (int i = 0; i < 10; i++) {
                        double a = (2 * Math.PI * i / 10.0) + boss.angle;
                        enemyBullets.add(new EnemyBullet(boss.x + 44, boss.y + 44, Math.cos(a) * 3.4 * spdScale, Math.sin(a) * 3.4 * spdScale, Color.CYAN, 0));
                    }
                }
            } else if (boss.ticks % (boss.isEnraged ? 155 : 200) == 90) {
                boss.blinkWarnTimer = 42;
                boss.blinkTargetX = (boss.x < w / 2.0 - 44) ? (w - 130 - Math.random() * 50) : (32 + Math.random() * 50);
                addPopup(boss.blinkTargetX + 8, boss.y + 40, "BLINK!", Color.CYAN);
            }
        }

        // v7 (Ch.8 白銀追獵航母) & v11 (Ch.12 AETHER): 重力黑洞漩渦
        if (boss.variant == 7 || boss.variant == 11) {
            if (boss.vortexTimer > 0) {
                boss.vortexTimer--;
                if (boss.vortexTimer % 28 == 0) {
                    for (int k = 0; k < 4; k++) {
                        double a = boss.ticks * 0.08 + k * Math.PI / 2.0;
                        enemyBullets.add(new EnemyBullet(boss.vortexX, boss.vortexY, Math.cos(a) * 2.5 * spdScale, Math.sin(a) * 2.5 * spdScale, new Color(185, 95, 255), 0));
                    }
                }
            } else if (boss.ticks % (boss.variant == 11 ? 340 : 270) == 100) {
                boss.vortexTimer = 175;
                boss.vortexX = 95 + Math.random() * (w - 190);
                boss.vortexY = 265 + Math.random() * 110;
                sound.playSfx("boss_warn.wav");
                addPopup(boss.vortexX - 42, boss.vortexY - 24, "GRAVITY VORTEX!", new Color(195, 110, 255));
            }
        }

        // v8 (Ch.9 審判稜鏡衛士) & v11 (Ch.12 AETHER): 定時十字星爆地雷陣
        if ((boss.variant == 8 || boss.variant == 11) && boss.ticks % (boss.isEnraged ? 145 : 195) == 75 && starMines.size() < 4) {
            int count = (boss.variant == 11) ? 2 : 3;
            for (int k = 0; k < count; k++) {
                double mx = Math.max(45, Math.min(w - 45, playerX + 10 + (Math.random() * 150 - 75)));
                double my = Math.max(240, Math.min(h - 70, playerY + 10 + (Math.random() * 120 - 60)));
                starMines.add(new StarMine(mx, my, 82));
            }
            sound.playSfx("click.wav");
            addPopup(boss.x, boss.y + 88, "STAR MINES!", Color.ORANGE);
        }

        // 垂直殲星雷射 (v3 / v5 / v9 / v11)
        if (boss.variant == 3 || boss.variant == 5 || boss.variant == 9 || boss.variant == 11) {
            if (boss.laserWarnTimer > 0) {
                boss.laserWarnTimer--;
                if (boss.laserWarnTimer == 0) {
                    boss.laserFireTimer = 50;
                    shakeTimer = 14;
                    sound.playSfx("laser_fire.wav");
                }
            } else if (boss.laserFireTimer > 0) {
                boss.laserFireTimer--;
            } else if (boss.ticks % (boss.isEnraged ? 245 : 320) == 150) {
                boss.laserWarnTimer = 62;
                boss.twinLaser = (boss.variant == 5 || boss.variant == 11);
                boss.laserLockX = boss.twinLaser ? cx : (playerX + 10);
                sound.playSfx("laser_charge.wav");
                addPopup(boss.x - 8, boss.y + 92, "⚠ MEGA LASER! ⚠", Color.RED);
            }
        }

        // 橫向掃描雷射網 (v9 神經干擾殲星艦 / v11 永恆蒼穹 AETHER)
        if (boss.variant == 9 || boss.variant == 11) {
            if (boss.hLaserWarnTimer > 0) {
                boss.hLaserWarnTimer--;
                if (boss.hLaserWarnTimer == 0) {
                    boss.hLaserFireTimer = 46;
                    shakeTimer = 12;
                    sound.playSfx("laser_fire.wav");
                }
            } else if (boss.hLaserFireTimer > 0) {
                boss.hLaserFireTimer--;
            } else if (boss.ticks % 280 == 220) {
                boss.hLaserWarnTimer = 64;
                boss.hLaserY = Math.max(290, Math.min(h - 70, playerY + 10));
                sound.playSfx("laser_charge.wav");
                addPopup(w / 2.0 - 60, boss.hLaserY - 22, "⚠ HORIZONTAL BEAM! ⚠", Color.RED);
            }
        }

        int bounces = (boss.variant == 2 || boss.variant == 4 || boss.variant == 5 || boss.variant == 8 || boss.variant == 10) ? 1 : 0;

        // v10 (Ch.11 審判長艾琳): 幻影鏡像分身協同開火
        if (boss.cloneActive && boss.ticks % 48 == 24) {
            double clX = boss.cloneX + 44, clY = boss.y + 44;
            double baseAng = Math.atan2((playerY + 10) - clY, (playerX + 10) - clX);
            for (int k = -1; k <= 1; k++) {
                double a = baseAng + k * 0.22;
                enemyBullets.add(new EnemyBullet(clX, clY, Math.cos(a) * 3.8 * spdScale, Math.sin(a) * 3.8 * spdScale, new Color(255, 110, 175), 0));
            }
        }

        if (!boss.isEnraged) {
            int phase = (boss.ticks / 210) % 3;
            if (phase == 0) {
                int interval = Math.max(18, 38 - tier * 3 - difficulty * 3);
                if (boss.ticks % interval == 0) {
                    int arms = 3 + tier + (difficulty == 2 ? 2 : 0);
                    double sweep = Math.sin(boss.ticks * 0.05) * 0.42;
                    for (int i = 0; i < arms; i++) {
                        double ang = Math.PI / 2.0 + sweep + ((i - (arms - 1) / 2.0) * 0.20);
                        enemyBullets.add(new EnemyBullet(cx, cy + 24, Math.cos(ang) * 3.6 * spdScale, Math.sin(ang) * 3.6 * spdScale, new Color(175, 120, 255), bounces));
                    }
                }
            } else if (phase == 1) {
                int interval = Math.max(26, 48 - tier * 3 - difficulty * 4);
                if (boss.ticks % interval == 0) {
                    int count = 8 + tier * 2 + (difficulty == 2 ? 4 : 0);
                    double offset = (boss.ticks / interval) * 0.24;
                    for (int i = 0; i < count; i++) {
                        double a = offset + (2 * Math.PI * i / count);
                        enemyBullets.add(new EnemyBullet(cx, cy, Math.cos(a) * 3.0 * spdScale, Math.sin(a) * 3.0 * spdScale, Color.CYAN));
                    }
                }
            } else {
                int interval = Math.max(20, 40 - tier * 3 - difficulty * 3);
                if (boss.ticks % interval == 0) {
                    double baseAng = Math.atan2((playerY + 10) - cy, (playerX + 10) - cx);
                    int spread = (tier >= 4 || difficulty == 2) ? 2 : (tier >= 2 ? 1 : 0);
                    for (int k = -spread; k <= spread; k++) {
                        double a = baseAng + k * 0.18;
                        enemyBullets.add(new EnemyBullet(cx, cy, Math.cos(a) * 4.4 * spdScale, Math.sin(a) * 4.4 * spdScale, Color.YELLOW, bounces));
                    }
                }
            }
        } else {
            boss.angle += desperate ? 0.18 : (0.12 + tier * 0.011);
            int spiralInt = desperate ? 8 : Math.max(9, 16 - tier - difficulty);
            if (boss.ticks % spiralInt == 0) {
                int arms = desperate ? 3 : ((tier >= 5 || difficulty == 2) ? 3 : 2);
                Color c = desperate ? getRainbowColor(boss.ticks * 12) : new Color(255, 55, 110);
                for (int k = 0; k < arms; k++) {
                    double a = boss.angle + k * (2 * Math.PI / arms);
                    enemyBullets.add(new EnemyBullet(cx, cy, Math.cos(a) * 3.1 * spdScale, Math.sin(a) * 3.1 * spdScale, c, 0));
                }
                if (tier >= 3 && boss.ticks % (spiralInt * 2) == 0) {
                    for (int k = 0; k < 2; k++) {
                        double a = -boss.angle * 0.8 + k * Math.PI;
                        enemyBullets.add(new EnemyBullet(cx, cy, Math.cos(a) * 2.6 * spdScale, Math.sin(a) * 2.6 * spdScale, new Color(255, 165, 45), 0));
                    }
                }
            }
            int ringInt = desperate ? 72 : Math.max(88, 122 - tier * 5);
            if (boss.ticks % ringInt == 0 && tier >= 2) {
                int count = 8 + tier * 2;
                for (int i = 0; i < count; i++) {
                    double a = boss.angle + (2 * Math.PI * i / count);
                    enemyBullets.add(new EnemyBullet(cx, cy, Math.cos(a) * 2.9 * spdScale, Math.sin(a) * 2.9 * spdScale, new Color(255, 90, 220), 0));
                }
            }
            int sniperInt = desperate ? 40 : Math.max(40, 64 - tier * 3 - difficulty * 4);
            if (boss.ticks % sniperInt == 0) {
                double baseAng = Math.atan2((playerY + 10) - cy, (playerX + 10) - cx);
                int sp = (tier >= 4) ? 1 : 0;
                for (int k = -sp; k <= sp; k++) {
                    double a = baseAng + k * 0.17;
                    enemyBullets.add(new EnemyBullet(cx, cy, Math.cos(a) * 4.4 * spdScale, Math.sin(a) * 4.4 * spdScale, Color.YELLOW, bounces));
                }
            }
        }
    }

    private Color getSkinBulletColor(int skin) {
        return switch (skin) {
            case 1 -> new Color(80, 230, 255);
            case 2 -> new Color(255, 215, 60);
            case 3 -> new Color(255, 95, 40);
            case 4 -> (uiTicks % 10 < 5) ? new Color(255, 50, 220) : new Color(0, 255, 240);
            case 5 -> new Color(150, 235, 255);
            case 6 -> new Color(190, 90, 255);
            case 7 -> getRainbowColor(uiTicks * 12);
            case 8 -> new Color(255, 70, 120);
            case 9 -> new Color(80, 255, 175);
            case 10 -> new Color(255, 215, 80);
            case 11 -> getRainbowColor(uiTicks * 16);
            default -> new Color(255, 150, 70);
        };
    }

    private void addPlayerBullet(double x, double y, double vx, double vy, boolean homing, Color col) {
        if (homing) {
            int homingCount = 0;
            for (Bullet existing : bullets) if (existing.isHoming) homingCount++;
            if (homingCount >= 20) return; // 限制場上同時追蹤飛彈數量，保持畫面極致清爽！
        }
        Bullet b = new Bullet(x, y, vx, vy, false, homing, col);
        b.pierceLeft = chipLevels[ProgressionData.CHIP_PIERCE] + (currentSkin == 8 ? 1 : 0);
        bullets.add(b);
    }

    private void firePlayerBullets() {
        sound.playSfx("shoot.wav");
        shotCounter++;
        Color col = getSkinBulletColor(currentSkin);
        double bx = playerX + 10, by = playerY - 6;

        int seekerLvl = chipLevels[ProgressionData.CHIP_SEEKER];
        if (seekerLvl > 0 && shotCounter % Math.max(2, 5 - seekerLvl) == 0) {
            addPlayerBullet(bx - 16, by, -2.4, -10.5, true, new Color(255, 120, 230));
            if (seekerLvl >= 2) addPlayerBullet(bx + 16, by, 2.4, -10.5, true, new Color(255, 120, 230));
        }

        // 劇情限定終章神話：永恆破曉・星穹之翼
        if (currentSkin == 11) {
            addPlayerBullet(bx - 10, by, 0, -14.5, false, getRainbowColor(uiTicks * 14));
            addPlayerBullet(bx + 10, by, 0, -14.5, false, getRainbowColor(uiTicks * 14 + 90));
            addPlayerBullet(bx, by - 6, 0, -15.0, false, Color.WHITE);
            if (weaponLevel >= 2 || uiTicks % 2 == 0) {
                addPlayerBullet(bx - 20, by + 4, -2.8, -10.8, true, new Color(255, 230, 90));
                addPlayerBullet(bx + 20, by + 4, 2.8, -10.8, true, new Color(90, 240, 255));
            }
            return;
        }
        // 劇情限定：白銀審判・艾琳（三路金光審判砲）
        if (currentSkin == 10) {
            addPlayerBullet(bx, by - 4, 0, -14.2, false, col);
            addPlayerBullet(bx - 14, by + 2, -1.0, -13.6, false, new Color(255, 80, 120));
            addPlayerBullet(bx + 14, by + 2, 1.0, -13.6, false, new Color(255, 80, 120));
            return;
        }
        // 劇情限定：星火遺志・林澈（翡翠主砲 + 雙翡翠追蹤浮游砲）
        if (currentSkin == 9) {
            addPlayerBullet(bx, by - 2, 0, -14.0, false, col);
            if (shotCounter % 2 == 0) {
                addPlayerBullet(bx - 18, by + 4, -2.4, -10.5, true, new Color(90, 255, 190));
                addPlayerBullet(bx + 18, by + 4, 2.4, -10.5, true, new Color(90, 255, 190));
            }
            return;
        }
        // 劇情限定：破曉幻影・零號（雙軌穿透幻影砲）
        if (currentSkin == 8) {
            addPlayerBullet(bx - 8, by, 0, -14.2, false, col);
            addPlayerBullet(bx + 8, by, 0, -14.2, false, Color.CYAN);
            if (weaponLevel >= 2) addPlayerBullet(bx, by - 6, 0, -14.5, false, Color.WHITE);
            return;
        }
        if (currentSkin == 7) {
            addPlayerBullet(bx - 9, by, 0, -14.0, false, new Color(255, 230, 100));
            addPlayerBullet(bx + 9, by, 0, -14.0, false, new Color(255, 230, 100));
            if (weaponLevel >= 2 || uiTicks % 2 == 0) {
                addPlayerBullet(bx - 18, by + 4, -2.6, -10.5, true, getRainbowColor(uiTicks * 15));
                addPlayerBullet(bx + 18, by + 4, 2.6, -10.5, true, getRainbowColor(uiTicks * 15 + 120));
            }
            return;
        }
        if (currentSkin == 3) {
            addPlayerBullet(bx, by - 4, 0, -13.5, false, col);
            addPlayerBullet(bx - 14, by + 2, -1.3, -12.8, false, col);
            addPlayerBullet(bx + 14, by + 2, 1.3, -12.8, false, col);
            if (weaponLevel >= 2) {
                addPlayerBullet(bx - 22, by + 6, -2.5, -12.0, false, Color.YELLOW);
                addPlayerBullet(bx + 22, by + 6, 2.5, -12.0, false, Color.YELLOW);
            }
            return;
        }
        if (weaponLevel == 1) {
            if (currentSkin == 4 || currentSkin == 6) {
                addPlayerBullet(bx - 7, by, 0, -13.5, false, col);
                addPlayerBullet(bx + 7, by, 0, -13.5, false, col);
            } else {
                addPlayerBullet(bx, by, 0, -13.5, false, col);
            }
        } else {
            addPlayerBullet(bx, by - 4, 0, -13.8, false, col);
            addPlayerBullet(bx - 16, by + 4, -1.4, -13.0, false, col);
            addPlayerBullet(bx + 16, by + 4, 1.4, -13.0, false, col);
        }
    }

    private void triggerDash() {
        if (dashCooldown > 0) return;
        double dx = 0, dy = 0;
        if (up) dy -= 1;
        if (down) dy += 1;
        if (left) dx -= 1;
        if (right) dx += 1;
        if (dx == 0 && dy == 0) dy = -1;
        double len = Math.hypot(dx, dy);
        dashVx = (dx / len) * 14.5;
        dashVy = (dy / len) * 14.5;
        dashActiveTimer = 8;
        int hasteLvl = chipLevels[ProgressionData.CHIP_HASTE];
        dashCooldown = (int) Math.max(45, 130 * Math.pow(0.72, hasteLvl));
        sound.playSfx("dash.wav");
        shockwaves.add(new Shockwave(playerX + 10, playerY + 10, 44, 6, Color.CYAN, 2.5f));
        addPopup(playerX - 6, playerY, "DASH!", Color.CYAN);

        // 肉鴿晶片：瞬移相位炸彈
        int bombLvl = chipLevels[ProgressionData.CHIP_DASH_BOMB];
        if (bombLvl > 0) {
            double rad = 95 + bombLvl * 25;
            clearNearbyBullets(playerX + 10, playerY + 10, rad);
            for (int i = enemies.size() - 1; i >= 0; i--) {
                Enemy en = enemies.get(i);
                if (Math.hypot((en.x + 12) - (playerX + 10), (en.y + 12) - (playerY + 10)) <= rad) {
                    en.hp -= 3 * bombLvl;
                    en.hitFlash = 6;
                    if (en.hp <= 0) { handleEnemyKilled(en); enemies.remove(i); }
                }
            }
            shockwaves.add(new Shockwave(playerX + 10, playerY + 10, rad, 11, Color.ORANGE, 4f));
        }
    }

    private void handleEnemyKilled(Enemy enemy) {
        sound.playSfx("boom.wav");
        spawnParticles(enemy.x + 12, enemy.y + 12, Color.ORANGE, 14);
        spawnParticles(enemy.x + 12, enemy.y + 12, Color.YELLOW, 6);
        shockwaves.add(new Shockwave(enemy.x + 12, enemy.y + 12, 34, 4.5, Color.ORANGE, 2f));

        int tier = getEffectiveTier();
        if (enemy.type == 2 && (tier >= 5 || (difficulty == 2 && tier >= 3))) {
            int burstCount = (currentLevel == StoryData.ENDLESS_LEVEL || difficulty == 2) ? 8 : 6;
            double offset = Math.random() * Math.PI;
            for (int k = 0; k < burstCount; k++) {
                double a = offset + (2 * Math.PI * k / burstCount);
                enemyBullets.add(new EnemyBullet(enemy.x + 10, enemy.y + 10, Math.cos(a) * 3.3, Math.sin(a) * 3.3, new Color(255, 80, 90)));
            }
        }

        comboCount++;
        comboTimer = 160;
        if (comboCount >= 30) unlockAchievement(ProgressionData.ACH_COMBO_30);
        if (comboCount == 15 && !feverActive) {
            feverActive = true;
            sound.playSfx("fever.wav");
            shockwaves.add(new Shockwave(playerX + 10, playerY + 10, 160, 12, Color.YELLOW, 4f));
            addPopup(playerX - 24, playerY - 24, "★ FEVER OVERDRIVE! ★", Color.YELLOW);
        }

        int mult = Math.min(5, 1 + comboCount / 8) * (feverActive ? 2 : 1);
        double diffReward = (difficulty == 2) ? 1.5 : 1.0;
        int gainScore = (int) Math.round(10 * mult * diffReward);
        score += gainScore;

        int baseCoin = Math.max(2, skinLevels[currentSkin] * 2);
        if (currentSkin == 2) baseCoin = (int) Math.ceil(baseCoin * 1.25);
        if (feverActive) baseCoin += 2;
        coins += (int) Math.round(baseCoin * diffReward);

        addEnergy(10);
        addPopup(enemy.x, enemy.y, (mult > 1 ? "+" + gainScore + " x" + mult : "+" + gainScore), feverActive ? Color.YELLOW : Color.WHITE);

        killCountForDrop++;
        int dropNeed = (difficulty == 0) ? 12 : 16;
        if (killCountForDrop >= dropNeed) {
            items.add(new Item(enemy.x, enemy.y, (int) (Math.random() * 4) + 1));
            killCountForDrop = 0;
        }
        killCountForBoss++;
        // 關卡中段達成 50% 擊殺時觸發一次肉鴿三選一強化（每關一次）
        if (!midStageChipOffered && boss == null && killCountForBoss >= Math.max(8, targetKillsForBoss / 2)) {
            midStageChipOffered = true;
            openChipSelect(false);
            return;
        }
        if (killCountForBoss >= targetKillsForBoss && boss == null && bossWarningTimer <= 0) {
            bossWarningTimer = 105;
            killCountForBoss = 0;
            sound.playSfx("boss_warn.wav");
        }
    }

    private void handleBossDefeated() {
        sound.playSfx("boss_boom.wav");
        shakeTimer = 34;
        int bx = (int) boss.x + 44, by = (int) boss.y + 44;
        shockwaves.add(new Shockwave(bx, by, 280, 12, Color.ORANGE, 6f));
        shockwaves.add(new Shockwave(bx, by, 180, 8, Color.WHITE, 3f));
        spawnParticles(bx, by, Color.RED, 60);
        spawnParticles(bx, by, Color.ORANGE, 60);
        spawnParticles(bx, by, Color.YELLOW, 40);
        addPopup(bx - 35, by, "BOSS DEFEATED +1500!", Color.YELLOW);

        boss = null;
        enemyBullets.clear();
        starMines.clear();
        double diffReward = (difficulty == 2) ? 1.5 : 1.0;
        score += (int) Math.round(1500 * diffReward);
        coins += (int) Math.round(180 * diffReward);
        endlessBossWaves++;

        // 劇情章節評級計算 (S / A / B)、成就與「劇情專屬限定戰機」解鎖！
        StoryData.ChapterInfo clearedCh = StoryData.getChapter(currentLevel);
        if (clearedCh != null) {
            int rank = (stageHitsTaken == 0 || (stageHitsTaken <= 1 && grazeCount >= 10)) ? 3
                     : (stageHitsTaken <= 2 ? 2 : 1);
            lastClearRank = rank;
            lastClearBonus = (rank == 3) ? 150 : (rank == 2 ? 80 : 40);
            coins += lastClearBonus;
            if (rank > chapterRanks[currentLevel - 1]) chapterRanks[currentLevel - 1] = rank;
            if (currentLevel == 1) unlockAchievement(ProgressionData.ACH_CLEAR_CH1);
            if (rank == 3) unlockAchievement(ProgressionData.ACH_RANK_S);
            if (currentLevel == 6) { coins += 300; unlockStorySkin(8, 3); }
            if (currentLevel == 10) unlockStorySkin(9, 4);
            if (currentLevel == 11) unlockStorySkin(10, 4);
            if (currentLevel == 12) unlockStorySkin(11, 5);
            savePlayerData();
        }

        if (currentLevel == StoryData.ENDLESS_LEVEL) {
            playStageBgm();
            midStageChipOffered = false;
            openChipSelect(false);
        } else if (clearedCh != null && currentLevel < StoryData.TOTAL_CHAPTERS) {
            playStageBgm();
            startChapterOutro(clearedCh, false);
        } else {
            coins += 1000;
            unlockAchievement(ProgressionData.ACH_CLEAR_CH6);
            sound.stopBgm();
            sound.playSfx("win.wav");
            saveLeaderboard();
            savePlayerData();
            startChapterOutro(clearedCh != null ? clearedCh : StoryData.CHAPTERS[StoryData.TOTAL_CHAPTERS - 1], true);
        }
    }

    private void damagePlayer() {
        sound.playSfx("hit.wav");
        playerHp -= 1;
        stageHitsTaken++;
        hitScreenFlash = 16;
        invincTimer = 68;
        shakeTimer = 16;
        comboCount = 0;
        comboTimer = 0;
        feverActive = false;
        shockwaves.add(new Shockwave(playerX + 10, playerY + 10, 70, 7, Color.RED, 3f));
        spawnParticles((int) playerX + 10, (int) playerY + 10, Color.RED, 28);
        addPopup(playerX - 6, playerY - 12, "HP -1", Color.RED);

        if (chipLevels[ProgressionData.CHIP_THORNS] > 0) {
            clearNearbyBullets(playerX + 10, playerY + 10, 170);
        }

        if (playerHp <= 0) {
            gameState = State.GAMEOVER;
            sound.stopBgm();
            sound.playSfx("gameover.wav");
            deathCount += 1;
            saveLeaderboard();
            savePlayerData();
        }
    }

    private void playStageBgm() {
        sound.playBgm(currentLevel >= 3 ? "bgm_space2.wav" : "bgm.wav");
    }

    private int getBossMaxHp() {
        StoryData.ChapterInfo ch = StoryData.getChapter(currentLevel);
        int base = (ch != null) ? ch.bossHp : (420 + endlessBossWaves * 240);
        if (difficulty == 0) return (int) Math.round(base * 0.78);
        if (difficulty == 2) return (int) Math.round(base * 1.25);
        return base;
    }

    private void advanceToNextLevel() {
        currentLevel++;
        StoryData.ChapterInfo ch = StoryData.getChapter(currentLevel);
        if (ch != null) {
            targetKillsForBoss = ch.targetKills;
            currentBgIndex = ch.bgIndex;
        }
        playerHp = Math.min(playerHp + 2, maxHpCapacity);
        playerX = PANEL_W / 2.0 - 10;
        playerY = PANEL_H - 130;
        energy = 0; powerUpTimer = 0; shieldTimer = 0; weaponLevel = 1;
        killCountForDrop = 0; killCountForBoss = 0; bossWarningTimer = 0;
        bossWasEnraged = false; stageHitsTaken = 0; midStageChipOffered = false;
        bullets.clear(); enemies.clear(); items.clear(); enemyBullets.clear(); starMines.clear();
        boss = null; particles.clear(); shockwaves.clear(); afterimages.clear(); popups.clear();
        initCompanions();
        up = false; down = false; left = false; right = false; firing = false; focusing = false;
        if (ch != null) startStoryIntro(ch, false);
        else gameState = State.PLAYING;
    }

    private void startStoryIntro(StoryData.ChapterInfo ch, boolean resetRun) {
        if (resetRun) prepareRunState(ch.level, ch.targetKills, ch.bgIndex);
        activeStory = ch.intro;
        activeStoryTitle = ch.fullTitle;
        activeStorySub = "— " + StoryData.ACT_TITLES[ch.act] + "・戰前通訊 —";
        activeStoryColor = ch.themeColor;
        storyLineIdx = 0;
        storyCharTick = 0;
        storyOutroLeadsToWin = false;
        gameState = State.STORY_INTRO;
        triggerStoryLineFx();
    }

    private void startChapterOutro(StoryData.ChapterInfo ch, boolean toWin) {
        activeStory = ch.outro;
        activeStoryTitle = toWin ? "★ 最終破曉：星穹守護者 ★" : (ch.fullTitle + "・戰後真相");
        activeStorySub = toWin ? "— 雙篇章全劇情完結 —" : ("— " + StoryData.ACT_TITLES[ch.act] + "・戰後紀錄 —");
        activeStoryColor = toWin ? Color.YELLOW : ch.themeColor;
        storyLineIdx = 0;
        storyCharTick = 0;
        storyOutroLeadsToWin = toWin;
        gameState = State.STORY_OUTRO;
        triggerStoryLineFx();
    }

    private void triggerStoryLineFx() {
        if (activeStory == null || storyLineIdx < 0 || storyLineIdx >= activeStory.length) return;
        int fx = activeStory[storyLineIdx].fx;
        if (fx == StoryData.FX_GLITCH) {
            storyFxTimer = 28;
            sound.playSfx("hit.wav");
        } else if (fx == StoryData.FX_ALERT) {
            storyFxTimer = 34;
            sound.playSfx("boss_warn.wav");
        } else if (fx == StoryData.FX_FLASH) {
            storyFxTimer = 32;
            sound.playSfx("gacha_ssr.wav");
        } else {
            storyFxTimer = 0;
        }
    }

    private void updateVfx() {
        for (int i = particles.size() - 1; i >= 0; i--) { particles.get(i).update(); if (particles.get(i).life <= 0) particles.remove(i); }
        for (int i = shockwaves.size() - 1; i >= 0; i--) { if (!shockwaves.get(i).update()) shockwaves.remove(i); }
        for (int i = afterimages.size() - 1; i >= 0; i--) { if (!afterimages.get(i).update()) afterimages.remove(i); }
        for (int i = popups.size() - 1; i >= 0; i--) { popups.get(i).update(); if (popups.get(i).life <= 0) popups.remove(i); }
    }

    private void spawnParticles(int x, int y, Color c, int count) {
        if (particles.size() > 480) return;
        for (int i = 0; i < count; i++) particles.add(new Particle(x, y, c, 4.8));
    }

    private void addPopup(double x, double y, String text, Color color) {
        if (popups.size() > 30) popups.remove(0);
        popups.add(new FloatingText(x, y, text, color));
    }

    private int getUpgradeCost(int currentLvl) { return (currentLvl >= 5) ? 0 : (int) (300 * Math.pow(2, currentLvl - 1)); }

    private void initCompanions() {
        companions.clear();
        if (lvlDrone >= 2) companions.add(new Companion(-42, 8));
        if (lvlDrone >= 3) companions.add(new Companion(46, 8));
        if (lvlDrone >= 4) companions.add(new Companion(-26, 32));
        if (lvlDrone >= 5) companions.add(new Companion(30, 32));
        for (Companion cp : companions) cp.snapTo((int) playerX, (int) playerY);
    }

    private static Color getRainbowColor(int phase) { return Color.getHSBColor((phase % 360) / 360f, 0.85f, 1.0f); }

    private static Color getRarityColor(int rarity, int ticks) {
        return switch (rarity) {
            case 0 -> new Color(80, 185, 255);
            case 1 -> new Color(200, 100, 255);
            case 2 -> new Color(255, 210, 50);
            case 3 -> getRainbowColor(ticks * 6);
            case 4 -> new Color(85, 255, 190); // SP 劇情限定翡翠光
            default -> getRainbowColor(ticks * 10); // EX 終章神話
        };
    }

    private static String rankLetter(int r) { return r == 3 ? "S" : (r == 2 ? "A" : (r == 1 ? "B" : "-")); }
    private static Color rankColor(int r) { return r == 3 ? Color.YELLOW : (r == 2 ? Color.CYAN : (r == 1 ? Color.GREEN : Color.GRAY)); }

    // ==========================================
    // 檔案存讀（完全向下相容舊存檔）
    // ==========================================
    private void loadPlayerData() {
        coins = 500; currentSkin = 0; pityCounter = 0; totalGachaPulls = 0;
        for (int i = 0; i < SKIN_COUNT; i++) { unlockedSkins[i] = (i == 0); skinLevels[i] = (i == 0) ? 1 : 0; }
        for (int i = 0; i < chapterRanks.length; i++) chapterRanks[i] = 0;
        for (int i = 0; i < achUnlocked.length; i++) achUnlocked[i] = false;
        lvlWeaponTime = 1; lvlShieldTime = 1; lvlMaxHp = 1; lvlSpeed = 1; lvlDrone = 1;

        File file = new File(playerName + "_data.txt");
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String l1 = br.readLine(); if (l1 != null) coins = Integer.parseInt(l1.trim());
            String l2 = br.readLine(); if (l2 != null) currentSkin = Math.max(0, Math.min(SKIN_COUNT - 1, Integer.parseInt(l2.trim())));
            String l3 = br.readLine();
            if (l3 != null) {
                String[] skins = l3.split(",");
                for (int i = 0; i < Math.min(skins.length, SKIN_COUNT); i++) {
                    if (skins[i].contains(":")) {
                        String[] parts = skins[i].split(":");
                        unlockedSkins[i] = Boolean.parseBoolean(parts[0].trim());
                        skinLevels[i] = Integer.parseInt(parts[1].trim());
                    } else {
                        unlockedSkins[i] = Boolean.parseBoolean(skins[i].trim());
                        skinLevels[i] = unlockedSkins[i] ? 1 : 0;
                    }
                }
            }
            String l4 = br.readLine();
            if (l4 != null) {
                String[] t = l4.split(",");
                if (t.length >= 5) {
                    lvlWeaponTime = Integer.parseInt(t[0].trim());
                    lvlShieldTime = Integer.parseInt(t[1].trim());
                    lvlMaxHp = Integer.parseInt(t[2].trim());
                    lvlSpeed = Integer.parseInt(t[3].trim());
                    lvlDrone = Integer.parseInt(t[4].trim());
                }
            }
            String l5 = br.readLine(); if (l5 != null && !l5.isBlank()) pityCounter = Integer.parseInt(l5.trim());
            String l6 = br.readLine();
            if (l6 != null && !l6.isBlank()) {
                String[] r = l6.split(",");
                for (int i = 0; i < Math.min(r.length, chapterRanks.length); i++) chapterRanks[i] = Integer.parseInt(r[i].trim());
            }
            String l7 = br.readLine();
            if (l7 != null && !l7.isBlank()) {
                String[] a = l7.split(",");
                for (int i = 0; i < Math.min(a.length, achUnlocked.length); i++) achUnlocked[i] = Boolean.parseBoolean(a[i].trim());
            }
            String l8 = br.readLine();
            if (l8 != null && !l8.isBlank()) {
                String[] cfg = l8.split(",");
                if (cfg.length >= 5) {
                    totalGachaPulls = Integer.parseInt(cfg[0].trim());
                    autoFire = Boolean.parseBoolean(cfg[1].trim());
                    mouseFollow = Boolean.parseBoolean(cfg[2].trim());
                    sound.setBgmVolume(Float.parseFloat(cfg[3].trim()));
                    sound.setSfxVolume(Float.parseFloat(cfg[4].trim()));
                }
            }
        } catch (Exception ignored) {
        }
        // 若存檔已通關對應劇情章節，自動同步解鎖劇情限定戰機
        if (chapterRanks[5] > 0)  { unlockedSkins[8] = true;  if (skinLevels[8] < 3)  skinLevels[8] = 3; }
        if (chapterRanks[9] > 0)  { unlockedSkins[9] = true;  if (skinLevels[9] < 4)  skinLevels[9] = 4; }
        if (chapterRanks[10] > 0) { unlockedSkins[10] = true; if (skinLevels[10] < 4) skinLevels[10] = 4; }
        if (chapterRanks[11] > 0) { unlockedSkins[11] = true; if (skinLevels[11] < 5) skinLevels[11] = 5; }
    }

    private void savePlayerData() {
        if (playerName.isEmpty()) return;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(playerName + "_data.txt"))) {
            bw.write(String.valueOf(coins)); bw.newLine();
            bw.write(String.valueOf(currentSkin)); bw.newLine();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < SKIN_COUNT; i++) { if (i > 0) sb.append(","); sb.append(unlockedSkins[i]).append(":").append(skinLevels[i]); }
            bw.write(sb.toString()); bw.newLine();
            bw.write(lvlWeaponTime + "," + lvlShieldTime + "," + lvlMaxHp + "," + lvlSpeed + "," + lvlDrone); bw.newLine();
            bw.write(String.valueOf(pityCounter)); bw.newLine();
            StringBuilder rb = new StringBuilder();
            for (int i = 0; i < chapterRanks.length; i++) { if (i > 0) rb.append(","); rb.append(chapterRanks[i]); }
            bw.write(rb.toString()); bw.newLine();
            StringBuilder ab = new StringBuilder();
            for (int i = 0; i < achUnlocked.length; i++) { if (i > 0) ab.append(","); ab.append(achUnlocked[i]); }
            bw.write(ab.toString()); bw.newLine();
            bw.write(totalGachaPulls + "," + autoFire + "," + mouseFollow + "," + sound.getBgmVolume() + "," + sound.getSfxVolume());
        } catch (Exception ignored) {
        }
        // 若存檔已通關對應劇情章節，自動同步解鎖劇情限定戰機
        if (chapterRanks[5] > 0)  { unlockedSkins[8] = true;  if (skinLevels[8] < 3)  skinLevels[8] = 3; }
        if (chapterRanks[9] > 0)  { unlockedSkins[9] = true;  if (skinLevels[9] < 4)  skinLevels[9] = 4; }
        if (chapterRanks[10] > 0) { unlockedSkins[10] = true; if (skinLevels[10] < 4) skinLevels[10] = 4; }
        if (chapterRanks[11] > 0) { unlockedSkins[11] = true; if (skinLevels[11] < 5) skinLevels[11] = 5; }
    }

    private void loadLeaderboard() {
        leaderboard.clear();
        File file = new File("leaderboard.txt");
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) leaderboard.add(new Record(parts[0].trim(), Integer.parseInt(parts[1].trim())));
            }
        } catch (Exception ignored) {}
        Collections.sort(leaderboard);
    }

    private void saveLeaderboard() {
        if (score <= 0 || playerName.isEmpty()) return;
        boolean playerExists = false;
        for (Record r : leaderboard) {
            if (r.name.equals(playerName)) { playerExists = true; if (score > r.score) r.score = score; break; }
        }
        if (!playerExists) leaderboard.add(new Record(playerName, score));
        Collections.sort(leaderboard);
        while (leaderboard.size() > 5) leaderboard.remove(leaderboard.size() - 1);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("leaderboard.txt"))) {
            for (Record r : leaderboard) { bw.write(r.name + "," + r.score); bw.newLine(); }
        } catch (Exception ignored) {}
    }

    // ==========================================
    // 繪製引擎
    // ==========================================
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();

        if (assets.hasBackgrounds() && gameState != State.GACHA_ANIM) {
            int nextIndex = (currentBgIndex + 1) % 3;
            g2d.drawImage(assets.scaledBgs[currentBgIndex], 0, bgY, null);
            g2d.drawImage(assets.scaledBgs[nextIndex], 0, bgY - h, null);
        } else {
            g2d.setColor(new Color(4, 6, 18));
            g2d.fillRect(0, 0, w, h);
        }

        boolean streakMode = (feverActive && gameState == State.PLAYING) || gameState == State.GACHA_ANIM;
        for (int i = 0; i < starX.length; i++) {
            g2d.setColor(streakMode ? new Color(180, 235, 255, 140) : new Color(255, 255, 255, 95));
            int len = streakMode ? (int) (starSpd[i] * 5) : 2;
            g2d.fillRect((int) starX[i], (int) starY[i], 2, Math.max(2, len));
        }

        int dx = 0, dy = 0;
        if ((gameState == State.PLAYING || gameState == State.GACHA_ANIM) && shakeTimer > 0) {
            dx = (int) (Math.random() * 12 - 6);
            dy = (int) (Math.random() * 12 - 6);
            g2d.translate(dx, dy);
        }

        switch (gameState) {
            case MENU -> drawMenu(g2d, w);
            case INPUT_NAME -> drawInputName(g2d, w);
            case LEVEL_SELECT -> drawLevelSelect(g2d, w);
            case STORY_INTRO, STORY_OUTRO -> drawStoryCutscene(g2d, w, h);
            case UPGRADE_SHOP -> drawUpgradeShop(g2d, w);
            case GACHA -> drawGacha(g2d, w);
            case GACHA_ANIM -> drawGachaAnim(g2d, w, h);
            case ACHIEVEMENTS -> drawAchievements(g2d, w);
            case SETTINGS -> drawSettings(g2d, w);
            case PLAYING -> drawPlaying(g2d, w, h);
            case CHIP_SELECT -> { drawPlaying(g2d, w, h); drawChipSelectOverlay(g2d, w, h); }
            case PAUSED -> { drawPlaying(g2d, w, h); drawPauseOverlay(g2d, w, h); }
            case LEVEL_TRANSITION -> drawTransition(g2d, w);
            case GAMEOVER -> drawGameOver(g2d, w);
            case WIN -> drawWin(g2d, w);
        }

        if ((gameState == State.PLAYING || gameState == State.GACHA_ANIM) && shakeTimer > 0) g2d.translate(-dx, -dy);

        // 頂部滑入式成就解鎖橫幅
        if (toastTimer > 0) {
            int ty = (toastTimer > 195) ? (210 - toastTimer) * 4 - 48 : (toastTimer < 15 ? toastTimer * 4 - 48 : 12);
            drawCard(g2d, 22, ty, w - 44, 54, Color.YELLOW);
            g2d.setColor(Color.YELLOW);
            g2d.setFont(FONT_BTN_SM);
            g2d.drawString(toastTitle, 36, ty + 22);
            g2d.setColor(Color.WHITE);
            g2d.setFont(FONT_SMALL);
            g2d.drawString(toastSub, 36, ty + 42);
        }

        drawMuteButton(g2d);
    }

    private void drawCenteredString(Graphics2D g, String text, int w, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, (w - fm.stringWidth(text)) / 2, y);
    }

    private void drawCard(Graphics2D g, int x, int y, int w, int h, Color border) {
        g.setColor(new Color(8, 12, 26, 212));
        g.fillRoundRect(x, y, w, h, 14, 14);
        g.setColor(border);
        g.drawRoundRect(x, y, w, h, 14, 14);
    }

    private void drawStyledButton(Graphics2D g, Rectangle r, boolean hover, Color fillHover, Color border, Color textCol, String label, Font font) {
        g.setColor(hover ? fillHover : new Color(12, 16, 32, 220));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        g.setColor(hover ? Color.WHITE : border);
        g.setStroke(new BasicStroke(hover ? 2.2f : 1.5f));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        g.setStroke(new BasicStroke(1f));
        g.setFont(font);
        g.setColor(textCol);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(label, r.x + (r.width - fm.stringWidth(label)) / 2, r.y + (r.height + fm.getAscent() - fm.getDescent()) / 2);
    }

    private void drawMuteButton(Graphics2D g) {
        g.setColor(new Color(10, 15, 28, 200));
        g.fillRoundRect(btnMute.x, btnMute.y, btnMute.width, btnMute.height, 8, 8);
        g.setColor(sound.isMuted() ? Color.RED : Color.CYAN);
        g.drawRoundRect(btnMute.x, btnMute.y, btnMute.width, btnMute.height, 8, 8);
        g.setFont(FONT_HUD);
        g.setColor(sound.isMuted() ? Color.RED : Color.WHITE);
        g.drawString(sound.isMuted() ? "X" : "♪", btnMute.x + 12, btnMute.y + 21);
    }

    private void drawMenu(Graphics2D g, int w) {
        drawCard(g, 22, 56, w - 44, 204, new Color(0, 210, 255, 180));
        g.setFont(FONT_TITLE);
        g.setColor(new Color(0, 230, 255));
        drawCenteredString(g, "邊緣人的彈幕生存", w, 120);

        g.setFont(FONT_BTN);
        g.setColor((uiTicks / 24) % 2 == 0 ? Color.YELLOW : Color.WHITE);
        drawCenteredString(g, "按 [ ENTER ] 登入星際機庫", w, 168);

        g.setFont(FONT_SMALL);
        g.setColor(new Color(185, 210, 235));
        drawCenteredString(g, "雙篇章12話反轉劇情｜12位專屬Boss｜12款戰機", w, 204);
        drawCenteredString(g, "[F]自動開火｜[C]滑鼠操控｜[X]瞬移｜[Q]大招｜[Shift]慢速", w, 230);

        drawCard(g, 34, 284, w - 68, 275, new Color(255, 215, 0, 160));
        g.setFont(FONT_SUBTITLE);
        g.setColor(Color.YELLOW);
        drawCenteredString(g, "殿堂英雄榜", w, 326);

        g.setFont(FONT_BODY);
        if (leaderboard.isEmpty()) {
            g.setColor(Color.GRAY);
            drawCenteredString(g, "目前無人達成紀錄...", w, 398);
        } else {
            for (int i = 0; i < leaderboard.size(); i++) {
                Record r = leaderboard.get(i);
                g.setColor(i == 0 ? Color.CYAN : (i == 1 ? Color.YELLOW : Color.WHITE));
                g.drawString("Top " + (i + 1) + ".  " + r.name, 70, 372 + i * 36);
                g.drawString(String.valueOf(r.score), 275, 372 + i * 36);
            }
        }
    }

    private void drawInputName(Graphics2D g, int w) {
        drawCard(g, 35, 150, w - 70, 290, Color.CYAN);
        g.setColor(Color.CYAN);
        g.setFont(FONT_SUBTITLE);
        drawCenteredString(g, "請輸入你的特工代號", w, 210);
        g.setColor(new Color(20, 28, 48));
        g.fillRoundRect(75, 250, 270, 52, 10, 10);
        g.setColor(Color.WHITE);
        g.drawRoundRect(75, 250, 270, 52, 10, 10);
        g.setColor(Color.YELLOW);
        g.setFont(FONT_INPUT);
        String cursor = (System.currentTimeMillis() % 1000 < 500) ? "_" : "";
        g.drawString(playerName + cursor, 92, 286);
        g.setColor(new Color(185, 200, 220));
        g.setFont(FONT_BODY);
        drawCenteredString(g, "僅限英數，新特工贈送 500 抽卡代幣！", w, 345);
        g.setColor(Color.YELLOW);
        drawCenteredString(g, "輸入完成請按 [ ENTER ]", w, 385);
    }

    private void drawLevelSelect(Graphics2D g, int w) {
        drawCard(g, 20, 12, w - 40, 112, getRarityColor(SKIN_RARITY[currentSkin], uiTicks));
        g.setColor(Color.YELLOW);
        g.setFont(FONT_BTN);
        g.drawString("特工: " + playerName + "   |   代幣: " + coins, 34, 40);

        g.setColor(getRarityColor(SKIN_RARITY[currentSkin], uiTicks));
        g.setFont(FONT_BTN_SM);
        g.drawString("[" + RARITY_LABELS[SKIN_RARITY[currentSkin]] + "] " + SKIN_NAMES[currentSkin] + " LV." + skinLevels[currentSkin], 34, 66);

        g.setColor(new Color(180, 205, 230));
        g.setFont(FONT_SMALL);
        g.drawString(SKIN_PERKS[currentSkin], 34, 88);
        g.setColor(Color.GRAY);
        g.drawString("[ESC] 切換帳號 | 自動開火:" + (autoFire ? "開" : "關") + " | 滑鼠:" + (mouseFollow ? "開" : "關"), 34, 110);

        if (assets.skinSprites[currentSkin] != null) g.drawImage(assets.skinSprites[currentSkin], w - 90, 28, 56, 56, null);

        // 難度模式切換列
        for (int d = 0; d < 3; d++) {
            Rectangle r = btnDiff[d];
            boolean sel = (difficulty == d);
            g.setColor(sel ? new Color(DIFF_COLORS[d].getRed() / 3, DIFF_COLORS[d].getGreen() / 3, DIFF_COLORS[d].getBlue() / 3, 235) : new Color(14, 18, 32, 200));
            g.fillRoundRect(r.x, r.y, r.width, r.height, 9, 9);
            g.setColor(sel ? DIFF_COLORS[d] : Color.DARK_GRAY);
            g.setStroke(new BasicStroke(sel ? 2.2f : 1.2f));
            g.drawRoundRect(r.x, r.y, r.width, r.height, 9, 9);
            g.setStroke(new BasicStroke(1f));
            g.setFont(FONT_HUD);
            g.setColor(sel ? Color.WHITE : Color.GRAY);
            String lbl = (sel ? "● " : "") + DIFF_NAMES[d];
            FontMetrics fm = g.getFontMetrics();
            g.drawString(lbl, r.x + (r.width - fm.stringWidth(lbl)) / 2, r.y + 19);
        }

        // 第一篇章 / 第二篇章 分頁切換列
        Color[] actCols = {new Color(80, 215, 255), new Color(255, 110, 175)};
        for (int a = 0; a < 2; a++) {
            Rectangle r = btnActs[a];
            boolean sel = (selectedAct == a);
            g.setColor(sel ? new Color(actCols[a].getRed() / 4, actCols[a].getGreen() / 4, actCols[a].getBlue() / 4, 240) : new Color(12, 16, 30, 195));
            g.fillRoundRect(r.x, r.y, r.width, r.height, 9, 9);
            g.setColor(sel ? actCols[a] : Color.DARK_GRAY);
            g.setStroke(new BasicStroke(sel ? 2.2f : 1.2f));
            g.drawRoundRect(r.x, r.y, r.width, r.height, 9, 9);
            g.setStroke(new BasicStroke(1f));
            g.setFont(FONT_HUD);
            g.setColor(sel ? Color.WHITE : Color.GRAY);
            String title = StoryData.ACT_TITLES[a];
            FontMetrics fm = g.getFontMetrics();
            g.drawString(title, r.x + (r.width - fm.stringWidth(title)) / 2, r.y + 20);
        }

        // 當前篇章的 6 話關卡（2×3 網格，附通關評級 S/A/B 徽章）
        int baseIdx = selectedAct * StoryData.ACT1_CHAPTERS;
        for (int i = 0; i < StoryData.ACT1_CHAPTERS; i++) {
            int chIdx = baseIdx + i;
            StoryData.ChapterInfo ch = StoryData.CHAPTERS[chIdx];
            Rectangle r = btnChapters[i];
            boolean hover = (hoverChapter == i);
            g.setColor(hover ? new Color(ch.themeColor.getRed() / 4, ch.themeColor.getGreen() / 4, ch.themeColor.getBlue() / 4, 235) : new Color(12, 16, 32, 215));
            g.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
            g.setColor(hover ? Color.WHITE : ch.themeColor);
            g.setStroke(new BasicStroke(hover ? 2.2f : 1.5f));
            g.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);
            g.setStroke(new BasicStroke(1f));

            g.setFont(FONT_BTN_SM);
            g.setColor(Color.WHITE);
            g.drawString(ch.shortTitle, r.x + 10, r.y + 23);

            int rk = chapterRanks[chIdx];
            if (rk > 0) {
                g.setFont(FONT_BTN);
                g.setColor(rankColor(rk));
                g.drawString(rankLetter(rk), r.x + r.width - 22, r.y + 24);
            }

            g.setFont(FONT_SMALL);
            g.setColor(ch.themeColor);
            String sub = ch.diffTag + "｜" + ch.bossTitle;
            if (sub.length() > 13) sub = sub.substring(0, 13);
            g.drawString(sub, r.x + 10, r.y + 45);
        }

        drawStyledButton(g, btnEndless, hoverEndless, new Color(85, 20, 120), new Color(230, 110, 255), Color.WHITE, "無盡模式：深淵挑戰（輪戰6大Boss＋肉鴿強化）", FONT_BTN_SM);
        drawStyledButton(g, btnGoGacha, hoverGoGacha, new Color(135, 90, 10), Color.ORANGE, Color.YELLOW, "★ 星魂戰機抽卡機 ★", FONT_BTN_SM);
        drawStyledButton(g, btnGoUpgrade, hoverGoUpgrade, new Color(10, 85, 110), Color.CYAN, Color.CYAN, "基地科技升級中心", FONT_BTN_SM);

        int achCount = 0;
        for (boolean u : achUnlocked) if (u) achCount++;
        drawStyledButton(g, btnGoAch, hoverGoAch, new Color(95, 75, 15), Color.YELLOW, Color.WHITE, "成就榮譽館 (" + achCount + "/8)", FONT_BTN_SM);
        drawStyledButton(g, btnGoSettings, hoverGoSettings, new Color(45, 58, 82), Color.LIGHT_GRAY, Color.WHITE, "音量與操控設定", FONT_BTN_SM);

        g.setFont(FONT_SMALL);
        g.setColor(actCols[selectedAct]);
        drawCenteredString(g, StoryData.ACT_SUBTITLES[selectedAct] + "｜" + DIFF_NAMES[difficulty], w, 560);
    }

    // 成就榮譽館畫面
    private void drawAchievements(Graphics2D g, int w) {
        drawCard(g, 18, 14, w - 36, 70, Color.YELLOW);
        g.setColor(Color.YELLOW);
        g.setFont(FONT_SUBTITLE);
        drawCenteredString(g, "★ 特工成就榮譽館 ★", w, 46);
        g.setColor(Color.WHITE);
        g.setFont(FONT_SMALL);
        drawCenteredString(g, "達成條件自動發放獎勵代幣（目前代幣：" + coins + "）", w, 72);

        for (int i = 0; i < ProgressionData.ACHIEVEMENTS.length; i++) {
            ProgressionData.AchievementDef a = ProgressionData.ACHIEVEMENTS[i];
            boolean done = achUnlocked[i];
            int y = 96 + i * 60;
            g.setColor(done ? new Color(20, 62, 42, 225) : new Color(12, 16, 30, 210));
            g.fillRoundRect(20, y, w - 40, 52, 10, 10);
            g.setColor(done ? Color.YELLOW : Color.DARK_GRAY);
            g.drawRoundRect(20, y, w - 40, 52, 10, 10);

            g.setFont(FONT_BTN_SM);
            g.setColor(done ? Color.YELLOW : Color.LIGHT_GRAY);
            g.drawString((done ? "✔ " : "○ ") + a.title, 34, y + 22);

            g.setFont(FONT_SMALL);
            g.setColor(done ? Color.WHITE : Color.GRAY);
            g.drawString(a.desc, 34, y + 42);

            g.setFont(FONT_HUD);
            g.setColor(done ? Color.GREEN : Color.ORANGE);
            g.drawString(done ? "已領取" : ("+" + a.rewardCoins + "幣"), w - 82, y + 32);
        }

        drawStyledButton(g, btnAchBack, false, new Color(55, 65, 85), Color.WHITE, Color.WHITE, "返回選關大廳", FONT_BTN_SM);
    }

    // 獨立音量拉桿 & 操控設定畫面
    private void drawSettings(Graphics2D g, int w) {
        drawCard(g, 24, 30, w - 48, 535, Color.CYAN);
        g.setColor(Color.CYAN);
        g.setFont(FONT_SUBTITLE);
        drawCenteredString(g, "音量與操控設定", w, 78);

        // BGM 音量條
        g.setColor(Color.WHITE);
        g.setFont(FONT_BTN_SM);
        g.drawString("背景音樂音量 (BGM): " + Math.round(sound.getBgmVolume() * 100) + "%", 60, 182);
        drawSlider(g, sliderBgm, sound.getBgmVolume(), Color.CYAN);

        // SFX 音量條
        g.setColor(Color.WHITE);
        g.setFont(FONT_BTN_SM);
        g.drawString("戰鬥音效音量 (SFX): " + Math.round(sound.getSfxVolume() * 100) + "%", 60, 262);
        drawSlider(g, sliderSfx, sound.getSfxVolume(), Color.ORANGE);

        // 自動開火切換
        drawStyledButton(g, btnToggleAuto, autoFire, new Color(20, 85, 55), autoFire ? Color.GREEN : Color.GRAY, Color.WHITE,
            "自動連續開火 [F]：" + (autoFire ? "開啟 (ON)" : "關閉 (OFF)"), FONT_BTN_SM);

        // 滑鼠跟隨操控切換
        drawStyledButton(g, btnToggleMouse, mouseFollow, new Color(20, 65, 110), mouseFollow ? Color.CYAN : Color.GRAY, Color.WHITE,
            "滑鼠跟隨移動 [C]：" + (mouseFollow ? "開啟 (ON)" : "關閉 (OFF)"), FONT_BTN_SM);

        g.setFont(FONT_SMALL);
        g.setColor(new Color(180, 200, 225));
        drawCenteredString(g, "開啟滑鼠跟隨時，移動滑鼠即可流暢閃彈，右鍵瞬移！", w, 474);

        drawStyledButton(g, btnSettingsBack, false, new Color(55, 65, 85), Color.WHITE, Color.WHITE, "儲存並返回", FONT_BTN_SM);
    }

    private void drawSlider(Graphics2D g, Rectangle r, float val, Color fill) {
        g.setColor(new Color(25, 32, 52));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 11, 11);
        int fw = (int) (r.width * val);
        g.setColor(fill);
        g.fillRoundRect(r.x, r.y, fw, r.height, 11, 11);
        g.setColor(Color.WHITE);
        g.drawRoundRect(r.x, r.y, r.width, r.height, 11, 11);
        int kx = r.x + fw;
        g.fillOval(kx - 9, r.y - 2, 18, 26);
    }

    // 局內肉鴿三選一強化卡片疊層
    private void drawChipSelectOverlay(Graphics2D g, int w, int h) {
        g.setColor(new Color(2, 6, 18, 198));
        g.fillRect(0, 0, w, h);

        g.setFont(FONT_TITLE);
        g.setColor(Color.YELLOW);
        drawCenteredString(g, "★ 戰術晶片三選一 ★", w, 92);
        g.setFont(FONT_SMALL);
        g.setColor(Color.CYAN);
        drawCenteredString(g, "點擊卡片或按鍵盤 [1] [2] [3] 立即武裝本局強化！", w, 128);

        for (int i = 0; i < 3; i++) {
            ProgressionData.ChipDef chip = ProgressionData.CHIPS[offeredChips[i]];
            Rectangle r = btnChipCards[i];
            boolean hover = (hoverChip == i);
            g.setColor(hover ? new Color(chip.color.getRed() / 4, chip.color.getGreen() / 4, chip.color.getBlue() / 4, 240) : new Color(14, 18, 36, 232));
            g.fillRoundRect(r.x, r.y, r.width, r.height, 14, 14);
            g.setColor(hover ? Color.WHITE : chip.color);
            g.setStroke(new BasicStroke(hover ? 3f : 2f));
            g.drawRoundRect(r.x, r.y, r.width, r.height, 14, 14);
            g.setStroke(new BasicStroke(1f));

            // 標籤方塊
            g.setColor(chip.color);
            g.fillRoundRect(r.x + 14, r.y + 18, 56, 30, 8, 8);
            g.setColor(Color.BLACK);
            g.setFont(FONT_BTN_SM);
            g.drawString(chip.tag, r.x + 26, r.y + 38);

            g.setColor(Color.WHITE);
            g.setFont(FONT_SUBTITLE);
            g.drawString("[" + (i + 1) + "] " + chip.name, r.x + 84, r.y + 40);

            int curLvl = chipLevels[chip.id];
            g.setFont(FONT_HUD);
            g.setColor(Color.YELLOW);
            g.drawString("LV." + curLvl + " -> LV." + (curLvl + 1), r.x + r.width - 96, r.y + 38);

            g.setFont(FONT_BODY);
            g.setColor(new Color(210, 225, 245));
            g.drawString(chip.desc, r.x + 18, r.y + 84);
        }
    }

    private void drawStoryCutscene(Graphics2D g, int w, int h) {
        g.setColor(new Color(4, 8, 22, 185));
        g.fillRect(0, 0, w, h);

        StoryData.DialogueLine curLine = (activeStory != null && storyLineIdx < activeStory.length) ? activeStory[storyLineIdx] : null;
        int fx = (curLine != null) ? curLine.fx : StoryData.FX_NONE;

        // 劇情震撼演出震動
        int sx = 0, sy = 0;
        if (storyFxTimer > 0 && (fx == StoryData.FX_ALERT || fx == StoryData.FX_GLITCH)) {
            sx = (int) (Math.random() * 8 - 4);
            sy = (int) (Math.random() * 8 - 4);
            g.translate(sx, sy);
        }

        // 紅屏警報外框（反轉／危機台詞）
        if (fx == StoryData.FX_ALERT) {
            int pulse = (int) (60 + 45 * Math.sin(uiTicks * 0.25));
            g.setColor(new Color(255, 25, 55, pulse));
            g.setStroke(new BasicStroke(8f));
            g.drawRect(4, 4, w - 8, h - 8);
            g.setStroke(new BasicStroke(1f));
        }

        g.setColor(new Color(20, 26, 46, 225));
        g.fillRoundRect(btnStorySkip.x, btnStorySkip.y, btnStorySkip.width, btnStorySkip.height, 8, 8);
        g.setColor(Color.LIGHT_GRAY);
        g.drawRoundRect(btnStorySkip.x, btnStorySkip.y, btnStorySkip.width, btnStorySkip.height, 8, 8);
        g.setFont(FONT_SMALL);
        g.setColor(Color.WHITE);
        g.drawString("跳過 [ESC]", btnStorySkip.x + 17, btnStorySkip.y + 19);

        // 章節標題卡片
        drawCard(g, 20, 68, w - 40, 76, activeStoryColor);
        g.setFont(FONT_BTN);
        g.setColor(activeStoryColor);
        drawCenteredString(g, activeStoryTitle, w, 102);
        g.setFont(FONT_SMALL);
        g.setColor(Color.LIGHT_GRAY);
        drawCenteredString(g, activeStorySub, w, 128);

        // 中央戰機或反派 Boss 全息投影（依講者動態切換，增強代入感！）
        int cx = w / 2, cy = 250;
        int bob = (int) (Math.sin(uiTicks * 0.08) * 6);
        Color holoCol = (curLine != null) ? curLine.speakerColor : activeStoryColor;
        g.setColor(new Color(holoCol.getRed(), holoCol.getGreen(), holoCol.getBlue(), 45));
        g.fillOval(cx - 76, cy - 76, 152, 152);
        g.setColor(holoCol);
        g.drawOval(cx - 76, cy - 76, 152, 152);
        g.setColor(new Color(holoCol.getRed(), holoCol.getGreen(), holoCol.getBlue(), 110));
        g.drawOval(cx - 88, cy - 88, 176, 176);

        boolean enemySpeaking = (curLine != null && ("AET".equals(curLine.avatarTag) || "CMD".equals(curLine.avatarTag)));
        StoryData.ChapterInfo ch = StoryData.getChapter(currentLevel);
        BufferedImage holoImg = (enemySpeaking && ch != null)
            ? assets.getBossSprite(ch.bossVariant, false)
            : assets.skinPreviews[currentSkin];
        if (holoImg != null) g.drawImage(holoImg, cx - holoImg.getWidth() / 2, cy - holoImg.getHeight() / 2 + bob, null);

        // 干擾雜訊掃描線（FX_GLITCH）
        if (fx == StoryData.FX_GLITCH && (storyFxTimer > 0 || uiTicks % 18 < 3)) {
            for (int k = 0; k < 6; k++) {
                int gy = (int) (Math.random() * h);
                g.setColor(k % 2 == 0 ? new Color(0, 255, 255, 110) : new Color(255, 40, 180, 110));
                g.fillRect(0, gy, w, 2 + (k % 3));
            }
        }

        // 底部通訊對話框＋角色專屬徽章頭像
        if (curLine != null) {
            String speaker = curLine.speaker.replace("{NAME}", playerName);
            String fullText = curLine.text.replace("{NAME}", playerName);
            int visibleChars = Math.min(fullText.length(), storyCharTick / 2 + 1);
            String shown = fullText.substring(0, visibleChars);

            drawCard(g, 18, 376, w - 36, 206, curLine.speakerColor);

            // 左上講者名牌
            g.setColor(new Color(14, 20, 38, 245));
            g.fillRoundRect(30, 360, 215, 30, 8, 8);
            g.setColor(curLine.speakerColor);
            g.drawRoundRect(30, 360, 215, 30, 8, 8);
            g.setFont(FONT_BTN_SM);
            g.drawString(speaker, 42, 380);

            // 角色全息徽章方框
            g.setColor(new Color(curLine.speakerColor.getRed() / 5, curLine.speakerColor.getGreen() / 5, curLine.speakerColor.getBlue() / 5, 230));
            g.fillRoundRect(30, 404, 54, 54, 10, 10);
            g.setColor(curLine.speakerColor);
            g.drawRoundRect(30, 404, 54, 54, 10, 10);
            g.setFont(FONT_BTN);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(curLine.avatarTag, 30 + (54 - fm.stringWidth(curLine.avatarTag)) / 2, 437);

            // 對話內文（自動換行）
            g.setFont(FONT_BODY);
            g.setColor(Color.WHITE);
            drawWrappedText(g, shown, 96, 424, w - 126, 26);

            // 進度與操作提示
            g.setFont(FONT_SMALL);
            g.setColor(Color.GRAY);
            g.drawString((storyLineIdx + 1) + " / " + activeStory.length, 32, 566);
            g.setColor((uiTicks / 22) % 2 == 0 ? Color.YELLOW : Color.WHITE);
            String nextHint = (visibleChars < fullText.length()) ? "點擊 / ENTER 顯示全文" : "點擊 / ENTER 繼續 ▶";
            g.drawString(nextHint, w - 178, 566);
        }

        // 覺醒／反轉聖光閃白（FX_FLASH）
        if (fx == StoryData.FX_FLASH && storyFxTimer > 0) {
            int flashA = Math.min(220, storyFxTimer * 7);
            g.setColor(new Color(255, 250, 220, flashA));
            g.fillRect(0, 0, w, h);
        }

        if (sx != 0 || sy != 0) g.translate(-sx, -sy);
    }

    private void drawWrappedText(Graphics2D g, String text, int x, int y, int maxW, int lineH) {
        FontMetrics fm = g.getFontMetrics();
        StringBuilder cur = new StringBuilder();
        int cy = y;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (fm.stringWidth(cur.toString() + c) > maxW) { g.drawString(cur.toString(), x, cy); cy += lineH; cur = new StringBuilder(); }
            cur.append(c);
        }
        if (!cur.isEmpty()) g.drawString(cur.toString(), x, cy);
    }

    private void drawUpgradeShop(Graphics2D g, int w) {
        drawCard(g, 20, 20, w - 40, 102, Color.CYAN);
        g.setColor(Color.CYAN); g.setFont(FONT_TITLE); drawCenteredString(g, "基地科技升級大廳", w, 68);
        g.setColor(Color.YELLOW); g.setFont(FONT_BTN); drawCenteredString(g, "可用研發代幣: " + coins, w, 104);

        drawUpgradeRow(g, btnUpgW, hoverUpgW, Color.ORANGE, "[W] 火力持續 LV." + lvlWeaponTime + " -> " + (8 + lvlWeaponTime * 2) + "秒", lvlWeaponTime);
        drawUpgradeRow(g, btnUpgS, hoverUpgS, Color.YELLOW, "[S] 護盾無敵 LV." + lvlShieldTime + " -> " + (4 + lvlShieldTime) + "秒", lvlShieldTime);
        drawUpgradeRow(g, btnUpgHp, hoverUpgHp, Color.GREEN, "[H] 裝甲生命 LV." + lvlMaxHp + " -> " + (4 + lvlMaxHp) + " 滴", lvlMaxHp);
        drawUpgradeRow(g, btnUpgSpeed, hoverUpgSpeed, Color.WHITE, "[V] 引擎速度 LV." + lvlSpeed + " -> 速度 " + (4 + lvlSpeed), lvlSpeed);
        drawUpgradeRow(g, btnUpgDrone, hoverUpgDrone, Color.CYAN, "[D] 僚機無人機 LV." + lvlDrone + " -> " + (lvlDrone - 1) + " 台", lvlDrone);
        drawStyledButton(g, btnUpgBack, hoverUpgBack, new Color(55, 65, 85), Color.WHITE, Color.WHITE, "返回選關大廳", FONT_BTN_SM);
    }

    private void drawUpgradeRow(Graphics2D g, Rectangle r, boolean hover, Color border, String label, int lvl) {
        g.setColor(hover ? new Color(35, 48, 70, 230) : new Color(12, 16, 30, 215));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);
        g.setColor(hover ? Color.WHITE : border);
        g.drawRoundRect(r.x, r.y, r.width, r.height, 10, 10);
        g.setFont(FONT_BTN_SM); g.setColor(Color.WHITE); g.drawString(label, r.x + 14, r.y + 31);
        String costStr = (lvl >= 5) ? "MAX" : ("$" + getUpgradeCost(lvl));
        g.setColor(lvl >= 5 ? Color.GREEN : (coins >= getUpgradeCost(lvl) ? Color.YELLOW : Color.GRAY));
        g.drawString(costStr, r.x + r.width - 68, r.y + 31);
    }

    private Rectangle getSkinCellRect(int idx) {
        return new Rectangle(20 + (idx % 4) * 97, 158 + (idx / 4) * 116, 90, 108);
    }

    private Rectangle getStorySkinRowRect(int slot) {
        return new Rectangle(20, 158 + slot * 88, PANEL_W - 40, 80);
    }

    private void drawGacha(Graphics2D g, int w) {
        drawCard(g, 18, 12, w - 36, 98, Color.ORANGE);
        g.setColor(Color.ORANGE); g.setFont(FONT_SUBTITLE); drawCenteredString(g, "★ 星魂戰機召喚機庫 (12款) ★", w, 42);
        g.setColor(Color.YELLOW); g.setFont(FONT_BTN_SM); drawCenteredString(g, "代幣: " + coins + "   |   SSR+保底: " + pityCounter + " / 10", w, 68);
        g.setColor(Color.CYAN); g.setFont(FONT_SMALL); drawCenteredString(g, "裝備中：" + SKIN_NAMES[currentSkin] + "（" + SKIN_PERKS[currentSkin] + "）", w, 94);

        // 機庫分頁：抽卡戰機 (8款) / 劇情限定 (4款)
        String[] tabLabels = {"抽卡戰機 (8款)", "★ 劇情限定 (4款)"};
        Color[] tabCols = {Color.ORANGE, new Color(85, 255, 190)};
        for (int t = 0; t < 2; t++) {
            Rectangle r = btnHangarTabs[t];
            boolean sel = (hangarTab == t);
            g.setColor(sel ? new Color(tabCols[t].getRed() / 4, tabCols[t].getGreen() / 4, tabCols[t].getBlue() / 4, 240) : new Color(14, 18, 32, 200));
            g.fillRoundRect(r.x, r.y, r.width, r.height, 9, 9);
            g.setColor(sel ? tabCols[t] : Color.DARK_GRAY);
            g.setStroke(new BasicStroke(sel ? 2.2f : 1.2f));
            g.drawRoundRect(r.x, r.y, r.width, r.height, 9, 9);
            g.setStroke(new BasicStroke(1f));
            g.setFont(FONT_HUD); g.setColor(sel ? Color.WHITE : Color.GRAY);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(tabLabels[t], r.x + (r.width - fm.stringWidth(tabLabels[t])) / 2, r.y + 20);
        }

        if (hangarTab == 0) {
            for (int i = 0; i < GACHA_SKIN_COUNT; i++) {
                Rectangle cell = getSkinCellRect(i);
                Color rarCol = getRarityColor(SKIN_RARITY[i], uiTicks);
                boolean owned = unlockedSkins[i], equipped = (currentSkin == i);
                g.setColor(equipped ? new Color(20, 68, 52, 230) : (owned ? new Color(16, 22, 40, 220) : new Color(10, 12, 20, 200)));
                g.fillRoundRect(cell.x, cell.y, cell.width, cell.height, 10, 10);
                g.setColor(equipped ? Color.GREEN : (owned ? rarCol : Color.DARK_GRAY));
                g.setStroke(new BasicStroke(equipped ? 2.4f : 1.4f));
                g.drawRoundRect(cell.x, cell.y, cell.width, cell.height, 10, 10);
                g.setStroke(new BasicStroke(1f));

                g.setFont(FONT_TINY); g.setColor(owned ? rarCol : Color.GRAY); g.drawString(RARITY_LABELS[SKIN_RARITY[i]], cell.x + 6, cell.y + 14);
                if (owned) { g.setColor(Color.WHITE); g.drawString("LV." + skinLevels[i], cell.x + cell.width - 30, cell.y + 14); }

                BufferedImage sp = assets.skinSprites[i];
                if (sp != null && owned) g.drawImage(sp, cell.x + (cell.width - 48) / 2, cell.y + 18, 48, 48, null);
                else {
                    g.setColor(new Color(45, 50, 70)); g.fillOval(cell.x + 25, cell.y + 22, 40, 40);
                    g.setColor(Color.GRAY); g.setFont(FONT_BTN); g.drawString("?", cell.x + 40, cell.y + 48);
                }
                g.setFont(FONT_SMALL); g.setColor(owned ? Color.WHITE : Color.GRAY);
                String title = owned ? SKIN_NAMES[i] : "未解鎖";
                FontMetrics fm = g.getFontMetrics();
                g.drawString(title, cell.x + (cell.width - fm.stringWidth(title)) / 2, cell.y + 84);
                if (equipped) { g.setFont(FONT_TINY); g.setColor(Color.GREEN); g.drawString("EQUIPPED", cell.x + 17, cell.y + 100); }
            }

            drawCard(g, 18, 396, w - 36, 114, new Color(255, 255, 255, 90));
            g.setFont(FONT_SMALL); g.setColor(Color.CYAN); drawCenteredString(g, gachaResultText, w, 424);
            g.setColor(new Color(200, 215, 235)); drawCenteredString(g, "機率：UR 4%｜SSR 14%｜SR 37%｜R 45%", w, 452);
            g.setColor(Color.YELLOW); drawCenteredString(g, "切換上方「劇情限定」可查看通關專屬戰機！", w, 482);

            drawStyledButton(g, btnDraw1, hoverDraw1, new Color(40, 95, 150), Color.CYAN, Color.WHITE, "單抽召喚 (500)", FONT_BTN_SM);
            drawStyledButton(g, btnDraw10, hoverDraw10, new Color(150, 95, 10), Color.YELLOW, Color.YELLOW, "十連召喚 (4500)", FONT_BTN_SM);
        } else {
            // 劇情專屬限定戰機（無法抽卡，必須看完＆通關指定劇情章節解鎖！）
            for (int s = 0; s < 4; s++) {
                int id = GACHA_SKIN_COUNT + s;
                Rectangle r = getStorySkinRowRect(s);
                Color rarCol = getRarityColor(SKIN_RARITY[id], uiTicks);
                boolean owned = unlockedSkins[id], equipped = (currentSkin == id);

                g.setColor(equipped ? new Color(20, 72, 54, 235) : (owned ? new Color(16, 24, 44, 225) : new Color(12, 14, 24, 210)));
                g.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
                g.setColor(equipped ? Color.GREEN : (owned ? rarCol : Color.DARK_GRAY));
                g.setStroke(new BasicStroke(equipped ? 2.4f : 1.5f));
                g.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);
                g.setStroke(new BasicStroke(1f));

                BufferedImage sp = assets.skinSprites[id];
                if (sp != null && owned) {
                    g.drawImage(sp, r.x + 12, r.y + 12, 56, 56, null);
                } else {
                    g.setColor(new Color(38, 44, 64)); g.fillOval(r.x + 16, r.y + 16, 48, 48);
                    g.setColor(Color.GRAY); g.setFont(FONT_SUBTITLE); g.drawString("?", r.x + 34, r.y + 48);
                }

                g.setFont(FONT_BTN_SM);
                g.setColor(owned ? rarCol : Color.LIGHT_GRAY);
                String tag = "[" + RARITY_LABELS[SKIN_RARITY[id]] + "] ";
                g.drawString(tag + (owned ? (SKIN_NAMES[id] + " LV." + skinLevels[id]) : "？？？（劇情限定機體）"), r.x + 80, r.y + 26);

                g.setFont(FONT_SMALL);
                if (owned) {
                    g.setColor(Color.WHITE);
                    g.drawString(SKIN_PERKS[id], r.x + 80, r.y + 49);
                    g.setColor(equipped ? Color.GREEN : Color.YELLOW);
                    g.drawString(equipped ? "● 目前裝備中" : "點擊即可裝備出擊！", r.x + 80, r.y + 69);
                } else {
                    g.setColor(Color.ORANGE);
                    g.drawString("解鎖條件：" + STORY_UNLOCK_REQ[s], r.x + 80, r.y + 52);
                    g.setColor(Color.GRAY);
                    g.drawString("※ 非賣品，無法透過扭蛋抽取", r.x + 80, r.y + 70);
                }
            }
            g.setFont(FONT_SMALL); g.setColor(new Color(85, 255, 190));
            drawCenteredString(g, "完成雙篇章關鍵劇情即可永久解鎖強力專屬戰機！", w, 542);
        }

        drawStyledButton(g, btnGachaBack, hoverGachaBack, new Color(55, 65, 85), Color.WHITE, Color.WHITE, "返回選關大廳", FONT_BTN_SM);
    }

    private void drawGachaAnim(Graphics2D g, int w, int h) {
        Color rarCol = getRarityColor(gachaBestRarity, uiTicks);
        if (gachaAnimTick < 54) {
            double p = gachaAnimTick / 54.0;
            double mx = w * (1.05 - 0.55 * p), my = h * (-0.05 + 0.53 * p);
            g.setStroke(new BasicStroke(10f));
            g.setColor(new Color(rarCol.getRed(), rarCol.getGreen(), rarCol.getBlue(), 130));
            g.drawLine((int) (mx + 90), (int) (my - 135), (int) mx, (int) my);
            g.setStroke(new BasicStroke(4f)); g.setColor(Color.WHITE);
            g.drawLine((int) (mx + 50), (int) (my - 75), (int) mx, (int) my);
            g.setStroke(new BasicStroke(1f));
            int r = 18 + (int) (p * 18);
            g.setColor(new Color(rarCol.getRed(), rarCol.getGreen(), rarCol.getBlue(), 110));
            g.fillOval((int) mx - r, (int) my - r, r * 2, r * 2);
            g.setColor(Color.WHITE); g.fillOval((int) mx - r / 2, (int) my - r / 2, r, r);
            g.setFont(FONT_SMALL); g.setColor(Color.GRAY); drawCenteredString(g, "點擊畫面或按空白鍵可跳過動畫", w, h - 36);
        } else {
            if (gachaAnimTick < 76) {
                int flashA = (int) (230 * (1.0 - (gachaAnimTick - 54) / 22.0));
                g.setColor(new Color(255, 255, 255, Math.max(0, Math.min(255, flashA))));
                g.fillRect(0, 0, w, h);
            }
            if (gachaAnimTick >= 68) {
                if (pullResults.size() == 1) drawSinglePullReveal(g, w, h, pullResults.get(0));
                else drawTenPullReveal(g, w, h);
            }
        }
        for (Shockwave sw : shockwaves) sw.draw(g);
        for (Particle pt : particles) pt.draw(g);
    }

    private void drawSinglePullReveal(Graphics2D g, int w, int h, PullOutcome out) {
        Color col = getRarityColor(out.rarity, uiTicks);
        int cx = w / 2, cy = h / 2 - 40;
        for (int i = 0; i < 12; i++) {
            double ang = (uiTicks * 0.025) + i * (Math.PI / 6.0);
            g.setColor(new Color(col.getRed(), col.getGreen(), col.getBlue(), 50));
            g.setStroke(new BasicStroke(14f));
            g.drawLine(cx, cy, cx + (int) (Math.cos(ang) * 260), cy + (int) (Math.sin(ang) * 260));
        }
        g.setStroke(new BasicStroke(1f));
        drawCard(g, 55, 115, w - 110, 390, col);
        g.setStroke(new BasicStroke(3f)); g.setColor(col); g.drawRoundRect(55, 115, w - 110, 390, 14, 14); g.setStroke(new BasicStroke(1f));
        g.setFont(FONT_TITLE); g.setColor(col); drawCenteredString(g, "★ " + RARITY_LABELS[out.rarity] + " ★", w, 165);
        BufferedImage prev = assets.skinPreviews[out.skinId];
        int bob = (int) (Math.sin(uiTicks * 0.1) * 6);
        if (prev != null) g.drawImage(prev, cx - prev.getWidth() / 2, cy - prev.getHeight() / 2 + 12 + bob, null);
        g.setFont(FONT_SUBTITLE); g.setColor(Color.WHITE); drawCenteredString(g, SKIN_NAMES[out.skinId], w, 385);
        g.setFont(FONT_SMALL); g.setColor(Color.CYAN); drawCenteredString(g, SKIN_PERKS[out.skinId], w, 415);
        g.setFont(FONT_BTN_SM);
        if (out.isNew) { g.setColor(Color.YELLOW); drawCenteredString(g, "✦ NEW！解鎖全新戰機！ ✦", w, 452); }
        else if (out.refunded) { g.setColor(Color.ORANGE); drawCenteredString(g, "已滿級！轉換退還代幣", w, 452); }
        else { g.setColor(Color.GREEN); drawCenteredString(g, "突破成功！戰機升至 LV." + out.newLevel, w, 452); }
        g.setFont(FONT_BODY); g.setColor((uiTicks / 24) % 2 == 0 ? Color.WHITE : Color.YELLOW);
        drawCenteredString(g, "點擊任意處或按 [ENTER] 返回機庫", w, 558);
    }

    private void drawTenPullReveal(Graphics2D g, int w, int h) {
        g.setFont(FONT_SUBTITLE); g.setColor(getRarityColor(gachaBestRarity, uiTicks));
        drawCenteredString(g, "★ 十連星魂召喚結果 ★", w, 56);
        int revealed = Math.min(pullResults.size(), Math.max(1, (gachaAnimTick - 64) / 4));
        for (int i = 0; i < revealed; i++) {
            PullOutcome out = pullResults.get(i);
            int x = 22 + (i % 2) * 194, y = 78 + (i / 2) * 96;
            Color c = getRarityColor(out.rarity, uiTicks);
            g.setColor(new Color(14, 18, 34, 230)); g.fillRoundRect(x, y, 182, 86, 10, 10);
            g.setColor(c); g.setStroke(new BasicStroke(out.rarity >= 2 ? 2.5f : 1.4f)); g.drawRoundRect(x, y, 182, 86, 10, 10); g.setStroke(new BasicStroke(1f));
            BufferedImage sp = assets.skinSprites[out.skinId];
            if (sp != null) g.drawImage(sp, x + 8, y + 17, 52, 52, null);
            g.setFont(FONT_HUD); g.setColor(c); g.drawString("[" + RARITY_LABELS[out.rarity] + "] " + SKIN_NAMES[out.skinId], x + 66, y + 32);
            g.setFont(FONT_SMALL);
            if (out.isNew) { g.setColor(Color.YELLOW); g.drawString("NEW! 解鎖", x + 66, y + 54); }
            else if (out.refunded) { g.setColor(Color.ORANGE); g.drawString("滿級退幣", x + 66, y + 54); }
            else { g.setColor(Color.GREEN); g.drawString("突破 LV." + out.newLevel, x + 66, y + 54); }
        }
        if (revealed >= pullResults.size()) {
            g.setFont(FONT_BODY); g.setColor((uiTicks / 24) % 2 == 0 ? Color.WHITE : Color.YELLOW);
            drawCenteredString(g, "點擊任意處或按 [ENTER] 返回機庫", w, h - 42);
        }
    }

    private void drawPlaying(Graphics2D g, int w, int h) {
        if (feverActive) {
            Color fc = getRainbowColor(uiTicks * 8);
            g.setColor(new Color(fc.getRed(), fc.getGreen(), fc.getBlue(), 95));
            g.setStroke(new BasicStroke(6f));
            g.drawRect(3, 3, w - 6, h - 6);
            g.setStroke(new BasicStroke(1f));
        }

        // 重力黑洞漩渦繪製（v7 / v11 Boss 專屬）
        if (boss != null && boss.vortexTimer > 0) {
            int vx = (int) boss.vortexX, vy = (int) boss.vortexY;
            for (int r = 18; r <= 78; r += 15) {
                int rot = (uiTicks * 5 + r * 3) % 360;
                g.setColor(new Color(165, 65, 255, Math.max(25, 155 - r)));
                g.setStroke(new BasicStroke(2.5f));
                g.drawArc(vx - r, vy - r, r * 2, r * 2, rot, 240);
            }
            g.setStroke(new BasicStroke(1f));
            g.setColor(new Color(20, 5, 40, 225)); g.fillOval(vx - 16, vy - 16, 32, 32);
            g.setColor(Color.CYAN); g.drawOval(vx - 16, vy - 16, 32, 32);
        }

        // 定時十字星爆地雷繪製（v8 / v11 Boss 專屬）
        for (StarMine m : starMines) {
            int mx = (int) m.x, my = (int) m.y;
            double ratio = (double) m.timer / m.maxTimer;
            int ringR = 12 + (int) (ratio * 34);
            g.setColor(new Color(255, 145, 30, 150));
            g.setStroke(new BasicStroke(2f));
            g.drawOval(mx - ringR, my - ringR, ringR * 2, ringR * 2);
            g.setStroke(new BasicStroke(1f));
            g.setColor((m.timer / 4) % 2 == 0 ? Color.RED : Color.YELLOW);
            g.fillOval(mx - 8, my - 8, 16, 16);
            g.setColor(Color.WHITE);
            g.fillOval(mx - 3, my - 3, 6, 6);
        }

        // Boss 垂直 & 橫向殲星雷射預警紅線與發射光束
        if (boss != null && (boss.laserWarnTimer > 0 || boss.laserFireTimer > 0)) {
            Rectangle[] rects = getBossLaserRects(h);
            if (boss.laserWarnTimer > 0) {
                int a = (boss.laserWarnTimer / 4) % 2 == 0 ? 115 : 45;
                for (Rectangle r : rects) {
                    g.setColor(new Color(255, 30, 50, a)); g.fillRect(r.x, r.y, r.width, r.height);
                    g.setColor(Color.RED); g.drawLine(r.x + r.width / 2, r.y, r.x + r.width / 2, h);
                }
            } else {
                for (Rectangle r : rects) {
                    g.setColor(new Color(255, 60, 120, 145)); g.fillRect(r.x - 8, r.y, r.width + 16, r.height);
                    g.setColor(new Color(255, 210, 80, 225)); g.fillRect(r.x, r.y, r.width, r.height);
                    g.setColor(Color.WHITE); g.fillRect(r.x + r.width / 4, r.y, r.width / 2, r.height);
                }
            }
        }
        if (boss != null && (boss.hLaserWarnTimer > 0 || boss.hLaserFireTimer > 0)) {
            int ly = (int) boss.hLaserY;
            if (boss.hLaserWarnTimer > 0) {
                int a = (boss.hLaserWarnTimer / 4) % 2 == 0 ? 120 : 45;
                g.setColor(new Color(255, 45, 90, a)); g.fillRect(0, ly - 18, w, 36);
                g.setColor(Color.RED); g.drawLine(0, ly, w, ly);
            } else {
                g.setColor(new Color(255, 60, 150, 145)); g.fillRect(0, ly - 24, w, 48);
                g.setColor(new Color(255, 200, 70, 225)); g.fillRect(0, ly - 16, w, 32);
                g.setColor(Color.WHITE); g.fillRect(0, ly - 8, w, 16);
            }
        }

        for (Shockwave sw : shockwaves) sw.draw(g);
        for (Afterimage ai : afterimages) {
            int alpha = (int) (130.0 * ai.life / ai.maxLife);
            g.setColor(new Color(ai.tint.getRed(), ai.tint.getGreen(), ai.tint.getBlue(), alpha));
            g.fillOval((int) ai.x - 10, (int) ai.y - 10, 40, 40);
        }

        // 玩家子彈繪製在最底層（半透明不遮擋敵機、戰機與敵方彈幕！）
        for (Bullet b : bullets) b.draw(g);
        for (Item item : items) item.draw(g);
        for (Companion cp : companions) cp.draw(g, assets.droneSprite);

        // 玩家戰機
        if (invincTimer == 0 || invincTimer % 8 < 4) {
            int cx = (int) playerX + 10, cy = (int) playerY + 10;
            int flameH = 10 + (uiTicks % 6) * 2 + (feverActive ? 6 : 0);
            Color flameCol = getSkinBulletColor(currentSkin);
            g.setColor(new Color(flameCol.getRed(), flameCol.getGreen(), flameCol.getBlue(), 145));
            g.fillOval(cx - 8, cy + 20, 6, flameH);
            g.fillOval(cx + 2, cy + 20, 6, flameH);

            BufferedImage skin = assets.skinSprites[currentSkin];
            if (skin != null) g.drawImage(skin, cx - skin.getWidth() / 2, cy - skin.getHeight() / 2, null);
            else { g.setColor(Color.RED); g.fillOval((int) playerX, (int) playerY, 20, 20); }

            // 永遠顯示微亮判定核心點（按住 Shift 更加醒目），閃彈位置一目了然！
            int coreA = focusing ? 240 : 145;
            g.setColor(new Color(255, 45, 95, coreA)); g.fillOval(cx - 5, cy - 5, 10, 10);
            g.setColor(new Color(255, 255, 255, Math.min(255, coreA + 40))); g.fillOval(cx - 3, cy - 3, 6, 6);
        }

        if (shieldTimer > 0) {
            int cx = (int) playerX + 10, cy = (int) playerY + 10;
            int pulse = (int) (Math.sin(uiTicks * 0.25) * 3);
            g.setColor(new Color(255, 230, 50, 55)); g.fillOval(cx - 34 - pulse, cy - 34 - pulse, 68 + pulse * 2, 68 + pulse * 2);
            g.setColor(Color.YELLOW); g.setStroke(new BasicStroke(2f)); g.drawOval(cx - 34 - pulse, cy - 34 - pulse, 68 + pulse * 2, 68 + pulse * 2); g.setStroke(new BasicStroke(1f));
        }

        for (Enemy e : enemies) {
            BufferedImage eImg = assets.enemySprites[Math.max(0, Math.min(2, e.type))];
            if (eImg != null) {
                int cx = e.x + 12, cy = e.y + 12;
                g.drawImage(eImg, cx - eImg.getWidth() / 2, cy - eImg.getHeight() / 2, null);
                if (e.hitFlash > 0) { g.setColor(new Color(255, 255, 255, 130)); g.fillOval(cx - 16, cy - 16, 32, 32); }
                e.drawHpBar(g);
            } else e.draw(g);
        }

        if (boss != null) {
            int cx = (int) boss.x + 44, cy = (int) boss.y + 44;

            // v6 高塔追獵者：閃現落點預告虛影
            if (boss.blinkWarnTimer > 0) {
                int tx = (int) boss.blinkTargetX + 44;
                g.setColor(new Color(0, 240, 255, 110));
                g.setStroke(new BasicStroke(2.5f));
                g.drawOval(tx - 42, cy - 42, 84, 84);
                g.setStroke(new BasicStroke(1f));
            }

            // v10 審判長艾琳：鏡像幻影分身繪製
            if (boss.cloneActive) {
                int clCx = (int) boss.cloneX + 44;
                g.setColor(new Color(255, 60, 130, 75));
                g.fillOval(clCx - 54, cy - 54, 108, 108);
                BufferedImage clImg = assets.getBossSprite(boss.variant, false);
                if (clImg != null) {
                    java.awt.Composite oldComp = g.getComposite();
                    g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.52f));
                    g.drawImage(clImg, clCx - clImg.getWidth() / 2, cy - clImg.getHeight() / 2, null);
                    g.setComposite(oldComp);
                }
            }

            // 壓迫感深淵暗影與蠕動觸鬚光環（讓 Boss 看起來極具威脅與生命感）
            double breath = 1.0 + Math.sin(uiTicks * (boss.isEnraged ? 0.16 : 0.08)) * (boss.isEnraged ? 0.065 : 0.038);
            int shadowR = (int) (82 * breath);
            g.setColor(boss.isEnraged ? new Color(110, 0, 22, 130) : new Color(25, 0, 42, 120));
            g.fillOval(cx - shadowR, cy - shadowR, shadowR * 2, shadowR * 2);

            // 暗影蠕動觸鬚環
            for (int t = 0; t < 6; t++) {
                double ang = uiTicks * (boss.isEnraged ? 0.045 : 0.022) + t * (Math.PI / 3.0);
                int tx = cx + (int) (Math.cos(ang) * (66 + Math.sin(uiTicks * 0.1 + t) * 10));
                int ty = cy + (int) (Math.sin(ang) * (54 + Math.cos(uiTicks * 0.1 + t) * 8));
                g.setColor(boss.isEnraged ? new Color(220, 15, 55, 95) : new Color(125, 25, 165, 85));
                g.setStroke(new BasicStroke(3f));
                g.drawLine(cx, cy, tx, ty);
            }
            g.setStroke(new BasicStroke(1f));

            BufferedImage bImg = assets.getBossSprite(boss.variant, boss.hitFlash > 0);
            if (bImg != null) {
                int dw = (int) Math.round(bImg.getWidth() * breath);
                int dh = (int) Math.round(bImg.getHeight() * breath);
                g.drawImage(bImg, cx - dw / 2, cy - dh / 2, dw, dh, null);
            } else {
                boss.draw(g);
            }

            // 狂暴狀態詭異精神低語殘影
            if (boss.isEnraged && (uiTicks % 240) < 42) {
                g.setFont(FONT_BTN_SM);
                g.setColor(new Color(255, 45, 85, 160));
                String wisp = HORROR_WHISPERS[(uiTicks / 240) % HORROR_WHISPERS.length];
                drawCenteredString(g, wisp, w, cy + 88);
            }

            // Ch 5 再生相位護盾光罩
            if (boss.shieldHp > 0) {
                g.setColor(new Color(0, 230, 255, 65)); g.fillOval(cx - 66, cy - 66, 132, 132);
                g.setColor(Color.CYAN); g.setStroke(new BasicStroke(3f)); g.drawOval(cx - 66, cy - 66, 132, 132); g.setStroke(new BasicStroke(1f));
            }

            // Boss 專屬名稱與血條（含護盾條）
            g.setColor(new Color(15, 15, 25, 215)); g.fillRoundRect(118, 56, 280, 16, 8, 8);
            int hpW = Math.max(0, (int) (((double) boss.hp / boss.maxHp) * 276));
            g.setColor(boss.isEnraged ? new Color(255, 45, 70) : new Color(210, 55, 255));
            g.fillRoundRect(120, 58, hpW, 12, 6, 6);
            if (boss.shieldHp > 0 && boss.shieldMaxHp > 0) {
                int shW = Math.max(0, (int) (((double) boss.shieldHp / boss.shieldMaxHp) * 276));
                g.setColor(Color.CYAN);
                g.fillRoundRect(120, 58, shW, 4, 2, 2);
            }
            g.setColor(Color.WHITE); g.drawRoundRect(118, 56, 280, 16, 8, 8);
            g.setFont(FONT_HUD); g.drawString(boss.name, 10, 69);
        }

        for (EnemyBullet eb : enemyBullets) eb.draw(g);
        for (Particle p : particles) p.draw(g);
        for (FloatingText ft : popups) ft.draw(g);

        // 受擊紅光閃爍 & 低血量紅框心跳警示
        if (hitScreenFlash > 0) {
            g.setColor(new Color(255, 20, 40, hitScreenFlash * 9));
            g.fillRect(0, 0, w, h);
        }
        if (playerHp == 1) {
            int pulseA = (int) (75 + 65 * Math.sin(uiTicks * 0.14));
            g.setColor(new Color(255, 20, 40, pulseA));
            g.setStroke(new BasicStroke(10f));
            g.drawRect(5, 5, w - 10, h - 10);
            g.setStroke(new BasicStroke(1f));
        }

        // Boss 壓迫感深淵暗角與狂暴雜訊干擾（心理恐懼氛圍）
        if (boss != null || bossWarningTimer > 0) {
            boolean enraged = (boss != null && boss.isEnraged);
            int borderAlpha = enraged ? (int) (95 + 45 * Math.sin(uiTicks * 0.14)) : 75;
            Color dreadCol = enraged ? new Color(90, 0, 18, borderAlpha) : new Color(12, 0, 24, borderAlpha);
            g.setColor(dreadCol);
            g.setStroke(new BasicStroke(24f));
            g.drawRect(0, 0, w, h);
            g.setStroke(new BasicStroke(1f));

            // 偶發 CRT 訊號雜訊裂紋
            if ((enraged && uiTicks % 45 < 3) || (bossWarningTimer > 0 && uiTicks % 8 < 2)) {
                for (int k = 0; k < 4; k++) {
                    int gy = (int) (Math.random() * h);
                    g.setColor(k % 2 == 0 ? new Color(255, 25, 65, 95) : new Color(180, 255, 255, 70));
                    g.fillRect(0, gy, w, 2);
                }
            }
        }

        if (bossWarningTimer > 0 && (bossWarningTimer / 8) % 2 == 0) {
            g.setColor(new Color(40, 0, 12, 225));
            g.fillRect(0, h / 2 - 58, w, 116);
            g.setColor(new Color(220, 15, 45));
            g.setStroke(new BasicStroke(2.5f));
            g.drawLine(0, h / 2 - 58, w, h / 2 - 58);
            g.drawLine(0, h / 2 + 58, w, h / 2 + 58);
            g.setStroke(new BasicStroke(1f));
            g.setColor(new Color(255, 65, 85)); g.setFont(FONT_SUBTITLE);
            StoryData.ChapterInfo ch = StoryData.getChapter(currentLevel);
            int v = (ch != null) ? ch.bossVariant : (endlessBossWaves % AssetManager.BOSS_COUNT);
            String bTitle = (ch != null) ? ch.bossTitle : ProgressionData.BOSS_NAMES[v];
            drawCenteredString(g, "⚠ 異常深淵反應：" + bTitle + " ⚠", w, h / 2 - 14);
            g.setColor(Color.WHITE); g.setFont(FONT_SMALL);
            drawCenteredString(g, "威脅特性：" + ProgressionData.BOSS_TRAITS[v], w, h / 2 + 14);
            g.setColor(new Color(255, 130, 150)); g.setFont(FONT_SMALL);
            drawCenteredString(g, HORROR_WHISPERS[v % HORROR_WHISPERS.length], w, h / 2 + 40);
        }

        // 頂部 HUD
        g.setColor(new Color(8, 12, 24, 185)); g.fillRoundRect(6, 6, w - 12, 46, 10, 10);
        g.setColor(feverActive ? getRainbowColor(uiTicks * 10) : new Color(0, 200, 255, 100));
        g.drawRoundRect(6, 6, w - 12, 46, 10, 10);

        g.setFont(FONT_HUD);
        g.setColor(playerHp == 1 ? Color.RED : Color.WHITE);
        g.drawString("HP:" + playerHp + "/" + maxHpCapacity, 14, 24);
        g.setColor(Color.YELLOW); g.drawString("Score:" + score, 94, 24);
        g.setColor(Color.ORANGE); g.drawString("幣:" + coins, 14, 43);
        g.setColor(Color.CYAN); g.drawString("擦彈:" + grazeCount, 94, 43);

        String lvText = (currentLevel == StoryData.ENDLESS_LEVEL) ? "Lv.∞" : "Ch." + currentLevel;
        g.setColor(DIFF_COLORS[difficulty]);
        g.drawString(lvText + " | Boss " + killCountForBoss + "/" + targetKillsForBoss, 224, 24);

        if (feverActive) {
            g.setColor(getRainbowColor(uiTicks * 14)); g.drawString("★ FEVER x" + comboCount, 224, 43);
        } else if (comboCount >= 2) {
            g.setColor(Color.YELLOW); g.drawString("COMBO x" + comboCount, 224, 43);
        } else {
            g.setColor(new Color(175, 195, 215));
            g.drawString("AUTO:" + (autoFire ? "ON" : "OFF") + " [F] [P]暫停", 224, 43);
        }

        int uiY = 92;
        g.setFont(FONT_HUD);
        if (powerUpTimer > 0) { g.setColor(Color.ORANGE); g.drawString("火力強化:" + (powerUpTimer / 60 + 1) + "s", 12, uiY); uiY += 16; }
        if (shieldTimer > 0) { g.setColor(Color.YELLOW); g.drawString("無敵護盾:" + (shieldTimer / 60 + 1) + "s", 12, uiY); }

        // 底部大招條 & 瞬移條
        int barY = h - 32;
        g.setColor(new Color(15, 20, 35, 210)); g.fillRoundRect(12, barY, 145, 14, 7, 7);
        g.setColor(energy >= maxEnergy ? Color.YELLOW : Color.CYAN);
        g.fillRoundRect(14, barY + 2, (int) (141.0 * energy / maxEnergy), 10, 5, 5);
        g.setColor(Color.WHITE); g.drawRoundRect(12, barY, 145, 14, 7, 7);
        if (energy >= maxEnergy) { g.setColor(Color.YELLOW); g.drawString("大招就緒 [Q]", 12, barY - 6); }

        g.setColor(new Color(15, 20, 35, 210)); g.fillRoundRect(168, barY, 112, 14, 7, 7);
        int maxDashCd = (int) Math.max(45, 130 * Math.pow(0.72, chipLevels[ProgressionData.CHIP_HASTE]));
        double dashPct = 1.0 - ((double) dashCooldown / maxDashCd);
        g.setColor(dashCooldown <= 0 ? Color.GREEN : new Color(90, 160, 255));
        g.fillRoundRect(170, barY + 2, (int) (108 * Math.max(0, Math.min(1, dashPct))), 10, 5, 5);
        g.setColor(Color.WHITE); g.drawRoundRect(168, barY, 112, 14, 7, 7);
        g.setFont(FONT_TINY); g.drawString(dashCooldown <= 0 ? "DASH [X]" : "DASH CD", 178, barY - 4);
    }

    private void drawPauseOverlay(Graphics2D g, int w, int h) {
        g.setColor(new Color(0, 0, 12, 180)); g.fillRect(0, 0, w, h);
        drawCard(g, 50, h / 2 - 125, w - 100, 250, Color.CYAN);
        g.setColor(Color.CYAN); g.setFont(FONT_TITLE); drawCenteredString(g, "遊戲暫停", w, h / 2 - 64);
        g.setColor(Color.WHITE); g.setFont(FONT_BODY);
        drawCenteredString(g, "按 [P] 或 [ESC] 繼續戰鬥", w, h / 2 - 14);
        drawCenteredString(g, "按 [F] 切換自動開火 (" + (autoFire ? "開" : "關") + ")", w, h / 2 + 18);
        drawCenteredString(g, "按 [C] 切換滑鼠跟隨 (" + (mouseFollow ? "開" : "關") + ")", w, h / 2 + 50);
        g.setColor(Color.YELLOW); drawCenteredString(g, "按 [O] 開啟音量與設定", w, h / 2 + 82);
        g.setColor(Color.ORANGE); drawCenteredString(g, "按 [R] 撤退返回選關大廳", w, h / 2 + 112);
    }

    private void drawTransition(Graphics2D g, int w) {
        drawCard(g, 34, 175, w - 68, 280, Color.CYAN);
        g.setColor(Color.CYAN); g.setFont(FONT_TITLE);
        String title = (currentLevel == StoryData.ACT1_CHAPTERS) ? "第一篇章完結！" : ("第 " + currentLevel + " 話通關！");
        drawCenteredString(g, title, w, 236);
        g.setFont(FONT_SUBTITLE); g.setColor(rankColor(lastClearRank));
        drawCenteredString(g, "通關評級： " + rankLetter(lastClearRank) + " 級 (獎勵 +" + lastClearBonus + " 幣)", w, 286);
        g.setColor(Color.WHITE); g.setFont(FONT_BODY);
        String nextMsg = (currentLevel == StoryData.ACT1_CHAPTERS) ? "即將進入【第二篇章：破曉叛亂】！" : "即將進入戰術晶片強化與下一話...";
        drawCenteredString(g, nextMsg, w, 336);
        g.setColor(Color.DARK_GRAY); g.fillRoundRect(110, 385, 200, 14, 7, 7);
        int prog = Math.max(0, Math.min(200, (int) (200.0 * (150 - transitionTimer) / 150.0)));
        g.setColor(Color.GREEN); g.fillRoundRect(110, 385, prog, 14, 7, 7);
    }

    private void drawGameOver(Graphics2D g, int w) {
        drawCard(g, 36, 145, w - 72, 310, Color.RED);
        g.setColor(new Color(255, 80, 80)); g.setFont(FONT_TITLE); drawCenteredString(g, "GAME OVER", w, 215);
        g.setColor(Color.YELLOW); g.setFont(FONT_SUBTITLE); drawCenteredString(g, "本次分數: " + score, w, 275);
        if (isOnLeaderboard()) { g.setColor(Color.CYAN); drawCenteredString(g, "恭喜登上殿堂英雄榜！", w, 330); }
        g.setColor(Color.WHITE); g.setFont(FONT_BODY); drawCenteredString(g, "按 [R] 鍵返回關卡大廳", w, 405);
    }

    private void drawWin(Graphics2D g, int w) {
        drawCard(g, 36, 145, w - 72, 330, Color.YELLOW);
        g.setColor(Color.YELLOW); g.setFont(FONT_TITLE); drawCenteredString(g, "YOU WIN!", w, 215);
        g.setColor(Color.CYAN); g.setFont(FONT_SUBTITLE); drawCenteredString(g, "破關分數: " + score, w, 275);
        if (isOnLeaderboard()) { g.setColor(Color.GREEN); drawCenteredString(g, "恭喜登上殿堂英雄榜！", w, 330); }
        g.setColor(Color.WHITE); g.setFont(FONT_BODY);
        drawCenteredString(g, "太神啦！雙篇章 12 話劇情完全破關！", w, 385);
        drawCenteredString(g, "按 [R] 鍵返回關卡大廳", w, 425);
    }

    private boolean isOnLeaderboard() {
        for (Record r : leaderboard) if (r.name.equals(playerName) && r.score == score) return true;
        return false;
    }

    // ==========================================
    // 滑鼠事件
    // ==========================================
    @Override
    public void mousePressed(MouseEvent e) {
        Point p = e.getPoint();
        if (btnMute.contains(p)) { sound.toggleMute(); repaint(); return; }

        if (gameState == State.PLAYING && SwingUtilities.isRightMouseButton(e)) { triggerDash(); return; }
        if (gameState == State.GACHA_ANIM) { advanceOrExitGachaAnim(); return; }

        if (gameState == State.CHIP_SELECT) {
            for (int i = 0; i < 3; i++) {
                if (btnChipCards[i].contains(p)) { pickChip(i); return; }
            }
            return;
        }

        if (gameState == State.STORY_INTRO || gameState == State.STORY_OUTRO) {
            if (btnStorySkip.contains(p)) skipStory(); else advanceStory();
            return;
        }

        if (gameState == State.ACHIEVEMENTS) {
            if (btnAchBack.contains(p)) { sound.playSfx("click.wav"); gameState = State.LEVEL_SELECT; repaint(); }
            return;
        }

        if (gameState == State.SETTINGS) {
            if (sliderBgm.contains(p)) { draggingBgm = true; updateSliderFromPoint(p); return; }
            if (sliderSfx.contains(p)) { draggingSfx = true; updateSliderFromPoint(p); sound.playSfx("click.wav"); return; }
            if (btnToggleAuto.contains(p)) { autoFire = !autoFire; sound.playSfx("click.wav"); savePlayerData(); repaint(); return; }
            if (btnToggleMouse.contains(p)) { mouseFollow = !mouseFollow; sound.playSfx("click.wav"); savePlayerData(); repaint(); return; }
            if (btnSettingsBack.contains(p)) { sound.playSfx("click.wav"); savePlayerData(); gameState = settingsReturnState; repaint(); return; }
            return;
        }

        if (gameState == State.LEVEL_SELECT) {
            for (int d = 0; d < 3; d++) {
                if (btnDiff[d].contains(p)) { difficulty = d; sound.playSfx("click.wav"); repaint(); return; }
            }
            for (int a = 0; a < 2; a++) {
                if (btnActs[a].contains(p)) { selectedAct = a; sound.playSfx("click.wav"); repaint(); return; }
            }
            int baseIdx = selectedAct * StoryData.ACT1_CHAPTERS;
            for (int i = 0; i < StoryData.ACT1_CHAPTERS; i++) {
                if (btnChapters[i].contains(p)) { sound.playSfx("click.wav"); startStoryIntro(StoryData.CHAPTERS[baseIdx + i], true); repaint(); return; }
            }
            if (btnEndless.contains(p)) {
                sound.playSfx("click.wav");
                prepareRunState(StoryData.ENDLESS_LEVEL, 42, 2);
                playStageBgm();
                gameState = State.PLAYING; repaint(); return;
            } else if (btnGoGacha.contains(p)) { sound.playSfx("click.wav"); gameState = State.GACHA; repaint(); return; }
            else if (btnGoUpgrade.contains(p)) { sound.playSfx("click.wav"); gameState = State.UPGRADE_SHOP; repaint(); return; }
            else if (btnGoAch.contains(p)) { sound.playSfx("click.wav"); gameState = State.ACHIEVEMENTS; repaint(); return; }
            else if (btnGoSettings.contains(p)) { sound.playSfx("click.wav"); settingsReturnState = State.LEVEL_SELECT; gameState = State.SETTINGS; repaint(); return; }

        } else if (gameState == State.GACHA) {
            for (int t = 0; t < 2; t++) {
                if (btnHangarTabs[t].contains(p)) { hangarTab = t; sound.playSfx("click.wav"); repaint(); return; }
            }
            if (btnGachaBack.contains(p)) { sound.playSfx("click.wav"); gameState = State.LEVEL_SELECT; repaint(); return; }
            if (hangarTab == 0) {
                if (btnDraw1.contains(p)) startGachaPull(1);
                else if (btnDraw10.contains(p)) startGachaPull(10);
                else {
                    for (int i = 0; i < GACHA_SKIN_COUNT; i++) {
                        if (getSkinCellRect(i).contains(p) && unlockedSkins[i]) {
                            sound.playSfx("coin.wav"); currentSkin = i;
                            gachaResultText = "已裝備 [" + RARITY_LABELS[SKIN_RARITY[i]] + "] " + SKIN_NAMES[i] + "！";
                            savePlayerData(); repaint(); break;
                        }
                    }
                }
            } else {
                for (int s = 0; s < 4; s++) {
                    int id = GACHA_SKIN_COUNT + s;
                    if (getStorySkinRowRect(s).contains(p)) {
                        if (unlockedSkins[id]) {
                            sound.playSfx("coin.wav"); currentSkin = id;
                            savePlayerData(); repaint();
                        } else {
                            sound.playSfx("hit.wav");
                        }
                        break;
                    }
                }
            }
        } else if (gameState == State.UPGRADE_SHOP) {
            if (btnUpgW.contains(p) && lvlWeaponTime < 5 && coins >= getUpgradeCost(lvlWeaponTime)) { sound.playSfx("coin.wav"); coins -= getUpgradeCost(lvlWeaponTime); lvlWeaponTime++; savePlayerData(); }
            else if (btnUpgS.contains(p) && lvlShieldTime < 5 && coins >= getUpgradeCost(lvlShieldTime)) { sound.playSfx("coin.wav"); coins -= getUpgradeCost(lvlShieldTime); lvlShieldTime++; savePlayerData(); }
            else if (btnUpgHp.contains(p) && lvlMaxHp < 5 && coins >= getUpgradeCost(lvlMaxHp)) { sound.playSfx("coin.wav"); coins -= getUpgradeCost(lvlMaxHp); lvlMaxHp++; savePlayerData(); }
            else if (btnUpgSpeed.contains(p) && lvlSpeed < 5 && coins >= getUpgradeCost(lvlSpeed)) { sound.playSfx("coin.wav"); coins -= getUpgradeCost(lvlSpeed); lvlSpeed++; savePlayerData(); }
            else if (btnUpgDrone.contains(p) && lvlDrone < 5 && coins >= getUpgradeCost(lvlDrone)) { sound.playSfx("coin.wav"); coins -= getUpgradeCost(lvlDrone); lvlDrone++; savePlayerData(); }
            else if (btnUpgBack.contains(p)) { sound.playSfx("click.wav"); gameState = State.LEVEL_SELECT; }
            repaint();
        }
    }

    private void updateSliderFromPoint(Point p) {
        if (draggingBgm) {
            float v = (float) (p.x - sliderBgm.x) / sliderBgm.width;
            sound.setBgmVolume(v);
            repaint();
        } else if (draggingSfx) {
            float v = (float) (p.x - sliderSfx.x) / sliderSfx.width;
            sound.setSfxVolume(v);
            repaint();
        }
    }

    private void advanceOrExitGachaAnim() {
        if (gachaAnimTick < 54) gachaAnimTick = 53;
        else if (pullResults.size() == 10 && gachaAnimTick < 110) gachaAnimTick = 110;
        else { sound.playSfx("click.wav"); gameState = State.GACHA; }
    }

    private void advanceStory() {
        if (activeStory == null || storyLineIdx >= activeStory.length) { skipStory(); return; }
        String fullText = activeStory[storyLineIdx].text.replace("{NAME}", playerName);
        if (storyCharTick / 2 + 1 < fullText.length()) { storyCharTick = fullText.length() * 2; return; }
        sound.playSfx("click.wav"); storyLineIdx++; storyCharTick = 0;
        if (storyLineIdx >= activeStory.length) skipStory();
        else triggerStoryLineFx();
    }

    private void skipStory() {
        sound.playSfx("click.wav");
        storyFxTimer = 0;
        if (gameState == State.STORY_INTRO) {
            playStageBgm();
            gameState = State.PLAYING;
        } else if (gameState == State.STORY_OUTRO) {
            if (storyOutroLeadsToWin) {
                gameState = State.WIN;
            } else {
                gameState = State.LEVEL_TRANSITION;
                transitionTimer = 140;
            }
        }
        repaint();
    }

    private void prepareRunState(int level, int killsForBoss, int bgIdx) {
        currentLevel = level; targetKillsForBoss = killsForBoss; currentBgIndex = bgIdx;
        maxHpCapacity = 4 + lvlMaxHp + (difficulty == 0 ? 2 : 0);
        basePlayerSpeed = 4 + lvlSpeed;
        playerHp = maxHpCapacity;
        playerX = PANEL_W / 2.0 - 10; playerY = PANEL_H - 130;

        for (int i = 0; i < chipLevels.length; i++) chipLevels[i] = 0;
        midStageChipOffered = false; shotCounter = 0; grazeHealCounter = 0;
        stageHitsTaken = 0; hitScreenFlash = 0;

        energy = 0; weaponLevel = 1; powerUpTimer = 0; shieldTimer = 0;
        score = 0; comboCount = 0; comboTimer = 0; feverActive = false; grazeCount = 0;
        dashCooldown = 0; dashActiveTimer = 0;
        killCountForDrop = 0; killCountForBoss = 0;
        endlessBossWaves = 0; bossWarningTimer = 0; bossWasEnraged = false;
        invincTimer = 0; shakeTimer = 0;
        bullets.clear(); enemies.clear(); items.clear(); enemyBullets.clear(); starMines.clear();
        boss = null; particles.clear(); shockwaves.clear(); afterimages.clear(); popups.clear();
        initCompanions();
        up = false; down = false; left = false; right = false; firing = false; focusing = false;
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        Point p = e.getPoint();
        mouseTargetX = p.x; mouseTargetY = p.y; mouseInside = true;
        if (gameState == State.LEVEL_SELECT) {
            hoverChapter = -1;
            for (int i = 0; i < StoryData.ACT1_CHAPTERS; i++) if (btnChapters[i].contains(p)) hoverChapter = i;
            hoverEndless = btnEndless.contains(p);
            hoverGoGacha = btnGoGacha.contains(p); hoverGoUpgrade = btnGoUpgrade.contains(p);
            hoverGoAch = btnGoAch.contains(p); hoverGoSettings = btnGoSettings.contains(p);
        } else if (gameState == State.CHIP_SELECT) {
            hoverChip = -1;
            for (int i = 0; i < 3; i++) if (btnChipCards[i].contains(p)) hoverChip = i;
        } else if (gameState == State.GACHA) {
            hoverDraw1 = btnDraw1.contains(p); hoverDraw10 = btnDraw10.contains(p); hoverGachaBack = btnGachaBack.contains(p);
        } else if (gameState == State.UPGRADE_SHOP) {
            hoverUpgW = btnUpgW.contains(p); hoverUpgS = btnUpgS.contains(p);
            hoverUpgHp = btnUpgHp.contains(p); hoverUpgSpeed = btnUpgSpeed.contains(p);
            hoverUpgDrone = btnUpgDrone.contains(p); hoverUpgBack = btnUpgBack.contains(p);
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseTargetX = e.getX(); mouseTargetY = e.getY();
        if (gameState == State.SETTINGS && (draggingBgm || draggingSfx)) updateSliderFromPoint(e.getPoint());
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (draggingBgm || draggingSfx) { draggingBgm = false; draggingSfx = false; savePlayerData(); }
    }

    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) { mouseInside = true; }
    @Override public void mouseExited(MouseEvent e) { mouseInside = false; }

    // ==========================================
    // 鍵盤事件
    // ==========================================
    @Override
    public void keyTyped(KeyEvent e) {
        if (gameState == State.INPUT_NAME) {
            char c = e.getKeyChar();
            if (Character.isLetterOrDigit(c) && playerName.length() < 10) { playerName += c; repaint(); }
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_W || key == KeyEvent.VK_UP) up = true;
        if (key == KeyEvent.VK_S || key == KeyEvent.VK_DOWN) down = true;
        if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) left = true;
        if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) right = true;
        if (key == KeyEvent.VK_SPACE) firing = true;
        if (key == KeyEvent.VK_SHIFT) focusing = true;

        if (key == KeyEvent.VK_M && gameState != State.INPUT_NAME) { sound.toggleMute(); repaint(); return; }
        if (key == KeyEvent.VK_F && (gameState == State.PLAYING || gameState == State.PAUSED)) {
            autoFire = !autoFire; sound.playSfx("click.wav");
            addPopup(playerX - 10, playerY - 16, "AUTO FIRE: " + (autoFire ? "ON" : "OFF"), Color.CYAN);
            return;
        }
        if (key == KeyEvent.VK_C && (gameState == State.PLAYING || gameState == State.PAUSED)) {
            mouseFollow = !mouseFollow; sound.playSfx("click.wav");
            addPopup(playerX - 10, playerY - 16, "MOUSE: " + (mouseFollow ? "ON" : "OFF"), Color.CYAN);
            return;
        }

        if (gameState == State.CHIP_SELECT) {
            if (key == KeyEvent.VK_1) pickChip(0);
            else if (key == KeyEvent.VK_2) pickChip(1);
            else if (key == KeyEvent.VK_3) pickChip(2);
            return;
        }
        if (gameState == State.GACHA_ANIM && (key == KeyEvent.VK_SPACE || key == KeyEvent.VK_ENTER || key == KeyEvent.VK_ESCAPE)) {
            advanceOrExitGachaAnim(); return;
        }
        if (gameState == State.STORY_INTRO || gameState == State.STORY_OUTRO) {
            if (key == KeyEvent.VK_ESCAPE) skipStory();
            else if (key == KeyEvent.VK_ENTER || key == KeyEvent.VK_SPACE) advanceStory();
            return;
        }

        if (gameState == State.MENU && key == KeyEvent.VK_ENTER) {
            sound.playSfx("click.wav"); gameState = State.INPUT_NAME;
        } else if (gameState == State.INPUT_NAME) {
            if (key == KeyEvent.VK_BACK_SPACE && !playerName.isEmpty()) { playerName = playerName.substring(0, playerName.length() - 1); repaint(); }
            else if (key == KeyEvent.VK_ENTER && !playerName.isEmpty()) { sound.playSfx("click.wav"); loadPlayerData(); gameState = State.LEVEL_SELECT; repaint(); }
        } else if (gameState == State.LEVEL_SELECT && key == KeyEvent.VK_ESCAPE) {
            gameState = State.MENU; playerName = ""; repaint();
        } else if ((gameState == State.ACHIEVEMENTS || gameState == State.SETTINGS) && key == KeyEvent.VK_ESCAPE) {
            savePlayerData(); gameState = (gameState == State.SETTINGS) ? settingsReturnState : State.LEVEL_SELECT; repaint();
        } else if (gameState == State.PLAYING) {
            if (key == KeyEvent.VK_P || key == KeyEvent.VK_ESCAPE) {
                gameState = State.PAUSED;
                up = false; down = false; left = false; right = false; firing = false; focusing = false;
                repaint(); return;
            }
            if (key == KeyEvent.VK_X) triggerDash();
            if (key == KeyEvent.VK_Q && energy >= maxEnergy) triggerUltimate();
        } else if (gameState == State.PAUSED) {
            if (key == KeyEvent.VK_P || key == KeyEvent.VK_ESCAPE) { gameState = State.PLAYING; repaint(); }
            else if (key == KeyEvent.VK_O) { settingsReturnState = State.PAUSED; gameState = State.SETTINGS; repaint(); }
            else if (key == KeyEvent.VK_R) { sound.stopBgm(); savePlayerData(); gameState = State.LEVEL_SELECT; repaint(); }
        } else if ((gameState == State.GAMEOVER || gameState == State.WIN) && key == KeyEvent.VK_R) {
            gameState = State.LEVEL_SELECT;
        }
    }

    private void triggerUltimate() {
        sound.playSfx("ult.wav");
        shakeTimer = 24;
        shockwaves.add(new Shockwave(playerX + 10, playerY + 10, 420, 18, Color.CYAN, 6f));
        shockwaves.add(new Shockwave(playerX + 10, playerY + 10, 320, 12, Color.WHITE, 3f));
        addPopup(playerX - 24, playerY - 24, "EMP ULTIMATE!", Color.CYAN);

        for (Enemy enemy : enemies) spawnParticles(enemy.x + 12, enemy.y + 12, Color.CYAN, 10);
        score += enemies.size() * 15;
        coins += enemies.size() * Math.max(2, skinLevels[currentSkin] * 2);
        enemies.clear();
        enemyBullets.clear();

        if (boss != null && !boss.entering) {
            int ultDmg = 35 + chipLevels[ProgressionData.CHIP_OVERCHARGE] * 25;
            if (boss.shieldHp > 0) { boss.shieldHp = Math.max(0, boss.shieldHp - ultDmg); }
            else { boss.hp -= ultDmg; }
            boss.hitFlash = 8;
            score += 450;
            spawnParticles((int) boss.x + 44, (int) boss.y + 44, Color.CYAN, 35);
            if (boss.hp <= 0) handleBossDefeated();
        }
        energy = 0;
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_W || key == KeyEvent.VK_UP) up = false;
        if (key == KeyEvent.VK_S || key == KeyEvent.VK_DOWN) down = false;
        if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) left = false;
        if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) right = false;
        if (key == KeyEvent.VK_SPACE) firing = false;
        if (key == KeyEvent.VK_SHIFT) focusing = false;
    }
}

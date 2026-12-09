package core;

import java.awt.Color;

/**
 * 局內肉鴿（Roguelike）三選一強化晶片、成就系統與 6 位 Boss 資料定義
 */
public class ProgressionData {

    public static class ChipDef {
        public final int id;
        public final String tag;
        public final String name;
        public final String desc;
        public final Color color;

        public ChipDef(int id, String tag, String name, String desc, Color color) {
            this.id = id;
            this.tag = tag;
            this.name = name;
            this.desc = desc;
            this.color = color;
        }
    }

    public static final int CHIP_PIERCE     = 0;
    public static final int CHIP_CRIT       = 1;
    public static final int CHIP_GRAZE_HEAL = 2;
    public static final int CHIP_DASH_BOMB  = 3;
    public static final int CHIP_HASTE      = 4;
    public static final int CHIP_OVERCHARGE = 5;
    public static final int CHIP_SEEKER     = 6;
    public static final int CHIP_THORNS     = 7;

    public static final ChipDef[] CHIPS = {
        new ChipDef(CHIP_PIERCE, "貫穿", "貫穿電漿彈", "主砲子彈額外穿透 +1 個敵人", new Color(80, 225, 255)),
        new ChipDef(CHIP_CRIT, "暴擊", "超頻暴擊核", "暴擊率 +22%，暴擊造成雙倍傷害", new Color(255, 215, 50)),
        new ChipDef(CHIP_GRAZE_HEAL, "回復", "擦彈奈米修復", "每累計擦彈 10 次自動回復 1 滴血", new Color(75, 235, 130)),
        new ChipDef(CHIP_DASH_BOMB, "爆破", "瞬移相位炸彈", "瞬移時引爆衝擊波清除周圍敵彈並傷敵", new Color(255, 130, 50)),
        new ChipDef(CHIP_HASTE, "疾速", "量子極速引擎", "射速提升 +15%，瞬移冷卻縮短 30%", new Color(180, 130, 255)),
        new ChipDef(CHIP_OVERCHARGE, "充能", "終焉超載電容", "大招能量獲取 +40%，大招對 Boss 傷 +25", new Color(0, 245, 220)),
        new ChipDef(CHIP_SEEKER, "追蹤", "星光微型飛彈", "每射擊 4 次額外發射自動追蹤星彈", new Color(255, 110, 220)),
        new ChipDef(CHIP_THORNS, "反震", "反應裝甲力場", "受傷或護盾撞擊時清除全場近身敵彈", new Color(255, 85, 95))
    };

    public static class AchievementDef {
        public final int id;
        public final String title;
        public final String desc;
        public final int rewardCoins;

        public AchievementDef(int id, String title, String desc, int rewardCoins) {
            this.id = id;
            this.title = title;
            this.desc = desc;
            this.rewardCoins = rewardCoins;
        }
    }

    public static final int ACH_CLEAR_CH1   = 0;
    public static final int ACH_RANK_S      = 1;
    public static final int ACH_GRAZE_25    = 2;
    public static final int ACH_COMBO_30    = 3;
    public static final int ACH_GACHA_10    = 4;
    public static final int ACH_SKINS_4     = 5;
    public static final int ACH_ENDLESS_30K = 6;
    public static final int ACH_CLEAR_CH6   = 7;

    public static final AchievementDef[] ACHIEVEMENTS = {
        new AchievementDef(ACH_CLEAR_CH1,   "初露鋒芒",   "成功通關第一章：星港啟航",       200),
        new AchievementDef(ACH_RANK_S,      "無傷王牌",   "任一劇情章節達成 S 級通關評價",   400),
        new AchievementDef(ACH_GRAZE_25,    "刀尖舞者",   "單局戰鬥累計擦彈達 25 次",       300),
        new AchievementDef(ACH_COMBO_30,    "連擊狂魔",   "單局達成 30 COMBO 超載連擊",     300),
        new AchievementDef(ACH_GACHA_10,    "星魂召喚師", "累積進行戰機召喚抽卡達 10 次",   500),
        new AchievementDef(ACH_SKINS_4,     "王牌收藏家", "機庫解鎖 4 款以上星魂戰機",      600),
        new AchievementDef(ACH_ENDLESS_30K, "深淵傳說",   "無盡模式單局分數突破 30,000",    600),
        new AchievementDef(ACH_CLEAR_CH6,   "星穹守護者", "通關第二篇章最終第 12 話擊敗主腦", 1000)
    };

    public static final String[] BOSS_NAMES = {
        "軌道防衛核心・偽裝型",
        "幽影躍遷艦",
        "紫晶稜鏡要塞",
        "赤紅殲星砲艦",
        "虛空神盾王座",
        "解放軍旗艦・偽裝主宰",
        "高塔追獵者・處刑核",
        "白銀追獵航母",
        "審判稜鏡衛士",
        "神經干擾殲星艦",
        "審判長旗艦・艾琳",
        "永恆蒼穹・AETHER"
    };

    public static final String[] BOSS_TRAITS = {
        "全向彈幕測試型",
        "召喚護衛無人機",
        "壁面反彈稜鏡彈",
        "紅線預警殲星雷射",
        "再生相位護盾＋反彈彈",
        "雙殲星雷射＋終焉螺旋",
        "高頻閃現突襲＋星爆彈",
        "重力黑洞漩渦牽引",
        "定時十字星爆地雷陣",
        "縱橫十字殲星雷射網",
        "雙翼幻影分身＋神盾",
        "黑洞・地雷・十字雷射全開"
    };
}

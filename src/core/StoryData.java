package core;

import java.awt.Color;

/**
 * 6 大劇情關卡 + 無盡模式的關卡參數與科幻劇情對話庫
 */
public class StoryData {

    public static final int STORY_CHAPTERS = 6;
    public static final int ENDLESS_LEVEL = 7;

    public static class DialogueLine {
        public final String speaker;
        public final Color speakerColor;
        public final String text;

        public DialogueLine(String speaker, Color speakerColor, String text) {
            this.speaker = speaker;
            this.speakerColor = speakerColor;
            this.text = text;
        }
    }

    public static class ChapterInfo {
        public final int level;
        public final String shortTitle;
        public final String fullTitle;
        public final String diffTag;
        public final Color themeColor;
        public final int targetKills;
        public final int bossHp;
        public final int bgIndex;
        public final DialogueLine[] intro;

        public ChapterInfo(int level, String shortTitle, String fullTitle, String diffTag,
                           Color themeColor, int targetKills, int bossHp, int bgIndex, DialogueLine[] intro) {
            this.level = level;
            this.shortTitle = shortTitle;
            this.fullTitle = fullTitle;
            this.diffTag = diffTag;
            this.themeColor = themeColor;
            this.targetKills = targetKills;
            this.bossHp = bossHp;
            this.bgIndex = bgIndex;
            this.intro = intro;
        }
    }

    private static final Color COL_CMD = new Color(90, 225, 255);    // 指揮官艾琳
    private static final Color COL_AI  = new Color(120, 255, 160);   // AI 副官星火
    private static final Color COL_EN  = new Color(255, 85, 120);    // 虛空艦隊
    private static final Color COL_PL  = new Color(255, 225, 80);    // 主角

    public static final ChapterInfo[] CHAPTERS = {
        new ChapterInfo(
            1, "1. 星港啟航", "第一章：星港啟航", "新手",
            new Color(70, 220, 140), 22, 220, 0,
            new DialogueLine[]{
                new DialogueLine("指揮官【艾琳】", COL_CMD, "警報！未知「虛空艦隊」突破近地軌道，主力部隊全數失聯！"),
                new DialogueLine("AI 副官【星火】", COL_AI, "機庫只剩測試型戰機與你一位待命特工，緊急啟動升空程序！"),
                new DialogueLine("特工【{NAME}】", COL_PL, "平時大家都叫我邊緣人……看來今天輪到我來拯救地球了！"),
                new DialogueLine("AI 副官【星火】", COL_AI, "提示：按住空白鍵連射、Shift 慢速閃彈、X 鍵可無敵瞬移！")
            }
        ),
        new ChapterInfo(
            2, "2. 隕石防線", "第二章：小行星防線", "入門",
            new Color(60, 210, 255), 32, 340, 0,
            new DialogueLine[]{
                new DialogueLine("指揮官【艾琳】", COL_CMD, "幹得好！外圍偵察機已清空，但敵軍封鎖了小行星帶航道。"),
                new DialogueLine("AI 副官【星火】", COL_AI, "偵測到高機動「幽影攔截機」，它們會蛇行並發射扇形彈幕！"),
                new DialogueLine("特工【{NAME}】", COL_PL, "剛好測試一下貼近彈幕的「擦彈充能」，準備強行突破！")
            }
        ),
        new ChapterInfo(
            3, "3. 紫晶裂隙", "第三章：紫晶裂隙", "進階",
            new Color(170, 130, 255), 42, 500, 1,
            new DialogueLine[]{
                new DialogueLine("AI 副官【星火】", COL_AI, "已進入紫晶星雲，這裡藏著虛空艦隊的空間躍遷中繼站。"),
                new DialogueLine("虛空先鋒官", COL_EN, "區區一架孤軍戰機也敢闖入裂隙？重裝親衛隊，碾碎他！"),
                new DialogueLine("指揮官【艾琳】", COL_CMD, "注意！緋紅重裝戰機會追蹤鎖定，善用 [E] 鍵反彈致命子彈！")
            }
        ),
        new ChapterInfo(
            4, "4. 赤紅封鎖", "第四章：赤紅封鎖圈", "困難",
            new Color(255, 165, 55), 50, 680, 2,
            new DialogueLine[]{
                new DialogueLine("指揮官【艾琳】", COL_CMD, "躍遷站已被摧毀！但敵軍母艦展開了赤紅星域的全面包圍網！"),
                new DialogueLine("AI 副官【星火】", COL_AI, "敵軍編隊襲擊頻率大幅上升，建議隨時保留 [Q] 終極清場大招。"),
                new DialogueLine("特工【{NAME}】", COL_PL, "越是密集的彈幕，越能點燃 FEVER 超載——放馬過來吧！")
            }
        ),
        new ChapterInfo(
            5, "5. 虛空王座", "第五章：虛空王座外環", "極難",
            new Color(255, 85, 85), 58, 880, 1,
            new DialogueLine[]{
                new DialogueLine("虛空艦隊統帥", COL_EN, "不可思議……你竟能一路殺到旗艦王座前。那就見識真正的絕望吧！"),
                new DialogueLine("AI 副官【星火】", COL_AI, "極度危險！此區重裝菁英機在擊破時會引爆「反擊星爆彈幕」！"),
                new DialogueLine("特工【{NAME}】", COL_PL, "還差最後一步就能直搗核心，別想攔住我！")
            }
        ),
        new ChapterInfo(
            6, "6. 星穹終戰", "最終章：星穹終戰", "終極",
            new Color(255, 80, 220), 65, 1150, 2,
            new DialogueLine[]{
                new DialogueLine("虛空主宰", COL_EN, "渺小的星塵，在吞噬銀河的終焉彈幕面前化為灰燼吧！"),
                new DialogueLine("指揮官【艾琳】", COL_CMD, "全基地已將剩餘能源傳送給你的戰機，這是決定太陽系命運的一戰！"),
                new DialogueLine("特工【{NAME}】", COL_PL, "從今天起，宇宙會記住我的代號——全彈發射，終結這場戰爭！")
            }
        )
    };

    public static final DialogueLine[] VICTORY_EPILOGUE = {
        new DialogueLine("AI 副官【星火】", COL_AI, "目標確認完全瓦解！虛空主宰核心崩潰，所有敵艦正在撤離太陽系！"),
        new DialogueLine("指揮官【艾琳】", COL_CMD, "我們贏了……特工 {NAME}，你以一己之力守護了整片星穹！"),
        new DialogueLine("特工【{NAME}】", COL_PL, "呼……總算可以回機庫好好休息，順便去抽幾發新戰機了。"),
        new DialogueLine("系統獎勵", COL_PL, "★ 全六章劇情通關！額外獲贈 500 榮譽代幣，歡迎挑戰無盡深淵與地獄模式！ ★")
    };

    public static ChapterInfo getChapter(int level) {
        if (level >= 1 && level <= STORY_CHAPTERS) {
            return CHAPTERS[level - 1];
        }
        return null;
    }
}

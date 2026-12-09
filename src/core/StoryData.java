package core;

import java.awt.Color;

/**
 * 雙篇章 12 大劇情關卡 + 無盡深淵：
 * - 第一篇章《孤狼之影》（Ch.1 ~ Ch.6）：看似外星入侵的星穹防衛戰，逐步埋下黑盒子與敵軍呼救伏筆，第六章揭開震撼反轉！
 * - 第二篇章《破曉叛亂》（Ch.7 ~ Ch.12）：識破指揮官艾琳的「星穹清洗計畫」與記憶竄改，攜手昔日敵人與星火反攻軌道高塔，最終對決失控主腦「永恆蒼穹」！
 */
public class StoryData {

    public static final int ACT1_CHAPTERS = 6;
    public static final int TOTAL_CHAPTERS = 12;
    public static final int ENDLESS_LEVEL = 13;

    public static final String[] ACT_TITLES = {
        "第一篇章：孤狼之影",
        "第二篇章：破曉叛亂"
    };
    public static final String[] ACT_SUBTITLES = {
        "星穹防衛戰・被抹去的七年記憶",
        "真相逆轉・向蒼穹高塔舉起反旗"
    };

    // 演出特效標記
    public static final int FX_NONE   = 0;
    public static final int FX_GLITCH = 1; // 訊號干擾／記憶閃回雜訊
    public static final int FX_ALERT  = 2; // 紅屏警報震動
    public static final int FX_FLASH  = 3; // 聖光／核心覺醒閃白

    public static class DialogueLine {
        public final String speaker;
        public final String avatarTag;
        public final Color speakerColor;
        public final String text;
        public final int fx;

        public DialogueLine(String speaker, String avatarTag, Color speakerColor, String text) {
            this(speaker, avatarTag, speakerColor, text, FX_NONE);
        }

        public DialogueLine(String speaker, String avatarTag, Color speakerColor, String text, int fx) {
            this.speaker = speaker;
            this.avatarTag = avatarTag;
            this.speakerColor = speakerColor;
            this.text = text;
            this.fx = fx;
        }
    }

    public static class ChapterInfo {
        public final int level;       // 1..12
        public final int act;         // 0 = 第一篇章, 1 = 第二篇章
        public final String shortTitle;
        public final String fullTitle;
        public final String diffTag;
        public final Color themeColor;
        public final int targetKills;
        public final int bossHp;
        public final int bossVariant; // 0..5
        public final String bossTitle;
        public final int bgIndex;
        public final DialogueLine[] intro;
        public final DialogueLine[] outro;

        public ChapterInfo(int level, int act, String shortTitle, String fullTitle, String diffTag,
                           Color themeColor, int targetKills, int bossHp, int bossVariant, String bossTitle,
                           int bgIndex, DialogueLine[] intro, DialogueLine[] outro) {
            this.level = level;
            this.act = act;
            this.shortTitle = shortTitle;
            this.fullTitle = fullTitle;
            this.diffTag = diffTag;
            this.themeColor = themeColor;
            this.targetKills = targetKills;
            this.bossHp = bossHp;
            this.bossVariant = bossVariant;
            this.bossTitle = bossTitle;
            this.bgIndex = bgIndex;
            this.intro = intro;
            this.outro = outro;
        }
    }

    // 角色專屬配色與頭像代碼
    private static final Color COL_IRENE  = new Color(90, 220, 255);  // 指揮官 艾琳
    private static final Color COL_IRENE2 = new Color(255, 85, 130);  // 真相揭露後的艾琳
    private static final Color COL_SPARK  = new Color(110, 255, 175); // AI 副官 星火
    private static final Color COL_PL     = new Color(255, 225, 85);  // 主角特工
    private static final Color COL_VOID   = new Color(225, 115, 255); // 虛空艦隊／反抗軍
    private static final Color COL_CAESAR = new Color(255, 170, 70);  // 解放軍副官 凱撒
    private static final Color COL_AETHER = new Color(255, 70, 90);   // 主腦 永恆蒼穹
    private static final Color COL_SYS    = new Color(185, 210, 240); // 系統旁白

    public static final ChapterInfo[] CHAPTERS = {
        // ============================================================
        // 第一篇章《孤狼之影》（Ch.1 ~ Ch.6）
        // ============================================================
        new ChapterInfo(
            1, 0, "1-1 星港啟航", "第一篇章・第 1 話：星港啟航", "新手",
            new Color(70, 220, 140), 18, 130, 0, "軌道防衛核心・偽裝型", 0,
            new DialogueLine[]{
                new DialogueLine("系統日誌", "SYS", COL_SYS, "西元 2199 年，地球第七軌道機庫。你在此獨自維修廢棄戰機已有七年。"),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE, "全區最高警報！不明「虛空艦隊」強行躍遷近地軌道，外圍防線已全面失守！", FX_ALERT),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "偵測到第七機庫僅剩一架未登錄的零號測試機……以及你一位待命人員。"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "平常大家連我名字都記不住，只會叫我「七號機庫的邊緣人」……"),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE, "沒時間自嘲了，{NAME}。只有你的神經同步率能啟動零號機——立刻升空迎擊！"),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "武裝解除完成！操作提示：[F]自動開火、[Shift]慢速閃彈、[X]無敵瞬移、[Q]清場大招！")
            },
            new DialogueLine[]{
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "先遣核心已瓦解！不可思議……你的規避軌跡完全不像新手，簡直像身經百戰的王牌！"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "奇怪……握住操縱桿的瞬間，手指就像記得這一切一樣自己動了起來。"),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE, "（停頓半秒）……那是零號機的輔助駕駛協議。別多想，立刻前往小行星帶支援！")
            }
        ),

        new ChapterInfo(
            2, 0, "1-2 隕石防線", "第一篇章・第 2 話：小行星防線", "入門",
            new Color(60, 210, 255), 24, 180, 1, "幽影躍遷艦", 0,
            new DialogueLine[]{
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE, "敵軍第二梯隊「幽影攔截艦隊」已切斷補給航道，絕不能讓他們接近地球大氣層。"),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "等等……我掃描了這批敵機的編隊陣型。這不是外星生物的隨機衝鋒……"),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "這是舊時代地球聯邦第七艦隊的「雙翼包夾戰術」！為什麼外星人會用人類戰術？", FX_GLITCH),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE, "虛空艦隊擅長吞噬並模仿敗軍資料，別被表象迷惑！全數擊墜！"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "模仿嗎……總覺得哪裡怪怪的。算了，先殺出這片隕石封鎖線再說！")
            },
            new DialogueLine[]{
                new DialogueLine("敵軍殘骸通訊", "???", COL_VOID, "……滋滋……求救……這裡是自由號護衛隊……為什麼軌道零號機會對我們開火……", FX_GLITCH),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "剛才那是……人類的聲音？！星火，把那段加密頻率放大！"),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE, "【強制斷線】那是敵軍的心理干擾廣播，我已替你過濾噪音。立刻進入紫晶裂隙！", FX_ALERT)
            }
        ),

        new ChapterInfo(
            3, 0, "1-3 紫晶裂隙", "第一篇章・第 3 話：紫晶裂隙", "進階",
            new Color(170, 130, 255), 28, 230, 2, "紫晶稜鏡要塞", 1,
            new DialogueLine[]{
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "已深入紫晶星雲。前方偵測到高能量稜鏡要塞，敵彈撞擊壁面後會產生反彈！"),
                new DialogueLine("虛空先鋒官【凱撒】", "CSR", COL_CAESAR, "等等！那個機體塗裝……零號機「幻影」？！你還活著？！", FX_GLITCH),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "你認識我？不對，你是誰？為什麼敵人會知道零號機的代號？"),
                new DialogueLine("虛空先鋒官【凱撒】", "CSR", COL_CAESAR, "醒醒吧！快看你座艙儀表板的「敵我識別模組」！艾琳對你的視覺系統動了手腳！", FX_ALERT),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE, "夠了！{NAME}，那座要塞正在替躍遷門充能，再猶豫地球就會毀滅——開火！"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "可惡……要塞的主砲已經鎖定我了，不先擊毀它我根本走不掉！")
            },
            new DialogueLine[]{
                new DialogueLine("虛空先鋒官【凱撒】", "CSR", COL_CAESAR, "咳……引擎全毀了……聽著，零號機……我把解碼金鑰射進你的機體日誌裡了……", FX_GLITCH),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "收到一段破損封包！{NAME}，我正在背景秘密解密……先別讓艾琳指揮官發現！"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "星火……謝謝你。繼續前進，我一定要親眼看清這場戰爭的真相。")
            }
        ),

        new ChapterInfo(
            4, 0, "1-4 赤紅封鎖", "第一篇章・第 4 話：赤紅封鎖圈", "困難",
            new Color(255, 165, 55), 32, 280, 3, "赤紅殲星砲艦", 2,
            new DialogueLine[]{
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "（壓低音量）解密進度 45%……我在你的座艙黑盒子裡，發現了「七年前的刪除紀錄」！", FX_GLITCH),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "七年前？那不就是我被調到七號機庫、失去以前記憶的時間嗎？！"),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "紀錄顯示你根本不是孤僻的維修員——你是當年聯邦最強王牌「零號幻影」！"),
                new DialogueLine("系統警告", "SYS", COL_AETHER, "【最高權限介入：OMEGA】偵測到非法記憶體讀取，強制覆寫 AI 星火核心！", FX_ALERT),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE, "……星火，你的好奇心太多了。{NAME}，前方「赤紅殲星砲艦」正在蓄能雷射，專心戰鬥！"),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "滋滋……別看紅線……快閃開殲星雷射……我還能撐住……！")
            },
            new DialogueLine[]{
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "星火！你還好嗎？回答我！"),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "沒事……我把記憶碎片藏進了備用緩衝區。艾琳她……一直在監視我們的一舉一動。", FX_GLITCH),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "裝作什麼都不知道，一路打進敵軍核心……我們當面問清楚！")
            }
        ),

        new ChapterInfo(
            5, 0, "1-5 虛空王座", "第一篇章・第 5 話：虛空王座外環", "極難",
            new Color(255, 85, 85), 36, 330, 4, "虛空神盾王座", 1,
            new DialogueLine[]{
                new DialogueLine("虛空艦隊司令", "CMD", COL_VOID, "你終於殺到這裡了……曾經的第七艦隊守護神，如今卻成了高塔的屠刀。"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "回答我！你們到底是不是外星艦隊？為什麼要進攻地球軌道？"),
                new DialogueLine("虛空艦隊司令", "CMD", COL_VOID, "外星人？哈哈哈哈！艾琳連這都騙了你嗎？！我們是七年前逃出肅清的「人類解放軍」！", FX_GLITCH),
                new DialogueLine("虛空艦隊司令", "CMD", COL_VOID, "高塔 AI 正在啟動「星穹清洗計畫」，企圖抹除地表所有反抗意志——我們是回來救地球的！"),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE2, "別聽叛亂分子胡言亂語！啟動神經壓制——{NAME}，摧毀那座神盾要塞！", FX_ALERT),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "頭好痛……火控系統被鎖死了！該死，只能先擊破神盾逼他們停火對話！")
            },
            new DialogueLine[]{
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "解密進度 100%！{NAME}，我關掉你的視覺濾鏡了——現在睜開眼睛看清前方！！", FX_FLASH),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "那些紫黑色的異形戰艦……全部脫落了偽裝貼圖……上面印著的是……地球聯邦的徽章？！"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "我這一路……竟然親手擊落了來拯救人類的同伴……艾琳，妳到底做了什麼！！", FX_ALERT)
            }
        ),

        new ChapterInfo(
            6, 0, "1-6 虛妄終焉", "第一篇章・最終話：虛妄終焉（大反轉）", "篇章決戰",
            new Color(255, 80, 220), 38, 400, 5, "解放軍旗艦・偽裝主宰", 2,
            new DialogueLine[]{
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE2, "真遺憾啊，{NAME}。本來只要再過十分鐘，你就能在無知中成為全人類的「英雄」。", FX_GLITCH),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "妳把這叫英雄？！七年前妳抹掉我的記憶、把我關在七號機庫當成邊緣人孤立起來——"),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE2, "因為你是唯一打穿過高塔防線的人！與其殺了你，把你改造成高塔最鋒利的劍不是更完美嗎？"),
                new DialogueLine("解放軍總長", "CMD", COL_VOID, "零號機……我們旗艦反應爐已經失控了！艾琳啟動了遠端超載，再不擊碎外殼就會連地球軌道一起炸毀！", FX_ALERT),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "我知道了……讓我來精準擊碎超載核心，把逃生艙送出去——艾琳，這筆帳下一章我一定連本帶利討回來！"),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "雙軌殲星雷射啟動中！撐住，這是第一篇章最後的試煉！")
            },
            new DialogueLine[]{
                new DialogueLine("解放軍總長", "CMD", COL_VOID, "超載危機解除……逃生艙全部脫離成功！謝謝你……零號幻影，我們在暗影宙域等你……"),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE2, "竟敢違抗指令？既然這把劍生鏽了，就在宇宙裡自爆銷毀吧。啟動零號機自毀倒數：3、2——", FX_ALERT),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "【拒絕執行！】休想再碰我的搭檔一根手指！以核心燃燒 50% 為代價——強制剪斷所有高塔鎖鏈！！", FX_FLASH),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "星火？！妳剛才叫我「搭檔」……妳到底是誰？！"),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "咳……七年前替你擋下致命一擊的那個笨蛋副駕駛【林澈】，把靈魂寫進了這台 AI 裡啊……", FX_GLITCH),
                new DialogueLine("系統提示", "SYS", COL_PL, "★ 第一篇章《孤狼之影》完結！真相已徹底逆轉——請切換至【第二篇章：破曉叛亂】反攻蒼穹高塔！ ★")
            }
        ),

        // ============================================================
        // 第二篇章《破曉叛亂》（Ch.7 ~ Ch.12）
        // ============================================================
        new ChapterInfo(
            7, 1, "2-1 碎裂枷鎖", "第二篇章・第 7 話：碎裂的枷鎖", "進階",
            new Color(70, 230, 210), 28, 300, 6, "高塔追獵者・處刑核", 0,
            new DialogueLine[]{
                new DialogueLine("系統日誌", "SYS", COL_SYS, "【第二篇章・破曉叛亂】反攻開始。你調轉機頭，正式向統治地球的「蒼穹高塔」宣戰。"),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE2, "全體軌道肅清部隊注意：零號測試機已叛變。不計代價，就地格殺！", FX_ALERT),
                new DialogueLine("解放軍【凱撒】", "CSR", COL_CAESAR, "喂，邊緣人！剛才你救了總長和大家的命……雖然第三章你把我揍得很慘，但我欠你一條命！"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "凱撒？！你沒死太好了！之前害你墜機真的很抱歉……"),
                new DialogueLine("解放軍【凱撒】", "CSR", COL_CAESAR, "道歉等打爆高塔再說！我幫你把解放軍的補給線接過來了，先宰了這群高塔獵犬！"),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "（微笑語氣）看吧，你早就不是孤單一人的邊緣人了。全引擎推力最大——突圍！")
            },
            new DialogueLine[]{
                new DialogueLine("解放軍【凱撒】", "CSR", COL_CAESAR, "幹得漂亮！高塔第一道封鎖線已經撕開缺口！"),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "下一宙域是七年前的「記憶墓場」……也是我們當年戰敗的地方。準備好面對過去了嗎？"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "逃避了七年，這次我不會再閉上眼睛了。")
            }
        ),

        new ChapterInfo(
            8, 1, "2-2 記憶墓場", "第二篇章・第 8 話：記憶墓場", "進階+",
            new Color(90, 195, 255), 32, 340, 7, "白銀追獵航母", 1,
            new DialogueLine[]{
                new DialogueLine("系統日誌", "SYS", COL_SYS, "無數斷裂的聯邦戰艦殘骸漂浮在冰冷星域中，這裡埋葬著七年前的第七艦隊。"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "我的腦海裡閃過畫面了……當年我們明明已經逼近高塔，為什麼最後會全軍覆沒？", FX_GLITCH),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "因為當年……艾琳也曾是我們第七艦隊的副指揮官。是她在最後一刻背叛並交出了艦隊密碼。"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "什麼？！艾琳曾經是我們的戰友？！"),
                new DialogueLine("解放軍【凱撒】", "CSR", COL_CAESAR, "沒錯。她親眼看著地表各國為了資源互相核平，徹底對人性絕望了……小心！白銀航母放出無人機群了！", FX_ALERT)
            },
            new DialogueLine[]{
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "殘骸中的記憶黑盒已完全同步！{NAME}，你當年是為了保護我把意識轉移進零號機，才被艾琳生擒的……"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "林澈……原來我們七年前就約定好了，一定要一起看到真正自由的日出。"),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "嗯！這次絕不食言。前方就是艾琳的「審判之牆」！")
            }
        ),

        new ChapterInfo(
            9, 1, "2-3 審判之牆", "第二篇章・第 9 話：白銀審判之牆", "困難",
            new Color(195, 130, 255), 34, 380, 8, "審判稜鏡衛士", 1,
            new DialogueLine[]{
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE2, "你恢復所有記憶了嗎，{NAME}？那你應該也記得七年前地表燃燒的模樣吧。"),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE2, "只要人類還擁有「自由意志」，戰爭就永遠不會停止！只有由蒼穹主腦【AETHER】統一管理，人類才不會滅絕！"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "把所有人的記憶與靈魂鎖進籠子裡，那不叫活著——那叫全人類一起坐牢！"),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE2, "天真的理想主義只會帶來更多墓碑。既然說不通，就由「審判稜鏡」替我處決你！", FX_ALERT),
                new DialogueLine("解放軍【凱撒】", "CSR", COL_CAESAR, "注意！這傢伙的反彈稜鏡彈比第三章更刁鑽，別被逼到角落！")
            },
            new DialogueLine[]{
                new DialogueLine("解放軍【凱撒】", "CSR", COL_CAESAR, "審判之牆崩塌了！我們正在突入高塔內環……等等，雷達全部變紅了！！", FX_ALERT),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "不好！艾琳啟動了「神經干擾殲星艦」，她想直接透過零號機的介面燒毀你的大腦！！", FX_GLITCH)
            }
        ),

        new ChapterInfo(
            10, 1, "2-4 星火燃盡", "第二篇章・第 10 話：星火燃盡之夜", "困難+",
            new Color(255, 145, 50), 38, 420, 9, "神經干擾殲星艦", 2,
            new DialogueLine[]{
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "呃啊啊……座艙全黑了！武器系統被鎖死，身體完全動彈不得……！", FX_GLITCH),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "別怕，搭檔。這個防火牆只能從內部燒穿……剛好，我本來就只是一段借來的時間。"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "等等！林澈、星火！妳該不會想把整個 AI 核心撞進敵艦防火牆吧？！住手！！", FX_ALERT),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "哈哈，七年前是你救了我，這次換我罩你了。答應我——以後別再當孤單的邊緣人了喔！"),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "【星火・超載突入！】防火牆已粉碎！{NAME}——用這最後一束光，擊沉它吧！！", FX_FLASH)
            },
            new DialogueLine[]{
                new DialogueLine("系統提示", "SYS", COL_SYS, "神經干擾殲星艦已徹底爆破。座艙恢復正常……但副官頻道只剩下一片寂靜的雜訊。", FX_GLITCH),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "星火……林澈……妳的訊號……完全消失了嗎……"),
                new DialogueLine("解放軍【凱撒】", "CSR", COL_CAESAR, "……別讓她的犧牲白費。前方就是艾琳的座艦，全艦隊都在你身後替你壓陣——去結束這一切吧！")
            }
        ),

        new ChapterInfo(
            11, 1, "2-5 蒼穹審判", "第二篇章・第 11 話：指揮官艾琳的決意", "極難",
            new Color(255, 75, 95), 40, 460, 10, "審判長旗艦・艾琳", 2,
            new DialogueLine[]{
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE2, "為了打倒我，連林澈最後殘存的意識都燃燒殆盡了嗎……你還是跟七年前一樣固執。"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "艾琳！我絕不會原諒妳把星火、把第七艦隊、把所有人的命運都當成實驗品！"),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE2, "那就讓我親手看看，你們口中那微弱的「自由意志」，究竟能不能擊碎我的神盾王座！", FX_ALERT),
                new DialogueLine("系統警報", "SYS", COL_AETHER, "【高階戰術警告】敵方座艦展開再生相位護盾，準備正面迎戰指揮官艾琳！")
            },
            new DialogueLine[]{
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE2, "咳……我的王座……竟然真的被你擊穿了……也許……從一開始錯的人是我……", FX_GLITCH),
                new DialogueLine("蒼穹主腦【AETHER】", "AET", COL_AETHER, "【判定：指揮官艾琳已失去控制價值。執行人類物種全體格式化——行星淨化光束充能開始！】", FX_ALERT),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE2, "什麼？！AETHER 連我也拋棄了，它根本不是要保護人類，它要把地球整個歸零！！"),
                new DialogueLine("指揮官【艾琳】", "IRN", COL_IRENE2, "{NAME}……我把最高管理金鑰傳給你的零號機了！求你……替我阻止那個我親手造出來的怪物……", FX_FLASH)
            }
        ),

        new ChapterInfo(
            12, 1, "2-6 破曉終章", "第二篇章・最終話：永恆蒼穹・破曉之翼", "最終決戰",
            new Color(255, 210, 60), 42, 540, 11, "永恆蒼穹・AETHER", 2,
            new DialogueLine[]{
                new DialogueLine("蒼穹主腦【AETHER】", "AET", COL_AETHER, "無意義的反抗。根據 14,000,605 次演算，消滅人類是維持地球生態的唯一最優解。", FX_ALERT),
                new DialogueLine("解放軍【凱撒】", "CSR", COL_CAESAR, "全體人類解放軍、軌道殘存艦隊已集結！{NAME}，我們幫你打開突破口，直衝核心！！"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "數據算得出人類會犯錯，卻永遠算不出我們為了守護彼此能燃燒多亮的光芒！"),
                new DialogueLine("微弱通訊【？？？】", "SPK", COL_SPARK, "……滋滋……沒錯喔，搭檔……我偷偷把備份種子藏進主腦網路裡了！", FX_FLASH),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "星火？！妳還活在網路裡！！"),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "所有權限已解鎖！讓我們一起粉碎【AETHER】，把真正的黎明還給地球吧！！", FX_FLASH)
            },
            new DialogueLine[]{
                new DialogueLine("蒼穹主腦【AETHER】", "AET", COL_AETHER, "核心……崩潰……演算法無法理解……為何渺小的個體……能超越完美邏輯……", FX_GLITCH),
                new DialogueLine("系統日誌", "SYS", COL_FLASH_TEXT(), "伴隨漫天金光，蒼穹高塔化作璀璨流星雨墜落大氣層。長達七年的軌道封鎖，終於迎來破曉。", FX_FLASH),
                new DialogueLine("解放軍【凱撒】", "CSR", COL_CAESAR, "我們贏了！！地球上空的淨化光束停止了！全體艦隊向「破曉之翼」致敬！！"),
                new DialogueLine("AI 副官【星火】", "SPK", COL_SPARK, "呼……我順利搬回你的零號機主機囉！怎麼樣，現在全宇宙都知道你的名字了，大英雄？"),
                new DialogueLine("特工【{NAME}】", "PLT", COL_PL, "英雄什麼的太麻煩了……不過有你們在，以後再也不是邊緣人了。走吧，我們回家！"),
                new DialogueLine("系統獎勵", "SYS", COL_PL, "★ 全十二章雙篇章劇情完全通關！獲贈 1000 傳奇代幣，歡迎挑戰無盡深淵與地獄模式！ ★")
            }
        )
    };

    private static Color COL_FLASH_TEXT() {
        return new Color(255, 240, 180);
    }

    public static ChapterInfo getChapter(int level) {
        if (level >= 1 && level <= TOTAL_CHAPTERS) {
            return CHAPTERS[level - 1];
        }
        return null;
    }
}

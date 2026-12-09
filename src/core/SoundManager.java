package core;

import javax.sound.sampled.*;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * 輕量無記憶體洩漏的音效與背景音樂管理器：
 * - 支援 BGM 與 SFX 獨立音量調整 (0.0 ~ 1.0) 與靜音切換。
 * - 使用 Clip 物件池避免頻繁開檔與 Mixer 耗盡。
 */
public class SoundManager {
    private static class SfxEntry {
        final Clip[] pool;
        final long minIntervalMs;
        int nextIdx = 0;
        long lastPlayTime = 0;

        SfxEntry(Clip[] pool, long minIntervalMs) {
            this.pool = pool;
            this.minIntervalMs = minIntervalMs;
        }
    }

    private final Map<String, SfxEntry> sfxMap = new HashMap<>();
    private Clip currentBgm = null;
    private String currentBgmName = null;
    private boolean muted = false;
    private float bgmVolume = 0.65f; // 0.0 ~ 1.0
    private float sfxVolume = 0.80f; // 0.0 ~ 1.0

    public void preloadAll() {
        preloadSfx("shoot.wav", 4, 45);
        preloadSfx("boom.wav", 4, 42);
        preloadSfx("boss_boom.wav", 2, 100);
        preloadSfx("coin.wav", 3, 40);
        preloadSfx("gacha.wav", 2, 100);
        preloadSfx("gacha_charge.wav", 1, 200);
        preloadSfx("gacha_ssr.wav", 1, 200);
        preloadSfx("graze.wav", 4, 42);
        preloadSfx("dash.wav", 2, 90);
        preloadSfx("fever.wav", 1, 300);
        preloadSfx("hit.wav", 2, 80);
        preloadSfx("ult.wav", 2, 200);
        preloadSfx("boss_warn.wav", 1, 300);
        preloadSfx("click.wav", 2, 35);
        preloadSfx("win.wav", 1, 200);
        preloadSfx("gameover.wav", 1, 200);
        preloadSfx("laser_charge.wav", 1, 200);
        preloadSfx("laser_fire.wav", 1, 200);
        preloadSfx("chip_select.wav", 2, 80);
        preloadSfx("achievement.wav", 2, 250);
        preloadSfx("crit.wav", 3, 55);
        preloadSfx("low_hp.wav", 1, 600);
        preloadSfx("shield_break.wav", 2, 150);
        preloadSfx("horror_sting.wav", 1, 400);
    }

    private void preloadSfx(String fileName, int poolSize, long minIntervalMs) {
        File file = new File("assets/" + fileName);
        if (!file.exists()) return;
        try (AudioInputStream raw = AudioSystem.getAudioInputStream(file)) {
            AudioFormat baseFmt = raw.getFormat();
            AudioFormat pcmFmt = new AudioFormat(
                AudioFormat.Encoding.PCM_SIGNED,
                baseFmt.getSampleRate(),
                16,
                baseFmt.getChannels(),
                baseFmt.getChannels() * 2,
                baseFmt.getSampleRate(),
                false
            );
            try (AudioInputStream pcmStream = AudioSystem.getAudioInputStream(pcmFmt, raw)) {
                byte[] data = pcmStream.readAllBytes();
                Clip[] pool = new Clip[poolSize];
                int created = 0;
                for (int i = 0; i < poolSize; i++) {
                    try {
                        Clip clip = AudioSystem.getClip();
                        clip.open(pcmFmt, data, 0, data.length);
                        applyLinearVolume(clip, sfxVolume);
                        pool[created++] = clip;
                    } catch (Exception ignored) {
                        break;
                    }
                }
                if (created > 0) {
                    Clip[] trimmed = new Clip[created];
                    System.arraycopy(pool, 0, trimmed, 0, created);
                    sfxMap.put(fileName, new SfxEntry(trimmed, minIntervalMs));
                }
            }
        } catch (Exception ignored) {
        }
    }

    public void playSfx(String fileName) {
        if (muted || sfxVolume <= 0.01f) return;
        SfxEntry entry = sfxMap.get(fileName);
        if (entry == null || entry.pool.length == 0) return;

        long now = System.currentTimeMillis();
        if (now - entry.lastPlayTime < entry.minIntervalMs) return;
        entry.lastPlayTime = now;

        Clip clip = entry.pool[entry.nextIdx];
        entry.nextIdx = (entry.nextIdx + 1) % entry.pool.length;
        try {
            if (clip.isRunning()) clip.stop();
            clip.setFramePosition(0);
            clip.start();
        } catch (Exception ignored) {
        }
    }

    public void playBgm(String fileName) {
        if (fileName.equals(currentBgmName) && currentBgm != null) {
            if (!muted && bgmVolume > 0.01f && !currentBgm.isRunning()) {
                currentBgm.loop(Clip.LOOP_CONTINUOUSLY);
            }
            return;
        }
        stopBgm();
        File file = new File("assets/" + fileName);
        if (!file.exists()) {
            file = new File("assets/bgm_space2.wav");
            if (!file.exists()) return;
        }
        try (AudioInputStream ais = AudioSystem.getAudioInputStream(file)) {
            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            applyLinearVolume(clip, bgmVolume);
            currentBgm = clip;
            currentBgmName = fileName;
            if (!muted && bgmVolume > 0.01f) {
                currentBgm.loop(Clip.LOOP_CONTINUOUSLY);
            }
        } catch (Exception ignored) {
        }
    }

    public void stopBgm() {
        if (currentBgm != null) {
            try {
                currentBgm.stop();
                currentBgm.close();
            } catch (Exception ignored) {
            }
            currentBgm = null;
            currentBgmName = null;
        }
    }

    public void toggleMute() {
        muted = !muted;
        if (currentBgm != null) {
            if (muted || bgmVolume <= 0.01f) currentBgm.stop();
            else currentBgm.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public boolean isMuted() { return muted; }

    public float getBgmVolume() { return bgmVolume; }
    public float getSfxVolume() { return sfxVolume; }

    public void setBgmVolume(float v) {
        bgmVolume = Math.max(0f, Math.min(1f, v));
        if (currentBgm != null) {
            applyLinearVolume(currentBgm, bgmVolume);
            if (!muted) {
                if (bgmVolume <= 0.01f && currentBgm.isRunning()) currentBgm.stop();
                else if (bgmVolume > 0.01f && !currentBgm.isRunning()) currentBgm.loop(Clip.LOOP_CONTINUOUSLY);
            }
        }
    }

    public void setSfxVolume(float v) {
        sfxVolume = Math.max(0f, Math.min(1f, v));
        for (SfxEntry entry : sfxMap.values()) {
            for (Clip c : entry.pool) {
                applyLinearVolume(c, sfxVolume);
            }
        }
    }

    private void applyLinearVolume(Clip clip, float vol) {
        try {
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float db = (vol <= 0.01f) ? gain.getMinimum() : (float) (20.0 * Math.log10(vol));
                gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
            }
        } catch (Exception ignored) {
        }
    }
}

package utils;

import javax.sound.sampled.*;

public class Sound {
    public static final String MENU_BGM = "assets/BgMusic.wav";
    public static final String GAME_BGM = "assets/GameBg.wav";

    private static Clip bgmClip;
    private static String currentBgmPath = "";

    public static float MenusVolume = -25.0f;
    public static float SFXVolume = -5.0f;
    public static long menuMusicPosition = 0;

    public static Clip getBGMClip() {
        return bgmClip;
    }

    public static void playSFX(String path) {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(AssetPath.file(path));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            applyGain(clip, SFXVolume);
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void playMenuBGM() {
        playBGM(MENU_BGM);
    }

    public static void playGameBGM() {
        playBGM(GAME_BGM);
    }

    public static void playBGM(String path) {
        if (bgmClip != null && bgmClip.isRunning() && path.equals(currentBgmPath)) {
            applyCurrentBGMVolume();
            return;
        }

        try {
            stopOnly();

            AudioInputStream audio = AudioSystem.getAudioInputStream(AssetPath.file(path));
            bgmClip = AudioSystem.getClip();
            bgmClip.open(audio);
            currentBgmPath = path;
            applyCurrentBGMVolume();

            if (MENU_BGM.equals(path) && menuMusicPosition > 0) {
                bgmClip.setMicrosecondPosition(menuMusicPosition);
            } else if (!MENU_BGM.equals(path)) {
                menuMusicPosition = 0;
            }

            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
            bgmClip.start();
        } catch (Exception e) {
            currentBgmPath = "";
            e.printStackTrace();
        }
    }

    public static void setBGMVolumeDb(float volumeDb) {
        MenusVolume = volumeDb;
        applyCurrentBGMVolume();
    }

    public static void setSFXVolumeDb(float volumeDb) {
        SFXVolume = volumeDb;
    }

    public static void setBGMVolume(int volumePercent) {
        setBGMVolumeDb(percentToDb(volumePercent));
    }

    public static void stopOnly() {
        if (bgmClip != null) {
            try {
                if (MENU_BGM.equals(currentBgmPath)) {
                    menuMusicPosition = bgmClip.getMicrosecondPosition();
                }
            } catch (Exception ignore) {}

            if (bgmClip.isRunning()) {
                bgmClip.stop();
            }
            bgmClip.close();
        }
        bgmClip = null;
        currentBgmPath = "";
    }

    public static void stopBGM() {
        if (bgmClip != null) {
            if (bgmClip.isRunning()) {
                bgmClip.stop();
            }
            bgmClip.close();
        }
        bgmClip = null;
        currentBgmPath = "";
        menuMusicPosition = 0;
    }

    private static void applyCurrentBGMVolume() {
        if (bgmClip != null) {
            applyGain(bgmClip, MenusVolume);
        }
    }

    private static void applyGain(Clip clip, float requestedDb) {
        try {
            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float clampedDb = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), requestedDb));
            gain.setValue(clampedDb);
        } catch (Exception ignore) {}
    }

    private static float percentToDb(int volumePercent) {
        int safePercent = Math.max(0, Math.min(100, volumePercent));
        if (safePercent == 0) {
            return -80f;
        }
        return -45f + (safePercent * 0.45f);
    }
}

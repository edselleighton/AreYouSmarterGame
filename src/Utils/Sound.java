package Utils;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.*;

public class Sound {

    private static volatile Clip bgmClip;

    public static boolean isMenuMusicPlaying = false;
    public static boolean comingFromGame = false;

    public static float MenusVolume = -25.0f;  // default menu BGM volume (dB)
    public static float SFXVolume   = -5.0f;   // default SFX volume (dB)

    // Getter so SettingPanel can access the clip safely
    public static Clip getBGMClip() {
        return bgmClip;
    }


    // Loading and starting sounds is slow, so it never happens on the thread that draws
    // the game. Music has its own thread, so a big music file can't hold up a click.
    private static final ExecutorService sfxThread = daemonThread("sfx");
    private static final ExecutorService musicThread = daemonThread("music");

    // Sound effects that are already open; null for one that failed to load
    private static final Map<String, Clip> sfxClips = new HashMap<>();

    private static ExecutorService daemonThread(String name) {
        return Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(task, name);
            thread.setDaemon(true);
            return thread;
        });
    }

    private static Clip openClip(String path) throws Exception {
        try (AudioInputStream audio = AudioSystem.getAudioInputStream(new File(path))) {
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            return clip;
        }
    }

    private static void setGain(Clip clip, float decibels) {
        try {
            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            gain.setValue(decibels);
        } catch (Exception ignore) {}
    }


    /** ---------------------------
     *  SOUND EFFECTS
     *  --------------------------- */

    /** Opens sound effects early, so the first click is instant too */
    public static void preloadSFX(String... paths) {
        for (String path : paths) sfxThread.execute(() -> sfxClip(path));
    }

    public static void playSFX(String path) {
        sfxThread.execute(() -> {
            Clip clip = sfxClip(path);
            if (clip == null) return;
            clip.stop();
            clip.setFramePosition(0);
            setGain(clip, SFXVolume);
            clip.start();
        });
    }

    public static void stopSFX(String path) {
        sfxThread.execute(() -> {
            Clip clip = sfxClips.get(path);
            if (clip != null) clip.stop();
        });
    }

    // Only used on the sfx thread
    private static Clip sfxClip(String path) {
        if (!sfxClips.containsKey(path)) {
            Clip clip = null;
            try {
                clip = openClip(path);
            } catch (Exception e) {
                e.printStackTrace();
            }
            sfxClips.put(path, clip);
        }
        return sfxClips.get(path);
    }


    /** ---------------------------
     *  PLAY BGM (MENU OR GAME)
     *  --------------------------- */
    public static void playBGM(String path) {

        if (isMenuMusicPlaying) {
            return;
        }
        isMenuMusicPlaying = true;

        musicThread.execute(() -> {
            closeBGM();
            try {
                Clip clip = openClip(path);
                setGain(clip, MenusVolume);
                bgmClip = clip;
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }


    /** Completely stop BGM and reset */
    public static void stopBGM() {
        isMenuMusicPlaying = false;
        musicThread.execute(Sound::closeBGM);
    }

    // Only used on the music thread
    private static void closeBGM() {
        if (bgmClip != null) bgmClip.close();
        bgmClip = null;
    }


    /** Adjust BGM volume by percent */
    public static void setBGMVolume(int volumePercent) {
        musicThread.execute(() -> {
            if (bgmClip == null) return;

            try {
                FloatControl gain = (FloatControl) bgmClip.getControl(FloatControl.Type.MASTER_GAIN);

                float min = gain.getMinimum();
                float max = gain.getMaximum();

                float value = min + (max - min) * (volumePercent / 100f);
                gain.setValue(value);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}

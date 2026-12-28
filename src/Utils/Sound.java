package Utils;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.*;

public class Sound {

    // Only used on the music thread
    private static Clip bgmClip;
    private static String bgmPath;

    // Music opened ahead of time, only used on the music thread
    private static Clip readyClip;
    private static String readyPath;

    public static boolean isMenuMusicPlaying = false;
    public static boolean comingFromGame = false;

    public static final String MENU_MUSIC = "assets/BgMusic.wav";
    public static final String GAME_MUSIC = "assets/GameBg.wav";
    private static final float GAME_MUSIC_BOOST = 10f; // recorded about this much quieter (dB)
    private static final float MUTE = -80f;
    private static final float MAX_GAIN = 6f; // the most Java's volume control allows

    private static volatile float musicVolume = -15.0f; // from Settings, for every track (dB)
    public static float SFXVolume   = -5.0f;   // default SFX volume (dB)

    public static float getMusicVolume() {
        return musicVolume;
    }

    // Changes the music that is playing now and any that starts later
    public static void setMusicVolume(float decibels) {
        musicVolume = decibels;
        musicThread.execute(() -> {
            if (bgmClip != null) setGain(bgmClip, musicGain(bgmPath));
        });
    }

    static float musicGain(String path) {
        if (musicVolume <= MUTE) return MUTE;
        float boost = path.equals(GAME_MUSIC) ? GAME_MUSIC_BOOST : 0;
        return Math.min(MAX_GAIN, musicVolume + boost);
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
        try (AudioInputStream audio = AudioSystem.getAudioInputStream(FileHandler.gameFile(path))) {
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
                Clip clip = path.equals(readyPath) ? readyClip : openClip(path);
                readyPath = null;
                setGain(clip, musicGain(path));
                bgmClip = clip;
                bgmPath = path;
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }


    /** Opens music early, so that playBGM starts it at once */
    public static void prepareBGM(String path) {
        musicThread.execute(() -> {
            try {
                readyClip = openClip(path);
                readyPath = path;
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
}

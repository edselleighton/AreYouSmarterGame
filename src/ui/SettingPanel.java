package ui;

import Utils.Sound;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.swing.*;

public class SettingPanel extends HillsScreen {

    private static final Color INK = new Color(21, 7, 86);
    private static final Color MUSIC_COLOR = new Color(249, 1, 124);
    private static final Color SFX_COLOR = new Color(14, 176, 150);

    private final BufferedImage note = Images.load("assets/music_note.png");
    private final VolumeSlider musicSlider;
    private final Picture charlie;

    public SettingPanel(GameWindow parent) {
        super(parent);
        addPicture("assets/window_settings.png", 360, 160, 1200, 608);
        charlie = addClassmate("charlie", 1740, 1040);

        musicSlider = addVolume("assets/icon_music.png", getBGMTick(), MUSIC_COLOR, 336);
        musicSlider.addChangeListener(e -> {
            Sound.MenusVolume = mapBGMdB(musicSlider.getValue());

            Clip clip = Sound.getBGMClip();
            if (clip != null) {
                try {
                    FloatControl gain =
                        (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                    gain.setValue(Sound.MenusVolume);
                } catch (Exception ignore) {}
            }
        });

        VolumeSlider sfxSlider = addVolume("assets/icon_sound.png", getSFXTick(), SFX_COLOR, 544);
        sfxSlider.addChangeListener(e -> {
            Sound.SFXVolume = mapSFXdB(sfxSlider.getValue());
            Sound.playSFX("assets/Hover.wav"); // preview
        });

        addBackButton(GameWindow.CARD_MENUOPTIONS);
    }

    // One row: icon, slider and the volume as a number
    private VolumeSlider addVolume(String icon, int tick, Color color, int y) {
        addPicture(icon, 440, y, 152, 152);
        VolumeSlider slider = new VolumeSlider(tick, color);
        placePlain(slider, 650, y + 8, 660, 128);

        JLabel value = new JLabel(volumeText(tick), SwingConstants.CENTER);
        value.setForeground(INK);
        place(value, 1340, y, 160, 144, 56);
        slider.addChangeListener(e -> value.setText(volumeText(slider.getValue())));
        return slider;
    }

    private static String volumeText(int tick) {
        return tick == 0 ? "OFF" : String.valueOf(tick);
    }

    // While the music is on, Charlie dances and notes float up from the icon
    @Override
    protected void animate(double t) {
        charlie.dy = musicSlider.getValue() > 0 ? hop(t % 1, 40) : 0;
    }

    @Override
    protected void paintEffects(Graphics2D g, double t) {
        if (musicSlider.getValue() == 0) return;
        for (int i = 0; i < 3; i++) {
            double rise = (t / 3 + i / 3.0) % 1;
            g.setComposite(AlphaComposite.SrcOver.derive((float) (1 - rise)));
            Images.draw(g, note, 1700 + i * 60 + snap(Math.sin(t * 2 + i) * 16),
                    snap(480 - rise * 300), note.getWidth(), note.getHeight());
        }
    }

    // Map stored volume to slider tick
    private int getBGMTick() {
        float v = Sound.MenusVolume;

        if (v <= -60f) return 0;   // mute
        if (v <= -25f) return 1;   // default = TICK 1
        if (v <= -10f) return 2;
        if (v <= -5f)  return 3;
        if (v <= -2f)  return 4;
        return 5;
    }

    private int getSFXTick() {
        float v = Sound.SFXVolume;

        if (v <= -60f) return 0;
        if (v <= -20f) return 1;
        if (v <= -10f) return 2;
        if (v <= -6f)  return 3;
        if (v <= -3f)  return 4;
        return 5;
    }

    // Tick → dB
    private float mapBGMdB(int tick) {
        switch (tick) {
            case 0: return -80f;   // mute
            case 1: return -25f;   // DEFAULT START (TICK 1)
            case 2: return -10f;
            case 3: return -5f;
            case 4: return -2f;
            case 5: return 0f;
        }
        return -10f;
    }

    private float mapSFXdB(int tick) {
        switch (tick) {
            case 0: return -80f;
            case 1: return -20f;
            case 2: return -10f;
            case 3: return -6f;
            case 4: return -3f;
            case 5: return 0f;
        }
        return -10f;
    }
}

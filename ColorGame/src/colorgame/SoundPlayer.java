package colorgame;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.AudioInputStream;
import java.io.BufferedInputStream;
import java.io.InputStream;

public class SoundPlayer {
    private Clip clip;

    public SoundPlayer(String fileName) {
        try {
            InputStream audioSrc = getClass().getResourceAsStream("/resources/" + fileName);
            
            if (audioSrc == null) {
                System.err.println("ERROR: Audio file not found on the classpath: " + fileName);
                return;
            }

            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(bufferedIn);
            
            clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            
        } catch (Exception e) {
            System.err.println("An error occurred while loading the audio file: " + fileName);
            e.printStackTrace();
        }
    }

    public void play() {
        if (clip != null) {
            clip.setFramePosition(0); 
            clip.start();
        }
    }

    public void loop() {
        if (clip != null) {
            clip.setFramePosition(0);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public void stop() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }
}
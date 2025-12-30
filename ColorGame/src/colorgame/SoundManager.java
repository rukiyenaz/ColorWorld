
package colorgame;

import java.io.File;
import java.io.IOException;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public class SoundManager {

    public static void playSound(String dosyaAdi) {
        try {
            File sesDosyasi = new File(dosyaAdi);

            if (!sesDosyasi.exists()) {
                System.err.println("ERROR: Sound data is not found! -> " + dosyaAdi);
                return;
            }

            AudioInputStream audioInput = AudioSystem.getAudioInputStream(sesDosyasi);

            Clip clip = AudioSystem.getClip();
            clip.open(audioInput);

            clip.start();
            
            clip.addLineListener(new LineListener() {
                @Override
                public void update(LineEvent event) {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                }
            });
   

        } catch (UnsupportedAudioFileException e) {
            System.err.println("ERROR: Unsupported audio format (Only .wav files are supported).");
        } catch (IOException e) {
            System.err.println("ERROR: File read error.");
        } catch (LineUnavailableException e) {
            System.err.println("ERROR: Sound card/line is busy or unavailable.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

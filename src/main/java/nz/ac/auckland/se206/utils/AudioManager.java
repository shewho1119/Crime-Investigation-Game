package nz.ac.auckland.se206.utils;

import java.io.File;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class AudioManager {
  private static MediaPlayer mediaPlayer;

  public static void playAudio(String audioFilePath) {
    Media media = new Media(new File(audioFilePath).toURI().toString());
    mediaPlayer = new MediaPlayer(media);
    mediaPlayer.play();
  }

  public static void stopAudio() {
    if (mediaPlayer != null) {
      mediaPlayer.stop();
    }
  }

  public static void pauseAudio() {
    if (mediaPlayer != null) {
      mediaPlayer.pause();
    }
  }

  public static void resumeAudio() {
    if (mediaPlayer != null && mediaPlayer.getStatus() == MediaPlayer.Status.PAUSED) {
      mediaPlayer.play();
    }
  }
}

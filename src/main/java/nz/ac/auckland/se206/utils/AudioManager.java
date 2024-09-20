package nz.ac.auckland.se206.utils;

import java.io.File;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class AudioManager {
  private static MediaPlayer backgroundMediaPlayer;
  private static MediaPlayer mediaPlayer;

  /**
   * Play audio file
   * 
   * @param audioFilePath path to audio file
   */
  public static void playAudio(String audioFilePath) {
    // Create a Media object from the audio file
    Media media = new Media(new File(audioFilePath).toURI().toString());
    mediaPlayer = new MediaPlayer(media);

    // Play the audio file
    mediaPlayer.play();
  }

  /**
   * Play intro audio file
   * 
   * @param introAudioFilePath path to intro audio file
   */
  public static void playIntroAudio(String introAudioFilePath) {
    // Create a Media object from the intro audio file
    Media media = new Media(new File(introAudioFilePath).toURI().toString());
    mediaPlayer = new MediaPlayer(media);

    // Set background volume low so you can hear the intro audio
    backgroundMediaPlayer.setVolume(0.05);
    mediaPlayer.play();

    // Set background volume back to normal after intro audio finishes
    mediaPlayer.setOnEndOfMedia(
        () -> {
          backgroundMediaPlayer.setVolume(0.25);
        });
  }

  /**
   * Play background audio file
   * 
   * @param backgroundAudioFilePath path to background audio file
   */
  public static void playBackgroundAudio(String backgroundAudioFilePath) {
    // Create a Media object from the background audio file
    Media media1 = new Media(new File(backgroundAudioFilePath).toURI().toString());
    backgroundMediaPlayer = new MediaPlayer(media1);

    // Play the background audio file
    backgroundMediaPlayer.setVolume(0.25);
    backgroundMediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
    backgroundMediaPlayer.play();
  }

  /**
   *  Stop audio file
   */
  public static void stopAudio() {
    // Stop the audio file
    if (mediaPlayer != null) {
      mediaPlayer.stop();
    }
  }

  /**
   * Pause audio file
   */
  public static void pauseAudio() {
    if (mediaPlayer != null) {
      mediaPlayer.pause();
    }
  }

  /**
   * Resume audio file
   */
  public static void resumeAudio() {
    if (mediaPlayer != null && mediaPlayer.getStatus() == MediaPlayer.Status.PAUSED) {
      mediaPlayer.play();
    }
  }
}

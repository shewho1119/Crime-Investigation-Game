package nz.ac.auckland.se206.utils;

import java.io.File;
import javafx.scene.image.ImageView;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * AudioManager class to handle audio files for the game.
 */
public class AudioManager {
  private static boolean isPlayingIntro = false;
  private static MediaPlayer backgroundMediaPlayer;
  private static MediaPlayer mediaPlayer;

  private static ImageView skipIntroBtn;

  /**
   * Play audio file for the background music.
   *
   * @param audioFilePath path to audio file.
   */
  public static void playAudio(String audioFilePath) {
    // Create a Media object from the audio file
    Media media = new Media(new File(audioFilePath).toURI().toString());
    mediaPlayer = new MediaPlayer(media);

    // Play the audio file
    mediaPlayer.play();
  }

  /**
   * Play background audio file for the background music.
   * 
   * @param skipIntroButton skip intro button image view.
   */
  public static void setSkipIntroButton(ImageView skipIntroButton) {
    skipIntroBtn = skipIntroButton;
  }

  /**
   * Play intro audio file when first opening up the crime scene.
   *
   * @param introAudioFilePath path to intro audio file.
   */
  public static void playIntroAudio(String introAudioFilePath, Runnable onIntroFinished) {
    // Create a Media object from the intro audio file
    isPlayingIntro = true;
    Media media = new Media(new File(introAudioFilePath).toURI().toString());
    mediaPlayer = new MediaPlayer(media);

    // Set background volume low so you can hear the intro audio
    backgroundMediaPlayer.setVolume(0.05);
    mediaPlayer.play();

    // Set background volume back to normal after intro audio finishes
    mediaPlayer.setOnEndOfMedia(
        () -> {
          isPlayingIntro = false;
          if (backgroundMediaPlayer != null) {
            backgroundMediaPlayer.setVolume(0.25);
          }
          // Execute callback to notify the controller
          if (onIntroFinished != null) {
            System.out.println("Intro audio finished");
            if (skipIntroBtn != null) {
              skipIntroBtn.setVisible(false);
            }
            onIntroFinished.run();
          }
        });
  }

  /**
   * Play background audio file for the background music.
   *
   * @param backgroundAudioFilePath path to background audio file.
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

  /** Skip intro audio file when skip intro button is clicked. */
  public static void skipIntroAudio() {
    // Stop the intro audio file
    if (mediaPlayer != null) {
      isPlayingIntro = false;
      mediaPlayer.stop();
      if (!backgroundMediaPlayer.isMute()) {
        backgroundMediaPlayer.setVolume(0.25);
      }
    }
  }

  /** Mute audio file when mute button is clicked. */
  public static void muteAudio() {
    if (backgroundMediaPlayer != null) {
      backgroundMediaPlayer.setMute(true);
      mediaPlayer.setMute(true);
    }
  }

  /** Unmute audio file when the unmute button is clicked. */
  public static void unmuteAudio() {
    if (backgroundMediaPlayer != null) {
      backgroundMediaPlayer.setMute(false);
    }
    if (mediaPlayer != null) {
      mediaPlayer.setMute(false);
    }
  }

  /**
   * Check if audio is muted when opening the room scene.
   *
   * @return true if audio is muted, false otherwise.
   */
  public static Boolean isMuted() {
    return backgroundMediaPlayer.isMute();
  }

  /**
   * Check if intro audio is playing to decide whether to show the skip intro button.
   *
   * @return true if intro audio is playing, false otherwise.
   */
  public static Boolean isPlayingIntro() {
    return isPlayingIntro;
  }
}

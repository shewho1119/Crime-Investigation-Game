package nz.ac.auckland.se206.utils;

import java.io.File;
import java.io.IOException;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;

/** A timer class for the game. */
public class Timer {

  private GameStateContext context;
  private int timeRemaining;
  private final int totalTime;
  private MediaPlayer mediaPlayer;
  private Timeline timeline;

  /**
   * Constructs a new Timer with the given number of seconds and game state context.
   *
   * @param seconds the number of seconds for the timer
   * @param context the context of the game state
   */
  public Timer(int seconds, GameStateContext context) {
    this.timeRemaining = seconds;
    this.totalTime = seconds;
    this.context = context;
    timeline =
        new Timeline(
            new KeyFrame(
                Duration.seconds(1),
                event -> {
                  updateTimer();
                }));

    timeline.setCycleCount(Timeline.INDEFINITE);
    timeline.playFromStart();
  }

  /**
   * Updates the timer by decrementing the time remaining by 1 second. If the time remaining is 0,
   * the timer stops and the onTimerFinished method is called.
   */
  private void updateTimer() {
    if (timeRemaining > 0) {
      timeRemaining--;
      Platform.runLater(TimeManager::updateLabel);
    } else {
      timeline.stop();
      onTimerFinished();
    }
  }

  /** When the timer finishes, the root view is set to makingGuess and the guessing state is set. */
  private void onTimerFinished() {
    Platform.runLater(
        () -> {
          try {
            App.setRoot("makingGuess");
          } catch (IOException e) {
            e.printStackTrace();
          }
          playMedia("src\\main\\resources\\sounds\\timesUp.mp3");
          context.setState(context.getGuessingState());
        });
  }

  /**
   * Getter for the time remaining.
   *
   * @return the time remaining in seconds
   */
  public int getTimeRemaining() {
    return timeRemaining;
  }

  public int getTotalTime() {
    return totalTime;
  }

  /**
   * Formats the time in minutes and seconds.
   *
   * @param totalSeconds the current time left in seconds
   * @return the formatted time in minutes and seconds
   */
  public String formatTime(int totalSeconds) {
    int minutes = totalSeconds / 60;
    int seconds = totalSeconds % 60;
    return String.format("%02d:%02d", minutes, seconds);
  }

  /**
   * Method to play mp3 files.
   *
   * @param path the path of the mp3 file
   */
  private void playMedia(String path) {
    Media media = new Media(new File(path).toURI().toString());
    mediaPlayer = new MediaPlayer(media);
    mediaPlayer.play();
  }

  /** Stops the timer. */
  public void stop() {
    timeline.stop();
  }
}

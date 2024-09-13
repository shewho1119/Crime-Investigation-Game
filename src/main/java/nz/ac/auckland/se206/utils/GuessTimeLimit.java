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
import nz.ac.auckland.se206.controllers.MakingGuessController;

/** A timer class for the guessing stage of the game. */
public class GuessTimeLimit {

  private GameStateContext context;
  private int timeRemaining;
  private MediaPlayer mediaPlayer;
  private Timeline timeline;

  /**
   * Constructs a new GuessTimeLimit with the given number of seconds and game state context.
   *
   * @param seconds the number of seconds for the timer
   * @param context the context of the game state
   */
  public GuessTimeLimit(int seconds, GameStateContext context) {
    this.timeRemaining = seconds;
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
      Platform.runLater(GuessTimeLimitManager::updateLabel); // Update all labels via TimerManager
    } else {
      timeline.stop();
      onTimerFinished();
    }
  }

  /**
   * When the timer finishes, the root view is set to gameOverLoss and the game over state is set.
   */
  private void onTimerFinished() {
    MakingGuessController controller = MakingGuessController.getInstance();
    if (controller != null) {
      String textFieldValue = controller.evidenceTextField.getText().trim();
      String selectedThief = controller.thiefDropDown.getValue();

      if (textFieldValue.isEmpty() || selectedThief == null) {
        Platform.runLater(
            () -> {
              try {
                App.setRoot("gameOverLoss");
              } catch (IOException e) {
                e.printStackTrace();
              }
              playMedia("src\\main\\resources\\sounds\\noGuessInTime.mp3");
              context.setState(context.getGameOverState());
            });
      } else {
        try {
          controller.onSubmitGuess();
        } catch (IOException e) {
          e.printStackTrace();
        }
      }
    } else {
      System.err.println("Controller instance is null.");
    }
  }

  /**
   * Format the time in seconds to mm:ss format.
   *
   * @param totalSeconds the total number of seconds left on the timer
   * @return the formatted time in mm:ss format
   */
  public String formatTime(int totalSeconds) {
    int minutes = totalSeconds / 60;
    int seconds = totalSeconds % 60;
    return String.format("%02d:%02d", minutes, seconds);
  }

  /**
   * Plays the media file at the given path.
   *
   * @param path the path of the media file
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

  public int getTimeRemaining() {
    return timeRemaining;
  }
}

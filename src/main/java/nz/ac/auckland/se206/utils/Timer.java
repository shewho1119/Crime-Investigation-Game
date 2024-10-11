package nz.ac.auckland.se206.utils;

import java.io.IOException;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.util.Duration;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.controllers.MakingGuessController;

/** A timer class for the game. */
public class Timer {
  private static GameStateContext context = GameStateContext.getInstance();

  private final int totalTime;
  private int timeRemaining;
  private String timerName;
  private Timeline timeline;

  /**
   * Constructs a new Timer with the given number of seconds and game state context.
   *
   * @param seconds the number of seconds for the timer
   * @param context the context of the game state
   */
  public Timer(int seconds, GameStateContext context, String timerName) {
    this.timeRemaining = seconds;
    this.timerName = timerName;
    this.totalTime = seconds;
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
    // Check which timer has finished
    if (timerName.equals("roomTimer")) {
      Boolean readyToGuess = !context.checkGuessRequirements().contains("false");
      if (readyToGuess) {
        // If the room timer has finished and they have met the requirements, transition to the
        // makingGuess view
        Platform.runLater(
            () -> {
              // Stop the timer and transition to the guessing state
              App.setRoot("makingGuess");
              context.setState(context.getGuessingState());
            });
      } else {
        // If the room timer has finished and they have not met the requirements, transition to loss
        Platform.runLater(
            () -> {
              // Stop the timer and transition to the guessing state
              App.setRoot("gameOverLoss");
              context.setState(context.getGameOverState());
            });
      }
    } else if (timerName.equals("guessTimer")) {
      // If the guess timer has finished, submit the guess and transition to the gameover view
      MakingGuessController controller = MakingGuessController.getInstance();
      if (controller != null) {
        try {
          // Submit the guess
          controller.onSubmitGuess();
        } catch (IOException e) {
          e.printStackTrace();
        }
      } else {
        System.err.println("Controller instance is null.");
      }
    }
  }

  /**
   * Getter for the time remaining.
   *
   * @return the time remaining in seconds
   */
  public int getTimeRemaining() {
    return timeRemaining;
  }

  /**
   * Getter for the total time.
   *
   * @return the total time in seconds
   */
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

  /** Stops the timer, to be called when moving on to the next scene or it ends. */
  public void stop() {
    timeline.stop();
  }
}

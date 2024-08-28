package nz.ac.auckland.se206.utils;

import javafx.scene.control.Label;
import nz.ac.auckland.se206.GameStateContext;

/**
 * A time manager class for the guessing stage timer. This class is responsible for managing the
 * guessing timer.
 */
public class GuessTimeLimitManager {

  private static GuessTimeLimit timer;
  private static Label label;

  /**
   * Starts a new timer with the given number of seconds and game state context.
   *
   * @param seconds the number of seconds for the timer
   * @param context the context of the game state
   */
  public static void startTimer(int seconds, GameStateContext context) {
    timer = new GuessTimeLimit(seconds, context);
  }

  /**
   * Sets the label to be updated with the time remaining.
   *
   * @param label1 the label to be updated
   */
  public static void setLabel(Label label1) {
    label = label1;
    if (timer != null) {
      label1.setText(timer.formatTime(timer.getTimeRemaining()));
    }
  }

  /** Updates the label with the time remaining on the timer. */
  public static void updateLabel() {
    if (timer != null) {
      label.setText(timer.formatTime(timer.getTimeRemaining()));
    }
  }

  /** Stops the timer. */
  public static void stopTimer() {
    timer.stop();
  }

  /**
   * Gets the time remaining on the timer.
   *
   * @return the time remaining on the timer in seconds
   */
  public static int getTimeRemaining() {
    if (timer != null) {
      return timer.getTimeRemaining();
    }
    return 0; // Or throw an exception or handle appropriately
  }
}

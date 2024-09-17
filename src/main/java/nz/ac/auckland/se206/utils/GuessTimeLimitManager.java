package nz.ac.auckland.se206.utils;

import javafx.scene.control.Label;
import javafx.scene.shape.Arc;
import nz.ac.auckland.se206.GameStateContext;

/**
 * A time manager class for the guessing stage timer. This class is responsible for managing the
 * guessing timer.
 */
public class GuessTimeLimitManager {

  private static Arc localArc1;
  private static Arc localArc2;
  private static Arc localArc3;
  private static Arc localArc4;
  private static Arc localArc5;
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

  public static void setArcs(Arc arc1, Arc arc2, Arc arc3, Arc arc4, Arc arc5) {
    localArc1 = arc1;
    localArc2 = arc2;
    localArc3 = arc3;
    localArc4 = arc4;
    localArc5 = arc5;
    int timeRemaining = timer.getTimeRemaining();
    double totalTime = timer.getTotalTime();
    double angle = (timeRemaining / totalTime) * 360;
    Arc[] arcs = {localArc1, localArc2, localArc3, localArc4, localArc5};
    for (Arc arc : arcs) {
      arc.setLength(angle);
    }
  }

  /** Updates the label with the time remaining on the timer. */
  public static void updateLabel() {
    if (timer != null) {
      label.setText(timer.formatTime(timer.getTimeRemaining()));
      int timeRemaining = timer.getTimeRemaining();
      double totalTime = timer.getTotalTime();
      double angle = (timeRemaining / totalTime) * 360;
      Arc[] arcs = {localArc1, localArc2, localArc3, localArc4, localArc5};
      for (Arc arc : arcs) {
        arc.setLength(angle);
      }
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

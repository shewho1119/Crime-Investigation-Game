package nz.ac.auckland.se206.utils;

import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import nz.ac.auckland.se206.GameStateContext;

/**
 * A time manager class for the game.
 * This class is responsible for managing the game timer,
 * updating the timer display, and handling the visual representation
 * of the remaining time using arcs and labels.
 */
public class TimeManager {

  // Static fields for UI components and timer management
  private static Arc localArc1;
  private static Arc localArc2;
  private static Arc localArc3;
  private static Arc localArc4;
  private static Arc localArc5;
  private static Label label; // Label to display the time remaining
  private static Timer timer; // The timer object
  private static final double WARNING_TIME = 60; // Time in seconds when the timer changes color
  private static final Color START_COLOUR = Color.web("#52ab2c"); // Initial color (green)
  private static final Color END_COLOUR = Color.RED; // Final color (red) when time is up

  /**
   * Starts a new timer with the given number of seconds and game state context.
   *
   * @param seconds the number of seconds for the timer
   * @param context the context of the game state
   * @param timerName the name of the timer (for identification)
   */
  public static void startTimer(int seconds, GameStateContext context, String timerName) {
    // Initialize the timer with specified parameters
    timer = new Timer(seconds, context, timerName);
  }

  /**
   * Sets the label to be updated with the time remaining.
   *
   * @param label1 the label to be updated
   */
  public static void setLabel(Label label1) {
    // Assign the provided label to the static label variable
    label = label1;

    if (timer != null) {
      // If the timer is running, update the label with the current time remaining
      label1.setText(timer.formatTime(timer.getTimeRemaining()));
    }
  }

  /**
   * Sets the arcs to be updated with the time remaining.
   * The arcs will change color when the time remaining is less than the warning time.
   *
   * @param arc1 the first arc
   * @param arc2 the second arc
   * @param arc3 the third arc
   * @param arc4 the fourth arc
   * @param arc5 the fifth arc
   */
  public static void setArcs(Arc arc1, Arc arc2, Arc arc3, Arc arc4, Arc arc5) {
    // Assign the provided arcs to the static arc variables
    localArc1 = arc1;
    localArc2 = arc2;
    localArc3 = arc3;
    localArc4 = arc4;
    localArc5 = arc5;

    if (timer != null) {
      // If the timer is running, update the arcs with the current time remaining
      updateArcs();
    }
  }

  /** Updates the label with the time remaining on the timer. */
  public static void updateLabel() {
    if (timer != null) {
      // Update the label text with the formatted time remaining
      label.setText(timer.formatTime(timer.getTimeRemaining()));
      // Update the arcs to reflect the new time remaining
      updateArcs();
    }
  }

  /**
   * Updates the arcs with the time remaining on the timer.
   * The arcs will change color and length based on the time remaining.
   */
  private static void updateArcs() {
    // Calculate the angle of the arc based on the time remaining
    int timeRemaining = timer.getTimeRemaining();
    double totalTime = timer.getTotalTime();
    // Calculate the angle proportionally to the time remaining
    double angle = (timeRemaining / totalTime) * 360;

    // Determine the color of the arcs based on the time remaining
    Color color = START_COLOUR; // Default color
    if (timeRemaining <= WARNING_TIME) {
      // If time is below the warning threshold, interpolate the color towards END_COLOUR
      double fraction = timeRemaining / WARNING_TIME;
      color = interpolateColor(END_COLOUR, START_COLOUR, fraction);
    }

    // Create an array of arcs to update them in a loop
    Arc[] arcs = {localArc1, localArc2, localArc3, localArc4, localArc5};
    for (Arc arc : arcs) {
      // Set the stroke color of each arc
      arc.setStroke(color);
      // Set the length of each arc to represent the time remaining
      arc.setLength(angle);
    }
  }

  /**
   * Interpolates the color between two colors based on a fraction.
   * Used to smoothly transition the arc color as time runs out.
   *
   * @param start the start color (when time is up)
   * @param end the end color (initial color)
   * @param fraction the fraction between 0 and 1 representing the proportion of time remaining
   * @return the interpolated color
   */
  private static Color interpolateColor(Color start, Color end, double fraction) {
    // Calculate the red, green, and blue components by interpolating between start and end colors
    double r = start.getRed() + (end.getRed() - start.getRed()) * fraction;
    double g = start.getGreen() + (end.getGreen() - start.getGreen()) * fraction;
    double b = start.getBlue() + (end.getBlue() - start.getBlue()) * fraction;
    // Return the new color with full opacity
    return new Color(r, g, b, 1.0);
  }

  /**
   * Gets the time remaining on the timer.
   *
   * @return the time remaining on the timer in seconds
   */
  public static int getTimeRemaining() {
    if (timer != null) {
      // Return the current time remaining from the timer
      return timer.getTimeRemaining();
    }
    // If timer is null, return 0
    return 0;
  }

  /** Stops the timer and any associated updates. */
  public static void stopTimer() {
    if (timer != null) {
      // Stop the timer
      timer.stop();
    }
  }
}

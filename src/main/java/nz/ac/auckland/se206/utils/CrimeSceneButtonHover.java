package nz.ac.auckland.se206.utils;

import javafx.animation.ScaleTransition;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.util.Duration;

/**
 * Adds hover effects to the crime scene button, including scaling and color adjustments.
 */
public class CrimeSceneButtonHover {
  /**
   * Adds hover effects to the crime scene button, including scaling and color adjustments.
   *
   * @param anchorPane the pane containing the button
   * @param imageView the image of the button
   */
  public static void addCrimeSceneButtonHoverEffect(AnchorPane anchorPane, ImageView imageView) {
    // Create scale transition and color adjust effect
    ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(100), anchorPane);
    ColorAdjust colorAdjust = new ColorAdjust();

    // Set scale transition properties
    scaleTransition.setFromX(1.0);
    scaleTransition.setFromY(1.0);

    // Set color adjust properties
    anchorPane.setOnMouseEntered(
        event -> {
          // Set scale transition properties
          scaleTransition.setToX(1.05);
          scaleTransition.setToY(1.05);
          scaleTransition.playFromStart();
          colorAdjust.setSaturation(0);
          imageView.setEffect(colorAdjust);

          // Set cursor to hand
          Node node = (Node) event.getSource();
          node.setCursor(Cursor.HAND);
        });

    // Set color adjust properties
    anchorPane.setOnMouseExited(
        event -> {
          scaleTransition.setToX(1.0);
          scaleTransition.setToY(1.0);
          scaleTransition.playFromStart();
          colorAdjust.setSaturation(-1);
          imageView.setEffect(colorAdjust);

          // Set cursor to default
          Node node = (Node) event.getSource();
          node.setCursor(Cursor.DEFAULT);
        });
  }
}

package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.animation.KeyFrame;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Arc;
import javafx.util.Duration;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.TimeManager;

public class ServerController {
  private static GameStateContext context = GameStateContext.getInstance();

  @FXML private AnchorPane crimeSceneButtonPane;
  @FXML private Arc arcTimer51, arcTimer52, arcTimer53, arcTimer54, arcTimer55;
  @FXML private ImageView cord2, leoServerRoom, IdCard, idNumber;
  @FXML private ImageView crimeSceneButtonImage;
  @FXML private Label timerLabel5;

  // Variables to track drag status
  private double initialX;
  private double initialY;

  private boolean isDragging = false; // Track if the cord is being dragged
  private boolean isDropping = false; // Track if drop animation is active
  private Timeline dropAnimation; // Declare dropAnimation as a class-level field

  // Boundary box limits
  private final double boxLeftX = 265;
  private final double boxRightX = 385;
  private final double boxTopY = 235;
  private final double boxBottomY = 275;

  @FXML
  public void initialize() {
    TimeManager.setLabel(timerLabel5);
    TimeManager.setArcs(arcTimer51, arcTimer52, arcTimer53, arcTimer54, arcTimer55);

    ColorAdjust colorAdjust = new ColorAdjust();
    colorAdjust.setSaturation(-1);
    crimeSceneButtonImage.setEffect(colorAdjust);
    addCrimeSceneButtonHoverEffect(crimeSceneButtonPane, crimeSceneButtonImage);

    IdCard.setVisible(false); // Hide ID card initially
    idNumber.setVisible(true); // Ensure idNumber is visible initially
  }

  @FXML
  public void onKeyPressed(KeyEvent event) {
    System.out.println("Key " + event.getCode() + " pressed");
  }

  @FXML
  public void onKeyReleased(KeyEvent event) {
    System.out.println("Key " + event.getCode() + " released");
  }

  /**
   * Called when the drag is detected on cord2. Start the drag and store the initial mouse
   * coordinates.
   */
  @FXML
  private void startDrag(MouseEvent event) {
    initialX = event.getSceneX() - cord2.getLayoutX();
    initialY = event.getSceneY() - cord2.getLayoutY();
    isDragging = true; // Drag has started, prevent drop animation
    if (dropAnimation != null) {
      dropAnimation.stop(); // Stop any active drop animation when dragging begins
    }
  }

  /** Handle drag event for cord2 */
  @FXML
  private void drag(MouseEvent event) {
    double newX = event.getSceneX() - initialX;
    double newY = event.getSceneY() - initialY;

    // Move cord2 to new position
    cord2.setLayoutX(newX);
    cord2.setLayoutY(newY);
  }

  /**
   * Called when the drag is completed (mouse released). If cord2 is outside the boundary box, it
   * will drop slowly downwards with an animation.
   */
  @FXML
  private void drop(MouseEvent event) {
    isDragging = false; // Dragging has stopped

    double currentX = cord2.getLayoutX();
    double currentY = cord2.getLayoutY();

    // Check if cord2 is outside the boundary box
    if (currentX < boxLeftX
        || currentX > boxRightX
        || currentY < boxTopY
        || currentY > boxBottomY) {

      // Show the ID card when the cord exits the box
      IdCard.setVisible(true);
      IdCard.toFront(); // Bring ID card to the front

      // Prevent multiple animations from running at the same time
      if (!isDropping) {
        isDropping = true;

        // Initialize the Timeline to animate the drop
        dropAnimation =
            new Timeline(
                new KeyFrame(
                    Duration.millis(100),
                    e -> {
                      if (!isDragging) { // Only drop if not dragging
                        double newY = cord2.getLayoutY() + 30; // Increase Y by 30 each frame

                        // Stop the animation if cord reaches the bottom Y of the scene (e.g., 514)
                        if (newY >= 514) {
                          cord2.setLayoutY(514); // Set the final Y position
                          dropAnimation.stop(); // Stop the animation properly
                          isDropping = false; // Reset dropping status
                        } else {
                          cord2.setLayoutY(newY); // Continue moving the cord down
                        }
                      }
                    }));
        dropAnimation.setCycleCount(Timeline.INDEFINITE); // Run until it stops
        dropAnimation.play(); // Start the animation
      }
    }
  }

  @FXML
  private void openMap(MouseEvent event) throws ApiProxyException, IOException {
    App.setRoot("map");
  }

  @FXML
  private void handleCrimesceneReturn(MouseEvent event) throws IOException {
    App.setRoot("room");
  }

  @FXML
  public void handleMouseEntered(MouseEvent event) {
    context.handleMouseEntered(event);
  }

  @FXML
  public void handleMouseExited(MouseEvent event) {
    context.handleMouseExited(event);
  }

  /**
   * Adds a pop-out hover effect to an anchor pane.
   *
   * @param anchorPane The anchor pane to apply the hover effect.
   * @param imageView The image view to apply the hover effect.
   */
  private void addCrimeSceneButtonHoverEffect(AnchorPane anchorPane, ImageView imageView) {
    ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(100), anchorPane);
    ColorAdjust colorAdjust = new ColorAdjust();

    scaleTransition.setFromX(1.0);
    scaleTransition.setFromY(1.0);

    anchorPane.setOnMouseEntered(
        event -> {
          scaleTransition.setToX(1.05);
          scaleTransition.setToY(1.05);
          scaleTransition.playFromStart();
          colorAdjust.setSaturation(0);
          imageView.setEffect(colorAdjust);
          Node node = (Node) event.getSource();
          node.setCursor(Cursor.HAND);
        });

    anchorPane.setOnMouseExited(
        event -> {
          scaleTransition.setToX(1.0);
          scaleTransition.setToY(1.0);
          scaleTransition.playFromStart();
          colorAdjust.setSaturation(-1);
          imageView.setEffect(colorAdjust);
          Node node = (Node) event.getSource();
          node.setCursor(Cursor.DEFAULT);
        });
  }

  // Reveals the ID card
  @FXML
  private void reveal(MouseEvent event) {
    IdCard.setVisible(false); // Hide the ID card
    idNumber.setVisible(true); // Show the idNumber
    idNumber.toFront(); // Bring idNumber to the front
  }

  // Goes back to ID card when clicked
  @FXML
  private void backwards(MouseEvent event) {
    idNumber.setVisible(false); // Hide the idNumber
    IdCard.setVisible(true); // Show the ID card
    IdCard.toFront(); // Bring ID card to the front
  }
}

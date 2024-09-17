package nz.ac.auckland.se206.controllers;

import java.io.IOException;
<<<<<<< Updated upstream
import javafx.event.ActionEvent;
=======
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
>>>>>>> Stashed changes
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.TimeManager;

public class ServerController {
  private static GameStateContext context = GameStateContext.getInstance();

<<<<<<< Updated upstream
  private static boolean isCord1Clicked = false;
  private static boolean isCord2Clicked = false;
  private static boolean isCord3Clicked = false;

=======
>>>>>>> Stashed changes
  @FXML private Label timerLabel5;
  @FXML private ImageView cord2, leoServerRoom, IdCard, idNumber;

<<<<<<< Updated upstream
  @FXML private Button idbtn; // Button to reveal the ID card
  @FXML private ImageView IdCard; // The ID card image view
  @FXML private ImageView cord1, cord2, cord3; // The cord images
=======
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
>>>>>>> Stashed changes

  @FXML
  public void initialize() {
    TimeManager.setLabel(timerLabel5);
<<<<<<< Updated upstream
    idbtn.setDisable(true); // Disable idbtn by default
    IdCard.setVisible(false); // Hide the IdCard by default
    if (isCord1Clicked) {
      cord1.setVisible(false); // Cord 1 was clicked, keep it hidden
      idbtn.setDisable(false); // Enable the idbtn
    }
    if (isCord2Clicked) {
      cord2.setVisible(false); // Cord 2 was clicked, keep it hidden
    }
    if (isCord3Clicked) {
      cord3.setVisible(false); // Cord 3 was clicked, keep it hidden
    }
  }

  /**
   * Handles the action of navigating back to the map.
   *
   * @param event the action event triggered by the open map button
   * @throws ApiProxyException if there is an error communicating with the API proxy
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void openMap(MouseEvent event) throws ApiProxyException, IOException {
    App.setRoot("map");
=======
    IdCard.setVisible(false); // Hide ID card initially
>>>>>>> Stashed changes
  }

  /**
   * Handles the key pressed event.
   *
   * @param event the key event
   */
  @FXML
  public void onKeyPressed(KeyEvent event) {
    System.out.println("Key " + event.getCode() + " pressed");
  }

  /**
   * Handles the key released event.
   *
   * @param event the key event
   */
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

  // Reveals the ID card
  @FXML
<<<<<<< Updated upstream
  private void dissapear(MouseEvent event) {
    ImageView clickedCord = (ImageView) event.getSource();
    clickedCord.setVisible(false); // Hide the clicked cord

    if (clickedCord == cord1) {
      isCord1Clicked = true; // Mark cord 1 as clicked
      idbtn.setDisable(false); // Enable idbtn after cord1 is gone
    } else if (clickedCord == cord2) {
      isCord2Clicked = true; // Mark cord 2 as clicked
    } else if (clickedCord == cord3) {
      isCord3Clicked = true; // Mark cord 3 as clicked
    }
  }

  // Handles the action when idbtn is clicked
  @FXML
  private void handleButtonClick1(ActionEvent event) {
    IdCard.setVisible(true); // Make the ID card visible
    IdCard.toFront(); // Bring the ID card to the front
=======
  private void reveal(MouseEvent event) {
    idNumber.setVisible(true); // Show the ID card when it's clicked
    idNumber.toFront(); // Bring it to the front
    IdCard.setVisible(false); // Hide the ID card
>>>>>>> Stashed changes
  }

  @FXML
  private void backwards(MouseEvent event) {
    idNumber.setVisible(false); // Show the ID card when it's clicked
    idNumber.toBack(); // Bring it to the front
    IdCard.setVisible(true);
  }
}

package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.TimeManager;

public class ServerController {
  private static GameStateContext context = GameStateContext.getInstance();

  private static boolean isCord1Clicked = false;
  private static boolean isCord2Clicked = false;
  private static boolean isCord3Clicked = false;

  @FXML private Label timerLabel5;

  @FXML private ImageView IdCard, interactableIdCard; // The ID card image view
  @FXML private ImageView cord1, cord2, cord3; // The cord images
  @FXML private ImageView leoServerRoom; // Background image

  @FXML
  public void initialize() {
    TimeManager.setLabel(timerLabel5);
    IdCard.setVisible(false); // Hide the IdCard by default
    interactableIdCard.setVisible(false); // Make the interactable IdCard invisible initially

    // Bind only leoServerRoom to the scene's width and height, so it resizes dynamically
    addSceneListener(leoServerRoom);

    // Restore the state of clicked cords and make interactableIdCard visible if cord1 was clicked
    if (isCord1Clicked) {
      cord1.setVisible(false); // Cord 1 was clicked, keep it hidden
      interactableIdCard.setVisible(true); // Enable and show interactableIdCard
    }
    if (isCord2Clicked) {
      cord2.setVisible(false); // Cord 2 was clicked, keep it hidden
    }
    if (isCord3Clicked) {
      cord3.setVisible(false); // Cord 3 was clicked, keep it hidden
    }
  }

  /**
   * Add a listener to the scene property of an ImageView. Once the ImageView is added to the scene,
   * dynamically bind its width and height properties to the scene's dimensions.
   *
   * @param imageView the ImageView to bind
   */
  private void addSceneListener(ImageView imageView) {
    imageView
        .sceneProperty()
        .addListener(
            new ChangeListener<>() {
              @Override
              public void changed(
                  ObservableValue<? extends javafx.scene.Scene> observable,
                  javafx.scene.Scene oldScene,
                  javafx.scene.Scene newScene) {
                if (newScene != null) {
                  bindImageViewToScene(imageView);
                }
              }
            });
  }

  /**
   * Dynamically binds the fitWidth and fitHeight properties of an ImageView to match the size of
   * the scene.
   *
   * @param imageView the ImageView to be resized dynamically (only applies to leoServerRoom)
   */
  private void bindImageViewToScene(ImageView imageView) {
    imageView.fitWidthProperty().bind(Bindings.selectDouble(imageView.getScene().widthProperty()));
    imageView
        .fitHeightProperty()
        .bind(Bindings.selectDouble(imageView.getScene().heightProperty()));
  }

  /**
   * Set the application to full-screen mode.
   *
   * @param stage the primary stage
   */
  public void setFullScreen(Stage stage) {
    stage.setFullScreen(true);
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

  @FXML
  public void handleMouseEntered(MouseEvent event) {
    context.handleMouseEntered(event);
  }

  @FXML
  public void handleMouseExited(MouseEvent event) {
    context.handleMouseExited(event);
  }

  // Handles the disappearance of cords when clicked
  @FXML
  private void dissapear(MouseEvent event) {
    ImageView clickedCord = (ImageView) event.getSource();
    clickedCord.setVisible(false); // Hide the clicked cord

    if (clickedCord == cord1) {
      isCord1Clicked = true; // Mark cord 1 as clicked
      interactableIdCard.setVisible(true); // Show interactableIdCard after cord1 is clicked
    } else if (clickedCord == cord2) {
      isCord2Clicked = true; // Mark cord 2 as clicked
    } else if (clickedCord == cord3) {
      isCord3Clicked = true; // Mark cord 3 as clicked
    }
  }

  // Handles the action when interactableIdCard is clicked
  @FXML
  private void forward(MouseEvent event) {
    if (isCord1Clicked) { // Ensure that cord1 is clicked before allowing this interaction
      IdCard.setVisible(true); // Make the ID card visible
      IdCard.toFront(); // Bring the ID card to the front
    }
  }
}

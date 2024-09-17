package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Arc;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.TimeManager;

public class ServerController {
  private static GameStateContext context = GameStateContext.getInstance();

  private static boolean isCord1Clicked = false;
  private static boolean isCord2Clicked = false;
  private static boolean isCord3Clicked = false;

  @FXML private Arc arcTimer51;
  @FXML private Arc arcTimer52;
  @FXML private Arc arcTimer53;
  @FXML private Arc arcTimer54;
  @FXML private Arc arcTimer55;
  @FXML private Label timerLabel5;

  @FXML private Button idbtn; // Button to reveal the ID card
  @FXML private ImageView IdCard; // The ID card image view
  @FXML private ImageView cord1, cord2, cord3; // The cord images

  @FXML
  public void initialize() {
    TimeManager.setLabel(timerLabel5);
    TimeManager.setArcs(arcTimer51, arcTimer52, arcTimer53, arcTimer54, arcTimer55);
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
  }

  @FXML
  private void handleCrimesceneReturn(MouseEvent event) throws IOException {
    App.setRoot("room"); // Switches to room.fxml
  }
}

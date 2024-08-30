package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.TimeManager;

/**
 * Controller class for the menu view. Handles user interactions on the main menu, including
 * transitioning to the game when the Play button is clicked.
 */
public class MapController {
  private static GameStateContext context = GameStateContext.getInstance();
  private static boolean isFirstTimeInit = true;

  @FXML private Button btnPlay;
  @FXML private Button btnExit;
  @FXML private Button btnCrimeScene;
  @FXML private Button btnManager;
  @FXML private Button btnCleaner;
  @FXML private Button btnRival;
  @FXML private ImageView menuImage;
  @FXML private ImageView mapImage;
  @FXML private Label timerLabel1;

  /**
   * Initializes the menu view. This method can be used to set up initial state or perform any
   * required setup when the menu is first displayed.
   */
  @FXML
  public void initialize() {
    if (isFirstTimeInit) {
      isFirstTimeInit = false;
      TimeManager.startTimer(300, context); // Start the timer if it's not already running
    }
    TimeManager.setLabel(timerLabel1);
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

  @FXML
  private void onCrimeScene(ActionEvent event) throws ApiProxyException, IOException {
    App.setRoot("room");
  }

  @FXML
  private void onPerson(MouseEvent event) throws ApiProxyException, IOException {
    String buttonId = ((Button) event.getSource()).getId();

    switch (buttonId) {
      case "btnManager":
        App.openChat(event, "Manager");
        break;
      case "btnCleaner":
        App.openChat(event, "Cleaner");
        break;
      case "btnRival":
        App.openChat(event, "Rival");
        break;
    }
  }
}

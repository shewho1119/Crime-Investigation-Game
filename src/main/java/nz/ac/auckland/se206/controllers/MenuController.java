package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.AudioManager;

/**
 * Controller class for the menu view. Handles user interactions on the main menu, including
 * transitioning to the game when the Play button is clicked.
 */
public class MenuController {
  private static GameStateContext context = GameStateContext.getInstance();

  @FXML private Button btnPlay;
  @FXML private Button btnExit;
  @FXML private Button btnCrimeScene;
  @FXML private Button btnManager;
  @FXML private Button btnCleaner;
  @FXML private Button btnRival;
  @FXML private ImageView menuImage;
  @FXML private ImageView mapImage;
  @FXML private ImageView exitglow;
  @FXML private ImageView startglow;

  /**
   * Initializes the menu view. This method can be used to set up initial state or perform any
   * required setup when the menu is first displayed.
   */
  @FXML
  public void initialize() {
    AudioManager.playBackgroundAudio("src/main/resources/sounds/backgroundMusic.mp3");

    // Initially hide the glow images
    exitglow.setVisible(false);
    startglow.setVisible(false);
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
   * Handles the mouse entered event.
   *
   * @param event the mouse event
   */
  @FXML
  public void handleMouseEntered(MouseEvent event) {
    context.handleMouseEntered(event);
    // Check which button triggered the event
    if (event.getSource() == btnExit) {
      exitglow.setVisible(true); // Show the exit glow
    } else if (event.getSource() == btnPlay) {
      startglow.setVisible(true); // Show the start glow
    }
  }

  /**
   * Handles the mouse exited event.
   *
   * @param event the mouse event
   */
  @FXML
  public void handleMouseExited(MouseEvent event) {
    context.handleMouseExited(event);
    // Check which button triggered the event
    if (event.getSource() == btnExit) {
      exitglow.setVisible(false); // Hide the exit glow
    } else if (event.getSource() == btnPlay) {
      startglow.setVisible(false); // Hide the start glow
    }
  }

  /**
   * Handles the action of clicking the Play button. Transitions the view from the menu to the game
   * started state.
   *
   * @param event the action event triggered by the play button
   * @throws ApiProxyException if there is an error communicating with the API proxy
   * @throws IOException if there is an I/O error during the scene transition
   */
  @FXML
  private void onPlayClick(ActionEvent event) throws ApiProxyException, IOException {
    App.setRoot("room");
  }

  /**
   * Handles the action of clicking the Exit button. Exits the application.
   *
   * @param event the action event triggered by the exit button
   * @throws ApiProxyException if there is an error communicating with the API proxy
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void onExitClick(ActionEvent event) throws ApiProxyException, IOException {
    Platform.exit();
  }
}

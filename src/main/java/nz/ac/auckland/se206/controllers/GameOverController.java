package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Rectangle;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.GuessTimeLimitManager;
import nz.ac.auckland.se206.utils.TimeManager;

/**
 * Controller class for the game over view. Handles user interactions within the room where the user
 * can check which person was the thief.
 */
public class GameOverController {

  private static GameStateContext context = new GameStateContext();
  private static String reasonText;
  private static boolean correctSuspect;

  @FXML private TextArea txtAreaReason;
  @FXML private Button btnExit;
  @FXML private Button btnPlayAgain;
  @FXML private Label txtWrongSuspect;
  @FXML private Label txtCorrectSuspect;

  /** Initializes the game over view for both win or loss. */
  @FXML
  public void initialize() {
    context.setState(context.getGameOverState());
    txtAreaReason.setText(reasonText);
    if (correctSuspect) {
      txtCorrectSuspect.setVisible(true);
    } else {
      txtWrongSuspect.setVisible(true);
    }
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
   * Handles mouse clicks on rectangles representing people in the room.
   *
   * @param event the mouse event triggered by clicking a rectangle
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void handleRectangleClick(MouseEvent event) throws IOException {
    Rectangle clickedRectangle = (Rectangle) event.getSource();
    context.handleRectangleClick(event, clickedRectangle.getId());
  }

  @FXML
  private void onPlayAgain(ActionEvent event) throws IOException {
    GameStateContext context = GameStateContext.getInstance();
    context.setState(context.getGameStartedState());

    TimeManager.stopTimer();
    GuessTimeLimitManager.stopTimer();

    reasonText = "";
    txtAreaReason.setText("");
    // Reset chat histories
    ChatController.clearChatHistory();
    // Reset make a guess requirements
    context.resetInteractions();
    // Fix the timer
    RoomController.setIsFirstTimeInit(true);

    App.setRoot("room");
  }

  public static void setText(String text) {
    reasonText = text;
  }

  public static void setCorrectSuspect(boolean correct) {
    correctSuspect = correct;
  }

  /**
   * Handles the exit button click event.
   *
   * @param event the action event triggered by clicking the guess button
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void onExitClick(ActionEvent event) throws IOException {
    Platform.exit();
  }
}

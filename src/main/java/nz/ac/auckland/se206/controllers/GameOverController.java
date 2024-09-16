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
import javafx.scene.text.Text;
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
  private static boolean selectedSuspect;
  private static boolean reasonGiven;
  private static boolean correctSuspect;

  @FXML private TextArea txtAreaReason;
  @FXML private Button btnExit;
  @FXML private Button btnPlayAgain;
  @FXML private Label txtWrongSuspect;
  @FXML private Label txtCorrectSuspect;
  @FXML private Label noArrest;
  @FXML private Text noInfo;
  @FXML private Text noSuspect;
  @FXML private Text noReasonCorrect;
  @FXML private Text noReasonIncorrect;

  public static void setText(String text) {
    reasonText = text;
  }

  public static void setSelectedSuspect(boolean selected) {
    selectedSuspect = selected;
  }

  public static void setReasonGiven(boolean given) {
    reasonGiven = given;
  }

  public static void setCorrectSuspect(boolean correct) {
    correctSuspect = correct;
  }

  /** Initializes the game over view for both win or loss. */
  @FXML
  public void initialize() {
    context.setState(context.getGameOverState());
    txtAreaReason.setText(reasonText);
    if (!selectedSuspect && !reasonGiven) {
      noInfo.setVisible(true);
      noArrest.setVisible(true);
    } else if (!selectedSuspect) {
      noSuspect.setVisible(true);
      noArrest.setVisible(true);
    } else if (!reasonGiven) {
      if (correctSuspect) {
        noReasonCorrect.setVisible(true);
        noArrest.setVisible(true);
      } else {
        noReasonIncorrect.setVisible(true);
        noArrest.setVisible(true);
      }
    } else {
      if (correctSuspect) {
        txtCorrectSuspect.setVisible(true);
      } else {
        txtWrongSuspect.setVisible(true);
      }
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

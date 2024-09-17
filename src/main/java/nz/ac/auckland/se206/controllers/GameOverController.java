package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Group;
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
  private static boolean reasonValidity = false;

  @FXML private TextArea txtAreaReason;
  @FXML private Label txtWrongSuspect;
  @FXML private Label txtCorrectSuspect;
  @FXML private Label noArrest;
  @FXML private Text noInfo;
  @FXML private Text noSuspect;
  @FXML private Text noReason;
  @FXML private Button btnPlayAgain;
  @FXML private Button btnExit;
  @FXML private Button btnViewAnswer;
  @FXML private Button btnHideAnswer;
  @FXML private Button btnPlayAgain1;
  @FXML private Button btnExit1;
  @FXML private Button btnViewAnswer1;
  @FXML private Button btnHideAnswer1;
  @FXML private Button btnRevealThief1;
  @FXML private Button btnPlayAgain2;
  @FXML private Button btnExit2;
  @FXML private Button btnViewAnswer2;
  @FXML private Button btnHideAnswer2;
  @FXML private Button btnShowFeedback2;
  @FXML private Button btnHideFeedback2;
  @FXML private Group revealThiefButtons;
  @FXML private Group noRevealThiefButtons;
  @FXML private Group showFeedbackButtons;
  @FXML private Rectangle revealBackground;
  @FXML private Text correctReveal;
  @FXML private Text incorrectReveal;
  @FXML private Text txtAnswer;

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

  public static void setReasonValidity(boolean validity) {
    reasonValidity = validity;
  }

  /** Initializes the game over view for both win or loss. */
  @FXML
  public void initialize() {
    context.setState(context.getGameOverState());

    if (!selectedSuspect && !reasonGiven) {
      // 1. No suspect selected and no reason given
      noInfo.setVisible(true);
      noArrest.setVisible(true);
      noRevealThiefButtons.setVisible(true);
    } else if (!reasonGiven) {
      if (correctSuspect) {
        // 3. No reason given - Correct suspect
        revealThiefButtons.setVisible(true);
        noArrest.setVisible(true);
        noReason.setVisible(true);
      } else {
        // 2. No reason given - Incorrect suspect
        revealThiefButtons.setVisible(true);
        noArrest.setVisible(true);
        noReason.setVisible(true);
      }
    } else if (!selectedSuspect) {
      // 4. No suspect selected
      noRevealThiefButtons.setVisible(true);
      noArrest.setVisible(true);
      noSuspect.setVisible(true);

    } else {
      if (correctSuspect) {
        // 7/8. Correct suspect
        txtAreaReason.setVisible(true);
        txtAreaReason.setText(reasonText);
        if (!reasonValidity) {
          txtCorrectSuspect.setVisible(true);
          noRevealThiefButtons.setVisible(true);
        }
      } else {
        // 5/6. Incorrect suspect
        txtWrongSuspect.setVisible(true);
        showFeedbackButtons.setVisible(true);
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
    txtAreaReason.setVisible(false);
    ChatController.clearChatHistory();
    context.resetInteractions();
    RoomController.setIsFirstTimeInit(true);

    App.setRoot("room");
  }

  @FXML
  void onRevealThief(ActionEvent event) {
    btnRevealThief1.setDisable(true);
    revealBackground.setVisible(true);
    if (correctSuspect) {
      correctReveal.setVisible(true);
    } else {
      incorrectReveal.setVisible(true);
    }
  }

  @FXML
  void onViewAnswer(ActionEvent event) throws IOException {
    App.setRoot("answer");
    txtAnswer.setVisible(true);
    btnViewAnswer.setVisible(false);
    btnViewAnswer1.setVisible(false);
    btnViewAnswer2.setVisible(false);
    btnHideAnswer.setVisible(true);
    btnHideAnswer1.setVisible(true);
    btnHideAnswer2.setVisible(true);
  }

  @FXML
  void onHideAnswer(ActionEvent event) {
    txtAnswer.setVisible(false);
    btnViewAnswer.setVisible(true);
    btnViewAnswer1.setVisible(true);
    btnViewAnswer2.setVisible(true);
    btnHideAnswer.setVisible(false);
    btnHideAnswer1.setVisible(false);
    btnHideAnswer2.setVisible(false);
  }

  @FXML
  void onShowFeedback(ActionEvent event) {
    txtAreaReason.setVisible(true);
    txtAreaReason.setText(reasonText);
    btnShowFeedback2.setVisible(false);
    btnHideFeedback2.setVisible(true);
  }

  @FXML
  void onHideFeedback(ActionEvent event) {
    txtAreaReason.setText("");
    txtAreaReason.setVisible(false);
    btnShowFeedback2.setVisible(true);
    btnHideFeedback2.setVisible(false);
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

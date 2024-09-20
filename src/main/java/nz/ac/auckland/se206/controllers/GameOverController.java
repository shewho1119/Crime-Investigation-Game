package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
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
  @FXML private Label txtWrongSuspect;
  @FXML private Label txtCorrectSuspect;
  @FXML private Label noArrest;
  @FXML private Rectangle revealBackground;
  @FXML private TabPane tabPane;
  @FXML private Text noInfo;
  @FXML private Text noSuspect;
  @FXML private Text noReason;
  @FXML private Text correctReveal;
  @FXML private Text incorrectReveal;
  @FXML private TextArea txtThiefInfo;
  @FXML private TextArea txtWhatHappened;
  @FXML private TextArea txtClues;
  @FXML private TextArea txtOtherInfo;
  @FXML private TextArea txtAreaReason;

  // Setters for the game over view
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

  /**
   * Handles the play again button click event.
   *
   * @param event the action event triggered by clicking the play again button
   */
  @FXML
  private void onPlayAgain(ActionEvent event) throws IOException {
    // Resets the game state to be game started
    GameStateContext context = GameStateContext.getInstance();
    context.setState(context.getGameStartedState());

    // Stops the timers
    TimeManager.stopTimer();
    GuessTimeLimitManager.stopTimer();

    // Resets all the game variables
    reasonText = "";
    txtAreaReason.setText("");
    txtAreaReason.setVisible(false);
    ChatController.clearChatHistory();
    ServerController.resetServerScene();
    context.resetInteractions();
    RoomController.setIsFirstTimeInit(true);

    // Switches the scene to the room view
    App.setRoot("room");
  }

  /**
   * Handles the reveal thief button click event to show if the user guessed correctly.
   *
   * @param event the action event triggered by clicking the reveal thief button
   */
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

  /**
   * Handles the view answer button click event to show the answer to the user.
   *
   * @param event
   * @throws IOException
   */
  @FXML
  void onViewAnswer(ActionEvent event) throws IOException {
    txtThiefInfo.setText("The thief was Timothy Cooke (the manager).");
    txtWhatHappened.setText(
        "Timothy Cooke was passed over for a promotion and because of this started looking"
            + " for work elsewhere. He was offered a job by Abble's main competitor, Sunsang, but"
            + " the offer was conditional that he brought the designs for Abble's new prototype"
            + " with him. On the 29th of June 2007 Timothy accessed the server room using his"
            + " access card, he removed the drive containing the designs and took them to Sunsang's"
            + " office. During this time, the cleaner, Amy Moore, entered the server room to clean"
            + " (later than normal due to visiting her daughter in the hospital). This is when the"
            + " missing drive was discovered, she promptly contacted PI Masters, who sent an"
            + " investigator. Later that night, Timothy went to the security room to delete the"
            + " footage of him in the server room and just as he was finishing up, the investigator"
            + " walked in question him.");

    txtClues.setText(
        "1. Through logging into the security account on the computer, you can see a video file was"
            + " deleted remotely from the security room and you can see the time of the video which"
            + " can be assumed to be the time of the crime.\n"
            + "2. Logging into the manager's account on the computer will show you his emails and"
            + " his calendar. The emails show that he was passed over for the promotion suggesting"
            + " a motive and the calendar shows he wasn't in a meeting until 8pm like he said he"
            + " was, invalidating his alibi.\n"
            + "3. Checking the access card reader will also show you that the cleaner and the"
            + " manager were the only two out of the 3 suspects to access the server room on the"
            + " day of the theft.\n"
            + "4. By interacting with the server, you can find someone's id card which you can"
            + " match up to the manager by checking the employee database.");
    txtOtherInfo.setText(
        "Both Amy Moore (the cleaner) and David Brown (the new employee) may have appeared to have"
            + " strong motives due to Amy's tough financial situation and David's previous working"
            + " relationship with their biggest competitor, there is no other evidence to suggest"
            + " that they had any involvement.\n"
            + "Amy Moore usually cleans the server room earlier in the day but cleaned it at 8pm on"
            + " this day due to needing to be in the hospital with her daughter. She was at the"
            + " hospital the entire day until she came to Abble to do her cleaning for the day when"
            + " she discovered the missing drive.\n"
            + "David Brown spent his day moving everything out of his onld office so that he can"
            + " settle into his new job at Abble. Although he didn't leave Sunsang on bad terms, he"
            + " still didn't steal the drive.\n"
            + "Through talking to the suspects, Timothy Cooke will tell you that he is in the"
            + " security room trying to figure out who the thief is, because Amy told him the drive"
            + " was stolen, but if you ask Amy, she will tell you that she never told Timothy.");
    tabPane.setVisible(true);
    btnViewAnswer.setVisible(false);
    btnViewAnswer1.setVisible(false);
    btnViewAnswer2.setVisible(false);
    btnHideAnswer.setVisible(true);
    btnHideAnswer1.setVisible(true);
    btnHideAnswer2.setVisible(true);
  }

  /**
   * Handles the hide answer button click event to hide the answer from the user.
   *
   * @param event
   */
  @FXML
  void onHideAnswer(ActionEvent event) {
    tabPane.setVisible(false);
    btnViewAnswer.setVisible(true);
    btnViewAnswer1.setVisible(true);
    btnViewAnswer2.setVisible(true);
    btnHideAnswer.setVisible(false);
    btnHideAnswer1.setVisible(false);
    btnHideAnswer2.setVisible(false);
  }

  /**
   * Handles the show feedback button click event to show the feedback to the user.
   *
   * @param event the action event triggered by clicking the show feedback button
   */
  @FXML
  void onShowFeedback(ActionEvent event) {
    txtAreaReason.setVisible(true);
    txtAreaReason.setText(reasonText);
    btnShowFeedback2.setVisible(false);
    btnHideFeedback2.setVisible(true);
  }

  /**
   * Handles the hide feedback button click event to hide the feedback from the user.
   *
   * @param event the action event triggered by clicking the hide feedback button
   */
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

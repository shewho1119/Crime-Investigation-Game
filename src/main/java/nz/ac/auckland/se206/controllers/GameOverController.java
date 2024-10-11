package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.TimeManager;

/**
 * Controller class for the game over view. Handles user interactions within the room where the user
 * can check which person was the thief.
 */
public class GameOverController {

  private static boolean correctSuspect;
  private static boolean reasonGiven;
  private static boolean reasonValidity = false;
  private static boolean selectedSuspect;
  private static GameStateContext context = new GameStateContext();
  private static String reasonText;

  // Static methods
  // Setters for the game over view
  public static void setCorrectSuspect(boolean correct) {
    correctSuspect = correct;
  }

  public static void setReasonGiven(boolean given) {
    reasonGiven = given;
  }

  public static void setReasonValidity(boolean validity) {
    reasonValidity = validity;
  }

  public static void setSelectedSuspect(boolean selected) {
    selectedSuspect = selected;
  }

  public static void setText(String text) {
    reasonText = text;
  }

  // Instance fields
  @FXML private Button btnExit;
  @FXML private Button btnExit1;
  @FXML private Button btnExit2;
  @FXML private Button btnHideAnswer;
  @FXML private Button btnHideAnswer1;
  @FXML private Button btnHideAnswer2;
  @FXML private Button btnHideFeedback2;
  @FXML private Button btnPlayAgain1;
  @FXML private Button btnPlayAgain2;
  @FXML private Button btnRevealThief1;
  @FXML private Button btnShowFeedback2;
  @FXML private Button btnViewAnswer;
  @FXML private Button btnViewAnswer1;
  @FXML private Button btnViewAnswer2;
  @FXML private Group noRevealThiefButtons;
  @FXML private Group revealThiefButtons;
  @FXML private Group showFeedbackButtons;
  @FXML private ImageView viewAnswerBtn;
  @FXML private ImageView viewAnswerBtn1;
  @FXML private ImageView viewAnswerBtn2;
  @FXML private ImageView exitBtn;
  @FXML private ImageView exitBtn1;
  @FXML private ImageView exitBtn2;
  @FXML private ImageView playAgainBtn;
  @FXML private ImageView playAgainBtn1;
  @FXML private ImageView playAgainBtn2;
  @FXML private ImageView revealThiefBtn1;
  @FXML private ImageView showFeedbackBtn2;
  @FXML private ImageView hideFeedbackBtn2;
  @FXML private ImageView hideAnswerBtn2;
  @FXML private ImageView hideAnswerBtn1;
  @FXML private ImageView hideAnswerBtn;
  @FXML private Label noArrest;
  @FXML private Label txtCorrectSuspect;
  @FXML private Label txtWrongSuspect;
  @FXML private Rectangle revealBackground;
  @FXML private TabPane tabPane;
  @FXML private Text correctReveal;
  @FXML private Text incorrectReveal;
  @FXML private Text noInfo;
  @FXML private Text noReason;
  @FXML private Text noSuspect;
  @FXML private TextArea txtAreaReason;
  @FXML private TextArea txtClues;
  @FXML private TextArea txtOtherInfo;
  @FXML private TextArea txtThiefInfo;
  @FXML private TextArea txtWhatHappened;

  // Instance methods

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
  private void onPlayAgain(MouseEvent event) throws IOException {
    // Resets the game state to be game started
    GameStateContext context = GameStateContext.getInstance();
    context.setState(context.getGameStartedState());

    // Stops the timers
    TimeManager.stopTimer();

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
  private void onRevealThief(MouseEvent event) {
    // Disables the reveal thief button and shows the reveal background
    revealThiefBtn1.setDisable(true);
    revealBackground.setVisible(true);

    // Shows the correct or incorrect reveal text
    if (correctSuspect) {
      correctReveal.setVisible(true);
    } else {
      incorrectReveal.setVisible(true);
    }
  }

  /**
   * Handles the view answer button click event to show the answer to the user.
   *
   * @param event the action event triggered by clicking the view answer button
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void onViewAnswer(MouseEvent event) throws IOException {
    // Shows the answer to the user
    txtThiefInfo.setText("The thief was Timothy Cooke (the manager).");

    // Shows the what ahppened text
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
    // Shows the clues text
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

    // Shows the other info text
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

    // Shows the tab pane and hides the view answer button
    tabPane.setVisible(true);
    viewAnswerBtn.setVisible(false);
    viewAnswerBtn1.setVisible(false);
    viewAnswerBtn2.setVisible(false);
    hideAnswerBtn.setVisible(true);
    hideAnswerBtn1.setVisible(true);
    hideAnswerBtn2.setVisible(true);
  }

  /**
   * Handles the hide answer button click event to hide the answer from the user.
   *
   * @param event the action event triggered by clicking the hide answer button.
   */
  @FXML
  private void onHideAnswer(MouseEvent event) {
    // Hides the answer from the user
    tabPane.setVisible(false);

    // Shows the view answer button
    viewAnswerBtn.setVisible(true);
    viewAnswerBtn1.setVisible(true);
    viewAnswerBtn2.setVisible(true);

    // Hides the hide answer button
    hideAnswerBtn.setVisible(false);
    hideAnswerBtn1.setVisible(false);
    hideAnswerBtn2.setVisible(false);
  }

  /**
   * Handles the show feedback button click event to show the feedback to the user.
   *
   * @param event the action event triggered by clicking the show feedback button
   */
  @FXML
  private void onShowFeedback(MouseEvent event) {
    // Shows the feedback to the user
    txtAreaReason.setVisible(true);
    txtAreaReason.setText(reasonText);

    // Hides the show feedback button and shows the hide feedback button
    showFeedbackBtn2.setVisible(false);
    hideFeedbackBtn2.setVisible(true);
  }

  /**
   * Handles the hide feedback button click event to hide the feedback from the user.
   *
   * @param event the action event triggered by clicking the hide feedback button
   */
  @FXML
  private void onHideFeedback(MouseEvent event) {
    // Hides the feedback from the user
    txtAreaReason.setText("");
    txtAreaReason.setVisible(false);

    // Shows the show feedback button and hides the hide feedback button
    showFeedbackBtn2.setVisible(true);
    hideFeedbackBtn2.setVisible(false);
  }

  /**
   * Handles the mouse entered event for the buttons.
   *
   * @param event the mouse event triggered by entering the button
   */
  @FXML
  public void handleMouseEntered(MouseEvent event) {
    // Handles the mouse entered event
    context.handleMouseEntered(event);
    if (event.getSource() == exitBtn) {
      // Enlarges the exit button
      enlargeElement(exitBtn);
    } else if (event.getSource() == exitBtn1) {
      // Enlarges the second exit button
      enlargeElement(exitBtn1);
    } else if (event.getSource() == exitBtn2) {
      // Enlarges the third exit button
      enlargeElement(exitBtn2);
    } else if (event.getSource() == playAgainBtn1) {
      // Enlarges the play again button
      enlargeElement(playAgainBtn1);
    } else if (event.getSource() == playAgainBtn) {
      // Enlarges the second play again button
      enlargeElement(playAgainBtn);
    } else if (event.getSource() == playAgainBtn2) {
      // Enlarges the third play again button
      enlargeElement(playAgainBtn2);
    } else if (event.getSource() == viewAnswerBtn) {
      // Enlarges the view answer button
      enlargeElement(viewAnswerBtn);
    } else if (event.getSource() == viewAnswerBtn1) {
      // Enlarges the second view answer button
      enlargeElement(viewAnswerBtn1);
    } else if (event.getSource() == revealThiefBtn1) {
      // Enlarges the reveal thief button
      enlargeElement(revealThiefBtn1);
    } else if (event.getSource() == viewAnswerBtn2) {
      // Enlarges the third view answer button
      enlargeElement(viewAnswerBtn2);
    } else if (event.getSource() == showFeedbackBtn2) {
      // Enlarges the show feedback button
      enlargeElement(showFeedbackBtn2);
    } else if (event.getSource() == hideAnswerBtn2) {
      // Enlarges the hide answer button
      enlargeElement(hideAnswerBtn2);
    } else if (event.getSource() == hideFeedbackBtn2) {
      // Enlarges the hide feedback button
      enlargeElement(hideFeedbackBtn2);
    } else if (event.getSource() == hideAnswerBtn1) {
      // Enlarges the second hide answer button
      enlargeElement(hideAnswerBtn1);
    } else if (event.getSource() == hideAnswerBtn) {
      // Enlarges the third hide answer button
      enlargeElement(hideAnswerBtn);
    }
  }

  /**
   * Handles the mouse exited event for the buttons.
   *
   * @param event the mouse event triggered by exiting the button
   */
  @FXML
  public void handleMouseExited(MouseEvent event) {
    // Handles the mouse exited event
    context.handleMouseExited(event);

    // Shrinks the buttons
    if (event.getSource() == exitBtn) {
      // Shrinks the exit button
      shrinkElement(exitBtn);
    } else if (event.getSource() == exitBtn1) {
      shrinkElement(exitBtn1);
    } else if (event.getSource() == exitBtn2) {
      shrinkElement(exitBtn2);
    } else if (event.getSource() == playAgainBtn1) {
      // Shrinks the play again button
      shrinkElement(playAgainBtn1);
    } else if (event.getSource() == playAgainBtn) {
      shrinkElement(playAgainBtn);
    } else if (event.getSource() == playAgainBtn2) {
      shrinkElement(playAgainBtn2);
    } else if (event.getSource() == viewAnswerBtn) {
      // Shrinks the view answer button
      shrinkElement(viewAnswerBtn);
    } else if (event.getSource() == viewAnswerBtn1) {
      shrinkElement(viewAnswerBtn1);
    } else if (event.getSource() == revealThiefBtn1) {
      // Shrinks the reveal thief button
      shrinkElement(revealThiefBtn1);
    } else if (event.getSource() == viewAnswerBtn2) {
      shrinkElement(viewAnswerBtn2);
    } else if (event.getSource() == showFeedbackBtn2) {
      // Shrinks the show feedback button
      shrinkElement(showFeedbackBtn2);
    } else if (event.getSource() == hideAnswerBtn2) {
      // Shrinks the hide answer button
      shrinkElement(hideAnswerBtn2);
    } else if (event.getSource() == hideFeedbackBtn2) {
      // Shrinks the hide feedback button
      shrinkElement(hideFeedbackBtn2);
    } else if (event.getSource() == hideAnswerBtn1) {
      shrinkElement(hideAnswerBtn1);
    } else if (event.getSource() == hideAnswerBtn) {
      // Shrinks the third hide answer button
      shrinkElement(hideAnswerBtn);
    }
  }

  /**
   * Enlarges the map sign and text when the mouse hovers over it.
   *
   * @param image the image to be enlarged
   */
  private void enlargeElement(ImageView image) {
    ScaleTransition scaleImage = new ScaleTransition(Duration.millis(200), image);
    scaleImage.setToX(1.06);
    scaleImage.setToY(1.06);

    scaleImage.play();
  }

  /**
   * Shrinks the map sign and text when the mouse exits it.
   *
   * @param image the image to be shrunk
   */
  private void shrinkElement(ImageView image) {
    ScaleTransition scaleImage = new ScaleTransition(Duration.millis(200), image);
    scaleImage.setToX(1.0);
    scaleImage.setToY(1.0);

    scaleImage.play();
  }

  /**
   * Handles the exit button click event.
   *
   * @param event the action event triggered by clicking the guess button
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void onExitClick(MouseEvent event) throws IOException {
    Platform.exit();
  }
}

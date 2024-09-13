package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Rectangle;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.GuessTimeLimitManager;
import nz.ac.auckland.se206.utils.TimeManager;

/**
 * Controller class for the making guess view. Handles user interactions within the scene where the
 * user can guess who the thief is.
 */
public class MakingGuessController {

  private static GameStateContext context = new GameStateContext();
  private static ChatController chatController = new ChatController();

  @FXML private Label guessTimerLabel;
  @FXML private ChoiceBox<String> thiefDropDown;
  @FXML private TextArea chatLog;
  @FXML private ImageView btnCloseChat;

  /** Initializes the making guess view and sets the time limit for guessing. */
  @FXML
  public void initialize() {
    int timeRemaining = TimeManager.getTimeRemaining();
    context.setState(context.getGuessingState());
    GuessTimeLimitManager.startTimer(60 + timeRemaining, context);
    GuessTimeLimitManager.setLabel(guessTimerLabel);
    thiefDropDown
        .getItems()
        .addAll(
            "Timothy Cooke - Manager (Left)",
            "Amy Moore - Cleaner (Middle)",
            "David Brown - New Employee (Right)");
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
  private void onCloseChat(MouseEvent event) {
    chatLog.setVisible(false);
    btnCloseChat.setVisible(false);
  }

  @FXML
  private void handleSuspectClick(MouseEvent event) throws IOException {
    Rectangle clickedRectangle = (Rectangle) event.getSource();
    chatLog.setVisible(true);
    btnCloseChat.setVisible(true);
    chatLog.clear();
    switch (clickedRectangle.getId()) {
      case "rectManager":
        chatLog.setText(chatController.getChatHistory("Manager"));
        thiefDropDown.setValue("Timothy Cooke - Manager (Left)");
        break;
      case "rectCleaner":
        chatLog.setText(chatController.getChatHistory("Cleaner"));
        thiefDropDown.setValue("Amy Moore - Cleaner (Middle)");
        break;
      case "rectNewEmployee":
        chatLog.setText(chatController.getChatHistory("Rival"));
        thiefDropDown.setValue("David Brown - New Employee (Right)");
        break;
    }
  }

  @FXML
  private void onSubmitGuess(ActionEvent event) throws IOException {
    String selectedThief = thiefDropDown.getValue();
    if (selectedThief == null) {
      return;
    } else if (selectedThief.equals("Timothy Cooke - Manager (Left)")) {
      GuessTimeLimitManager.stopTimer();
      context.setState(context.getGameOverState());
      App.setRoot("gameOverWin");
    } else {
      GuessTimeLimitManager.stopTimer();
      context.setState(context.getGameOverState());
      App.setRoot("gameOverLoss");
    }
  }
}

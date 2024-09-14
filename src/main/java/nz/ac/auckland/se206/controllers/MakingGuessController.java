package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import javafx.beans.binding.Bindings;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Rectangle;
import nz.ac.auckland.apiproxy.chat.openai.ChatCompletionRequest;
import nz.ac.auckland.apiproxy.chat.openai.ChatCompletionResult;
import nz.ac.auckland.apiproxy.chat.openai.ChatMessage;
import nz.ac.auckland.apiproxy.config.ApiProxyConfig;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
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
  private static MakingGuessController instance;

  @FXML public ChoiceBox<String> thiefDropDown;
  @FXML public TextField evidenceTextField;
  @FXML private Label guessTimerLabel;
  @FXML private TextArea chatLog;
  @FXML private ImageView btnCloseChat;
  @FXML private Button btnSubmitGuess;

  public static MakingGuessController getInstance() {
    return instance;
  }

  /** Initializes the making guess view and sets the time limit for guessing. */
  @FXML
  public void initialize() {
    instance = this;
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
    btnSubmitGuess
        .disableProperty()
        .bind(
            Bindings.createBooleanBinding(
                () ->
                    thiefDropDown.getValue() == null
                        || evidenceTextField.getText().trim().isEmpty(),
                thiefDropDown.valueProperty(),
                evidenceTextField.textProperty()));
    EventHandler<KeyEvent> enterKeyHandler =
        event -> {
          if (event.getCode() == KeyCode.ENTER) {
            if (!btnSubmitGuess.isDisabled()) {
              try {
                onSubmitGuess();
              } catch (IOException e) {
                e.printStackTrace();
              }
            }
          }
        };

    evidenceTextField.setOnKeyPressed(enterKeyHandler);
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
        break;
      case "rectCleaner":
        chatLog.setText(chatController.getChatHistory("Cleaner"));
        break;
      case "rectNewEmployee":
        chatLog.setText(chatController.getChatHistory("Rival"));
        break;
    }
  }

  @FXML
  public void onSubmitGuess() throws IOException {
    String selectedThief = "";
    if (thiefDropDown.getItems().isEmpty() || evidenceTextField.getText().isEmpty()) {
      return;
    } else {
      selectedThief = thiefDropDown.getValue();
    }
    if (selectedThief.equals("Timothy Cooke - Manager (Left)")) {
      try {
        if (isReasoningValid()) {
          GuessTimeLimitManager.stopTimer();
          context.setState(context.getGameOverState());
          App.setRoot("gameOverWin");
        } else {
          GuessTimeLimitManager.stopTimer();
          context.setState(context.getGameOverState());
          App.setRoot("gameOverLoss");
        }
      } catch (ApiProxyException | IOException e) {
        e.printStackTrace();
      }
    } else {
      GuessTimeLimitManager.stopTimer();
      context.setState(context.getGameOverState());
      App.setRoot("gameOverLoss");
    }
  }

  private boolean isReasoningValid() throws ApiProxyException {
    try {
      String evidencePrompt =
          new String(Files.readAllBytes(Paths.get("src/main/resources/prompts/Evidence.txt")));

      String fullPrompt =
          evidencePrompt + "\nUser Reasoning:\n" + evidenceTextField.getText() + "\n";

      ChatCompletionRequest request =
          new ChatCompletionRequest(ApiProxyConfig.readConfig())
              .setN(1)
              .setTemperature(0.2)
              .setTopP(0.5)
              .setMaxTokens(150)
              .addMessage(
                  new ChatMessage(
                      "system",
                      "You are an expert at evaluating reasoning based on clues and evidence."
                          + " Provide only a yes or no answer based on whether the reasoning is"
                          + " valid."));

      request.addMessage(new ChatMessage("user", fullPrompt));

      ChatCompletionResult result = request.execute();
      String response =
          result.getChoices().iterator().next().getChatMessage().getContent().trim().toLowerCase();
      System.out.println(response);
      return response.equals("yes");
    } catch (IOException | ApiProxyException e) {
      e.printStackTrace();
      return false;
    }
  }
}

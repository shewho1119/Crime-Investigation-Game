package nz.ac.auckland.se206.controllers;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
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
  @FXML public TextArea evidenceTextArea;
  @FXML private Label guessTimerLabel;
  @FXML private Arc guessArcTimer1;
  @FXML private Arc guessArcTimer2;
  @FXML private Arc guessArcTimer3;
  @FXML private Arc guessArcTimer4;
  @FXML private Arc guessArcTimer5;
  @FXML private TextArea chatLog;
  @FXML private ImageView btnCloseChat;
  @FXML private Button btnSubmitGuess;
  @FXML private ProgressIndicator loadingWheel;
  @FXML private Label loadingText;
  @FXML private Label submitRequirements;
  @FXML private Rectangle loadingBackground;

  private List<String> loadingMessages = new ArrayList<>();
  private Timeline textCycleTimeline;
  private Random random = new Random();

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
    GuessTimeLimitManager.setArcs(
        guessArcTimer1, guessArcTimer2, guessArcTimer3, guessArcTimer4, guessArcTimer5);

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
                    thiefDropDown.getValue() == null || evidenceTextArea.getText().trim().isEmpty(),
                thiefDropDown.valueProperty(),
                evidenceTextArea.textProperty()));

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

    evidenceTextArea.setOnKeyPressed(enterKeyHandler);

    try {
      loadMessagesFromFile();
    } catch (IOException e) {
      e.printStackTrace();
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

  @FXML
  public void handleMouseEntered(MouseEvent event) {
    context.handleMouseEntered(event);
  }

  @FXML
  public void handleMouseExited(MouseEvent event) {
    context.handleMouseExited(event);
  }

  @FXML
  public void showSubmitRequirements(MouseEvent event) {
    submitRequirements.setVisible(true);
    if (thiefDropDown.getValue() == null && evidenceTextArea.getText().isEmpty()) {
      submitRequirements.setText(
          "Please select a suspect and provide reasoning before submitting.");
      evidenceTextArea.setPrefHeight(50);
    } else if (thiefDropDown.getValue() == null) {
      submitRequirements.setText("Please select a suspect before submitting.");
      evidenceTextArea.setPrefHeight(50);
    } else if (evidenceTextArea.getText().isEmpty()) {
      submitRequirements.setText("Please provide reasoning before submitting.");
      evidenceTextArea.setPrefHeight(50);
    } else {
      submitRequirements.setText("");
    }
  }

  @FXML
  public void hideSubmitRequirements(MouseEvent event) {
    submitRequirements.setVisible(false);
    evidenceTextArea.setPrefHeight(62);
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
    if (thiefDropDown.getValue() == null && evidenceTextArea.getText().isEmpty()) {
      GameOverController.setReasonGiven(false);
      GameOverController.setSelectedSuspect(false);
      App.setRoot("gameOverLoss");
      return;
    } else if (thiefDropDown.getValue() == null) {
      GameOverController.setSelectedSuspect(false);
      GameOverController.setReasonGiven(true);
      App.setRoot("gameOverLoss");
      return;
    } else if (evidenceTextArea.getText().isEmpty()) {
      GameOverController.setReasonGiven(false);
      GameOverController.setSelectedSuspect(true);
      if (thiefDropDown.getValue().equals("Timothy Cooke - Manager (Left)")) {
        GameOverController.setCorrectSuspect(true);
        App.setRoot("gameOverLoss");
        return;
      } else {
        GameOverController.setCorrectSuspect(false);
        App.setRoot("gameOverLoss");
        return;
      }
    } else {
      GameOverController.setReasonGiven(true);
      GameOverController.setSelectedSuspect(true);
      selectedThief = thiefDropDown.getValue();
    }

    startLoadingAnimation();

    if (selectedThief.equals("Timothy Cooke - Manager (Left)")) {
      Task<Void> task =
          new Task<Void>() {
            @Override
            protected Void call() throws Exception {
              try {
                String reasoningValid = isReasoningValid();
                GameOverController.setText(reasoningValid);

                String[] split = reasoningValid.trim().split(" ");
                boolean validityBool = split[0].toLowerCase().contains("yes");
                GameOverController.setReasonValidity(validityBool);

                Platform.runLater(
                    () -> {
                      stopLoadingAnimation();
                      GuessTimeLimitManager.stopTimer();
                      if (validityBool) {
                        context.setState(context.getGameOverState());
                        try {
                          GameOverController.setCorrectSuspect(true);
                          App.setRoot("gameOverWin");
                        } catch (IOException e) {
                          e.printStackTrace();
                        }
                      } else {
                        context.setState(context.getGameOverState());
                        try {
                          GameOverController.setCorrectSuspect(true);
                          App.setRoot("gameOverLoss");
                        } catch (IOException e) {
                          e.printStackTrace();
                        }
                      }
                    });
              } catch (ApiProxyException e) {
                e.printStackTrace();
              }
              return null;
            }
          };

      thiefDropDown.setDisable(true);
      evidenceTextArea.setDisable(true);

      new Thread(task).start();
    } else {
      Task<Void> task =
          new Task<Void>() {
            @Override
            protected Void call() throws Exception {
              try {
                String wrongSuspectReason = getReasonForWrongSuspect();
                GameOverController.setText(wrongSuspectReason);

                Platform.runLater(
                    () -> {
                      stopLoadingAnimation();
                      GameOverController.setCorrectSuspect(false);
                      GuessTimeLimitManager.stopTimer();
                      context.setState(context.getGameOverState());
                      try {
                        App.setRoot("gameOverLoss");
                      } catch (IOException e) {
                        e.printStackTrace();
                      }
                    });
              } catch (ApiProxyException e) {
                e.printStackTrace();
              }
              return null;
            }
          };

      thiefDropDown.setDisable(true);
      evidenceTextArea.setDisable(true);

      new Thread(task).start();
    }
  }

  private String isReasoningValid() throws ApiProxyException {
    try {
      String evidencePrompt =
          new String(Files.readAllBytes(Paths.get("src/main/resources/prompts/Evidence.txt")));

      String fullPrompt =
          evidencePrompt + "\nUser Reasoning:\n" + evidenceTextArea.getText() + "\n";

      ChatCompletionRequest request =
          new ChatCompletionRequest(ApiProxyConfig.readConfig())
              .setN(1)
              .setTemperature(0.2)
              .setTopP(0.5)
              .setMaxTokens(150)
              .addMessage(
                  new ChatMessage(
                      "system",
                      "You are an expert at evaluating reasoning based on clues and evidence."));

      request.addMessage(new ChatMessage("user", fullPrompt));

      ChatCompletionResult result = request.execute();
      String response = result.getChoices().iterator().next().getChatMessage().getContent().trim();

      return response;
    } catch (IOException | ApiProxyException e) {
      e.printStackTrace();
      return null;
    }
  }

  private String getReasonForWrongSuspect() throws ApiProxyException {
    try {
      String wrongSuspectPrompt =
          new String(Files.readAllBytes(Paths.get("src/main/resources/prompts/WrongSuspect.txt")));

      String fullPrompt =
          wrongSuspectPrompt
              + "\nUser Guess:\n"
              + thiefDropDown.getValue()
              + "\n"
              + "\nUser Reasoning:\n"
              + evidenceTextArea.getText()
              + "\n";

      ChatCompletionRequest request =
          new ChatCompletionRequest(ApiProxyConfig.readConfig())
              .setN(1)
              .setTemperature(0.2)
              .setTopP(0.5)
              .setMaxTokens(150)
              .addMessage(
                  new ChatMessage(
                      "system",
                      "You are an expert at evaluating reasoning based on clues and evidence."));

      request.addMessage(new ChatMessage("user", fullPrompt));

      ChatCompletionResult result = request.execute();
      String response = result.getChoices().iterator().next().getChatMessage().getContent().trim();
      return response;
    } catch (IOException | ApiProxyException e) {
      e.printStackTrace();
      return null;
    }
  }

  private void loadMessagesFromFile() throws IOException {
    InputStream inputStream = getClass().getResourceAsStream("/prompts/LoadingTexts.txt");

    if (inputStream == null) {
      throw new FileNotFoundException("File not found: prompts/LoadingTexts.txt");
    }

    BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
    String line;
    while ((line = reader.readLine()) != null) {
      loadingMessages.add(line);
    }
    reader.close();
  }

  public void startLoadingAnimation() {
    btnCloseChat.setVisible(false);
    chatLog.setVisible(false);
    loadingWheel.setVisible(true);
    loadingText.setVisible(true);
    loadingBackground.setVisible(true);

    textCycleTimeline =
        new Timeline(
            new KeyFrame(
                Duration.seconds(0),
                event -> {
                  if (!loadingMessages.isEmpty()) {
                    int randomIndex = random.nextInt(loadingMessages.size());
                    loadingText.setText(loadingMessages.get(randomIndex));
                  }
                }),
            new KeyFrame(Duration.seconds(2)));
    textCycleTimeline.setCycleCount(Timeline.INDEFINITE);
    textCycleTimeline.play();
  }

  private void stopLoadingAnimation() {
    if (textCycleTimeline != null) {
      textCycleTimeline.stop();
    }
    loadingWheel.setVisible(false);
    loadingText.setVisible(false);
    loadingBackground.setVisible(false);
  }

  @FXML
  private void onExit(ActionEvent event) {
    Platform.exit();
  }
}

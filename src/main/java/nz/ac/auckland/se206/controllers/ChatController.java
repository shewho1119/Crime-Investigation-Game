package nz.ac.auckland.se206.controllers;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import nz.ac.auckland.apiproxy.chat.openai.ChatCompletionRequest;
import nz.ac.auckland.apiproxy.chat.openai.ChatCompletionResult;
import nz.ac.auckland.apiproxy.chat.openai.ChatMessage;
import nz.ac.auckland.apiproxy.chat.openai.Choice;
import nz.ac.auckland.apiproxy.config.ApiProxyConfig;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.prompts.PromptEngineering;
import nz.ac.auckland.se206.speech.TextToSpeech;
import nz.ac.auckland.se206.utils.TimeManager;

public class ChatController {

  private static GameStateContext context = GameStateContext.getInstance();
  private static String cleanerChatHistory =
      "You: Hi, I just need to ask you a few questions about a stolen watch.\n\n";
  private static String managerChatHistory =
      "You: Hi, I just need to ask you a few questions as a watch was stolen.\n\n";
  private static String rivalChatHistory =
      "You: A watch has gone missing from this store, I just need to ask you a few questions.\n\n";

  @FXML private TextArea txtaChat;
  @FXML private TextField txtInput;
  @FXML private Button btnSend;
  @FXML private Button btnGoBack;
  @FXML private Button btnMakeGuess;
  @FXML private Button btnExit;
  @FXML private Rectangle rectFootprint;
  @FXML private Rectangle rectPerson1;
  @FXML private Rectangle rectPerson2;
  @FXML private Rectangle rectPerson3;
  @FXML private Rectangle rectMissingWatch;
  @FXML private Rectangle rectWatch2;
  @FXML private Rectangle rectWatch3;
  @FXML private Label timerLabel2;
  @FXML private Label lblPerson;
  @FXML private Label lblPerson1;
  @FXML private ImageView cleanerImage;
  @FXML private ImageView managerImage;
  @FXML private ImageView rivalImage;

  private ChatCompletionRequest chatCompletionRequest;
  private MediaPlayer mediaPlayer;
  private String profession;
  private Timeline thinkingTimeline;
  private boolean isThinking;

  // FXML-annotated methods

  /**
   * Initializes the chat controller. Sets the label for the timer.
   *
   * @throws ApiProxyException if there is an error with the API configuration
   */
  @FXML
  public void initialize() throws ApiProxyException {
    TimeManager.setLabel(timerLabel2);
  }

  /**
   * Handles the action of sending a message to the GPT model.
   *
   * @param event the action event triggered by the send button
   * @throws ApiProxyException if there is an error communicating with the API proxy
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void onSendMessage(ActionEvent event) throws ApiProxyException, IOException {
    String message = txtInput.getText().trim();
    if (message.isEmpty()) {
      return;
    }
    txtInput.clear();

    switch (profession) {
      case "Cleaner":
        cleanerChatHistory += message + "\n\n";
        break;
      case "Manager":
        managerChatHistory += message + "\n\n";
        break;
      case "Rival":
        rivalChatHistory += message + "\n\n";
        break;
    }

    ChatMessage msg = new ChatMessage("user", message);

    appendUserMessage(msg);

    Task<Void> task =
        new Task<Void>() {
          @Override
          protected Void call() throws Exception {
            try {
              runGpt(msg);
            } catch (ApiProxyException e) {
              e.printStackTrace();
            }
            return null;
          }
        };

    btnSend.setDisable(true);
    startThinking(txtaChat);
    new Thread(task).start();
  }

  /**
   * Handles the action of navigating back to the previous view.
   *
   * @param event the action event triggered by the go back button
   * @throws ApiProxyException if there is an error communicating with the API proxy
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void onGoBack(ActionEvent event) throws ApiProxyException, IOException {
    App.setRoot("room");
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
    if (clickedRectangle.getId().equals("rectPerson1") && profession.equals("Cleaner")
        || clickedRectangle.getId().equals("rectPerson2") && profession.equals("Manager")
        || clickedRectangle.getId().equals("rectPerson3") && profession.equals("Rival")) {
      Media media =
          new Media(
              new File("src\\main\\resources\\sounds\\alreadyTalking.mp3").toURI().toString());
      mediaPlayer = new MediaPlayer(media);
      mediaPlayer.play();
    } else {
      context.handleRectangleClick(event, clickedRectangle.getId());
    }
  }

  /**
   * Handles the guess button click event.
   *
   * @param event the action event triggered by clicking the guess button
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void onMakeGuessClick(ActionEvent event) throws IOException {
    context.handleGuessClick();
  }

  /**
   * Handles the exit button click event.
   *
   * @param event the action event triggered by clicking the exit button
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void onExitClick(ActionEvent event) throws IOException {
    Platform.exit();
  }

  /**
   * Sets the profession for the chat context and initializes the ChatCompletionRequest.
   *
   * @param profession the profession to set
   */
  public void setProfession(String profession) {
    this.profession = profession;
    boolean firstInteraction = true;
    switch (profession) {
      case "Cleaner":
        cleanerImage.setVisible(true);
        managerImage.setVisible(false);
        rivalImage.setVisible(false);
        appendChatHistory(cleanerChatHistory);
        if (!cleanerChatHistory.equals(
            "You: Hi, I just need to ask you a few questions about a stolen watch.\n\n")) {
          firstInteraction = false;
        }
        break;
      case "Manager":
        cleanerImage.setVisible(false);
        managerImage.setVisible(true);
        rivalImage.setVisible(false);
        appendChatHistory(managerChatHistory);
        if (!managerChatHistory.equals(
            "You: Hi, I just need to ask you a few questions as a watch was stolen.\n\n")) {
          firstInteraction = false;
        }
        break;
      case "Rival":
        cleanerImage.setVisible(false);
        managerImage.setVisible(false);
        rivalImage.setVisible(true);
        appendChatHistory(rivalChatHistory);
        if (!rivalChatHistory.equals(
            "You: A watch has gone missing from this store, I just need to ask you a few"
                + " questions.\n\n")) {
          firstInteraction = false;
        }
        break;
    }

    System.out.println("1");

    try {
      ApiProxyConfig config = ApiProxyConfig.readConfig();
      chatCompletionRequest =
          new ChatCompletionRequest(config)
              .setN(1)
              .setTemperature(0.2)
              .setTopP(0.5)
              .setMaxTokens(100);

      if (firstInteraction) {
        Task<Void> task =
            new Task<Void>() {
              @Override
              protected Void call() throws Exception {
                try {
                  runGpt(new ChatMessage("system", getSystemPrompt()));
                } catch (ApiProxyException e) {
                  e.printStackTrace();
                }
                return null;
              }
            };

        btnSend.setDisable(true);
        startThinking(txtaChat);
        new Thread(task).start();
      }

      System.out.println("2");

      lblPerson.setText(profession);
      switch (profession) {
        case "Cleaner":
          lblPerson1.setText("Person 1");
          break;
        case "Manager":
          lblPerson1.setText("Person 2");
          break;
        case "Rival":
          lblPerson1.setText("Person 3");
          break;
      }
    } catch (ApiProxyException e) {
      e.printStackTrace();
    }
  }

  /**
   * Generates the system prompt based on the profession.
   *
   * @return the system prompt string
   */
  private String getSystemPrompt() {
    Map<String, String> map = new HashMap<>();
    map.put("profession", profession);
    return PromptEngineering.getPrompt("prompts/" + profession + ".txt", map);
  }

  /**
   * Appends a user message to the chat text area.
   *
   * @param message the chat message to append
   */
  private void appendUserMessage(ChatMessage message) {
    txtaChat.appendText(message.getContent() + "\n\n");
  }

  /**
   * Appends the chat history to the chat text area.
   *
   * @param message the chat message to append
   */
  private void appendChatHistory(String chatHistory) {
    if (chatHistory.equals("")) {
      return;
    }
    txtaChat.appendText(chatHistory);
  }

  /**
   * Appends a GPT-generated chat message to the chat text area with a typing animation.
   *
   * @param msg the chat message to append
   */
  private void appendChatMessage(ChatMessage msg) {
    Platform.runLater(() -> stopThinking(txtaChat, msg.getContent()));
    String content = msg.getContent();

    switch (profession) {
      case "Cleaner":
        cleanerChatHistory += content + "\n\n";
        break;
      case "Manager":
        managerChatHistory += content + "\n\n";
        break;
      case "Rival":
        rivalChatHistory += content + "\n\n";
        break;
    }

    Timeline timeline = new Timeline();

    // txtaChat.appendText(content);

    for (int i = 0; i < content.length(); i++) {
      char c = content.charAt(i);
      KeyFrame keyFrame =
          new KeyFrame(
              Duration.millis(5 * i),
              event -> {
                if (c == '\n') {
                  txtaChat.appendText("\n");
                } else {
                  txtaChat.appendText(String.valueOf(c));
                }
              });
      timeline.getKeyFrames().add(keyFrame);
    }

    KeyFrame endFrame =
        new KeyFrame(
            Duration.millis(50 * content.length()),
            event -> {
              txtaChat.appendText("\n\n");
              btnSend.setDisable(false);
            });
    timeline.getKeyFrames().add(endFrame);

    timeline.play();
  }

  /**
   * Sends a message to the GPT model and retrieves the response.
   *
   * @param msg the chat message to process
   * @return the response chat message
   * @throws ApiProxyException if there is an error communicating with the API proxy
   */
  private ChatMessage runGpt(ChatMessage msg) throws ApiProxyException {
    chatCompletionRequest.addMessage(msg);
    try {
      ChatCompletionResult chatCompletionResult = chatCompletionRequest.execute();
      Choice result = chatCompletionResult.getChoices().iterator().next();
      chatCompletionRequest.addMessage(result.getChatMessage());

      btnSend.setDisable(true);
      Platform.runLater(() -> appendChatMessage(result.getChatMessage()));

      TextToSpeech.speakDiffVoice(result.getChatMessage().getContent(), profession);
      return result.getChatMessage();
    } catch (ApiProxyException e) {
      e.printStackTrace();
      return null;
    }
  }

  /**
   * Starts the thinking animation in the chat text area.
   *
   * @param textArea the TextArea where the thinking animation will be displayed
   */
  private void startThinking(TextArea textArea) {
    thinkingTimeline =
        new Timeline(
            new KeyFrame(Duration.ZERO, event -> textArea.appendText(".")),
            new KeyFrame(Duration.seconds(0.5), event -> textArea.appendText(".")),
            new KeyFrame(Duration.seconds(1.0), event -> textArea.appendText(".")),
            new KeyFrame(
                Duration.seconds(1.5),
                event ->
                    textArea.deleteText(
                        textArea.getText().length() - 3, textArea.getText().length())));

    thinkingTimeline.setCycleCount(Timeline.INDEFINITE);
    thinkingTimeline.play();

    isThinking = true;
  }

  /**
   * Stops the thinking animation and removes the thinking dots from the chat text area.
   *
   * @param textArea the TextArea where the thinking animation is displayed
   * @param finalMessage the final message to be displayed (optional)
   */
  private void stopThinking(TextArea textArea, String finalMessage) {
    if (thinkingTimeline != null) {
      thinkingTimeline.stop();
      thinkingTimeline = null;
    }

    if (isThinking) {
      String currentText = textArea.getText();
      int dotCount = 3;
      if (currentText.endsWith("...")) {
        textArea.deleteText(currentText.length() - dotCount, currentText.length());
      } else if (currentText.endsWith("..")) {
        textArea.deleteText(currentText.length() - 2, currentText.length());
      } else if (currentText.endsWith(".")) {
        textArea.deleteText(currentText.length() - 1, currentText.length());
      }

      isThinking = false;
    }
  }
}

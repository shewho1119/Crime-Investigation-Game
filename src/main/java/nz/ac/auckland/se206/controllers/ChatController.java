package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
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
  private static String cleanerStartMessage =
      "You: Hi, I just need to ask you a few questions about a stolen watch.\n\n";
  private static String cleanerChatHistory = cleanerStartMessage;
  private static String managerStartMessage =
      "You: Hi, I just need to ask you a few questions as a watch was stolen.\n\n";
  private static String managerChatHistory = managerStartMessage;
  private static String rivalStartMessage =
      "You: A watch has gone missing from this store, I just need to ask you a few questions.\n\n";
  private static String rivalChatHistory = rivalStartMessage;

  @FXML private TextArea txtaChat;
  @FXML private TextField txtInput;
  @FXML private Button btnSend;
  @FXML private Button btnOpenMap;
  @FXML private Button btnMakeGuess;
  @FXML private Label timerLabel3;
  @FXML private Label lblPerson;
  @FXML private ImageView cleanerImage;
  @FXML private ImageView managerImage;
  @FXML private ImageView manager_noface;
  @FXML private ImageView rivalImage;
  @FXML private Label guessRequirementsLabel;
  @FXML private Arc arcTimer31;
  @FXML private Arc arcTimer32;
  @FXML private Arc arcTimer33;
  @FXML private Arc arcTimer34;
  @FXML private Arc arcTimer35;
  @FXML private ImageView mapIcon;


  private ChatCompletionRequest chatCompletionRequest;
  private String profession;
  private Timeline thinkingTimeline;
  private boolean isThinking;
  private String guessRequirementsTextToDisplay;
  private boolean readyToGuess = false;

  public static void clearChatHistory() {
    cleanerChatHistory = cleanerStartMessage;
    managerChatHistory = managerStartMessage;
    rivalChatHistory = rivalStartMessage;
  }

  /**
   * Initializes the chat controller. Sets the label for the timer.
   *
   * @throws ApiProxyException if there is an error with the API configuration
   */
  @FXML
  public void initialize() throws ApiProxyException {
    TimeManager.setLabel(timerLabel3);

    TimeManager.setArcs(arcTimer31, arcTimer32, arcTimer33, arcTimer34, arcTimer35);


    // Add hover effect for mapIcon
    addHoverEffect(mapIcon);


    txtInput.setOnKeyPressed(
        event -> {
          if (event.getCode() == KeyCode.ENTER && !btnSend.isDisabled()) {
            try {
              onSendMessage(
                  null); // Pass null because no ActionEvent is triggered by pressing Enter
            } catch (ApiProxyException | IOException e) {
              e.printStackTrace();
            }
          }
        });


    String guessRequirementsString = context.checkGuessRequirements();
    readyToGuess = !guessRequirementsString.contains("false");

    btnMakeGuess.setDisable(!readyToGuess);

    String[] splitGuessRequirements = context.checkGuessRequirements().split(" ");
    if (splitGuessRequirements.length == 4) {
      int numSuspectInteractionsNeeded = 0;
      for (int i = 0; i < 3; i++) {
        if (splitGuessRequirements[i].equals("false")) {
          numSuspectInteractionsNeeded++;
        }
      }
      if (numSuspectInteractionsNeeded == 0) {
        guessRequirementsTextToDisplay =
            ("You still need to interact with a clue in the crime scene before you can make a"
                + " guess.");
      } else if (splitGuessRequirements[3].equals("false")) {
        if (numSuspectInteractionsNeeded == 1) {
          guessRequirementsTextToDisplay =
              "You need to interact with one more suspect and a clue before you can make a guess.";
        } else if (numSuspectInteractionsNeeded == 2) {
          guessRequirementsTextToDisplay =
              "You need to interact with "
                  + numSuspectInteractionsNeeded
                  + " more suspects and a clue before you can make a guess.";
        } else {
          guessRequirementsTextToDisplay =
              "You need to interact with "
                  + numSuspectInteractionsNeeded
                  + " suspects and a clue before you can make a guess.";
        }
      } else {
        if (numSuspectInteractionsNeeded == 1) {
          guessRequirementsTextToDisplay =
              "You need to interact with 1 more suspect before you can make a guess.";
        } else if (numSuspectInteractionsNeeded == 2) {
          guessRequirementsTextToDisplay =
              "You need to interact with "
                  + numSuspectInteractionsNeeded
                  + " more suspects before you can make a guess.";
        } else {
          guessRequirementsTextToDisplay =
              "You need to interact with "
                  + numSuspectInteractionsNeeded
                  + " suspects before you can make a guess.";
        }
      }
    }

    txtaChat.setStyle("-fx-background-color: white;");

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
   * Handles the action of navigating back to the map.
   *
   * @param event the action event triggered by the open map button
   * @throws ApiProxyException if there is an error communicating with the API proxy
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void onOpenMap(MouseEvent event) throws ApiProxyException, IOException {
    App.setRoot("map");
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
  private void hoverGuessButton(MouseEvent event) {
    if (!readyToGuess) {
      guessRequirementsLabel.setVisible(true);
      guessRequirementsLabel.setText(guessRequirementsTextToDisplay);
    }
  }

  @FXML
  private void unhoverGuessButton(MouseEvent event) {
    guessRequirementsLabel.setVisible(false);
    guessRequirementsLabel.setText("");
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
        manager_noface.setVisible(false);
        rivalImage.setVisible(false);
        appendChatHistory(cleanerChatHistory);
        if (!cleanerChatHistory.equals(cleanerStartMessage)) {
          firstInteraction = false;
        }
        break;
      case "Manager":
        cleanerImage.setVisible(false);
        managerImage.setVisible(true);
        manager_noface.setVisible(true);
        playPopOutAnimation(manager_noface);
        rivalImage.setVisible(false);
        appendChatHistory(managerChatHistory);
        if (!managerChatHistory.equals(managerStartMessage)) {
          firstInteraction = false;
        }
        break;
      case "Rival":
        cleanerImage.setVisible(false);
        managerImage.setVisible(false);
        manager_noface.setVisible(false);
        rivalImage.setVisible(true);
        appendChatHistory(rivalChatHistory);
        if (!rivalChatHistory.equals(rivalStartMessage)) {
          firstInteraction = false;
        }
        break;
    }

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

      lblPerson.setText(profession);
    } catch (ApiProxyException e) {
      e.printStackTrace();
    }
  }

  /**
   * Plays a pop-out animation on the given ImageView.
   *
   * @param imageView the ImageView to animate
   */
  private void playPopOutAnimation(ImageView imageView) {
    // Set the image to start from below the screen (adjust based on layout)
    imageView.setTranslateY(600); // Assume 600 is below the screen. Adjust based on layout.

    // Create a TranslateTransition to move the image upwards
    TranslateTransition translateTransition =
        new TranslateTransition(Duration.millis(1000), imageView);
    translateTransition.setFromY(600); // Starting from below the screen
    translateTransition.setToY(0); // Ending at its original position

    // Create a scale transition for the image
    ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(1000), imageView);

    // Set the starting and ending scale values (0 to 1 for pop-out effect)
    scaleTransition.setFromX(0);
    scaleTransition.setFromY(0);
    scaleTransition.setToX(1);
    scaleTransition.setToY(1);

    // Set the easing effect (slightly slower at the end)
    scaleTransition.setCycleCount(1);
    scaleTransition.setAutoReverse(false);

    // Create a fade transition for the image
    FadeTransition fadeTransition = new FadeTransition(Duration.millis(1000), imageView);
    fadeTransition.setFromValue(0);
    fadeTransition.setToValue(1);

    // Combine all transitions to play together
    ParallelTransition parallelTransition =
        new ParallelTransition(translateTransition, scaleTransition, fadeTransition);

    // Start the combined animation
    parallelTransition.play();
  }

  /**
   * Adds a pop-out hover effect to a button.
   *
   * @param imageView The image view to apply the hover effect.
   */
  private void addHoverEffect(ImageView imageView) {
    // Create ScaleTransition for hovering (popping out)
    ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(200), imageView);

    // Set default scale for the ImageView
    scaleTransition.setFromX(1.0);
    scaleTransition.setFromY(1.0);

    imageView.setOnMouseEntered(
        event -> {
          // When the mouse enters, slightly increase the scale
          scaleTransition.setToX(1.05); // Slightly larger size
          scaleTransition.setToY(1.05);
          scaleTransition.playFromStart();
        });

    imageView.setOnMouseExited(
        event -> {
          // When the mouse exits, scale it back to normal size
          scaleTransition.setToX(1.0); // Normal size
          scaleTransition.setToY(1.0);
          scaleTransition.playFromStart();
        });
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
            Duration.millis(5 * content.length()),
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

  public String getChatHistory(String profession) {
    switch (profession) {
      case "Cleaner":
        return cleanerChatHistory;
      case "Manager":
        return managerChatHistory;
      case "Rival":
        return rivalChatHistory;
      default:
        return "";
    }
  }
}

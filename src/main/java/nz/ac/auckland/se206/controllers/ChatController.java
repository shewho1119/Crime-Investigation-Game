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
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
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
import nz.ac.auckland.se206.utils.TimeManager;

public class ChatController {
  // Static field
  private static GameStateContext context = GameStateContext.getInstance();
  private static String cleanerStartMessage =
      "You: Hi, I need to ask you some questions about a recent theft involving a revolutionary"
          + " prototype.\n\n";
  private static String cleanerChatHistory = cleanerStartMessage;
  private static String managerStartMessage =
      "You: Hi, I just need a moment of your time to ask about the missing prototype stolen from"
          + " Abble.\n\n";
  private static String managerChatHistory = managerStartMessage;
  private static String rivalStartMessage =
      "You: We’re investigating the theft of a prototype, and I need to speak with you"
          + " briefly.\n\n";

  private static String rivalChatHistory = rivalStartMessage;

  // Static method
  public static void clearChatHistory() {
    cleanerChatHistory = cleanerStartMessage;
    managerChatHistory = managerStartMessage;
    rivalChatHistory = rivalStartMessage;
  }

  @FXML private AnchorPane mapButtonPane;
  @FXML private Arc arcTimer31;
  @FXML private Arc arcTimer32;
  @FXML private Arc arcTimer33;
  @FXML private Arc arcTimer34;
  @FXML private Arc arcTimer35;
  @FXML private Button btnSend;
  @FXML private Button contbtn;
  @FXML private Button startbtn;
  @FXML private ImageView cleaner1;
  @FXML private ImageView cleaner2;
  @FXML private ImageView cleaner3;
  @FXML private ImageView cleaner4;
  @FXML private ImageView cleanerImage;
  @FXML private ImageView cleanerInitial;
  @FXML private ImageView mapButtonImage;
  @FXML private ImageView manager1;
  @FXML private ImageView manager2;
  @FXML private ImageView manager3;
  @FXML private ImageView manager4;
  @FXML private ImageView managerImage;
  @FXML private ImageView managerInitial;
  @FXML private ImageView rival1;
  @FXML private ImageView rival2;
  @FXML private ImageView rival3;
  @FXML private ImageView rival4;
  @FXML private ImageView rivalImage;
  @FXML private ImageView rivalInitial;
  @FXML private ImageView speechbubble;
  @FXML private Label timerLabel3;
  @FXML private TextArea txtaChat;
  @FXML private TextField txtInput;
  @FXML private VBox chatContainer;
  @FXML private Label thinkingLabel;
  @FXML private HBox thinkingBox;

  private boolean hasVisitedCleaner = false;
  private boolean hasVisitedManager = false;
  private boolean hasVisitedRival = false;
  private boolean isThinking;
  private ChatCompletionRequest chatCompletionRequest;
  private int cleanerImageIndex = 0;
  private int managerImageIndex = 0;
  private int rivalImageIndex = 0;
  private String profession;
  private Timeline thinkingTimeline;

  /**
   * Initializes the chat controller. Sets the label for the timer.
   *
   * @throws ApiProxyException if there is an error with the API configuration
   */
  @FXML
  public void initialize() throws ApiProxyException {
    TimeManager.setLabel(timerLabel3);
    TimeManager.setArcs(arcTimer31, arcTimer32, arcTimer33, arcTimer34, arcTimer35);

    // Initially hide the conversation elements
    txtaChat.setVisible(false);
    speechbubble.setVisible(false);
    txtInput.setVisible(false);
    btnSend.setVisible(false);
    contbtn.setVisible(false);
    startbtn.setVisible(false);

    addMapButtonHoverEffect(mapButtonImage);

    txtInput.setOnKeyPressed(
        event -> {
          if (event.getCode() == KeyCode.ENTER && !btnSend.isDisabled()) {
            try {
              onSendMessage(null);
            } catch (ApiProxyException | IOException e) {
              e.printStackTrace();
            }
          }
        });

    txtaChat.setStyle("-fx-background-color: white;");
  }

  /**
   * Handles the start of the conversation.
   *
   * <p>This method makes the chat elements visible and hides the start button.
   */
  @FXML
  private void onStart(ActionEvent event) {
    // Make chat-related elements visible and interactive
    enableChatElements();
    txtaChat.setVisible(true);
    speechbubble.setVisible(true);
    txtInput.setVisible(true);
    btnSend.setVisible(true);

    // Hide the start button
    startbtn.setVisible(false);
  }

  /**
   * Handles the action of continuing the conversation after revisiting.
   *
   * @param event the action event triggered by the continue button
   */
  @FXML
  private void onContinue(ActionEvent event) {
    // Enable chat elements and allow the user to continue the conversation
    enableChatElements();

    // Hide the continue button
    contbtn.setVisible(false);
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

    // Append user's message to the chat container
    addMessageToChat(message, true);

    startThinking(); //start thinking after the response

    switch (profession) {
      case "Cleaner":
        cleanerChatHistory += message + "\n\n";
        updateCleanerImage();
        break;
      case "Manager":
        managerChatHistory += message + "\n\n";
        updateManagerImage();
        break;
      case "Rival":
        rivalChatHistory += message + "\n\n";
        updateRivalImage();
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
    //startThinking(txtaChat);
    new Thread(task).start();
  }

  /// Method to cycle through the cleaner images
  private void updateCleanerImage() {
    ImageView currentImage = getCleanerCurrentImage();
    cleanerImageIndex = (cleanerImageIndex + 1) % 4;
    ImageView nextImage = getCleanerCurrentImage();

    // Make sure the next image starts invisible
    nextImage.setVisible(true);
    nextImage.setOpacity(0);

    // Create a fade-out transition for the current image
    FadeTransition fadeOut = new FadeTransition(Duration.millis(500), currentImage);
    fadeOut.setFromValue(1.0);
    fadeOut.setToValue(0.0);

    // Create a fade-in transition for the next image
    FadeTransition fadeIn = new FadeTransition(Duration.millis(500), nextImage);
    fadeIn.setFromValue(0.0);
    fadeIn.setToValue(1.0);

    // When the fade-out finishes, hide the current image to prevent glitching
    fadeOut.setOnFinished(
        event -> {
          currentImage.setVisible(false);
        });

    // Play both transitions simultaneously
    fadeOut.play();
    cleanerInitial.setVisible(false);
    fadeIn.play();
  }

  // Helper method to get the current cleaner ImageView based on the index
  private ImageView getCleanerCurrentImage() {
    switch (cleanerImageIndex) {
      case 0:
        return cleaner1; // show cleaner1 image
      case 1:
        return cleaner2; // show cleaner2 image
      case 2:
        return cleaner3; // show cleaner3 image
      case 3:
        return cleaner4; // show cleaner4 image
      default:
        return cleanerInitial; // at the start show cleanerInitial image
    }
  }

  // Method to cycle through the manager images
  private void updateManagerImage() {
    // Get the current and next manager images based on the index
    ImageView currentImage = getManagerCurrentImage();
    managerImageIndex = (managerImageIndex + 1) % 4;
    ImageView nextImage = getManagerCurrentImage();

    // Make sure the next image starts invisible
    nextImage.setVisible(true);
    nextImage.setOpacity(0);

    // Create a fade-out transition for the current image
    FadeTransition fadeOut = new FadeTransition(Duration.millis(500), currentImage);
    fadeOut.setFromValue(1.0);
    fadeOut.setToValue(0.0);

    // Create a fade-in transition for the next image
    FadeTransition fadeIn = new FadeTransition(Duration.millis(500), nextImage);
    fadeIn.setFromValue(0.0);
    fadeIn.setToValue(1.0);

    // When the fade-out finishes, hide the current image to prevent glitching
    fadeOut.setOnFinished(event -> currentImage.setVisible(false));

    // Play both transitions simultaneously
    fadeOut.play();
    managerInitial.setVisible(false);
    fadeIn.play();
  }

  // Helper method to get the current manager ImageView based on the index
  private ImageView getManagerCurrentImage() {
    switch (managerImageIndex) {
      case 0:
        return manager1; // show manager1 image
      case 1:
        return manager2; // show manager2 image
      case 2:
        return manager3; // show manager3 image
      case 3:
        return manager4; // show manager4 image
      default:
        return managerInitial; // at the start show managerInitial image
    }
  }

  // Method to cycle through the rival images
  private void updateRivalImage() {
    // Get the current and next rival images based on the index
    ImageView currentImage = getRivalCurrentImage();
    rivalImageIndex = (rivalImageIndex + 1) % 4;
    ImageView nextImage = getRivalCurrentImage();

    // Make sure the next image starts invisible
    nextImage.setVisible(true);
    nextImage.setOpacity(0);

    // Create a fade-out transition for the current image
    FadeTransition fadeOut = new FadeTransition(Duration.millis(500), currentImage);
    fadeOut.setFromValue(1.0);
    fadeOut.setToValue(0.0);

    // Create a fade-in transition for the next image
    FadeTransition fadeIn = new FadeTransition(Duration.millis(500), nextImage);
    fadeIn.setFromValue(0.0);
    fadeIn.setToValue(1.0);

    // When the fade-out finishes, hide the current image to prevent glitching
    fadeOut.setOnFinished(event -> currentImage.setVisible(false));

    // Play both transitions simultaneously
    fadeOut.play();
    rivalInitial.setVisible(false);
    fadeIn.play();
  }

  // Helper method to get the current rival ImageView based on the index
  private ImageView getRivalCurrentImage() {
    switch (rivalImageIndex) {
      case 0:
        return rival1; // show rival1 image
      case 1:
        return rival2; // show rival2 image
      case 2:
        return rival3; // show rival3 image
      case 3:
        return rival4; // show rival4 image
      default:
        return rivalInitial; // at the start show rivalInitial image
    }
  }

  /**
   * Handles the action of navigating back to the map.
   *
   * @param event the action event triggered by the open map button
   * @throws ApiProxyException if there is an error communicating with the API proxy
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void handleOpenMap(MouseEvent event) throws ApiProxyException, IOException {
    App.setRoot("map");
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

  /**
   * Sets the profession for the chat context and initializes the ChatCompletionRequest.
   *
   * @param profession the profession to set
   */
  public void setProfession(String profession) {
    // Set the profession and initialize the chat completion request
    this.profession = profession;
    boolean firstInteraction = true;

    switch (profession) {
      case "Cleaner":
        // Show the cleaner image and initial message
        cleanerImage.setVisible(true);
        cleanerInitial.setVisible(true);
        playPopOutAnimation(cleanerInitial);
        cleaner1.setVisible(false);
        cleaner2.setVisible(false);
        cleaner3.setVisible(false);
        cleaner4.setVisible(false);
        managerImage.setVisible(false);
        managerInitial.setVisible(false);
        manager1.setVisible(false);
        manager2.setVisible(false);
        manager3.setVisible(false);
        manager4.setVisible(false);
        rivalImage.setVisible(false);
        rivalInitial.setVisible(false);
        rival1.setVisible(false);
        rival2.setVisible(false);
        rival3.setVisible(false);
        rival4.setVisible(false);
        appendChatHistory(cleanerChatHistory);

        // Check if the cleaner has been visited before
        if (!cleanerChatHistory.equals(cleanerStartMessage)) {
          firstInteraction = false;
          hasVisitedCleaner = true;
        }
        break;
      case "Manager":
        // Show the manager image and initial message
        cleanerImage.setVisible(false);
        cleanerInitial.setVisible(false);
        cleaner1.setVisible(false);
        cleaner2.setVisible(false);
        cleaner3.setVisible(false);
        cleaner4.setVisible(false);
        managerImage.setVisible(true);
        managerInitial.setVisible(true);
        playPopOutAnimation(managerInitial);
        manager1.setVisible(false);
        manager2.setVisible(false);
        manager3.setVisible(false);
        manager4.setVisible(false);
        rivalImage.setVisible(false);
        rivalInitial.setVisible(false);
        rival1.setVisible(false);
        rival2.setVisible(false);
        rival3.setVisible(false);
        rival4.setVisible(false);
        appendChatHistory(managerChatHistory);

        // Check if the manager has been visited before
        if (!managerChatHistory.equals(managerStartMessage)) {
          firstInteraction = false;
          hasVisitedManager = true;
        }
        break;
      case "Rival":
        // Show the rival image and initial message
        cleanerImage.setVisible(false);
        cleanerInitial.setVisible(false);
        cleaner1.setVisible(false);
        cleaner2.setVisible(false);
        cleaner3.setVisible(false);
        cleaner4.setVisible(false);
        managerImage.setVisible(false);
        managerInitial.setVisible(false);
        manager1.setVisible(false);
        manager2.setVisible(false);
        manager3.setVisible(false);
        manager4.setVisible(false);
        rivalImage.setVisible(true);
        rivalInitial.setVisible(true);
        playPopOutAnimation(rivalInitial);
        rival1.setVisible(false);
        rival2.setVisible(false);
        rival3.setVisible(false);
        rival4.setVisible(false);
        appendChatHistory(rivalChatHistory);

        // Check if the rival has been visited before
        if (!rivalChatHistory.equals(rivalStartMessage)) {
          firstInteraction = false;
          hasVisitedRival = true;
        }
        break;
    }

    // Show the start or continue button based on the visit status
    switch (profession) {
      // Show the start button if the player is visiting the suspect for the first time
      case "Cleaner":
        if (!hasVisitedCleaner) {
          showStartButton();
        } else {
          showContinueButton();
        }
        break;

      // Show the start button if the player is visiting the suspect for the first time
      case "Manager":
        if (!hasVisitedManager) {
          showStartButton();
        } else {
          showContinueButton();
        }
        break;

      // Show the start button if the player is visiting the suspect for the first time
      case "Rival":
        if (!hasVisitedRival) {
          showStartButton();
        } else {
          showContinueButton();
        }
        break;
    }

    try {
      // Initialize the ChatCompletionRequest with the API configuration
      ApiProxyConfig config = ApiProxyConfig.readConfig();
      chatCompletionRequest =
          new ChatCompletionRequest(config)
              .setN(1)
              .setTemperature(0.2)
              .setTopP(0.5)
              .setMaxTokens(100);

      // Start the conversation with the system prompt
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

        // Disable the send button while the GPT model is thinking
        btnSend.setDisable(true);
        startThinking(); //thinking in the beginning
        new Thread(task).start();
      }
    } catch (ApiProxyException e) {
      e.printStackTrace();
    }
  }

  /** Show the start button when the player is visiting the suspect for the first time. */
  private void showStartButton() {
    startbtn.setVisible(true);
    contbtn.setVisible(false);
    disableChatElements(); // Initially disable the chat elements
  }

  /** Show the continue button when the player is revisiting the suspect. */
  private void showContinueButton() {
    contbtn.setVisible(true);
    startbtn.setVisible(false);
    disableChatElements(); // Make chat elements slightly transparent and disabled
  }

  /** Disables the chat elements and makes them slightly transparent. */
  private void disableChatElements() {
    // Make the chat elements slightly transparent and disabled
    txtaChat.setOpacity(0.5);
    txtInput.setOpacity(0.5);
    // Make send button slightly transparent
    btnSend.setOpacity(0.5);
    // Make the speech bubble slightly transparent
    speechbubble.setOpacity(0.5);
    // Disable the chat elements
    txtaChat.setDisable(true);
    txtInput.setDisable(true);
    btnSend.setDisable(true);
  }

  /** Enables the chat elements and makes them fully visible. */
  private void enableChatElements() {
    txtaChat.setOpacity(1.0);
    txtInput.setOpacity(1.0);
    btnSend.setOpacity(1.0);
    speechbubble.setOpacity(1.0);

    // Make sure they are visible
    txtaChat.setVisible(true);
    txtInput.setVisible(true);
    btnSend.setVisible(true);
    speechbubble.setVisible(true);

    txtaChat.setDisable(false);
    txtInput.setDisable(false);
    btnSend.setDisable(false);
  }

  /**
   * Plays a pop-out animation on the given ImageView.
   *
   * @param imageView the ImageView to animate
   */
  private void playPopOutAnimation(ImageView imageView) {
    // Set the image to start from below the screen (adjust based on layout)
    imageView.setTranslateY(600);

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
   * Adds a pop-out hover effect to an anchor pane.
   *
   * @param anchorPane The anchor pane to apply the hover effect.
   * @param imageView The image view to apply the hover effect.
   */
  private void addMapButtonHoverEffect(ImageView imageView) {
    ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(100), imageView);

    scaleTransition.setFromX(1.0); // start 1.0 in x direction
    scaleTransition.setFromY(1.0); // start 1.0 in y direction

    // Increase the scale of the image view when hovered
    imageView.setOnMouseEntered(
        event -> {
          scaleTransition.setToX(1.05); // increased it by 1.05 times in x direction
          scaleTransition.setToY(1.05); // increased it by 1.05 times in y direction
          scaleTransition.playFromStart();
          Node node = (Node) event.getSource(); // get the source of the event
          node.setCursor(Cursor.HAND); // set the cursor to hand
        });

    // Reset the scale of the image view when exited
    imageView.setOnMouseExited(
        event -> {
          // reset the scale of the image view
          scaleTransition.setToX(1.0);
          scaleTransition.setToY(1.0);
          scaleTransition.playFromStart();
          Node node = (Node) event.getSource(); // get the source of the event
          node.setCursor(Cursor.DEFAULT); // set the cursor to default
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

    Platform.runLater(() -> {
      stopThinking();
      addMessageToChat(msg.getContent(), false); // Add message after stopping thinking
  });

    // Appends the message with a typing animation
    String content = msg.getContent();

    btnSend.setDisable(false);

    // Append the message to the chat history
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

    // Typing animation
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

  private void addMessageToChat(String message, boolean isUser) {
    HBox messageBox = new HBox();
    Label messageLabel = new Label(message);

    // Style the label
    messageLabel.setWrapText(true);
    messageLabel.setMaxWidth(300); // Adjust as needed
    messageLabel.setStyle("-fx-padding: 10px; -fx-background-radius: 10px;");

    if (isUser) {
        messageLabel.setStyle(messageLabel.getStyle() + "-fx-background-color: #569aec; -fx-text-fill: white;");
        messageBox.setAlignment(Pos.CENTER_RIGHT);
    } else {
        messageLabel.setStyle(messageLabel.getStyle() + "-fx-background-color: #f0f0f0; -fx-text-fill: black;");
        messageBox.setAlignment(Pos.CENTER_LEFT);
    }

    messageBox.getChildren().add(messageLabel);
    chatContainer.getChildren().add(messageBox);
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
      // Send the message to the GPT model and retrieve the response
      ChatCompletionResult chatCompletionResult = chatCompletionRequest.execute();
      Choice result = chatCompletionResult.getChoices().iterator().next();
      chatCompletionRequest.addMessage(result.getChatMessage());

      // Disable the send button while the GPT model is thinking and append the chat message
      btnSend.setDisable(true);
      Platform.runLater(() -> appendChatMessage(result.getChatMessage()));
      Platform.runLater(() -> {
        //chatContainer.getChildren().remove(thinkingBox);
        stopThinking();
    });

      return result.getChatMessage();
    } catch (ApiProxyException e) {
      e.printStackTrace();
      return null;
    }
  }


  private void startThinking() {
    // Stop any previous thinking animation if it exists
  if (thinkingTimeline != null) {
    thinkingTimeline.stop();
    thinkingTimeline = null;
  }
  if (thinkingLabel != null) {
    chatContainer.getChildren().remove(thinkingBox);
    thinkingLabel = null;
}
    
    // Create a "thinking" label for the suspect's response
    thinkingLabel = new Label(".");
    thinkingLabel.setStyle("-fx-padding: 10px; -fx-background-color: #f0f0f0; -fx-background-radius: 10px;");
    
    HBox thinkingBox1 = new HBox(thinkingLabel);
    thinkingBox1.setAlignment(Pos.CENTER_LEFT);
    chatContainer.getChildren().add(thinkingBox1);

    // Start the dot animation
    thinkingTimeline = new Timeline(
        new KeyFrame(Duration.ZERO, event -> thinkingLabel.setText(".")),
        new KeyFrame(Duration.seconds(0.5), event -> thinkingLabel.setText("..")),
        new KeyFrame(Duration.seconds(1.0), event -> thinkingLabel.setText("...")),
        new KeyFrame(Duration.seconds(1.5), event -> thinkingLabel.setText(""))
    );
    thinkingTimeline.setCycleCount(Timeline.INDEFINITE);
    thinkingTimeline.play();

    isThinking = true;
}


 private void stopThinking() {
  // Stop the thinking animation
  if (thinkingTimeline != null) {
      thinkingTimeline.stop();
      thinkingTimeline = null;
  }

  // Remove the thinking label from the chat container
  if (thinkingLabel != null) {
      chatContainer.getChildren().remove(thinkingBox);
      thinkingLabel = null;
  }

  // Append the actual response message from GPT
  //addMessageToChat(finalMessage, false);
  isThinking = false;
}


  /**
   * Gets the chat history for a given profession.
   *
   * @param profession the profession to get the chat history for
   * @return the chat history for the given profession
   */
  public String getChatHistory(String profession) {
    switch (profession) {
      case "Cleaner":
        return cleanerChatHistory; // return the chat history of cleaner
      case "Manager":
        return managerChatHistory; // return the chat history of manager
      case "Rival":
        return rivalChatHistory; // return the chat history of rival
      default:
        return "";
    }
  }
}

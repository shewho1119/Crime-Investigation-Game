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
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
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
  private static String cleanerChatStart =
      "Hi, I am the cleaner for Abble, Amy Moore. I'm the one who found and reported the missing"
          + " drive, what can I do to help?\n\n";
  private static String cleanerChatHistory = cleanerChatStart;
  private static String managerChatStart =
      "Hello, I am Timothy Cooke a manager here at Abble. How can I help you?\n\n";
  private static String managerChatHistory = managerChatStart;
  private static String rivalChatStart = "Hi, I'm David Brown, what's going on? \n\n";
  private static String rivalChatHistory = rivalChatStart;

  /**
   * Clears the chat history for all professions when a new game is started.
   */
  public static void clearChatHistory() {
    cleanerChatHistory = cleanerChatStart;
    managerChatHistory = managerChatStart;
    rivalChatHistory = rivalChatStart;
  }

  @FXML private AnchorPane mapButtonPane;
  @FXML private Arc arcTimer31;
  @FXML private Arc arcTimer32;
  @FXML private Arc arcTimer33;
  @FXML private Arc arcTimer34;
  @FXML private Arc arcTimer35;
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
  @FXML private ImageView sendBtn;
  @FXML private Label timerLabel3;
  @FXML private TextField txtInput;
  @FXML private ScrollPane verticalBoxScrollPane;
  @FXML private VBox chatContainer;
  @FXML private HBox thinkingBox;

  private ChatCompletionRequest chatCompletionRequest;
  private int imageIndex = 0;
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

    speechbubble.setVisible(true);
    txtInput.setVisible(true);
    sendBtn.setVisible(true);
    chatContainer.setVisible(true);
    verticalBoxScrollPane.setVisible(true);
    verticalBoxScrollPane.setVvalue(1.0);

    addMapButtonHoverEffect(mapButtonImage);

    txtInput.setOnKeyPressed(
        event -> {
          if (event.getCode() == KeyCode.ENTER && !sendBtn.isDisabled()) {
            try {
              onSendMessage(null);
            } catch (ApiProxyException | IOException e) {
              e.printStackTrace();
            }
          }
        });
  }

  /**
   * Handles the action of sending a message to the GPT model.
   *
   * @param event the action event triggered by the send button
   * @throws ApiProxyException if there is an error communicating with the API proxy
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void onSendMessage(MouseEvent event) throws ApiProxyException, IOException {
    // Get the message from the text input field
    String message = txtInput.getText().trim();

    // Check if the message is empty
    if (message.isEmpty()) {
      return;
    }
    txtInput.clear();

    // Add the user message to the chat container
    switch (profession) {
      case "Cleaner":
        // Add the user message to the chat container
        cleanerChatHistory += message + "\n\n";
        updateImage();
        break;
      case "Manager":
        // Add the user message to the chat container
        managerChatHistory += message + "\n\n";
        updateImage();
        break;
      case "Rival":
        // Add the user message to the chat container
        rivalChatHistory += message + "\n\n";
        updateImage();
        break;
    }

    // Add the user message to the chat container
    addUserMessage(message);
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
   * Gets the current image based on the profession and image index.
   *
   * @return the current image
   */
  private ImageView getCurrentImage() {
    // Return the current image based on the profession and image index
    switch (profession) {
      // Return the corresponding image based on the profession and image index
      case "Cleaner":
        switch (imageIndex) {
          case 0:
            return cleaner1;
          case 1:
            return cleaner2;
          case 2:
            return cleaner3;
          case 3:
            return cleaner4;
          default:
            // Return the initial image if the index is out of bounds
            return cleanerInitial;
        }
      // Return the corresponding image based on the profession and image index
      case "Manager":
        // Return the corresponding image based on the profession and image index
        switch (imageIndex) {
          case 0:
            return manager1;
          case 1:
            return manager2;
          case 2:
            return manager3;
          case 3:
            return manager4;
          default:
            // Return the initial image if the index is out of bounds
            return managerInitial;
        }
      // Return the corresponding image based on the profession and image index
      case "Rival":
        // Return the corresponding image based on the profession and image index
        switch (imageIndex) {
          case 0:
            return rival1;
          case 1:
            return rival2;
          case 2:
            return rival3;
          case 3:
            return rival4;
          default:
            // Return the initial image if the index is out of bounds
            return rivalInitial;
        }
      // Return the initial image if the index is out of bounds
      default:
        // Return null if the index is out of bounds
        return null;
    }
  }

  /** Updates the image based on the profession and image index. */
  private void updateImage() {
    ImageView currentImage = getCurrentImage();
    imageIndex = (imageIndex + 1) % 4;
    ImageView nextImage = getCurrentImage();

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
    switch (profession) {
      case "Cleaner":
        cleanerInitial.setVisible(false);
        break;
      case "Manager":
        managerInitial.setVisible(false);
        break;
      case "Rival":
        rivalInitial.setVisible(false);
        break;
    }
    fadeIn.play();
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

  /**
   * Handles mouse clicks on the map button.
   *
   * @param event the mouse event triggered by clicking the map button
   */
  @FXML
  public void handleMouseEntered(MouseEvent event) {
    context.handleMouseEntered(event);
  }

  /**
   * Handles mouse exits on the map button.
   *
   * @param event the mouse event triggered by exiting the map button
   */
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

    try {
      // Initialize the ChatCompletionRequest with the API configuration
      ApiProxyConfig config = ApiProxyConfig.readConfig();
      chatCompletionRequest =
          new ChatCompletionRequest(config)
              .setN(1)
              .setTemperature(0.2)
              .setTopP(0.5)
              .setMaxTokens(100);
      Task<Void> task =
          new Task<Void>() {
            @Override
            protected Void call() throws Exception {
              try {
                runGpt(new ChatMessage("system", getSystemPrompt()), null);
              } catch (ApiProxyException e) {
                e.printStackTrace();
              }
              return null;
            }
          };

      new Thread(task).start();
    } catch (ApiProxyException e) {
      e.printStackTrace();
    }

    switch (profession) {
      case "Cleaner":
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
        break;
      case "Manager":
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
        break;
      case "Rival":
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
        break;
    }

    addChatHistory();
  }

  /**
   * Gets the system prompt based on the profession.
   *
   * @return the system prompt
   */
  private String getSystemPrompt() {
    Map<String, String> map = new HashMap<>();
    map.put("profession", profession);
    return PromptEngineering.getPrompt("prompts/" + profession + ".txt", map);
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
   * Sends a message to the GPT model and retrieves the response.
   *
   * @param msg the chat message to process
   * @return the response chat message
   * @throws ApiProxyException if there is an error communicating with the API proxy
   */
  private ChatMessage runGpt(ChatMessage msg, HBox textBox1) throws ApiProxyException {
    chatCompletionRequest.addMessage(msg);
    try {
      // Send the message to the GPT model and retrieve the response
      ChatCompletionResult chatCompletionResult = chatCompletionRequest.execute();
      Choice result = chatCompletionResult.getChoices().iterator().next();
      chatCompletionRequest.addMessage(result.getChatMessage());

      // Disable the send button while the GPT model is thinking and append the chat message
      if (textBox1 != null) {
        sendBtn.setDisable(true);

        Platform.runLater(
            () -> {
              stopThinking(textBox1);
              verticalBoxScrollPane.setVvalue(1.0);
              addChatMessage(result.getChatMessage().getContent(), textBox1);
            });
      }

      return result.getChatMessage();
    } catch (ApiProxyException e) {
      e.printStackTrace();
      return null;
    }
  }

  /**
   * Adds a user message to the chat container.
   *
   * @param message the message to add
   */
  public void addUserMessage(String message) {
    // User chat part
    HBox textBox = new HBox();

    // Style the label based on the message index
    Label textLabel = new Label(message);

    // Style the label to wrap text and adjust size based on content
    textLabel.setWrapText(true);
    textLabel.setMaxWidth(400);
    textLabel.setMinHeight(Label.USE_PREF_SIZE);
    textLabel.setStyle("-fx-padding: 10px; -fx-background-radius: 10px;");

    // Alternate background colors for cleaner and manager messages
    textLabel.setStyle(
        textLabel.getStyle() + "-fx-background-color: #569aec; -fx-text-fill: white;");
    textBox.setAlignment(Pos.CENTER_RIGHT);

    // Set the text of the label and add it to the text box
    textBox.getChildren().add(textLabel);
    chatContainer.getChildren().add(textBox);

    // Start chat part
    HBox textBox1 = new HBox();
    Label textLabel1 = new Label();

    // Style the label to wrap text and adjust size based on content
    textLabel1.setWrapText(true);
    textLabel1.setMaxWidth(400);
    textLabel1.setMinHeight(Label.USE_PREF_SIZE);
    textLabel1.setStyle("-fx-padding: 10px; -fx-background-radius: 10px;");

    // Alternate background colors for cleaner and manager messages
    textLabel1.setStyle(
        textLabel1.getStyle() + "-fx-background-color: #f0f0f0; -fx-text-fill: black;");
    textBox1.setAlignment(Pos.CENTER_LEFT);

    // Set the text of the label and add it to the text box
    textBox1.getChildren().add(textLabel1);
    chatContainer.getChildren().add(textBox1);

    // Typing animation
    startThinking(textBox1, textLabel1);

    // Send the message to the GPT model and retrieve the response
    ChatMessage msg = new ChatMessage("user", message);

    // Run the GPT model in a background task
    Task<Void> task =
        new Task<Void>() {
          @Override
          protected Void call() throws Exception {
            try {
              // Run the GPT model and add the response to the chat container
              runGpt(msg, textBox1);
            } catch (ApiProxyException e) {
              e.printStackTrace();
            }
            return null;
          }
        };

    sendBtn.setDisable(true);

    new Thread(task).start();
  }

  /**
   * Adds a chat message to the chat container.
   *
   * @param message the message to add
   * @param textBox the HBox to add the message to
   */
  public void addChatMessage(String message, HBox textBox) {
    // Add the chat message to the chat container
    Platform.runLater(
        () -> {
          // Create a new text label for the chat message
          Label textLabel = new Label();

          // Add the chat message to the chat history based on the profession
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

          // Style the label to wrap text and adjust size based on content
          textLabel.setWrapText(true);
          textLabel.setMaxWidth(400); // Set a max width to ensure wrapping occurs
          textLabel.setMinHeight(Label.USE_PREF_SIZE); // Let the label adjust height dynamically

          // Style the label padding and background
          textLabel.setStyle("-fx-padding: 10px; -fx-background-radius: 10px;");

          textLabel.setStyle(
              textLabel.getStyle() + "-fx-background-color: #f0f0f0; -fx-text-fill: black;");
          textBox.setAlignment(Pos.CENTER_LEFT);

          textBox.getChildren().add(textLabel);
          // Typing animation
          Timeline timeline = new Timeline();

          for (int i = 0; i < message.length(); i++) {
            char c = message.charAt(i);
            KeyFrame keyFrame =
                new KeyFrame(
                    Duration.millis(5 * i),
                    event -> {
                      if (c == '\n') {
                        textLabel.setText(textLabel.getText() + "\n");
                      } else {
                        textLabel.setText(textLabel.getText() + String.valueOf(c));
                      }
                    });
            timeline.getKeyFrames().add(keyFrame);
          }

          KeyFrame endFrame =
              new KeyFrame(
                  Duration.millis(5 * message.length()),
                  event -> {
                    sendBtn.setDisable(false);
                    verticalBoxScrollPane.setVvalue(1.0);
                  });
          timeline.getKeyFrames().add(endFrame);

          timeline.play();
        });
  }

  /** Adds the chat history to the chat container. */
  public void addChatHistory() {
    // Split the chat history into individual messages
    String[] messages = getChatHistory(profession).split("\n\n");

    // Add each message to the chat container
    int index = 0;
    for (String message : messages) {
      HBox textBox = new HBox();
      Label textLabel = new Label();

      // Style the label based on the message index
      textLabel.setWrapText(true);
      textLabel.setMaxWidth(400);
      textLabel.setMinHeight(Label.USE_PREF_SIZE);
      textLabel.setStyle("-fx-padding: 10px; -fx-background-radius: 10px;");

      // Alternate background colors for cleaner and manager messages
      if (index % 2 == 0) {
        // Set the background color to grey for cleaner messages
        textLabel.setStyle(
            textLabel.getStyle() + "-fx-background-color: #f0f0f0; -fx-text-fill: black;");
        textBox.setAlignment(Pos.CENTER_LEFT);
      } else {
        // Set the background color to blue for cleaner messages
        textLabel.setStyle(
            textLabel.getStyle() + "-fx-background-color: #569aec; -fx-text-fill: white;");
        textBox.setAlignment(Pos.CENTER_RIGHT);
      }

      // Set the text of the label and add it to the text box
      textLabel.setText(message);
      textBox.getChildren().add(textLabel);
      chatContainer.getChildren().add(textBox);

      // Increment the message index
      index++;
    }
  }

  /**
   * Starts the thinking animation.
   *
   * @param textBox the HBox to add the thinking animation to
   * @param textLabel the Label to display the thinking animation
   */
  public void startThinking(HBox textBox, Label textLabel) {
    if (thinkingTimeline != null) {
      thinkingTimeline.stop();
      thinkingTimeline = null;
    }

    // Start the dot animation
    thinkingTimeline =
        new Timeline(
            new KeyFrame(Duration.ZERO, event -> textLabel.setText(".")),
            new KeyFrame(Duration.seconds(0.5), event -> textLabel.setText("..")),
            new KeyFrame(Duration.seconds(1.0), event -> textLabel.setText("...")),
            new KeyFrame(Duration.seconds(1.5), event -> textLabel.setText("")));
    thinkingTimeline.setCycleCount(Timeline.INDEFINITE);
    thinkingTimeline.play();
  }

  /**
   * Stops the thinking animation.
   *
   * @param textBox the HBox to clear the thinking animation from
   */
  public void stopThinking(HBox textBox) {
    if (thinkingTimeline != null) {
      thinkingTimeline.stop();
      thinkingTimeline = null;
    }

    Platform.runLater(() -> textBox.getChildren().clear());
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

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
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.concurrent.Task;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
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
import nz.ac.auckland.se206.utils.TimeManager;

/**
 * Controller class for the making guess view. Handles user interactions within the scene where the
 * user can guess who the thief is.
 */
public class MakingGuessController {

  // Static fields
  private static ChatController chatController = new ChatController();
  private static GameStateContext context = new GameStateContext();
  private static MakingGuessController instance;

  /**
   * Gets the instance of the making guess controller.
   *
   * @return the instance of the making guess controller
   */
  public static MakingGuessController getInstance() {
    return instance;
  }

  // Instance fields
  @FXML private Arc guessArcTimer1;
  @FXML private Arc guessArcTimer2;
  @FXML private Arc guessArcTimer3;
  @FXML private Arc guessArcTimer4;
  @FXML private Arc guessArcTimer5;
  @FXML private Button btnSubmitGuess;
  @FXML private Group madeGuessGroup;
  @FXML private ImageView btnCloseChat;
  @FXML private ImageView exitBtn;
  @FXML private ImageView viewChatBtn;
  @FXML private ImageView rivalGlow;
  @FXML private ImageView managerGlow;
  @FXML private ImageView cleanerGlow;
  @FXML private ImageView submitEnableBtn;
  @FXML private ImageView submitDisabledBtn;
  @FXML private Label guessTimerLabel;
  @FXML private Label loadingText;
  @FXML private Label noGuessText;
  @FXML private Label selectedThief;
  @FXML private Label submitRequirements;
  @FXML private ProgressIndicator loadingWheel;
  @FXML private Rectangle loadingBackground;
  @FXML private ScrollPane cleanerScrollPane;
  @FXML private ScrollPane managerScrollPane;
  @FXML private ScrollPane rivalScrollPane;
  // @FXML private TabPane tabPane;
  @FXML private TextArea evidenceTextArea;
  @FXML private VBox cleanerVerticalBox;
  @FXML private VBox managerVerticalBox;
  @FXML private VBox rivalVerticalBox;

  private List<String> loadingMessages = new ArrayList<>();
  private Random random = new Random();
  private Timeline textCycleTimeline;

  // Constructors (none)

  // Instance methods

  /** Initializes the making guess view and sets the time limit for guessing. */
  @FXML
  public void initialize() {
    // Set the instance of the controller
    instance = this;

    // Starts a new timer
    context.setState(context.getGuessingState());
    TimeManager.startTimer(60, context, "guessTimer");

    // Set the timer label and arcs
    TimeManager.setLabel(guessTimerLabel);
    TimeManager.setArcs(
        guessArcTimer1, guessArcTimer2, guessArcTimer3, guessArcTimer4, guessArcTimer5);

    // Add the chat history for each person to the chat container
    addChatHistory(managerVerticalBox, "Manager");
    addChatHistory(cleanerVerticalBox, "Cleaner");
    addChatHistory(rivalVerticalBox, "Rival");

    // Replace the disable binding with visibility control for images
    evidenceTextArea
        .textProperty()
        .addListener((observable, oldValue, newValue) -> updateSubmitButtonVisibility());
    selectedThief
        .textProperty()
        .addListener((observable, oldValue, newValue) -> updateSubmitButtonVisibility());

    // Bind the submit button to the choice box and text area so it can only be clicked when both
    // are filled
    btnSubmitGuess
        .disableProperty()
        .bind(
            Bindings.createBooleanBinding(
                () ->
                    selectedThief.getText() == null
                        || selectedThief.getText() == ""
                        || evidenceTextArea.getText().trim().isEmpty(),
                selectedThief.textProperty(),
                evidenceTextArea.textProperty()));

    // Handle the enter key press event to submit the user's guess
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

  // Method to update visibility of the submit button images
  private void updateSubmitButtonVisibility() {
    boolean isSubmitEnabled =
        selectedThief.getText() != null
            && !selectedThief.getText().isEmpty()
            && !evidenceTextArea.getText().trim().isEmpty();

    // If both fields are filled, enable the submit image
    submitEnableBtn.setVisible(isSubmitEnabled);
    submitDisabledBtn.setVisible(!isSubmitEnabled);
  }

  /**
   * Adds the chat history for a person to the chat container.
   *
   * @param chatContainer the chat container to add the chat history to
   * @param profession the profession of the person to get the chat history for
   */
  public void addChatHistory(VBox chatContainer, String profession) {
    // Get the chat history for the specified profession
    String[] messages = chatController.getChatHistory(profession).split("\n\n");

    int index = 0;
    // Add each message to the chat container
    for (String message : messages) {
      // Create a new HBox to hold the text
      HBox textBox = new HBox();

      // Create a new Label to display the text
      Label textLabel = new Label();

      // Set the text properties
      textLabel.setWrapText(true);
      textLabel.setMaxWidth(400);
      textLabel.setMinHeight(Label.USE_PREF_SIZE);

      // Set the style of the text
      textLabel.setStyle("-fx-padding: 10px; -fx-background-radius: 10px;");

      // Set the alignment of the text box based on the index
      if (index % 2 == 0) {
        // If the index is even, set the text box to the left
        textLabel.setStyle(
            textLabel.getStyle() + "-fx-background-color: #f0f0f0; -fx-text-fill: black;");
        textBox.setAlignment(Pos.CENTER_LEFT);
      } else {
        // If the index is odd, set the text box to the right
        textLabel.setStyle(
            textLabel.getStyle() + "-fx-background-color: #569aec; -fx-text-fill: white;");
        textBox.setAlignment(Pos.CENTER_RIGHT);
      }

      // Set the text of the label
      textLabel.setText(message);
      textBox.getChildren().add(textLabel);

      // Add the text box to the chat container
      chatContainer.getChildren().add(textBox);

      // Increment the index
      index++;
    }
  }

  /**
   * Handles mouse clicks on the exit button.
   *
   * @param event the mouse event triggered by clicking the exit button
   */
  @FXML
  public void handleMouseEntered(MouseEvent event) {
    context.handleMouseEntered(event);
    if (event.getSource() == exitBtn) {
      enlargeElement(exitBtn);
    } else if (event.getSource() == viewChatBtn) {
      enlargeElement(viewChatBtn);
    }
  }

  /**
   * Handles mouse clicks on the exit button.
   *
   * @param event the mouse event triggered by clicking the exit button.
   */
  @FXML
  public void handleMouseExited(MouseEvent event) {
    context.handleMouseExited(event);
    if (event.getSource() == exitBtn) {
      shrinkElement(exitBtn);
    } else if (event.getSource() == viewChatBtn) {
      shrinkElement(viewChatBtn);
    }
  }

  /**
   * Enlarges the map sign and text when the mouse enters the map sign.
   *
   * @param image the image to enlarge.
   */
  private void enlargeElement(ImageView image) {
    ScaleTransition scaleImage = new ScaleTransition(Duration.millis(200), image);
    scaleImage.setToX(1.06);
    scaleImage.setToY(1.06);

    scaleImage.play();
  }

  /**
   * Shrinks the map sign and text when the mouse exits the map sign.
   *
   * @param image the image to shrink
   */
  private void shrinkElement(ImageView image) {
    ScaleTransition scaleImage = new ScaleTransition(Duration.millis(200), image);
    scaleImage.setToX(1.0);
    scaleImage.setToY(1.0);

    scaleImage.play();
  }

  /**
   * Shows the submit requirements label when the mouse enters the submit button.
   *
   * @param event the mouse event triggered by entering the submit button
   */
  @FXML
  public void showSubmitRequirements(MouseEvent event) {
    submitRequirements.setVisible(true);
    if ((selectedThief.getText() == null || selectedThief.getText() == "")
        && evidenceTextArea.getText().isEmpty()) {
      // If the user has not selected a suspect and has not provided reasoning
      submitRequirements.setText(
          "Please select a suspect and provide reasoning before submitting.");
      evidenceTextArea.setPrefHeight(50);
    } else if (selectedThief.getText() == null || selectedThief.getText() == "") {
      // If the user has not selected a suspect
      submitRequirements.setText("Please select a suspect before submitting.");
      evidenceTextArea.setPrefHeight(50);
    } else if (evidenceTextArea.getText().isEmpty()) {
      // If the user has not provided reasoning
      submitRequirements.setText("Please provide reasoning before submitting.");
      evidenceTextArea.setPrefHeight(50);
    } else {
      // If the user has selected a suspect and provided reasoning
      submitRequirements.setText("");
    }
  }

  /**
   * Hides the submit requirements label when the mouse exits the submit button.
   *
   * @param event the mouse event triggered by exiting the submit button
   */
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

  /**
   * Handles mouse clicks on the view chat button. Displays the chat log for the clicked person.
   *
   * @param event the mouse event triggered by clicking the chat button
   */
  @FXML
  private void onViewChatLogs(MouseEvent event) {
    viewChatBtn.setVisible(false);
    btnCloseChat.setVisible(true);
  }

  /**
   * Handles the event when the chat button is clicked. Displays the chat log for the clicked
   * person.
   *
   * @param event the mouse event triggered by clicking the chat button
   */
  @FXML
  private void onCloseChat(MouseEvent event) {
    // tabPane.setVisible(false);
    btnCloseChat.setVisible(false);
    viewChatBtn.setVisible(true);
  }

  /**
   * Handles the event when the chat button is clicked. Displays the chat log for the clicked
   * person.
   *
   * @param event the mouse event triggered by clicking the chat button
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void handleSuspectClick(MouseEvent event) throws IOException {
    // Get the rectangle that was clicked
    Rectangle clickedRectangle = (Rectangle) event.getSource();

    // Hide the no guess text and show the made guess group
    noGuessText.setVisible(false);
    madeGuessGroup.setVisible(true);

    // Display the chat log for the clicked person
    switch (clickedRectangle.getId()) {
      // Set the selected thief based on the rectangle clicked
      case "rectManager":
        selectedThief.setText("Timothy Cooke");
        // Set the glow for the selected thief
        managerGlow.setVisible(true);
        cleanerGlow.setVisible(false);
        rivalGlow.setVisible(false);
        break;
      // Set the selected thief based on the rectangle clicked
      case "rectCleaner":
        selectedThief.setText("Amy Moore");
        // Set the glow for the selected thief
        cleanerGlow.setVisible(true);
        rivalGlow.setVisible(false);
        managerGlow.setVisible(false);
        break;
      // Set the selected thief based on the rectangle clicked
      case "rectNewEmployee":
        selectedThief.setText("David Brown");
        // Set the glow for the selected thief
        rivalGlow.setVisible(true);
        cleanerGlow.setVisible(false);
        managerGlow.setVisible(false);
        break;
    }
  }

  /**
   * Handles the event when the submit button is clicked. Submits the user's guess and reasoning to
   * the AI for evaluation.
   *
   * @throws IOException if there is an I/O error.
   */
  @FXML
  public void onSubmitGuess() throws IOException {
    if (submitEnableBtn.isVisible()) {
      if (selectedThief.getText() == null && evidenceTextArea.getText().isEmpty()) {
        // If the user has not selected a suspect and has not provided reasoning
        GameOverController.setReasonGiven(false);
        GameOverController.setSelectedSuspect(false);
        App.setRoot("gameOverLoss");
        return;
      } else if (selectedThief.getText() == null) {
        // If the user has not selected a suspect
        GameOverController.setSelectedSuspect(false);
        GameOverController.setReasonGiven(true);
        App.setRoot("gameOverLoss");
        return;
      } else if (evidenceTextArea.getText().isEmpty()) {
        // If the user has not provided reasoning
        GameOverController.setReasonGiven(false);
        GameOverController.setSelectedSuspect(true);
        if (selectedThief.getText().equals("Timothy Cooke - Manager")) {
          GameOverController.setCorrectSuspect(true);
          App.setRoot("gameOverLoss");
          return;
        } else {
          GameOverController.setCorrectSuspect(false);
          App.setRoot("gameOverLoss");
          return;
        }
      } else {
        // If the user has selected a suspect and provided reasoning
        GameOverController.setReasonGiven(true);
        GameOverController.setSelectedSuspect(true);
      }

      // Start the loading animation
      startLoadingAnimation();

      if (selectedThief.getText().equals("Timothy Cooke - Manager")) {
        // If the user has selected the correct suspect
        Task<Void> task =
            new Task<Void>() {
              @Override
              protected Void call() throws Exception {
                try {
                  // Check if the reasoning is valid
                  String reasoningValid = isReasoningValid();
                  GameOverController.setText(reasoningValid);

                  // Set the validity of the reasoning
                  String[] split = reasoningValid.trim().split(" ");
                  boolean validityBool = split[0].toLowerCase().contains("yes");
                  GameOverController.setReasonValidity(validityBool);

                  // Check if the reasoning is valid
                  Platform.runLater(
                      () -> {
                        stopLoadingAnimation();
                        TimeManager.stopTimer();
                        if (validityBool) {
                          // If the reasoning is valid
                          context.setState(context.getGameOverState());
                          GameOverController.setCorrectSuspect(true);
                          App.setRoot("gameOverWin");
                        } else {
                          // If the reasoning is invalid
                          context.setState(context.getGameOverState());
                          GameOverController.setCorrectSuspect(true);
                          App.setRoot("gameOverLoss");
                        }
                      });
                } catch (ApiProxyException e) {
                  e.printStackTrace();
                }
                return null;
              }
            };

        evidenceTextArea.setDisable(true);

        new Thread(task).start();
      } else {
        // If the user has selected the wrong suspect
        Task<Void> task =
            new Task<Void>() {
              @Override
              protected Void call() throws Exception {
                try {
                  // Get the reasoning for the wrong suspect
                  String wrongSuspectReason = getReasonForWrongSuspect();
                  GameOverController.setText(wrongSuspectReason);

                  // Check if the reasoning is valid
                  Platform.runLater(
                      () -> {
                        stopLoadingAnimation();
                        GameOverController.setCorrectSuspect(false);
                        TimeManager.stopTimer();
                        context.setState(context.getGameOverState());
                        App.setRoot("gameOverLoss");
                      });
                } catch (ApiProxyException e) {
                  e.printStackTrace();
                }
                return null;
              }
            };

        evidenceTextArea.setDisable(true);

        new Thread(task).start();
      }
    }
  }

  /**
   * Checks if the reasoning provided by the user is valid using AI.
   *
   * @return the response from the AI
   * @throws ApiProxyException if there is an error with the API proxy
   */
  private String isReasoningValid() throws ApiProxyException {
    try {
      // Read the prompt from the file
      String evidencePrompt =
          new String(Files.readAllBytes(Paths.get("src/main/resources/prompts/Evidence.txt")));

      // Combine the prompt with the user's reasoning
      String fullPrompt =
          evidencePrompt + "\nUser Reasoning:\n" + evidenceTextArea.getText() + "\n";

      return completeChatRequest(fullPrompt);
    } catch (IOException e) {
      e.printStackTrace();
      return null;
    }
  }

  /**
   * Gets the reasoning for the wrong suspect using AI.
   *
   * @return the response from the AI
   * @throws ApiProxyException if there is an error with the API proxy
   */
  private String getReasonForWrongSuspect() throws ApiProxyException {
    try {
      // Read the prompt from the file
      String wrongSuspectPrompt =
          new String(Files.readAllBytes(Paths.get("src/main/resources/prompts/WrongSuspect.txt")));

      // Combine the prompt with the user's reasoning and their guess
      String fullPrompt =
          wrongSuspectPrompt
              + "\nUser Guess:\n"
              + selectedThief.getText()
              + "\n"
              + "\nUser Reasoning:\n"
              + evidenceTextArea.getText()
              + "\n";

      return completeChatRequest(fullPrompt);
    } catch (IOException e) {
      e.printStackTrace();
      return null;
    }
  }

  /**
   * Completes the chat request using the AI.
   *
   * @param prompt the prompt to send to the AI
   * @return the response from the AI
   */
  private String completeChatRequest(String prompt) {
    try {
      // Create a new chat completion request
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

      request.addMessage(new ChatMessage("user", prompt));

      // Execute the request and get the response
      ChatCompletionResult result = request.execute();
      String response = result.getChoices().iterator().next().getChatMessage().getContent().trim();

      return response;
    } catch (ApiProxyException e) {
      e.printStackTrace();
      return null;
    }
  }

  /**
   * Loads the messages from the file containing the loading texts.
   *
   * @throws IOException if there is an I/O error
   */
  private void loadMessagesFromFile() throws IOException {
    InputStream inputStream = getClass().getResourceAsStream("/prompts/LoadingTexts.txt");

    if (inputStream == null) {
      throw new FileNotFoundException("File not found: prompts/LoadingTexts.txt");
    }

    // Read the file line by line and add each line to the list
    BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
    String line;
    while ((line = reader.readLine()) != null) {
      loadingMessages.add(line);
    }
    reader.close();
  }

  /** Starts the loading animation for when the reasoning is being validated. */
  public void startLoadingAnimation() {
    // Toggle fxml item visibility
    btnCloseChat.setVisible(false);
    // tabPane.setVisible(false);
    loadingWheel.setVisible(true);
    loadingText.setVisible(true);
    loadingBackground.setVisible(true);

    // Start the text cycle timeline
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

  /** Stops the loading animation once the ai has validated the reasoning. */
  private void stopLoadingAnimation() {
    if (textCycleTimeline != null) {
      textCycleTimeline.stop();
    }
    loadingWheel.setVisible(false);
    loadingText.setVisible(false);
    loadingBackground.setVisible(false);
  }

  /** Handles the exit button click event. */
  @FXML
  private void onExit(MouseEvent event) {
    Platform.exit();
  }
}

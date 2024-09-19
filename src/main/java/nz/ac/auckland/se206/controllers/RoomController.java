package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Rectangle;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.AudioManager;
import nz.ac.auckland.se206.utils.TimeManager;

/**
 * Controller class for the room view. Handles user interactions within the room where the user can
 * chat with customers and guess their profession.
 */
public class RoomController {
  private static GameStateContext context = GameStateContext.getInstance();
  private static boolean isFirstTimeInit = true;

  @FXML private Button btnGuess;
  @FXML private Button btnExit;
  @FXML private Button btnOpenMap;
  @FXML private Rectangle rectDoor;
  @FXML private Rectangle rectComputer;
  @FXML private Rectangle rectServer;
  @FXML private Rectangle rectAccess;
  @FXML private Arc arcTimer21;
  @FXML private Arc arcTimer22;
  @FXML private Arc arcTimer23;
  @FXML private Arc arcTimer24;
  @FXML private Arc arcTimer25;
  @FXML private Label timerLabel2;
  @FXML private Label introductoryInfo;
  @FXML private Label guessRequirementsLabel;

  private boolean readyToGuess = false;
  private String guessRequirementsTextToDisplay;

  public static void setIsFirstTimeInit(boolean isFirstTime) {
    isFirstTimeInit = isFirstTime;
  }

  /**
   * Initializes the room view. If it's the first time initialization, it will provide instructions
   * via text-to-speech.
   */
  @FXML
  public void initialize() {
    if (isFirstTimeInit) {
      isFirstTimeInit = false;
      TimeManager.startTimer(300, context);
      AudioManager.playIntroAudio("src/main/resources/sounds/introAudio.mp3");
    }
    TimeManager.setLabel(timerLabel2);
    TimeManager.setArcs(arcTimer21, arcTimer22, arcTimer23, arcTimer24, arcTimer25);

    String guessRequirementsString = context.checkGuessRequirements();
    readyToGuess = !guessRequirementsString.contains("false");

    btnGuess.setDisable(!readyToGuess);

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
  }

  /**
   * Handles the action of navigating back to the map.
   *
   * @param event the action event triggered by the open map button
   * @throws ApiProxyException if there is an error communicating with the API proxy
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void onOpenMap(ActionEvent event) throws ApiProxyException, IOException {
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
      introductoryInfo.setVisible(false);
      guessRequirementsLabel.setVisible(true);
      guessRequirementsLabel.setText(guessRequirementsTextToDisplay);
    }
  }

  @FXML
  private void unhoverGuessButton(MouseEvent event) {
    introductoryInfo.setVisible(true);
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
  private void handleGuessClick(ActionEvent event) throws IOException {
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
}

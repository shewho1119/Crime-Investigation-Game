package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.animation.KeyFrame;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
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

  // Static field
  private static boolean isFirstTimeInit = true;
  private static GameStateContext context = GameStateContext.getInstance();

  // Static method
  public static void setIsFirstTimeInit(boolean isFirstTime) {
    isFirstTimeInit = isFirstTime;
  }

  @FXML private Arc arcTimer21;
  @FXML private Arc arcTimer22;
  @FXML private Arc arcTimer23;
  @FXML private Arc arcTimer24;
  @FXML private Arc arcTimer25;
  @FXML private Button btnOpenMap;
  @FXML private ImageView skipIntroButton;
  @FXML private ImageView computerglow;
  @FXML private ImageView logglow;
  @FXML private ImageView mapsign;
  @FXML private ImageView mutedIcon;
  @FXML private ImageView unmutedIcon;
  @FXML private ImageView serverglow;
  @FXML private ImageView guessBtn;
  @FXML private ImageView guessGlow;
  @FXML private ImageView guessEnable;
  @FXML private ImageView exitBtn;
  @FXML private Label guessRequirementsLabel;
  @FXML private Label introductoryInfo;
  @FXML private Label timerLabel2;
  @FXML private Rectangle rectAccess;
  @FXML private Rectangle rectComputer;
  @FXML private Rectangle rectDoor;
  @FXML private Rectangle rectServer;

  private boolean readyToGuess = false;
  private String guessRequirementsTextToDisplay;
  private String introductoryInfoText =
      "On the 29th of June 2007, the server drive containing Abble's revolutionary prototype has"
          + " been stolen and 3 suspects have been identified. Search the crime scene for clues and"
          + " interrogate each of the suspects to identify the thief.";

  // Instance method

  /**
   * Initializes the room view. If it's the first time initialization, it will provide instructions
   * via text-to-speech.
   */
  @FXML
  public void initialize() {
    logglow.setVisible(false);
    computerglow.setVisible(false);
    serverglow.setVisible(false);
    guessBtn.setVisible(false);
    guessEnable.setVisible(false);
    guessGlow.setVisible(false);

    AudioManager.setSkipIntroButton(skipIntroButton);

    if (isFirstTimeInit) {
      isFirstTimeInit = false;
      TimeManager.startTimer(300, context, "roomTimer");
      AudioManager.playIntroAudio(
          "src/main/resources/sounds/introAudio.mp3", this::onIntroFinished);

      Timeline timeline = new Timeline();

      ComputerController.setIsLoggedIn(false);

      mutedIcon.setVisible(false);
      unmutedIcon.setVisible(true);
      AudioManager.unmuteAudio();

      for (int i = 0; i < introductoryInfoText.length(); i++) {
        char c = introductoryInfoText.charAt(i);
        KeyFrame keyFrame =
            new KeyFrame(
                Duration.millis(70 * i),
                event -> {
                  introductoryInfo.setText(introductoryInfo.getText() + String.valueOf(c));
                });
        timeline.getKeyFrames().add(keyFrame);
      }

      timeline.play();
    } else {
      introductoryInfo.setText(introductoryInfoText);
    }
    TimeManager.setLabel(timerLabel2);
    TimeManager.setArcs(arcTimer21, arcTimer22, arcTimer23, arcTimer24, arcTimer25);

    String guessRequirementsString = context.checkGuessRequirements();
    readyToGuess = !guessRequirementsString.contains("false");

    updateGuessButtonState(); // This updates the ImageView button state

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

    if (AudioManager.isMuted()) {
      mutedIcon.setVisible(true);
      unmutedIcon.setVisible(false);
    } else {
      mutedIcon.setVisible(false);
      unmutedIcon.setVisible(true);
    }

    if (AudioManager.isPlayingIntro()) {
      skipIntroButton.setVisible(true);
    } else {
      skipIntroButton.setVisible(false);
    }
  }

  /** Updates the state of the guess button based on the requirements to make a guess. */
  private void updateGuessButtonState() {
    if (readyToGuess) {
      guessEnable.setVisible(true);
      guessBtn.setVisible(false); // Make sure the button looks active
    } else {
      guessBtn.setVisible(true);
      guessEnable.setVisible(false);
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
   * Method to enlarge the map sign and text when hovered over.
   *
   * @param image the image to enlarge
   */
  private void enlargeElement(ImageView image) {
    ScaleTransition scaleImage = new ScaleTransition(Duration.millis(200), image);
    scaleImage.setToX(1.06);
    scaleImage.setToY(1.06);

    scaleImage.play();
  }

  /**
   * Method to shrink the map sign and text when hovered over.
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
   * Handles the event when the mouse enters a button.
   *
   * @param event the mouse event
   */
  @FXML
  public void handleMouseEntered(MouseEvent event) {
    context.handleMouseEntered(event);
    // Check which button triggered the event
    if (event.getSource() == rectComputer) {
      computerglow.setVisible(true);
    } else if (event.getSource() == rectServer) {
      serverglow.setVisible(true);
    } else if (event.getSource() == rectAccess) {
      logglow.setVisible(true);
    } else if (event.getSource() == rectDoor) {
      enlargeElement(mapsign);
    } else if (event.getSource() == exitBtn) {
      enlargeElement(exitBtn);
    }
  }

  /**
   * Handles the event when the mouse exits a button.
   *
   * @param event the mouse event
   */
  @FXML
  public void handleMouseExited(MouseEvent event) {
    context.handleMouseExited(event);
    // Check which button triggered the event
    if (event.getSource() == rectComputer) {
      computerglow.setVisible(false);
    } else if (event.getSource() == rectServer) {
      serverglow.setVisible(false);
    } else if (event.getSource() == rectAccess) {
      logglow.setVisible(false);
    } else if (event.getSource() == rectDoor) {
      shrinkElement(mapsign);
    } else if (event.getSource() == exitBtn) {
      shrinkElement(exitBtn);
    }
  }

  /**
   * Handles the event when the mouse enters the guess button.
   *
   * @param event the mouse event
   */
  @FXML
  private void hoverGuessButton(MouseEvent event) {
    // guessGlow.setVisible(true);
    if (!readyToGuess) {
      introductoryInfo.setVisible(false);
      guessRequirementsLabel.setVisible(true);
      guessRequirementsLabel.setText(guessRequirementsTextToDisplay);
    }

    if (readyToGuess) {
      guessGlow.setVisible(true);
    }
  }

  /**
   * Handles the event when the mouse exits the guess button.
   *
   * @param event the mouse event
   */
  @FXML
  private void unhoverGuessButton(MouseEvent event) {
    // guessGlow.setVisible(true);
    introductoryInfo.setVisible(true);
    guessRequirementsLabel.setVisible(false);
    guessRequirementsLabel.setText("");

    if (readyToGuess) {
      guessGlow.setVisible(false);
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
   * Handles the guess image click event.
   *
   * @param event the mouse event triggered by clicking the guess image
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void handleGuessImageClick(MouseEvent event) throws IOException {
    if (readyToGuess) {
      context.handleGuessClick();
    }
  }

  /**
   * Handles the mute button click event.
   *
   * @param event the mouse event triggered by clicking the mute button
   */
  @FXML
  private void onMute(MouseEvent event) {
    // Toggle the audio
    if (mutedIcon.isVisible()) {
      // Unmute the audio
      AudioManager.unmuteAudio();

      // Update the icon
      mutedIcon.setVisible(false);
      unmutedIcon.setVisible(true);
    } else {
      // Mute the audio
      AudioManager.muteAudio();

      // Update the icon
      mutedIcon.setVisible(true);
      unmutedIcon.setVisible(false);
    }
  }

  /**
   * Handles the skip intro button click event.
   *
   * @param event the mouse event triggered by clicking the skip intro button
   */
  @FXML
  private void onSkipIntro(MouseEvent event) {
    AudioManager.skipIntroAudio();
    skipIntroButton.setVisible(false);
  }

  /** Handles the event when the intro audio has finished playing. */
  private void onIntroFinished() {
    skipIntroButton.setVisible(false);
  }

  /**
   * Handles the exit button click event.
   *
   * @param event the action event triggered by clicking the exit button
   * @throws IOException if there is an I/O error
   */
  @FXML
  private void onExitClick(MouseEvent event) throws IOException {
    Platform.exit();
  }
}

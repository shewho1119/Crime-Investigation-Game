package nz.ac.auckland.se206.states;

import java.io.File;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.TimeManager;

/**
 * The GameStarted state of the game. Handles the initial interactions when the game starts,
 * allowing the player to chat with characters and prepare to make a guess.
 */
public class GameStarted implements GameState {

  private final GameStateContext context;
  private Boolean interactedPerson = false;
  private Boolean interactedObject = false;
  private MediaPlayer mediaPlayer;

  /**
   * Constructs a new GameStarted state with the given game state context.
   *
   * @param context the context of the game state
   */
  public GameStarted(GameStateContext context) {
    this.context = context;
  }

  /**
   * Handles the event when a rectangle is clicked. Depending on the clicked rectangle, it either
   * provides a hint or transitions to the chat view.
   *
   * @param event the mouse event triggered by clicking a rectangle
   * @param rectangleId the ID of the clicked rectangle
   * @throws IOException if there is an I/O error
   */
  @Override
  public void handleRectangleClick(MouseEvent event, String rectangleId) throws IOException {
    // Transition to chat view or provide an introduction based on the clicked rectangle
    switch (rectangleId) {
      case "rectDoor":
        App.setRoot("map");
        return;
      case "rectComputer":
        App.setRoot("computer");
        return;
      case "rectAccess":
        App.setRoot("access");
        return;
      case "rectServer":
        App.setRoot("server");
        return;
    }
    // App.openChat(event, context.getProfession(rectangleId));
  }

  /**
   * Handles the event when the guess button is clicked. Prompts the player to make a guess and
   * transitions to the guessing state if a person and object have been interacted with.
   *
   * @throws IOException if there is an I/O error
   */
  @Override
  public void handleGuessClick() throws IOException {
    if (!interactedPerson && !interactedObject) {
      playMedia("src\\main\\resources\\sounds\\interactBoth.mp3");
      return;
    } else if (!interactedPerson) {
      playMedia("src\\main\\resources\\sounds\\interactPerson.mp3");
      return;
    } else if (!interactedObject) {
      playMedia("src\\main\\resources\\sounds\\interactObject.mp3");
      return;
    } else {
      TimeManager.stopTimer();
      App.setRoot("makingGuess");
      context.setState(context.getGuessingState());
      playMedia("src\\main\\resources\\sounds\\makeGuess.mp3");
    }
  }

  @FXML
  public void handleMouseEntered(MouseEvent event) {
    Node node = (Node) event.getSource();
    node.setCursor(Cursor.HAND);
  }

  @FXML
  public void handleMouseExited(MouseEvent event) {
    Node node = (Node) event.getSource(); // Use Node instead of Button
    node.setCursor(Cursor.DEFAULT);
  }

  /**
   * Plays the media file at the given path.
   *
   * @param path the path of the media file
   */
  private void playMedia(String path) {
    Media media = new Media(new File(path).toURI().toString());
    mediaPlayer = new MediaPlayer(media);
    mediaPlayer.play();
  }
}

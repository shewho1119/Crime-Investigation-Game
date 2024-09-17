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
import nz.ac.auckland.se206.utils.GuessTimeLimitManager;

/**
 * The Guessing state of the game. Handles the logic for when the player is making a guess about the
 * profession of the characters in the game.
 */
public class Guessing implements GameState {

  private final GameStateContext context;
  private MediaPlayer mediaPlayer;

  /**
   * Constructs a new Guessing state with the given game state context.
   *
   * @param context the context of the game state
   */
  public Guessing(GameStateContext context) {
    this.context = context;
  }

  @Override
  public String checkGuessRequirements() {
    return null;
  }

  /**
   * Handles the event when a rectangle is clicked if the game state is guessing. Checks if the
   * clicked rectangle is an object or person and handles it accordingly.
   *
   * @param event the mouse event triggered by clicking a rectangle
   * @param rectangleId the ID of the clicked rectangle
   * @throws IOException if there is an I/O error
   */
  @Override
  public void handleRectangleClick(MouseEvent event, String rectangleId) throws IOException {
    if (rectangleId.equals("rectFootprint")
        || rectangleId.equals("rectMissingWatch")
        || rectangleId.equals("rectWatch2")
        || rectangleId.equals("rectWatch3")) {
      playMedia("src\\main\\resources\\sounds\\clickToGuess.mp3");
      return;
    }

    String clickedProfession = context.getProfession(rectangleId);
    if (clickedProfession.equals("Store Manager")) {
      GuessTimeLimitManager.stopTimer();
      playMedia("src\\main\\resources\\sounds\\correctGuess.mp3");
      App.setRoot("gameOverWin");
    } else if (clickedProfession.equals("Teacher")) {
      GuessTimeLimitManager.stopTimer();
      playMedia("src\\main\\resources\\sounds\\lostTeacher.mp3");
      App.setRoot("gameOverLoss");
    } else if (clickedProfession.equals("Accountant")) {
      GuessTimeLimitManager.stopTimer();
      playMedia("src\\main\\resources\\sounds\\lostAccountant.mp3");
      App.setRoot("gameOverLoss");
    }
    context.setState(context.getGameOverState());
  }

  /**
   * Handles the event when the guess button is clicked.
   *
   * @throws IOException if there is an I/O error
   */
  @Override
  public void handleGuessClick() throws IOException {}

  @Override
  public void interactWithPerson(MouseEvent event) {}

  @Override
  public void resetInteractions() {}

  @FXML
  public void handleMouseEntered(MouseEvent event) {
    Node node = (Node) event.getSource();
    node.setCursor(Cursor.HAND);
  }

  @FXML
  public void handleMouseExited(MouseEvent event) {
    Node node = (Node) event.getSource();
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

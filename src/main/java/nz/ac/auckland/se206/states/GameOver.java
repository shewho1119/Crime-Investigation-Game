package nz.ac.auckland.se206.states;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.input.MouseEvent;
import nz.ac.auckland.se206.GameStateContext;

/**
 * The GameOver state of the game. Handles interactions after the game has ended, informing the
 * player that the game is over and no further actions can be taken.
 */
public class GameOver implements GameState {
  /**
   * Constructs a new GameOver state with the given game state context.
   *
   * @param context the context of the game state
   */
  public GameOver(GameStateContext context) {}

  @Override
  public String checkGuessRequirements() {
    return null;
  }

  /**
   * Handles the event when a rectangle is clicked. Informs the player that the game is over and
   * tells them if the person they clicked was the thief or not.
   *
   * @param event the mouse event triggered by clicking a rectangle
   * @param rectangleId the ID of the clicked rectangle
   * @throws IOException if there is an I/O error
   */
  @Override
  public void handleRectangleClick(MouseEvent event, String rectangleId) throws IOException {}

  /**
   * Handles the event when the guess button is clicked. Informs the player that the game is over
   * and no further guesses can be made.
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
  public void handleMouseEntered(MouseEvent event) {}

  @FXML
  public void handleMouseExited(MouseEvent event) {}
}

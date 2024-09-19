package nz.ac.auckland.se206.states;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import nz.ac.auckland.se206.GameStateContext;

/**
 * The Guessing state of the game. Handles the logic for when the player is making a guess about the
 * profession of the characters in the game.
 */
public class Guessing implements GameState {
  /**
   * Constructs a new Guessing state with the given game state context.
   *
   * @param context the context of the game state
   */
  public Guessing(GameStateContext context) {}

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
  public void handleRectangleClick(MouseEvent event, String rectangleId) throws IOException {}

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
}

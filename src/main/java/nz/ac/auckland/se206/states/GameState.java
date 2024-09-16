package nz.ac.auckland.se206.states;

import java.io.IOException;
import javafx.scene.input.MouseEvent;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;

/**
 * Interface representing the state of the game. Defines methods to handle user interactions such as
 * clicking on a rectangle and making a guess.
 */
public interface GameState {

  String checkGuessRequirements();

  /**
   * Handles the event when a rectangle is clicked.
   *
   * @param event the mouse event triggered by clicking a rectangle
   * @param rectangleId the ID of the clicked rectangle
   * @throws IOException if there is an I/O error
   */
  void handleRectangleClick(MouseEvent event, String rectangleId) throws IOException;

  /**
   * Handles the event when the guess button is clicked.
   *
   * @throws IOException if there is an I/O error
   */
  void handleGuessClick() throws IOException;

  void interactWithPerson(MouseEvent event) throws ApiProxyException, IOException;

  void resetInteractions();

  void handleMouseEntered(MouseEvent event);

  void handleMouseExited(MouseEvent event);
}

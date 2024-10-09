package nz.ac.auckland.se206.states;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.TimeManager;

/**
 * The GameStarted state of the game. Handles the initial interactions when the game starts,
 * allowing the player to chat with characters and prepare to make a guess.
 */
public class GameStarted implements GameState {

  private Boolean interactedCleaner = false;
  private Boolean interactedManager = false;
  private Boolean interactedNewEmployee = false;
  private Boolean interactedObject = false;
  private final GameStateContext context;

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
        interactedObject = true;
        App.setRoot("computer");
        return;
      case "rectAccess":
        interactedObject = true;
        App.setRoot("access");
        return;
      case "rectServer":
        interactedObject = true;
        App.setRoot("server");
        return;
    }
  }

  /**
   * Handles the event when the guess button is clicked. Prompts the player to make a guess and
   * transitions to the guessing state if a person and object have been interacted with.
   *
   * @throws IOException if there is an I/O error
   */
  @Override
  public void handleGuessClick() throws IOException {
    // Stop the timer and transition to the guessing state if the player has interacted with a
    // person and an object
    TimeManager.stopTimer();
    App.setRoot("makingGuess");

    // Transition to the guessing state if the player has interacted with a person and an object
    context.setState(context.getGuessingState());
  }

  /**
   * Handles the event when a person is clicked. Opens the chat view with the corresponding
   * profession.
   *
   * @param event the mouse event triggered by clicking a person
   */
  @Override
  public void interactWithPerson(MouseEvent event) throws ApiProxyException, IOException {
    // Get the ID of the clicked button
    String buttonId = ((Button) event.getSource()).getId();

    // Open the chat view with the corresponding profession
    switch (buttonId) {
      case "btnManager":
        interactedManager = true;
        App.openChat(event, "Manager");
        break;
      case "btnCleaner":
        interactedCleaner = true;
        App.openChat(event, "Cleaner");
        break;
      case "btnRival":
        interactedNewEmployee = true;
        App.openChat(event, "Rival");
        break;
    }
  }

  /** Resets the interactions with the characters and objects so it can be played again. */
  @Override
  public void resetInteractions() {
    interactedManager = false;
    interactedNewEmployee = false;
    interactedCleaner = false;
    interactedObject = false;
  }

  /**
   * Checks if the player has interacted with a person and an object.
   *
   * @return a string representation of the interactions with the characters and objects
   */
  @Override
  public String checkGuessRequirements() {
    // Return a string representation of the interactions with the characters and objects, separated
    // by spaces
    return (interactedManager.toString()
        + " "
        + interactedNewEmployee.toString()
        + " "
        + interactedCleaner.toString()
        + " "
        + interactedObject.toString());
  }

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

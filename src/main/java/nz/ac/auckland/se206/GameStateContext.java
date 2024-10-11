package nz.ac.auckland.se206;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.input.MouseEvent;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.states.GameOver;
import nz.ac.auckland.se206.states.GameStarted;
import nz.ac.auckland.se206.states.GameState;
import nz.ac.auckland.se206.states.Guessing;

/**
 * Context class for managing the state of the game. Handles transitions between different game
 * states and maintains game data such as the professions and rectangle IDs.
 */
public class GameStateContext {

  // Static fields
  private static GameStateContext instance;

  // Static methods
  /**
   * Gets the singleton instance of the GameStateContext.
   *
   * @return the singleton instance of the GameStateContext
   */
  public static synchronized GameStateContext getInstance() {
    if (instance == null) {
      instance = new GameStateContext();
    }
    return instance;
  }

  private final GameOver gameOverState;
  private final GameStarted gameStartedState;
  private final Guessing guessingState;

  private GameState gameState;

  private final String thiefToGuess;
  private final Map<String, String> rectIdToProfessionMap;

  /** Constructs a new GameStateContext and initializes the game states and professions. */
  public GameStateContext() {
    // Initialize game states
    gameStartedState = new GameStarted(this);
    guessingState = new Guessing(this);
    gameOverState = new GameOver(this);
    gameState = gameStartedState;

    // Initialize professions and thief to guess
    rectIdToProfessionMap = new HashMap<>();
    rectIdToProfessionMap.put("rectPerson1", "Cleaner");
    rectIdToProfessionMap.put("rectPerson2", "Manager");
    rectIdToProfessionMap.put("rectPerson3", "Rival");

    thiefToGuess = rectIdToProfessionMap.get("rectPerson2");
  }

  /**
   * Sets the current state of the game.
   *
   * @param state the new state to set
   */
  public void setState(GameState state) {
    this.gameState = state;
  }

  /**
   * Gets the initial game started state.
   *
   * @return the game started state
   */
  public GameState getGameStartedState() {
    return gameStartedState;
  }

  /**
   * Gets the guessing state.
   *
   * @return the guessing state
   */
  public GameState getGuessingState() {
    return guessingState;
  }

  /**
   * Gets the game over state.
   *
   * @return the game over state
   */
  public GameState getGameOverState() {
    return gameOverState;
  }

  /**
   * Gets the thief to be guessed.
   *
   * @return the thief to guess
   */
  public String getThiefToGuess() {
    return thiefToGuess;
  }

  /**
   * Gets the profession associated with a specific rectangle ID.
   *
   * @param rectangleId the rectangle ID
   * @return the profession associated with the rectangle ID
   */
  public String getProfession(String rectangleId) {
    return rectIdToProfessionMap.get(rectangleId);
  }

  /**
   * Checks the requirements for guessing the thief.
   *
   * @return the message indicating the requirements for guessing the thief
   */
  public String checkGuessRequirements() {
    return gameState.checkGuessRequirements();
  }

  /**
   * Handles the event when a rectangle is clicked.
   *
   * @param event the mouse event triggered by clicking a rectangle
   * @param rectangleId the ID of the clicked rectangle
   * @throws IOException if there is an I/O error
   */
  public void handleRectangleClick(MouseEvent event, String rectangleId) throws IOException {
    gameState.handleRectangleClick(event, rectangleId);
  }

  /**
   * Handles the event when the guess button is clicked.
   *
   * @throws IOException if there is an I/O error
   */
  public void handleGuessClick() throws IOException {
    gameState.handleGuessClick();
  }

  /**
   * Handles the event when a person is clicked.
   *
   * @param event the mouse event triggered by clicking a person
   * @throws ApiProxyException if there is an error with the API proxy
   * @throws IOException if there is an I/O error
   */
  public void interactWithPerson(MouseEvent event) throws ApiProxyException, IOException {
    gameState.interactWithPerson(event);
  }

  /** Resets the interactions in the game. */
  public void resetInteractions() {
    gameState.resetInteractions();
  }

  /**
   * Handles the event when the mouse enters a node.
   *
   * @param event the mouse event triggered by entering a node
   */
  public void handleMouseEntered(MouseEvent event) {
    gameState.handleMouseEntered(event);
  }

  /**
   * Handles the event when the mouse exits a node.
   *
   * @param event the mouse event triggered by exiting a node
   */
  public void handleMouseExited(MouseEvent event) {
    gameState.handleMouseEntered(event);
  }
}

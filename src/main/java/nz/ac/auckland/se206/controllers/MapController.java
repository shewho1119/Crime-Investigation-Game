package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Arc;
import javafx.util.Duration;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.TimeManager;

/**
 * Controller class for the menu view. Handles user interactions on the main menu, including
 * transitioning to the game when the Play button is clicked.
 */
public class MapController {
  private static GameStateContext context = GameStateContext.getInstance();

  @FXML private Arc arcTimer11;
  @FXML private Arc arcTimer12;
  @FXML private Arc arcTimer13;
  @FXML private Arc arcTimer14;
  @FXML private Arc arcTimer15;
  @FXML private Button btnCleaner;
  @FXML private Button btnCrimeScene;
  @FXML private Button btnExit;
  @FXML private Button btnManager;
  @FXML private Button btnPlay;
  @FXML private Button btnRival;
  @FXML private ImageView bankglow;
  @FXML private ImageView cleanerpop;
  @FXML private ImageView crimeScenePop;
  @FXML private ImageView mapImage;
  @FXML private ImageView managerpop;
  @FXML private ImageView menuImage;
  @FXML private ImageView rivalpop;
  @FXML private ImageView securityglow;
  @FXML private ImageView serverglow;
  @FXML private ImageView sunsangglow;
  @FXML private Label timerLabel1;

  /**
   * Initializes the menu view. This method can be used to set up initial state or perform any
   * required setup when the menu is first displayed.
   */
  @FXML
  public void initialize() {
    TimeManager.setLabel(timerLabel1);
    TimeManager.setArcs(arcTimer11, arcTimer12, arcTimer13, arcTimer14, arcTimer15);
    hideAllGlows();
    hideAllPops();
  }

  private void hideAllGlows() {
    bankglow.setVisible(false);
    sunsangglow.setVisible(false);
    serverglow.setVisible(false);
    securityglow.setVisible(false);
  }

  private void hideAllPops() {
    cleanerpop.setVisible(false);
    crimeScenePop.setVisible(false);
    managerpop.setVisible(false);
    rivalpop.setVisible(false);
  }

  /**
   * Transitions to the game view when the Play button is clicked.
   *
   * @param image the image to be animated
   * @param button the button that was clicked
   */
  private void playPopOutAnimation(Node image, Node button) {
    // Set initial position to the button's location
    image.setTranslateX(button.getLayoutX() - image.getLayoutX());
    image.setTranslateY(button.getLayoutY() - image.getLayoutY());

    // Create translate transition to move the image to its original position
    TranslateTransition translateTransition = new TranslateTransition(Duration.millis(300), image);
    translateTransition.setFromX(button.getLayoutX() - image.getLayoutX());
    translateTransition.setFromY(button.getLayoutY() - image.getLayoutY());
    translateTransition.setToX(0);
    translateTransition.setToY(0);

    // Create scale transition to give a pop-out effect (start from 0 to full size)
    ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(300), image);
    scaleTransition.setFromX(0.1);
    scaleTransition.setFromY(0.1);
    scaleTransition.setToX(1);
    scaleTransition.setToY(1);

    // Create fade transition to fade in the image
    FadeTransition fadeTransition = new FadeTransition(Duration.millis(300), image);
    fadeTransition.setFromValue(0);
    fadeTransition.setToValue(1);

    // Play the transitions together
    translateTransition.play();
    scaleTransition.play();
    fadeTransition.play();
  }

  /**
   * Handles the event when the mouse enters a button.
   *
   * @param event the mouse event
   */
  @FXML
  public void handleMouseEntered(MouseEvent event) {
    context.handleMouseEntered(event);
    hideAllGlows(); // Hide all glows first
    if (event.getSource() == btnCleaner) {
      bankglow.setVisible(true); // Show bankglow when hovering over Cleaner button
      cleanerpop.setVisible(true); // Show cleanerpop when hovering over Cleaner button
      playPopOutAnimation(cleanerpop, btnCleaner);
    } else if (event.getSource() == btnRival) {
      sunsangglow.setVisible(true); // Show sunsangglow when hovering over Rival button
      rivalpop.setVisible(true); // Show rivalpop when hovering over Rival button
      playPopOutAnimation(rivalpop, btnRival);
    } else if (event.getSource() == btnManager) {
      securityglow.setVisible(true); // Show securityglow when hovering over Manager button
      managerpop.setVisible(true); // Show managerpop when hovering over Manager button
      playPopOutAnimation(managerpop, btnManager);
    } else if (event.getSource() == btnCrimeScene) {
      serverglow.setVisible(true); // Show serverglow when hovering over Crime Scene button
      crimeScenePop.setVisible(true); // Show crimescene_pop when hovering over Crime Scene button
      playPopOutAnimation(crimeScenePop, btnCrimeScene);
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
    hideAllGlows();
    hideAllPops();
  }

  /**
   * Handles the event when the Play button is clicked.
   *
   * @param event the action event
   * @throws ApiProxyException if an error occurs with the API proxy
   * @throws IOException if an error occurs with the input/output
   */
  @FXML
  private void onCrimeSceneClicked(ActionEvent event) throws ApiProxyException, IOException {
    App.setRoot("room");
  }

  /**
   * Handles the event when the Exit button is clicked.
   *
   * @param event the action event
   */
  @FXML
  private void onPersonClicked(MouseEvent event) throws ApiProxyException, IOException {
    context.interactWithPerson(event);
  }
}

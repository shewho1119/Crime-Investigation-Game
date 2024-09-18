package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Arc;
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

  @FXML private Button btnPlay;
  @FXML private Button btnExit;
  @FXML private Button btnCrimeScene;
  @FXML private Button btnManager;
  @FXML private Button btnCleaner;
  @FXML private Button btnRival;
  @FXML private ImageView menuImage;
  @FXML private ImageView mapImage;
  @FXML private Label timerLabel1;
  @FXML private Arc arcTimer11;
  @FXML private Arc arcTimer12;
  @FXML private Arc arcTimer13;
  @FXML private Arc arcTimer14;
  @FXML private Arc arcTimer15;

  @FXML private ImageView bankglow;
  @FXML private ImageView sunsangglow;
  @FXML private ImageView serverglow;
  @FXML private ImageView securityglow;

  @FXML private ImageView rivalpop;
  @FXML private ImageView crimescene_pop;
  @FXML private ImageView managerpop;
  @FXML private ImageView cleanerpop;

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
    crimescene_pop.setVisible(false);
    managerpop.setVisible(false);
    rivalpop.setVisible(false);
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
    hideAllGlows(); // Hide all glows first
    if (event.getSource() == btnCleaner) {
      bankglow.setVisible(true); // Show bankglow when hovering over Cleaner button
      cleanerpop.setVisible(true); // Show cleanerpop when hovering over Cleaner button
    } else if (event.getSource() == btnRival) {
      sunsangglow.setVisible(true); // Show sunsangglow when hovering over Rival button
      rivalpop.setVisible(true); // Show rivalpop when hovering over Rival button
    } else if (event.getSource() == btnManager) {
      securityglow.setVisible(true); // Show securityglow when hovering over Manager button
      managerpop.setVisible(true); // Show managerpop when hovering over Manager button
    } else if (event.getSource() == btnCrimeScene) {
      serverglow.setVisible(true); // Show serverglow when hovering over Crime Scene button
      crimescene_pop.setVisible(true); // Show crimescene_pop when hovering over Crime Scene button
    }
  }

  @FXML
  public void handleMouseExited(MouseEvent event) {
    context.handleMouseExited(event);
    hideAllGlows();
    hideAllPops();
  }

  @FXML
  private void onCrimeScene(ActionEvent event) throws ApiProxyException, IOException {
    App.setRoot("room");
  }

  @FXML
  private void onPerson(MouseEvent event) throws ApiProxyException, IOException {
    context.interactWithPerson(event);
  }
}

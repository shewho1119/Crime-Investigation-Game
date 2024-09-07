package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.TimeManager;

public class AccessController {
  private static GameStateContext context = GameStateContext.getInstance();

  @FXML private Label timerLabel6;
  @FXML private Button btnOpenMap;
  @FXML private ImageView mapIcon;
  @FXML private TableView<AccessLog> tableView;
  @FXML private TableColumn<AccessLog, String> userColumn;
  @FXML private TableColumn<AccessLog, LocalDate> dateColumn;
  @FXML private TableColumn<AccessLog, LocalTime> timeColumn;
  @FXML private TableColumn<AccessLog, String> departmentColumn;
  @FXML private TableColumn<AccessLog, String> actionColumn;
  @FXML private TextField nameSearch;
  @FXML private DatePicker dateFilter;

  @FXML
  public void initialize() {
    TimeManager.setLabel(timerLabel6);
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
  }

  @FXML
  public void handleMouseExited(MouseEvent event) {
    context.handleMouseExited(event);
  }
}

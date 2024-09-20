package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javafx.animation.KeyFrame;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.TimeManager;

public class ComputerController {
  /** Represents a video log entry. */
  public static class VideoLog {
    // Fields
    private final String date;
    private final String time;
    private final String fileName;
    private final String status;

    // Constructor
    public VideoLog(String date, String time, String fileName, String status) {
      this.date = date;
      this.time = time;
      this.fileName = fileName;
      this.status = status;
    }

    // Getters
    public String getDate() {
      return date;
    }

    public String getTime() {
      return time;
    }

    public String getFileName() {
      return fileName;
    }

    public String getStatus() {
      return status;
    }
  }

  private static GameStateContext context;

  @FXML private AnchorPane crimeSceneButtonPane;
  @FXML private Arc arcTimer41;
  @FXML private Arc arcTimer42;
  @FXML private Arc arcTimer43;
  @FXML private Arc arcTimer44;
  @FXML private Arc arcTimer45;
  @FXML private Button btnCalendarTab;
  @FXML private Button btnEmailTab;
  @FXML private Button btnLogIn;
  @FXML private Button btnLogOut;
  @FXML private Button btnLogOut1;
  @FXML private Button btnNotePad;
  @FXML private Group fileErrorGroup;
  @FXML private ImageView calendarView;
  @FXML private ImageView closedBook;
  @FXML private ImageView crimeSceneButtonImage;
  @FXML private ImageView emailView;
  @FXML private ImageView errorGroupX;
  @FXML private ImageView openBook;
  @FXML private Label timerLabel4;
  @FXML private Label wrongUserOrPassLabel;
  @FXML private Rectangle securityLogBanner;
  @FXML private TableView<VideoLog> tableView;
  @FXML private TableColumn<VideoLog, String> dateColumn;
  @FXML private TableColumn<VideoLog, String> fileColumn;
  @FXML private TableColumn<VideoLog, String> statusColumn;
  @FXML private TableColumn<VideoLog, String> timeColumn;
  @FXML private Text txtMngPass;
  @FXML private Text txtMngUser;
  @FXML private Text txtSecPass;
  @FXML private Text txtSecurity;
  @FXML private Text txtSecUser;
  @FXML private TextField txtFieldPass;
  @FXML private TextField txtFieldUser;

  private Timeline loginAttemptTimeline;
  private final String mngUser = "Tim Cooke";
  private final String mngPass = "@bbleMngr";
  private final String secUser = "Security";
  private final String secPass = "@bbleSec";

  /** Initializes the computer clue scene. */
  @FXML
  public void initialize() {
    // Set up the timer
    TimeManager.setLabel(timerLabel4);
    TimeManager.setArcs(arcTimer41, arcTimer42, arcTimer43, arcTimer44, arcTimer45);
    context = GameStateContext.getInstance();

    // Set up the crime scene button
    ColorAdjust colorAdjust = new ColorAdjust();
    colorAdjust.setSaturation(-1);
    crimeSceneButtonImage.setEffect(colorAdjust);
    addCrimeSceneButtonHoverEffect(crimeSceneButtonPane, crimeSceneButtonImage);

    // Set up the security log table view
    dateColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate()));
    timeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTime()));
    fileColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFileName()));
    statusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

    // Set the column widths
    dateColumn.setPrefWidth(110);
    timeColumn.setPrefWidth(80);
    fileColumn.setPrefWidth(160);
    statusColumn.setPrefWidth(105);

    // Set the cell factories
    dateColumn.setCellFactory(
        column -> {
          // Set the cell alignment
          TableCell<VideoLog, String> cell =
              new TableCell<VideoLog, String>() {
                /**
                 * Updates the item in the cell with the date in the correct format.
                 *
                 * @param item The item to update.
                 * @param empty Whether the item is empty.
                 */
                @Override
                protected void updateItem(String item, boolean empty) {
                  // Update the item
                  super.updateItem(item, empty);
                  setText(empty ? null : item);
                }
              };
          // Set the cell alignment
          cell.setAlignment(Pos.CENTER);
          return cell;
        });

    // Set the cell factory for the time column
    timeColumn.setCellFactory(
        column -> {
          // Set the cell alignment
          TableCell<VideoLog, String> cell =
              new TableCell<VideoLog, String>() {
                /**
                 * Updates the item in the cell with the time in the correct format.
                 *
                 * @param item The item to update.
                 * @param empty Whether the item is empty.
                 */
                @Override
                protected void updateItem(String item, boolean empty) {
                  // Update the item
                  super.updateItem(item, empty);
                  setText(empty ? null : item);
                }
              };
          // Set the cell alignment
          cell.setAlignment(Pos.CENTER);
          return cell;
        });

    // Set the cell factory for the file column
    fileColumn.setCellFactory(
        column -> {
          return new TableCell<VideoLog, String>() {
            private final Button btn = new Button();

            /**
             * Updates the item in the cell with a button if the video is corrupted.
             *
             * @param item The item to update.
             * @param empty Whether the item is empty.
             */
            @Override
            protected void updateItem(String item, boolean empty) {
              super.updateItem(item, empty);

              // Set the button if the video is corrupted
              if (empty || item == null) {
                setGraphic(null);
              } else {
                // Get the log
                VideoLog log = getTableView().getItems().get(getIndex());
                setAlignment(Pos.CENTER);

                // Set the button if the video is corrupted
                if ("Corrupted".equals(log.getStatus())) {
                  btn.setText(item);
                  btn.setPrefHeight(20);
                  btn.setStyle("-fx-padding: 2 4 2 4;");

                  // Set the button action
                  btn.setOnAction(
                      event -> {
                        System.out.println("Corrupted video: " + item);
                        fileErrorGroup.setVisible(true);
                      });

                  // Set the button in the cell
                  StackPane stackPane = new StackPane();
                  stackPane.getChildren().add(btn);
                  StackPane.setAlignment(btn, Pos.CENTER);
                  setText(null);
                  setGraphic(stackPane);
                } else {
                  // Set the text if the video is safe
                  setText(item);
                  setGraphic(null);
                }
              }
            }
          };
        });

    // Set the cell factory for the status column
    statusColumn.setCellFactory(
        column -> {
          TableCell<VideoLog, String> cell =
              new TableCell<VideoLog, String>() {
                /**
                 * Updates the item in the cell with the status in the correct format.
                 *
                 * @param item The item to update.
                 * @param empty Whether the item is empty.
                 */
                @Override
                protected void updateItem(String item, boolean empty) {
                  // Update the item
                  super.updateItem(item, empty);
                  setText(empty ? null : item);
                }
              };
          // Set the cell alignment
          cell.setAlignment(Pos.CENTER);
          return cell;
        });

    // Allow enter to be used for logging in
    EventHandler<KeyEvent> enterKeyHandler =
        event -> {
          if (event.getCode() == KeyCode.ENTER) {
            // Log in the user when they click enter
            try {
              onLogIn(null);
            } catch (IOException e) {
              e.printStackTrace();
            }
          }
        };

    // Set the key handlers
    txtFieldUser.setOnKeyPressed(enterKeyHandler);
    txtFieldPass.setOnKeyPressed(enterKeyHandler);
  }

  /** Changes the cursor to a default when the mouse exits the button it is applied to. */
  @FXML
  public void handleMouseExited(MouseEvent event) {
    context.handleMouseExited(event);
  }

  /** Changes the cursor to a hand when the mouse enters the button it is applied to. */
  @FXML
  public void handleMouseEntered(MouseEvent event) {
    context.handleMouseEntered(event);
  }

  /**
   * Opens the map scene.
   *
   * @param event The action event.
   */
  @FXML
  private void onOpenMap(ActionEvent event) throws ApiProxyException, IOException {
    App.setRoot("map");
  }

  /**
   * Opens the notepad to show the login information.
   *
   * @param event The action event.
   */
  @FXML
  private void onNotePadClick(ActionEvent event) throws IOException {
    if (txtMngUser.isVisible()) {
      // If the user clicks when the manager login is visible, switch to the security login
      txtMngUser.setVisible(false);
      txtMngPass.setVisible(false);
      txtSecUser.setVisible(true);
      txtSecPass.setVisible(true);
    } else if (txtSecUser.isVisible()) {
      // If the user clicks when the security login is visible, switch to the closed book
      openBook.setVisible(false);
      closedBook.setVisible(true);
      txtSecUser.setVisible(false);
      txtSecPass.setVisible(false);
      txtMngUser.setVisible(false);
      txtMngPass.setVisible(false);
    } else {
      // If the user clicks when the closed book is visible, switch to the manager login
      openBook.setVisible(true);
      closedBook.setVisible(false);
      txtMngUser.setVisible(true);
      txtMngPass.setVisible(true);
    }
  }

  /**
   * Logs in the user.
   *
   * @param event The action event.
   */
  @FXML
  private void onLogIn(ActionEvent event) throws IOException {
    // If the login attempt timeline is running, stop it
    if (loginAttemptTimeline != null) {
      loginAttemptTimeline.stop();
    }
    wrongUserOrPassLabel.setVisible(false);
    if (txtFieldUser.getText().equals(secUser) && txtFieldPass.getText().equals(secPass)) {
      // Security login
      txtFieldUser.clear();
      txtFieldPass.clear();
      txtFieldUser.setVisible(false);
      txtFieldPass.setVisible(false);
      btnLogIn.setVisible(false);
      securityLogBanner.setVisible(true);
      btnLogOut.setVisible(true);
      txtSecurity.setVisible(true);

      // Set up the security log table view
      ObservableList<VideoLog> logData = FXCollections.observableArrayList();
      String date = "29-06-2007";
      LocalTime time = LocalTime.of(0, 0);
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

      // Add the video logs
      for (int i = 0; i < 24; i++) {
        // The 20th video is corrupted
        String status = (i == 19) ? "Corrupted" : "Safe";
        String fileName = "video" + (i + 1) + ".mp4";
        logData.add(new VideoLog(date, time.format(formatter), fileName, status));
        time = time.plusMinutes(60);
      }

      // Set the items in the table view
      tableView.setItems(logData);

      // Set the row factory
      tableView.setRowFactory(
          tv ->
              new TableRow<VideoLog>() {
                @Override
                protected void updateItem(VideoLog item, boolean empty) {
                  super.updateItem(item, empty);
                  // Set the row style
                  if (item == null || empty) {
                    setStyle("");
                  } else if ("Corrupted".equals(item.getStatus())) {
                    setStyle("-fx-background-color: #ffcccc;");
                  } else {
                    setStyle("");
                  }
                }
              });

      tableView.setVisible(true);
    } else if (txtFieldUser.getText().equals(mngUser) && txtFieldPass.getText().equals(mngPass)) {
      // Manager login
      txtFieldUser.clear();
      txtFieldPass.clear();
      txtFieldUser.setVisible(false);
      txtFieldPass.setVisible(false);
      btnLogIn.setVisible(false);
      emailView.setVisible(true);
      btnCalendarTab.setVisible(true);
      btnEmailTab.setVisible(true);
      btnLogOut1.setVisible(true);
    } else if (txtFieldUser.getText().equals(secUser) || txtFieldUser.getText().equals(mngUser)) {
      // Incorrect password
      wrongUserOrPassLabel.setVisible(true);
      wrongUserOrPassLabel.setText("Incorrect password");
      txtFieldPass.clear();
      loginAttemptTimeline =
          new Timeline(
              new KeyFrame(Duration.seconds(3), ae -> wrongUserOrPassLabel.setVisible(false)));
      loginAttemptTimeline.setCycleCount(1);
      loginAttemptTimeline.play();
    } else if (txtFieldPass.getText().equals(secPass) || txtFieldPass.getText().equals(mngPass)) {
      // Incorrect username
      wrongUserOrPassLabel.setVisible(true);
      wrongUserOrPassLabel.setText("Incorrect username");
      txtFieldUser.clear();
      loginAttemptTimeline =
          new Timeline(
              new KeyFrame(Duration.seconds(3), ae -> wrongUserOrPassLabel.setVisible(false)));
      loginAttemptTimeline.setCycleCount(1);
      loginAttemptTimeline.play();
    } else {
      // Incorrect username and password
      wrongUserOrPassLabel.setVisible(true);
      wrongUserOrPassLabel.setText("Incorrect username and password");
      txtFieldUser.clear();
      txtFieldPass.clear();
      loginAttemptTimeline =
          new Timeline(
              new KeyFrame(Duration.seconds(3), ae -> wrongUserOrPassLabel.setVisible(false)));
      loginAttemptTimeline.setCycleCount(1);
      loginAttemptTimeline.play();
    }
  }

  /**
   * Adds a pop-out hover effect to an anchor pane.
   *
   * @param anchorPane The anchor pane to apply the hover effect.
   * @param imageView The image view to apply the hover effect.
   */
  private void addCrimeSceneButtonHoverEffect(AnchorPane anchorPane, ImageView imageView) {
    // Set up the hover effect
    ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(100), anchorPane);
    ColorAdjust colorAdjust = new ColorAdjust();

    // Set the initial scale
    scaleTransition.setFromX(1.0);
    scaleTransition.setFromY(1.0);

    // Set the scale on mouse enter and exit
    anchorPane.setOnMouseEntered(
        event -> {
          scaleTransition.setToX(1.05);
          scaleTransition.setToY(1.05);
          scaleTransition.playFromStart();
          colorAdjust.setSaturation(0);
          imageView.setEffect(colorAdjust);

          // Change the cursor to a hand
          Node node = (Node) event.getSource();
          node.setCursor(Cursor.HAND);
        });

    // Set the scale on mouse enter and exit
    anchorPane.setOnMouseExited(
        event -> {
          scaleTransition.setToX(1.0);
          scaleTransition.setToY(1.0);
          scaleTransition.playFromStart();
          colorAdjust.setSaturation(-1);
          imageView.setEffect(colorAdjust);

          // Change the cursor to the default
          Node node = (Node) event.getSource();
          node.setCursor(Cursor.DEFAULT);
        });
  }

  /**
   * Logs out the user.
   *
   * @param event The action event.
   */
  @FXML
  private void onLogOut(ActionEvent event) throws IOException {
    // Log out the user
    txtFieldUser.setVisible(true);
    txtFieldPass.setVisible(true);
    btnLogIn.setVisible(true);
    btnLogOut.setVisible(false);
    securityLogBanner.setVisible(false);
    txtSecurity.setVisible(false);
    tableView.setVisible(false);
    calendarView.setVisible(false);
    emailView.setVisible(false);
    btnLogOut1.setVisible(false);
    btnCalendarTab.setVisible(false);
    btnEmailTab.setVisible(false);
    fileErrorGroup.setVisible(false);
  }

  /**
   * Switches to the calendar tab.
   *
   * @param event The action event.
   */
  @FXML
  private void onCalendarTab(ActionEvent event) throws IOException {
    calendarView.setVisible(true);
    emailView.setVisible(false);
  }

  /**
   * Switches to the email tab.
   *
   * @param event The action event.
   */
  @FXML
  private void onEmailTab(ActionEvent event) throws IOException {
    emailView.setVisible(true);
    calendarView.setVisible(false);
  }

  /**
   * Closes the error group popup.
   *
   * @param event The action event.
   */
  @FXML
  private void closeErrorGroup(MouseEvent event) {
    fileErrorGroup.setVisible(false);
  }

  /**
   * Returns to the room scene.
   *
   * @param event The mouse event.
   */
  @FXML
  private void handleCrimesceneReturn(MouseEvent event) throws IOException {
    App.setRoot("room");
  }
}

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
  private static GameStateContext context = GameStateContext.getInstance();

  @FXML private AnchorPane crimeSceneButtonPane;
  @FXML private Arc arcTimer41;
  @FXML private Arc arcTimer42;
  @FXML private Arc arcTimer43;
  @FXML private Arc arcTimer44;
  @FXML private Arc arcTimer45;
  @FXML private Button btnNotePad;
  @FXML private Button btnLogIn;
  @FXML private Button btnLogOut;
  @FXML private Button btnLogOut1;
  @FXML private Button btnCalendarTab;
  @FXML private Button btnEmailTab;
  @FXML private Group fileErrorGroup;
  @FXML private ImageView closedBook;
  @FXML private ImageView openBook;
  @FXML private ImageView emailView;
  @FXML private ImageView calendarView;
  @FXML private ImageView errorGroupX;
  @FXML private ImageView crimeSceneButtonImage;
  @FXML private Label timerLabel4;
  @FXML private Label wrongUserOrPassLabel;
  @FXML private Rectangle securityLogBanner;
  @FXML private TableView<VideoLog> tableView;
  @FXML private TableColumn<VideoLog, String> dateColumn;
  @FXML private TableColumn<VideoLog, String> timeColumn;
  @FXML private TableColumn<VideoLog, String> fileColumn;
  @FXML private TableColumn<VideoLog, String> statusColumn;
  @FXML private Text txtSecUser;
  @FXML private Text txtSecPass;
  @FXML private Text txtMngUser;
  @FXML private Text txtMngPass;
  @FXML private Text txtSecurity;
  @FXML private TextField txtFieldUser;
  @FXML private TextField txtFieldPass;

  private Timeline loginAttemptTimeline;
  private final String mngUser = "Tim Cooke";
  private final String mngPass = "@bbleMngr";
  private final String secUser = "Security";
  private final String secPass = "@bbleSec";

  @FXML
  public void initialize() {
    TimeManager.setLabel(timerLabel4);
    TimeManager.setArcs(arcTimer41, arcTimer42, arcTimer43, arcTimer44, arcTimer45);

    ColorAdjust colorAdjust = new ColorAdjust();
    colorAdjust.setSaturation(-1);
    crimeSceneButtonImage.setEffect(colorAdjust);
    addCrimeSceneButtonHoverEffect(crimeSceneButtonPane, crimeSceneButtonImage);

    dateColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate()));
    timeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTime()));
    fileColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFileName()));
    statusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

    dateColumn.setPrefWidth(110);
    timeColumn.setPrefWidth(80);
    fileColumn.setPrefWidth(160);
    statusColumn.setPrefWidth(105);

    dateColumn.setCellFactory(
        column -> {
          TableCell<VideoLog, String> cell =
              new TableCell<VideoLog, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                  super.updateItem(item, empty);
                  setText(empty ? null : item);
                }
              };
          cell.setAlignment(Pos.CENTER);
          return cell;
        });

    timeColumn.setCellFactory(
        column -> {
          TableCell<VideoLog, String> cell =
              new TableCell<VideoLog, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                  super.updateItem(item, empty);
                  setText(empty ? null : item);
                }
              };
          cell.setAlignment(Pos.CENTER);
          return cell;
        });

    fileColumn.setCellFactory(
        column -> {
          return new TableCell<VideoLog, String>() {
            private final Button btn = new Button();

            @Override
            protected void updateItem(String item, boolean empty) {
              super.updateItem(item, empty);

              if (empty || item == null) {
                setGraphic(null);
              } else {
                VideoLog log = getTableView().getItems().get(getIndex());
                setAlignment(Pos.CENTER);

                if ("Corrupted".equals(log.getStatus())) {
                  btn.setText(item);
                  btn.setPrefHeight(20);
                  btn.setStyle("-fx-padding: 2 4 2 4;");

                  btn.setOnAction(
                      event -> {
                        System.out.println("Corrupted video: " + item);
                        fileErrorGroup.setVisible(true);
                      });

                  StackPane stackPane = new StackPane();
                  stackPane.getChildren().add(btn);
                  StackPane.setAlignment(btn, Pos.CENTER);
                  setText(null);
                  setGraphic(stackPane);
                } else {
                  setText(item);
                  setGraphic(null);
                }
              }
            }
          };
        });

    statusColumn.setCellFactory(
        column -> {
          TableCell<VideoLog, String> cell =
              new TableCell<VideoLog, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                  super.updateItem(item, empty);
                  setText(empty ? null : item);
                }
              };
          cell.setAlignment(Pos.CENTER);
          return cell;
        });

    EventHandler<KeyEvent> enterKeyHandler =
        event -> {
          if (event.getCode() == KeyCode.ENTER) {
            try {
              onLogIn(null);
            } catch (IOException e) {
              e.printStackTrace();
            }
          }
        };

    txtFieldUser.setOnKeyPressed(enterKeyHandler);
    txtFieldPass.setOnKeyPressed(enterKeyHandler);
  }

  @FXML
  private void onOpenMap(ActionEvent event) throws ApiProxyException, IOException {
    App.setRoot("map");
  }

  @FXML
  public void onKeyPressed(KeyEvent event) {
    System.out.println("Key " + event.getCode() + " pressed");
  }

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

  /**
   * Adds a pop-out hover effect to an anchor pane.
   *
   * @param anchorPane The anchor pane to apply the hover effect.
   * @param imageView The image view to apply the hover effect.
   */
  private void addCrimeSceneButtonHoverEffect(AnchorPane anchorPane, ImageView imageView) {
    ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(100), anchorPane);
    ColorAdjust colorAdjust = new ColorAdjust();

    scaleTransition.setFromX(1.0);
    scaleTransition.setFromY(1.0);

    anchorPane.setOnMouseEntered(
        event -> {
          scaleTransition.setToX(1.05);
          scaleTransition.setToY(1.05);
          scaleTransition.playFromStart();
          colorAdjust.setSaturation(0);
          imageView.setEffect(colorAdjust);
          Node node = (Node) event.getSource();
          node.setCursor(Cursor.HAND);
        });

    anchorPane.setOnMouseExited(
        event -> {
          scaleTransition.setToX(1.0);
          scaleTransition.setToY(1.0);
          scaleTransition.playFromStart();
          colorAdjust.setSaturation(-1);
          imageView.setEffect(colorAdjust);
          Node node = (Node) event.getSource();
          node.setCursor(Cursor.DEFAULT);
        });
  }

  @FXML
  private void onNotePadClick(ActionEvent event) throws IOException {
    if (txtMngUser.isVisible()) {
      txtMngUser.setVisible(false);
      txtMngPass.setVisible(false);
      txtSecUser.setVisible(true);
      txtSecPass.setVisible(true);
    } else if (txtSecUser.isVisible()) {
      openBook.setVisible(false);
      closedBook.setVisible(true);
      txtSecUser.setVisible(false);
      txtSecPass.setVisible(false);
      txtMngUser.setVisible(false);
      txtMngPass.setVisible(false);
    } else {
      openBook.setVisible(true);
      closedBook.setVisible(false);
      txtMngUser.setVisible(true);
      txtMngPass.setVisible(true);
    }
  }

  @FXML
  private void onLogIn(ActionEvent event) throws IOException {
    if (loginAttemptTimeline != null) {
      loginAttemptTimeline.stop();
    }
    wrongUserOrPassLabel.setVisible(false);
    if (txtFieldUser.getText().equals(secUser) && txtFieldPass.getText().equals(secPass)) {
      System.out.println("Logged in: Security");
      txtFieldUser.clear();
      txtFieldPass.clear();
      txtFieldUser.setVisible(false);
      txtFieldPass.setVisible(false);
      btnLogIn.setVisible(false);
      securityLogBanner.setVisible(true);
      btnLogOut.setVisible(true);
      txtSecurity.setVisible(true);

      ObservableList<VideoLog> logData = FXCollections.observableArrayList();
      String date = "29-06-2007";
      LocalTime time = LocalTime.of(0, 0);
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

      for (int i = 0; i < 24; i++) {
        String status = (i == 19) ? "Corrupted" : "Safe";
        String fileName = "video" + (i + 1) + ".mp4";
        logData.add(new VideoLog(date, time.format(formatter), fileName, status));
        time = time.plusMinutes(60);
      }

      tableView.setItems(logData);

      tableView.setRowFactory(
          tv ->
              new TableRow<VideoLog>() {
                @Override
                protected void updateItem(VideoLog item, boolean empty) {
                  super.updateItem(item, empty);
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
      System.out.println("Logged in: Manager");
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
      wrongUserOrPassLabel.setVisible(true);
      wrongUserOrPassLabel.setText("Incorrect password");
      txtFieldPass.clear();
      loginAttemptTimeline =
          new Timeline(
              new KeyFrame(Duration.seconds(3), ae -> wrongUserOrPassLabel.setVisible(false)));
      loginAttemptTimeline.setCycleCount(1);
      loginAttemptTimeline.play();
    } else if (txtFieldPass.getText().equals(secPass) || txtFieldPass.getText().equals(mngPass)) {
      wrongUserOrPassLabel.setVisible(true);
      wrongUserOrPassLabel.setText("Incorrect username");
      txtFieldUser.clear();
      loginAttemptTimeline =
          new Timeline(
              new KeyFrame(Duration.seconds(3), ae -> wrongUserOrPassLabel.setVisible(false)));
      loginAttemptTimeline.setCycleCount(1);
      loginAttemptTimeline.play();
    } else {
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

  public static class VideoLog {
    private final String date;
    private final String time;
    private final String fileName;
    private final String status;

    public VideoLog(String date, String time, String fileName, String status) {
      this.date = date;
      this.time = time;
      this.fileName = fileName;
      this.status = status;
    }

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

  @FXML
  private void onLogOut(ActionEvent event) throws IOException {
    System.out.println("Logged out");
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

  @FXML
  private void onCalendarTab(ActionEvent event) throws IOException {
    calendarView.setVisible(true);
    emailView.setVisible(false);
  }

  @FXML
  private void onEmailTab(ActionEvent event) throws IOException {
    emailView.setVisible(true);
    calendarView.setVisible(false);
  }

  @FXML
  private void closeErrorGroup(MouseEvent event) {
    fileErrorGroup.setVisible(false);
  }

  @FXML
  private void handleCrimesceneReturn(MouseEvent event) throws IOException {
    App.setRoot("room");
  }
}

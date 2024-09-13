package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.TimeManager;

public class ComputerController {
  private static GameStateContext context = GameStateContext.getInstance();

  @FXML private Button btnNotePad;
  @FXML private Button btnLogIn;
  @FXML private Button btnLogOut;
  @FXML private Button btnLogOut1;
  @FXML private Button btnCalendarTab;
  @FXML private Button btnEmailTab;
  @FXML private Button btnReturn;
  @FXML private Button btnOpenMap;
  @FXML private ImageView closedBook;
  @FXML private ImageView openBook;
  @FXML private ImageView emailView;
  @FXML private ImageView calendarView;
  @FXML private Rectangle securityLogBanner;
  @FXML private Text txtUser;
  @FXML private Text txtPass;
  @FXML private Text txtSecurity;
  @FXML private TextField txtFieldUser;
  @FXML private TextField txtFieldPass;
  @FXML private TableView<VideoLog> tableView;
  @FXML private TableColumn<VideoLog, String> dateColumn;
  @FXML private TableColumn<VideoLog, String> timeColumn;
  @FXML private TableColumn<VideoLog, String> fileColumn;
  @FXML private TableColumn<VideoLog, String> statusColumn;
  @FXML private Label timerLabel4;

  @FXML
  public void initialize() {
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
                btn.setText(item);
                btn.setPrefHeight(20);
                btn.setStyle("-fx-padding: 2 4 2 4;");
                btn.setOnAction(
                    event -> {
                      if (item.equals("video20.mp4")) {
                        System.out.println("Corrupted video: " + item);
                      } else {
                        System.out.println("Opening video: " + item);
                      }
                    });

                StackPane stackPane = new StackPane();
                stackPane.getChildren().add(btn);
                StackPane.setAlignment(btn, Pos.CENTER);
                setGraphic(stackPane);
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

    TimeManager.setLabel(timerLabel4);

    EventHandler<KeyEvent> enterKeyHandler =
        event -> {
          if (event.getCode() == KeyCode.ENTER) {
            if ((txtFieldUser.getText().equals("Security") && txtFieldPass.getText().equals("123"))
                || (txtFieldUser.getText().equals("Manager")
                    && txtFieldPass.getText().equals("123"))) {
              try {
                onLogIn(null);
              } catch (IOException e) {
                e.printStackTrace();
              }
            }
          }
        };

    txtFieldUser.setOnKeyPressed(enterKeyHandler);
    txtFieldPass.setOnKeyPressed(enterKeyHandler);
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

  @FXML
  private void onNotePadClick(ActionEvent event) throws IOException {
    if (!openBook.isVisible()) {
      openBook.setVisible(true);
      closedBook.setVisible(false);
      txtUser.setVisible(true);
      txtPass.setVisible(true);
    } else {
      openBook.setVisible(false);
      closedBook.setVisible(true);
      txtUser.setVisible(false);
      txtPass.setVisible(false);
    }
  }

  @FXML
  private void onLogIn(ActionEvent event) throws IOException {
    if (txtFieldUser.getText().equals("Security") && txtFieldPass.getText().equals("123")) {
      System.out.println("Logged in: Security");
      txtFieldUser.clear();
      txtFieldPass.clear();
      txtFieldUser.setVisible(false);
      txtFieldPass.setVisible(false);
      btnLogIn.setVisible(false);
      btnReturn.setVisible(false);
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
    } else if (txtFieldUser.getText().equals("Manager") && txtFieldPass.getText().equals("123")) {
      System.out.println("Logged in: Manager");
      txtFieldUser.clear();
      txtFieldPass.clear();
      txtFieldUser.setVisible(false);
      txtFieldPass.setVisible(false);
      btnLogIn.setVisible(false);
      btnReturn.setVisible(false);
      emailView.setVisible(true);
      btnCalendarTab.setVisible(true);
      btnEmailTab.setVisible(true);
      btnLogOut1.setVisible(true);
    } else if (txtFieldUser.getText().equals("Security")) {
      System.out.println("Incorrect password");
      txtFieldPass.clear();
    } else if (txtFieldPass.getText().equals("123")) {
      System.out.println("Incorrect username");
      txtFieldUser.clear();
    } else {
      System.out.println("Incorrect username and password");
      txtFieldUser.clear();
      txtFieldPass.clear();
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
    btnReturn.setVisible(true);
    btnLogOut.setVisible(false);
    securityLogBanner.setVisible(false);
    txtSecurity.setVisible(false);
    tableView.setVisible(false);
    calendarView.setVisible(false);
    emailView.setVisible(false);
    btnLogOut1.setVisible(false);
    btnCalendarTab.setVisible(false);
    btnEmailTab.setVisible(false);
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
  private void onReturn(ActionEvent event) throws IOException {
    App.setRoot("room");
  }

  @FXML
  private void handleCrimesceneReturn(MouseEvent event) throws IOException {
    App.setRoot("room"); // Switches to room.fxml
  }
}

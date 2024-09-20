package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import javafx.animation.KeyFrame;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Arc;
import javafx.util.Duration;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.TimeManager;

public class ServerController {
  private static GameStateContext context = GameStateContext.getInstance();

  @FXML private AnchorPane crimeSceneButtonPane;
  @FXML private Arc arcTimer51;
  @FXML private Arc arcTimer52;
  @FXML private Arc arcTimer53;
  @FXML private Arc arcTimer54;
  @FXML private Arc arcTimer55;
  @FXML private ImageView crimeSceneButtonImage;
  @FXML private Label timerLabel5;
  @FXML private ImageView cord2;
  @FXML private ImageView leoServerRoom;
  @FXML private ImageView idCard;
  @FXML private ImageView idNumber;
  @FXML private TableView<User> tableView;
  @FXML private TableColumn<User, String> nameColumn;
  @FXML private TableColumn<User, String> idColumn;
  @FXML private TableColumn<User, String> passwordColumn;
  @FXML private Button btnExitTable;

  // Variables to track drag status
  private double initialX;
  private double initialY;
  private boolean isDragging = false; // Track if the cord is being dragged
  private boolean idNumberVisible = false; // Track if idNumber is visible
  private Timeline dropAnimation; // Declare dropAnimation as a class-level field

  // Boundary box limits
  private final double boxLeftX = 265;
  private final double boxRightX = 385;
  private final double boxTopY = 235;
  private final double boxBottomY = 275;

  // Boolean flags to check the state of the cord and ID card
  private boolean hasCordMoved = false; // Track if cord has been moved
  private static boolean cordDropped = false; // Static to persist across scenes
  private static boolean idCardShown = false; // Static to track if ID card is shown

  // User list for TableView
  private static final List<String> names =
      Arrays.asList(
          "Paityn Yates",
          "Braylon Delgado",
          "Alani Hawkins",
          "Victor Harris",
          "Penelope Woods",
          "Zion Phillips",
          "Naomi Gallegos",
          "Jonas Quintana",
          "Kenia Lucero",
          "Felipe Farmer",
          "Madelynn McKinney",
          "Romeo Vance",
          "Maxine Christensen",
          "Gregory Gaines",
          "Aya Becker",
          "Lawson Walter",
          "Penny Velazquez",
          "Drew Matthews",
          "Lila Bryant",
          "Jonah Lozano",
          "Cecelia Alvarez",
          "Xavier Gregory",
          "Alaya Copeland",
          "Timothy Cooke",
          "Axton Lopez",
          "Gianna Roth",
          "Roy Todd",
          "Zariah Simon",
          "Zayne Evans",
          "Eliana Blackwell",
          "Marcellus Davis");

  private ObservableList<User> users = FXCollections.observableArrayList();

  public static void resetServerScene() {
    cordDropped = false;
    idCardShown = false;
  }

  @FXML
  public void initialize() {
    TimeManager.setLabel(timerLabel5);
    TimeManager.setArcs(arcTimer51, arcTimer52, arcTimer53, arcTimer54, arcTimer55);

    ColorAdjust colorAdjust = new ColorAdjust();
    colorAdjust.setSaturation(-1);
    crimeSceneButtonImage.setEffect(colorAdjust);
    addCrimeSceneButtonHoverEffect(crimeSceneButtonPane, crimeSceneButtonImage);

    idCard.setVisible(false); // Hide ID card initially
    idNumber.setVisible(false); // Hide idNumber initially

    if (cordDropped) {
      cord2.setVisible(false); // Hide the cord if it has been dropped
      if (idCardShown) {
        idCard.setVisible(true); // Show the ID card if it was previously shown
        idCard.toFront(); // Bring ID card to the front
      }
    }

    // Initialize the table columns
    nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
    idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
    passwordColumn.setCellValueFactory(new PropertyValueFactory<>("password"));

    populateUserList(); // Populate the table with user data
  }

  // Method to populate the user list
  private void populateUserList() {
    Random random = new Random();
    for (String name : names) {
      String id;
      if (name.equals("Timothy Cooke")) {
        id = "02496"; // Fixed ID for Timothy Cooke
      } else {
        id = String.format("%05d", random.nextInt(99999)); // Random 5-digit ID
      }
      users.add(new User(name, id, "***")); // Password set as ***
    }
    tableView.setItems(users); // Set the user data in the table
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
  private void startDrag(MouseEvent event) {
    initialX = event.getSceneX() - cord2.getLayoutX();
    initialY = event.getSceneY() - cord2.getLayoutY();
    isDragging = true;
    if (dropAnimation != null) {
      dropAnimation.stop(); // Stop any active drop animation when dragging begins
    }
  }

  @FXML
  private void drag(MouseEvent event) {
    double newX = event.getSceneX() - initialX;
    double newY = event.getSceneY() - initialY;

    cord2.setLayoutX(newX);
    cord2.setLayoutY(newY);

    // Set the flag to true when the cord is moved
    hasCordMoved = true;
  }

  @FXML
  private void drop(MouseEvent event) {
    isDragging = false; // Dragging has stopped

    double currentX = cord2.getLayoutX();
    double currentY = cord2.getLayoutY();

    // Check if the cord has already reached Y=600
    if (cord2.getLayoutY() >= 600) {
      cord2.setVisible(false); // Hide the cord for the rest of the game
      cordDropped = true; // Mark the cord as dropped
      idCardShown = true; // Ensure the ID card is shown after the cord drops
      idCard.setVisible(true); // Show the ID card
      idCard.toFront(); // Bring ID card to the front
      return;
    }

    // Check if cord2 is outside the boundary box
    if (currentX < boxLeftX
        || currentX > boxRightX
        || currentY < boxTopY
        || currentY > boxBottomY) {
      // Show the ID card when the cord exits the box
      idCard.setVisible(true);
      idCard.toFront(); // Bring ID card to the front
      idCardShown = true; // Mark that the ID card should remain visible

      if (dropAnimation != null) {
        dropAnimation.stop(); // Stop any active drop animation
      }

      // Create a new Timeline to animate the drop
      dropAnimation = new Timeline();
      KeyFrame keyFrame =
          new KeyFrame(
              Duration.millis(100),
              e -> {
                if (!isDragging) { // Prevent animation if dragging starts again
                  double newY = cord2.getLayoutY() + 30; // Increase Y by 30 each frame

                  // Stop the animation if cord reaches the bottom Y of the scene (600)
                  if (newY >= 600) {
                    cord2.setLayoutY(600); // Set the final Y position
                    cord2.setVisible(false); // Hide the cord for the rest of the game
                    cordDropped = true; // Mark the cord as dropped
                    idCardShown = true; // Mark that the ID card should remain visible
                    dropAnimation.stop(); // Stop the animation properly
                  } else {
                    cord2.setLayoutY(newY); // Continue moving the cord down
                  }
                }
              });
      dropAnimation.getKeyFrames().add(keyFrame);
      dropAnimation.setCycleCount(Timeline.INDEFINITE); // Keep running until we stop it
      dropAnimation.play(); // Start the animation
    }
  }

  @FXML
  private void accessTable(MouseEvent event) {
    tableView.setVisible(true);
    btnExitTable.setVisible(true);
    idCard.setVisible(false);
    idNumber.setVisible(false);
  }

  @FXML
  private void hideTable(MouseEvent event) {
    tableView.setVisible(false);
    btnExitTable.setVisible(false);

    // Only show idNumber or IdCard if the cord has been moved
    if (hasCordMoved) {

      if (idNumberVisible) {
        idNumber.setVisible(true);
        idNumber.toFront();
      } else {
        idCard.setVisible(true);
        idCard.toFront();
      }
    } else {

      // Hide both idNumber and IdCard if the cord has not been moved
      idNumber.setVisible(false);
      idCard.setVisible(false);
    }
  }

  @FXML
  private void openMap(MouseEvent event) throws ApiProxyException, IOException {
    App.setRoot("map");
  }

  @FXML
  private void handleCrimesceneReturn(MouseEvent event) throws IOException {
    App.setRoot("room");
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
  private void showIdCard(MouseEvent event) {
    idCard.setVisible(false);
    idNumber.setVisible(true);
    idNumber.toFront();
    idNumberVisible = true;
  }

  @FXML
  private void hideIdCard(MouseEvent event) {
    idNumber.setVisible(false);
    idCard.setVisible(true);
    idCard.toFront();
    idNumberVisible = false;
  }

  // User class to hold the name, id, and password
  public static class User {
    private String name;
    private String id;
    private String password;

    public User(String name, String id, String password) {
      this.name = name;
      this.id = id;
      this.password = password;
    }

    public String getName() {
      return name;
    }

    public String getId() {
      return id;
    }

    public String getPassword() {
      return password;
    }
  }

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
}

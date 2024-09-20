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
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Arc;
import javafx.util.Duration;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.TimeManager;

public class ServerController {

  /** User class to hold the name, id, and password. */
  public static class User {
    private String name;
    private String id;
    private String password;

    /**
     * Constructs a new User with the specified name, id, and password.
     *
     * @param name the user's name
     * @param id the user's ID
     * @param password the user's password
     */
    public User(String name, String id, String password) {
      this.name = name;
      this.id = id;
      this.password = password;
    }

    /**
     * Gets the user's name.
     *
     * @return the user's name
     */
    public String getName() {
      return name;
    }

    /**
     * Gets the user's ID.
     *
     * @return the user's ID
     */
    public String getId() {
      return id;
    }

    /**
     * Gets the user's password.
     *
     * @return the user's password
     */
    public String getPassword() {
      return password;
    }
  }

  // Static fields
  private static boolean cordDropped = false; // Static to persist across scenes
  private static boolean idCardShown = false; // Static to track if ID card is shown
  private static final GameStateContext context = GameStateContext.getInstance();
  private static final List<String> NAMES =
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

  // Static methods

  /** Resets the state of the server scene, specifically the cord and ID card visibility. */
  public static void resetServerScene() {
    cordDropped = false;
    idCardShown = false;
  }

  // Instance fields
  @FXML private AnchorPane crimeSceneButtonPane;
  @FXML private Arc arcTimer51;
  @FXML private Arc arcTimer52;
  @FXML private Arc arcTimer53;
  @FXML private Arc arcTimer54;
  @FXML private Arc arcTimer55;
  @FXML private Button btnExitTable;
  @FXML private ImageView cord2;
  @FXML private ImageView crimeSceneButtonImage;
  @FXML private ImageView idCard;
  @FXML private ImageView idNumber;
  @FXML private ImageView leoServerRoom;
  @FXML private Label timerLabel5;
  @FXML private TableView<User> tableView;
  @FXML private TableColumn<User, String> idColumn;
  @FXML private TableColumn<User, String> nameColumn;
  @FXML private TableColumn<User, String> passwordColumn;

  // Variables to track drag status
  private boolean isDragging = false; // Track if the cord is being dragged
  private boolean hasCordMoved = false; // Track if cord has been moved
  private boolean idNumberVisible = false; // Track if idNumber is visible
  private double initialX;
  private double initialY;

  // Boundary box limits
  private static final double BOX_LEFT_X = 265;
  private static final double BOX_RIGHT_X = 385;
  private static final double BOX_TOP_Y = 235;
  private static final double BOX_BOTTOM_Y = 275;
  private static final double DROP_Y_LIMIT = 600;
  private static final double DROP_INCREMENT = 30;

  private ObservableList<User> users = FXCollections.observableArrayList();
  private Timeline dropAnimation; // Declare dropAnimation as a class-level field

  /**
   * Initializes the server scene by setting up timers, images, and initial visibility of
   * components. It also populates the user list for the table view.
   */
  @FXML
  public void initialize() {
    // Set the timer label and arcs
    TimeManager.setLabel(timerLabel5);
    TimeManager.setArcs(arcTimer51, arcTimer52, arcTimer53, arcTimer54, arcTimer55);

    // Set the image of the crime scene button
    ColorAdjust colorAdjust = new ColorAdjust();
    colorAdjust.setSaturation(-1);
    crimeSceneButtonImage.setEffect(colorAdjust);
    addCrimeSceneButtonHoverEffect(crimeSceneButtonPane, crimeSceneButtonImage);

    // Hide the cord and id card initially
    idCard.setVisible(false); // Hide ID card initially
    idNumber.setVisible(false); // Hide idNumber initially

    // Hide or show the cord and id card initially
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

  /**
   * Populates the user list with random IDs and passwords, including a fixed ID for a specific
   * user.
   */
  private void populateUserList() {
    Random random = new Random();
    for (String name : NAMES) {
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

  /**
   * Starts the drag event for the cord, tracking the initial position and stopping any animations.
   *
   * @param event the mouse event triggering the start of the drag
   */
  @FXML
  private void startDrag(MouseEvent event) {
    initialX = event.getSceneX() - cord2.getLayoutX();
    initialY = event.getSceneY() - cord2.getLayoutY();
    isDragging = true;
    if (dropAnimation != null) {
      dropAnimation.stop(); // Stop any active drop animation when dragging begins
    }
  }

  /**
   * Handles the dragging of the cord, updating its position based on mouse movement.
   *
   * @param event the mouse event during dragging
   */
  @FXML
  private void drag(MouseEvent event) {
    double newX = event.getSceneX() - initialX;
    double newY = event.getSceneY() - initialY;

    cord2.setLayoutX(newX);
    cord2.setLayoutY(newY);

    // Set the flag to true when the cord is moved
    hasCordMoved = true;
  }

  /**
   * Handles the drop event of the cord. If the cord is dropped outside the designated area, it
   * triggers an animation that moves the cord down until it disappears.
   *
   * @param event the mouse event triggering the drop
   */
  @FXML
  private void drop(MouseEvent event) {
    isDragging = false; // Dragging has stopped

    double currentX = cord2.getLayoutX();
    double currentY = cord2.getLayoutY();

    // Check if the cord has already reached the drop limit
    if (cord2.getLayoutY() >= DROP_Y_LIMIT) {
      cord2.setVisible(false); // Hide the cord for the rest of the game
      cordDropped = true; // Mark the cord as dropped
      idCardShown = true; // Ensure the ID card is shown after the cord drops
      idCard.setVisible(true); // Show the ID card
      idCard.toFront(); // Bring ID card to the front
      return;
    }

    // Check if cord2 is outside the boundary box
    if (currentX < BOX_LEFT_X
        || currentX > BOX_RIGHT_X
        || currentY < BOX_TOP_Y
        || currentY > BOX_BOTTOM_Y) {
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
                  double newY = cord2.getLayoutY() + DROP_INCREMENT; // Increase Y each frame

                  // Stop the animation if cord reaches the drop limit
                  if (newY >= DROP_Y_LIMIT) {
                    cord2.setLayoutY(DROP_Y_LIMIT); // Set the final Y position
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

  /**
   * Displays the user table and hides the ID card and number.
   *
   * @param event the mouse event triggering the action
   */
  @FXML
  private void accessTable(MouseEvent event) {
    tableView.setVisible(true);
    btnExitTable.setVisible(true);
    idCard.setVisible(false);
    idNumber.setVisible(false);
  }

  /**
   * Hides the user table and shows the ID card or number based on cord movement.
   *
   * @param event the mouse event triggering the action
   */
  @FXML
  private void hideTable(MouseEvent event) {
    tableView.setVisible(false);
    btnExitTable.setVisible(false);

    // Only show idNumber or idCard if the cord has been moved
    if (hasCordMoved) {
      if (idNumberVisible) {
        idNumber.setVisible(true);
        idNumber.toFront();
      } else {
        idCard.setVisible(true);
        idCard.toFront();
      }
    } else {
      // Hide both idNumber and idCard if the cord has not been moved
      idNumber.setVisible(false);
      idCard.setVisible(false);
    }
  }

  /**
   * Opens the map scene.
   *
   * @param event the mouse event triggering the action
   * @throws ApiProxyException if there's an API proxy error
   * @throws IOException if there's an input/output error
   */
  @FXML
  private void openMap(MouseEvent event) throws ApiProxyException, IOException {
    App.setRoot("map");
  }

  /**
   * Returns to the crime scene room.
   *
   * @param event the mouse event triggering the action
   * @throws IOException if there's an input/output error
   */
  @FXML
  private void handleCrimesceneReturn(MouseEvent event) throws IOException {
    App.setRoot("room");
  }

  /**
   * Handles mouse enter events for hover effects.
   *
   * @param event the mouse event triggering the action
   */
  @FXML
  public void handleMouseEntered(MouseEvent event) {
    context.handleMouseEntered(event);
  }

  /**
   * Handles mouse exit events for hover effects.
   *
   * @param event the mouse event triggering the action
   */
  @FXML
  public void handleMouseExited(MouseEvent event) {
    context.handleMouseExited(event);
  }

  /**
   * Shows the ID number and hides the ID card.
   *
   * @param event the mouse event triggering the action
   */
  @FXML
  private void showIdCard(MouseEvent event) {
    idCard.setVisible(false);
    idNumber.setVisible(true);
    idNumber.toFront();
    idNumberVisible = true;
  }

  /**
   * Hides the ID number and shows the ID card.
   *
   * @param event the mouse event triggering the action
   */
  @FXML
  private void hideIdCard(MouseEvent event) {
    idNumber.setVisible(false);
    idCard.setVisible(true);
    idCard.toFront();
    idNumberVisible = false;
  }

  /**
   * Adds hover effects to the crime scene button, including scaling and color adjustments.
   *
   * @param anchorPane the pane containing the button
   * @param imageView the image of the button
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
}

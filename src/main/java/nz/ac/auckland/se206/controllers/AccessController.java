package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Arc;
import javafx.util.Duration;
import nz.ac.auckland.apiproxy.exceptions.ApiProxyException;
import nz.ac.auckland.se206.App;
import nz.ac.auckland.se206.GameStateContext;
import nz.ac.auckland.se206.utils.TimeManager;

public class AccessController {
  private static GameStateContext context = GameStateContext.getInstance();

  @FXML private AnchorPane crimeSceneButtonPane;
  @FXML private Arc arcTimer61;
  @FXML private Arc arcTimer62;
  @FXML private Arc arcTimer63;
  @FXML private Arc arcTimer64;
  @FXML private Arc arcTimer65;
  @FXML private Button btnOpenMap;
  @FXML private DatePicker dateFilter;
  @FXML private DialogPane errorDialogPane;
  @FXML private ImageView crimeSceneButtonImage;
  @FXML private Label timerLabel6;
  @FXML private TableColumn<AccessLog, String> userColumn;
  @FXML private TableColumn<AccessLog, LocalDate> dateColumn;
  @FXML private TableColumn<AccessLog, LocalTime> timeColumn;
  @FXML private TableColumn<AccessLog, String> departmentColumn;
  @FXML private TableColumn<AccessLog, String> actionColumn;
  @FXML private TableView<AccessLog> tableView;
  @FXML private TextField nameSearch;

  private ObservableList<AccessLog> accessLogList;

  // Predefined date for the game (26th December 2024)
  private static final LocalDate GAME_DATE = LocalDate.of(2007, 06, 30);
  private static final LocalDate START_DATE = GAME_DATE.minusDays(7); // 23th June 2007

  // Predefined data for specific workers
  private static final AccessLog[] predefinedLogs = {
    new AccessLog("Amy Moore", GAME_DATE, LocalTime.of(12, 01), "Cleaner", "Routine Cleaning"),
    new AccessLog(
        "Amy Moore",
        LocalDate.of(2024, 12, 19),
        LocalTime.of(11, 58),
        "Cleaner",
        "Routine Cleaning"),
    new AccessLog(
        "Amy Moore",
        LocalDate.of(2024, 12, 25),
        LocalTime.of(12, 5),
        "Cleaner",
        "Routine Cleaning"),
    new AccessLog(
        "Amy Moore",
        LocalDate.of(2024, 12, 24),
        LocalTime.of(11, 59),
        "Cleaner",
        "Routine Cleaning"),
    new AccessLog(
        "Amy Moore",
        LocalDate.of(2024, 12, 23),
        LocalTime.of(12, 02),
        "Cleaner",
        "Routine Cleaning"),
    new AccessLog(
        "Amy Moore",
        LocalDate.of(2024, 12, 22),
        LocalTime.of(12, 10),
        "Cleaner",
        "Routine Cleaning"),
    new AccessLog(
        "Amy Moore",
        LocalDate.of(2024, 12, 21),
        LocalTime.of(12, 13),
        "Cleaner",
        "Routine Cleaning"),
    new AccessLog(
        "Amy Moore",
        LocalDate.of(2024, 12, 20),
        LocalTime.of(11, 55),
        "Cleaner",
        "Routine Cleaning"),
    new AccessLog("James Walker", GAME_DATE, LocalTime.of(15, 0), "Manager", "Server Check"),
    new AccessLog(
        "James Walker", LocalDate.of(2024, 12, 25), LocalTime.of(12, 5), "Manager", "Audit"),
    new AccessLog(
        "James Walker",
        LocalDate.of(2024, 12, 24),
        LocalTime.of(15, 45),
        "Manager",
        "Server Check"),
    new AccessLog(
        "James Walker",
        LocalDate.of(2024, 12, 19),
        LocalTime.of(15, 30),
        "Manager",
        "Server Check"),
    new AccessLog("David Brown", GAME_DATE, LocalTime.of(17, 0), "Security", "Security Check"),
    new AccessLog(
        "David Brown",
        LocalDate.of(2024, 12, 25),
        LocalTime.of(17, 10),
        "Security",
        "Security Check")
  };

  // Lists for random data generation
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
          "Axton Lopez",
          "Gianna Roth",
          "Roy Todd",
          "Zariah Simon",
          "Zayne Evans",
          "Eliana Blackwell",
          "Marcellus Davis");

  private static final List<String> departments =
      Arrays.asList(
          "Asset Management",
          "BOD",
          "Customer Service",
          "Engineering",
          "Finance",
          "General Management",
          "Human Resources",
          "Legal",
          "Marketing",
          "Production",
          "Sales");

  private static final List<String> actions =
      Arrays.asList(
          "Server Maintenance",
          "Security Checks",
          "Data Backup and Recovery",
          "System Monitoring",
          "Network Maintenance",
          "Power System Checks",
          "Inventory Management",
          "Cabling Management",
          "Rack Management",
          "System Audits",
          "Incident Response");

  private Random random = new Random();

  // Map to store name-to-department mapping
  private Map<String, String> nameDepartmentMap = new HashMap<>();

  @FXML
  public void initialize() {
    TimeManager.setLabel(timerLabel6);
    TimeManager.setArcs(arcTimer61, arcTimer62, arcTimer63, arcTimer64, arcTimer65);

    ColorAdjust colorAdjust = new ColorAdjust();
    colorAdjust.setSaturation(-1);
    crimeSceneButtonImage.setEffect(colorAdjust);
    addCrimeSceneButtonHoverEffect(crimeSceneButtonPane, crimeSceneButtonImage);

    errorDialogPane.setVisible(false);

    userColumn.setCellValueFactory(new PropertyValueFactory<>("user"));
    dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
    timeColumn.setCellValueFactory(new PropertyValueFactory<>("time"));
    departmentColumn.setCellValueFactory(new PropertyValueFactory<>("department"));
    actionColumn.setCellValueFactory(new PropertyValueFactory<>("action"));

    // Set the prompt text
    dateFilter.setPromptText("Filter By Date");

    // Add a listener to adjust the calendar display when the DatePicker is shown
    dateFilter
        .showingProperty()
        .addListener(
            (obs, wasShowing, isShowing) -> {
              if (isShowing) {
                // Get the DatePicker's content and force it to display June 2007
                dateFilter.getEditor().clear(); // Ensure the text box is empty
                dateFilter.setChronology(
                    java.time.chrono.IsoChronology.INSTANCE); // Set standard chronology
                // Open the popup, and programmatically set the calendar to June 2007
                dateFilter.setValue(LocalDate.of(2007, 6, 1)); // Show June 2007
                dateFilter.getEditor().clear(); // Keep prompt text visible
              }
            });

    // Add event listener for the Enter key in the nameSearch TextField
    nameSearch.setOnKeyPressed(
        event -> {
          if (event.getCode() == KeyCode.ENTER) {
            handleSearch(); // Trigger the search when Enter is pressed
          }
        });

    // Load the predefined and random data
    accessLogList = FXCollections.observableArrayList(predefinedLogs);
    generateRandomLogs(30);
    FXCollections.shuffle(accessLogList); // randomize the order of logs
    tableView.setItems(accessLogList);
  }

  // Method to generate random logs for 30 entries within the specific date range
  private void generateRandomLogs(int count) {
    for (int i = 0; i < count; i++) {
      String randomName = names.get(random.nextInt(names.size()));

      // Check if the person already has a department assigned
      String randomDepartment =
          nameDepartmentMap.computeIfAbsent(
              randomName,
              key -> {
                return departments.get(random.nextInt(departments.size()));
              });

      String randomAction = actions.get(random.nextInt(actions.size()));

      // Generate multiple logs for each person
      int logCount = 1 + random.nextInt(3); // Each person can have between 1 and 3 logs
      for (int j = 0; j < logCount; j++) {
        LocalDate randomDate =
            START_DATE.plusDays(
                random.nextInt((int) (GAME_DATE.toEpochDay() - START_DATE.toEpochDay() + 1)));
        LocalTime randomTime = LocalTime.of(random.nextInt(24), random.nextInt(60)); // Random time

        accessLogList.add(
            new AccessLog(randomName, randomDate, randomTime, randomDepartment, randomAction));
      }
    }
  }

  // Method to filter logs based on both name and date
  private void filterLogs() {
    String searchName = nameSearch.getText().trim().toLowerCase();
    LocalDate selectedDate = dateFilter.getValue();

    // Start with the full list of logs
    ObservableList<AccessLog> filteredList = FXCollections.observableArrayList(accessLogList);

    // Apply name filter if a name is provided
    if (!searchName.isEmpty()) {
      filteredList =
          filteredList.stream()
              .filter(log -> log.getUser().toLowerCase().contains(searchName))
              .collect(Collectors.toCollection(FXCollections::observableArrayList));

      // If the name filter results in an empty list, show no matching alert
      if (filteredList.isEmpty()) {
        nameSearch.setStyle("-fx-border-color: red; -fx-border-width: 2;");
        showNoMatchAlert("No Matching Name", "No matching name found. Please try again.");
        return; // No need to apply date filter if no matching name is found
      } else {
        nameSearch.setStyle(null);
      }
    }

    // Apply date filter if a date is selected
    if (selectedDate != null) {
      dateFilter.setStyle(null);
      if (!selectedDate.isAfter(GAME_DATE) && !selectedDate.isBefore(START_DATE)) {
        filteredList =
            filteredList.stream()
                .filter(log -> log.getDate().isEqual(selectedDate))
                .collect(Collectors.toCollection(FXCollections::observableArrayList));

      } else {
        dateFilter.setStyle("-fx-border-color: red; -fx-border-width: 2;");
        showNoMatchAlert(
            "Invalid date or no match",
            "Only previous 7 days of log data are viewable. Please select a date within 30/06/2007"
                + " and 23/06/2007.");
      }
    }

    /**
     * // Apply date filter if a date is selected if (selectedDate != null &&
     * !selectedDate.isAfter(GAME_DATE) && !selectedDate.isBefore(START_DATE)) { filteredList =
     * filteredList.stream() .filter(log -> log.getDate().isEqual(selectedDate))
     * .collect(Collectors.toCollection(FXCollections::observableArrayList));
     *
     * <p>} else if (selectedDate.isAfter(GAME_DATE) || selectedDate.isBefore(START_DATE)) {
     * dateFilter.setStyle("-fx-border-color: red; -fx-border-width: 2;"); showNoMatchAlert(
     * "Invalid date or no match", "Only previous 7 days of log datas are viewable. Please select a
     * date within 30/06/2007" + " and 27/06/2007."); } else { nameSearch.setStyle(null); }
     */
    // Update the table with the filtered list
    tableView.setItems(filteredList);
  }

  // Existing method for searching by name, now calling the combined filter method
  @FXML
  private void handleSearch() {
    filterLogs();
  }

  // Existing method for filtering by date, now calling the combined filter method
  @FXML
  private void handleFilter() {
    filterLogs();
  }

  // Method to show a pop-up alert when no matching name is found
  private void showNoMatchAlert(String title, String content) {
    Alert alert = new Alert(AlertType.INFORMATION);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(content);
    alert.showAndWait();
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

  /**
   * Adds a pop-out hover effect to an anchor pane.
   *
   * @param anchorPane The anchor pane to apply the hover effect.
   * @param imageView The image view to apply the hover effect.
   */
  private void addCrimeSceneButtonHoverEffect(AnchorPane anchorPane, ImageView imageView) {
    // Create a scale transition for the hover effect
    ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(100), anchorPane);
    ColorAdjust colorAdjust = new ColorAdjust();

    // Set the scale transition properties
    scaleTransition.setFromX(1.0);
    scaleTransition.setFromY(1.0);

    // Add event listeners for mouse enter and exit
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

  /**
   * Handles the action of navigating back to the room.
   *
   * @param event the mouse event triggered by the crime scene button
   */
  @FXML
  private void handleCrimesceneReturn(MouseEvent event) throws IOException {
    App.setRoot("room"); // Switches to room.fxml
  }
}

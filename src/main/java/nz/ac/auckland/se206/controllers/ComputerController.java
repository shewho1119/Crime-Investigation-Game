package nz.ac.auckland.se206.controllers;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.text.Text;

public class ComputerController {
  @FXML private Button btnNotePad;
  @FXML private Button btnLogIn;
  @FXML private ImageView closedBook;
  @FXML private ImageView openBook;
  @FXML private Text txtUser;
  @FXML private Text txtPass;
  @FXML private TextField txtFieldUser;
  @FXML private TextField txtFieldPass;

  /** Initializes the game over view for both win or loss. */
  @FXML
  public void initialize() {}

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
  private void onNotePadClick(ActionEvent event) throws IOException {
    openBook.setVisible(true);
    closedBook.setVisible(false);
    txtUser.setVisible(true);
    txtPass.setVisible(true);
  }

  @FXML
  private void onLogIn(ActionEvent event) throws IOException {
    if (txtFieldUser.getText().equals("Security") && txtFieldPass.getText().equals("123")) {
      System.out.println("Logged in");
    } else {
      System.out.println("Incorrect username or password");
    }
  }
}

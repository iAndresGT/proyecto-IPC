/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controladores;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * FXML Controller class
 *
 * @author marco
 */
public class RegisterController implements Initializable {

    @FXML
    private Label regBirthError;
    @FXML
    private Label regPassErr;
    @FXML
    private Label regMailErr;
    @FXML
    private Label regCon;
    @FXML
    private TextField regPass;
    @FXML
    private Label regUserError;
    @FXML
    private TextField RegUser;
    @FXML
    private DatePicker regBirth;
    @FXML
    private Button regButton;
    @FXML
    private Button volverButton;
    @FXML
    private Label regCorreo;
    @FXML
    private TextField regMail;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void regConfirm(ActionEvent event) {
    }

    @FXML
    private void regVolver(ActionEvent event) {
    }
    
}

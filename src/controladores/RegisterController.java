/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controladores;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author Usuario
 */
public class RegisterController implements Initializable {

    @FXML
    private TextField RegUser;
    @FXML
    private Label regUserError;
    @FXML
    private Label regCon;
    @FXML
    private PasswordField regPass;
    @FXML
    private Label regPasswordErr;
    @FXML
    private Label regCorreo;
    @FXML
    private TextField regMail;
    @FXML
    private Label regBirthError;
    @FXML
    private DatePicker regBirth;
    @FXML
    private Button regButton;
    @FXML
    private Button volverButton;
    @FXML
    private Button regImButton;
    @FXML
    private ImageView regIm;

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
    private void regVolver(ActionEvent event) throws IOException {
        Stage actualStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        actualStage.close();
        
        // 1- creación del grafo de escena a partir del fichero FXML
        FXMLLoader loader = new  FXMLLoader(getClass().getResource("/vistas/inicio.fxml"));
        Parent root = loader.load();
        //======================================================================
        // 2- creación de la escena con el nodo raiz del grafo de escena
        Scene scene = new Scene(root);
        //======================================================================
        // 3- asiganación de la escena al Stage que recibe el metodo 
        //     - configuracion del stage
        //     - se muestra el stage de manera no modal mediante el metodo show()
        Stage stage = new Stage();
        stage.setTitle("Pantalla Inicio Nautica UPV");
        stage.setScene(scene);
        stage.show();
    }
    
}

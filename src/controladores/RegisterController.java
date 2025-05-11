/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controladores;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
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
import model.Navigation;
import model.User;

/**
 * FXML Controller class
 *
 * @author Usuario
 */
public class RegisterController implements Initializable {
    
    /* ===== VALIDATING BOOLS =====*/
    //properties to control valid fields values.
    private BooleanProperty validNick;
    private BooleanProperty validPassword;
    private BooleanProperty validConfirm;
    private BooleanProperty validEmail;
    private BooleanProperty validBirth;
    
    @FXML
    private TextField regNick;
    @FXML
    private Label regNickError;
    @FXML
    private Label regPasswordError;
    @FXML
    private TextField regEmail;
    @FXML
    private ImageView regAvatar;
    @FXML
    private Label regCon;
    @FXML
    private PasswordField regPass;
    @FXML
    private Label regCorreo;
    @FXML
    private DatePicker regBirth;
    @FXML
    private Label regBirthError;
    @FXML
    private Button regButton;
    @FXML
    private Button volverButton;
    @FXML
    private Button regImButton;
    
    /* ===== LISTENERS ===== */
    // listener to register on textProperty() or valueProperty()
    private ChangeListener<String> listenerNick;
    private ChangeListener<String> listenerPassword;
    private ChangeListener<String> listenerConfirm;
    private ChangeListener<String> listenerEmail;
    private ChangeListener<String> listenerBirth;
    
    @FXML
    private Label regEmailError;
    
    
    private void checkNick() {
        boolean isValid = User.checkNickName(regNick.getText());
        validNick.set(isValid);
        showError(isValid, regNick, regNickError); //muestra o esconde el mensaje de error
    }
    
    private void checkPassword() {
        boolean isValid = User.checkPassword(regPass.getText());
        validPassword.set(isValid);
        showError(isValid, regPass, regPasswordError); //muestra o esconde el mensaje de error
    }
    
    private void checkEmail() {
        boolean isValid = User.checkEmail(regEmail.getText());
        validEmail.set(isValid);
        showError(isValid, regEmail, regEmailError); //muestra o esconde el mensaje de error
    }
    
    private void checkBirth() { // FALTA POR HACER (comparar con el dia de hoy de hace 16 anyos?)
        boolean isValid = false;
        regBirth.equals(null);
        regBirth.getValue();
        validBirth.set(isValid);
        showError(isValid, regBirth, regBirthError); //muestra o esconde el mensaje de error
    }
    
    private void showError(boolean isValid, Node field, Node errorMessage){
        errorMessage.setVisible(!isValid);
        field.setStyle(((isValid) ? "" : "-fx-background-color: #FCE5E0"));
    }
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
       
        // ======= COMPROBAR NICK =======
        validNick = new SimpleBooleanProperty(false);

        //When the field loses focus, the field is validated. 
        regNick.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                checkNick();
                if (!validNick.get()) {
                    //If it is not correct, a listener is added to the text or value 
                    //so that the field is validated while it is being edited.
                    if (listenerNick == null) {
                        listenerEmail = (a, b, c) -> checkNick();
                        regNick.textProperty().addListener(listenerNick);
                    }
                }
            }
        });
        
        // ======= COMPROBAR PASSWORD =======
        validPassword= new SimpleBooleanProperty(false);

        //When the field loses focus, the field is validated. 
        regPass.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                checkPassword();
                if (!validPassword.get()) {
                    //If it is not correct, a listener is added to the text or value 
                    //so that the field is validated while it is being edited.
                    if (listenerPassword == null) {
                        listenerPassword = (a, b, c) -> checkPassword();
                        regPass.textProperty().addListener(listenerPassword);
                    }
                }
            }
        });
        
        // ======= COMPROBAR E-MAIL =======
        validEmail = new SimpleBooleanProperty(false);

        //When the field loses focus, the field is validated. 
        regEmail.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                checkEmail();
                if (!validEmail.get()) {
                    //If it is not correct, a listener is added to the text or value 
                    //so that the field is validated while it is being edited.
                    if (listenerEmail == null) {
                        listenerEmail = (a, b, c) -> checkEmail();
                        regEmail.textProperty().addListener(listenerEmail);
                    }
                }
            }
        });
        
        // ======= COMPROBAR CUMPLE =======
        validBirth = new SimpleBooleanProperty(false);

        //When the field loses focus, the field is validated. 
        regBirth.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                checkBirth(); // Falta esto
                if (!validBirth.get()) {
                    //If it is not correct, a listener is added to the text or value 
                    //so that the field is validated while it is being edited.
                    if (listenerBirth == null) {
                        listenerBirth = (a, b, c) -> checkEmail();
                        //regBirth.textProperty().addListener(listenerBirth); ESTO NO VA :: probablemente declaracion listener (no es String)
                    }
                }
            }
        });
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

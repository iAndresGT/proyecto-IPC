/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controladores;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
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
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import model.NavDAOException;
import model.Navigation;
import model.User;
import modelos.SessionContext;

/**
 * FXML Controller class
 *
 * @author Usuario
 */
public class RegisterController implements Initializable {
    
    /* ===== VALIDATING BOOLS =====*/
    //properties to control valid fields values.
    private boolean validNick = false;
    private boolean validPassword = false;
    private boolean validConfirm = false;
    private boolean validEmail = false;
    private boolean validBirth = false;
    
    @FXML
    private TextField regNick;
    @FXML
    private Label regNickError;
    @FXML
    private Label regPasswordError;
    @FXML
    private TextField regEmail;
    @FXML
    private PasswordField regPass;
    @FXML
    private DatePicker regBirth;
    @FXML
    private Label regBirthError;
    @FXML
    private Label regEmailError;
    @FXML
    private PasswordField regPassComp;
    @FXML
    private Label regPasswordCompError;
    @FXML
    private Button regImButton;
    @FXML
    private ImageView regAvatar;
    @FXML
    private Label regPasswordError2;
    @FXML
    private TextField visiblePassword;
    @FXML
    private TextField visiblePasswordComp;
    
    
    private void checkNick() throws NavDAOException {
        boolean isValid = User.checkNickName(regNick.getText());
        if(!isValid){
            regNickError.setText("Usuario incorrecto (introduzca 6-15 caracteres)");
        }
        Navigation nav = Navigation.getInstance();
        if(nav.exitsNickName(regNick.getText())){
            isValid = false;
            regNickError.setText("Este usuario ya está siendo utilizado");
        }
        validNick = isValid;
        
        showError(isValid, regNick, regNickError); //muestra o esconde el mensaje de error
    }
    
    private void checkPassword() {
        boolean isValid = User.checkPassword(regPass.getText());
        validPassword = isValid;
        showError(isValid, regPass, regPasswordError); //muestra o esconde el mensaje de error
        showError(isValid, regPass, regPasswordError2); //muestra o esconde el mensaje de error
    }
    
    private void checkPasswordComp() {
        boolean isValid = regPass.getText().equals(regPassComp.getText());
        validConfirm = isValid;
        showError(isValid, regPassComp, regPasswordCompError); //muestra o esconde el mensaje de error
    }
    
    private void checkEmail() {
        boolean isValid = User.checkEmail(regEmail.getText());
        validEmail = isValid;
        showError(isValid, regEmail, regEmailError); //muestra o esconde el mensaje de error
    }
    
    private void checkBirth() {
        boolean isValid = regBirth.getValue() != null && regBirth.getValue().isBefore(LocalDate.now().minusYears(16));
        validBirth = isValid;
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
       
        // ======= LIMITAR CALENDARIO CUMPLE =======
        regBirth.setDayCellFactory((DatePicker picker) -> {
            return new DateCell() {
                @Override
                public void updateItem(LocalDate date, boolean empty) {
                    super.updateItem(date, empty);
                    LocalDate limit = LocalDate.now().minusYears(16);
                    setDisable(empty || date.compareTo(limit) > 0);
                }
            };
        });
        
        /* ===== DEFAULT IMAGE ===== */
        Image imgDef = new Image("./resources/defaultAvatar.jpg");
        regAvatar.setImage(imgDef);
        
    }    

    @FXML
    private void registrar(ActionEvent event) throws NavDAOException, IOException {
        
        if(visiblePassword.isVisible()) {
            // Volver al PasswordField
            visiblePasswordComp.setVisible(false);
            visiblePasswordComp.setManaged(false);
            regPassComp.setText(visiblePasswordComp.getText());
            regPassComp.setVisible(true);
            regPassComp.setManaged(true);
        }
        
        if(visiblePasswordComp.isVisible()) {
            // Volver al PasswordField
            visiblePasswordComp.setVisible(false);
            visiblePasswordComp.setManaged(false);
            regPassComp.setText(visiblePasswordComp.getText());
            regPassComp.setVisible(true);
            regPassComp.setManaged(true);
        }
        
        /* ===== COMPROBACIONES ===== */
        checkNick(); checkPassword(); 
        checkPasswordComp(); 
        checkEmail(); checkBirth();
        /* ========================== */
        
        if(validNick && validPassword && validConfirm && validEmail && validBirth) {
            
            /*----- TODO CORRECTO -----*/
            Navigation navigation = Navigation.getInstance();
            String nickName = regNick.getText();
            String email = regEmail.getText();
            String password = regPass.getText();
            LocalDate birthdate = regBirth.getValue();
            Image avatar = regAvatar.getImage();
            
            User usuario = navigation.registerUser(nickName, email, password, avatar, birthdate);
            
            /* ===== CAMBIO DE VENTANA ===== */
            // 1- creación del grafo de escena a partir del fichero FXML
            FXMLLoader loader = new  FXMLLoader(getClass().getResource("/vistas/MenuUser.fxml"));
            Parent root = loader.load();
            // ---- Si se cierra sesion no vuelve a ejecutar inizialice ----
            MenuUserController micontroller = loader.getController();
            micontroller.iniMenu();
            //INFORMAR DEL USUARIO QUE INICIA SESION
            SessionContext.setUser(usuario);
            //======================================================================
            // 2- creación de la escena con el nodo raiz del grafo de escena
            
            Scene scene = new Scene(root);
            
            //======================================================================
            // 3- asignación de la escena al Stage que recibe el metodo 
            //     - configuracion del stage
            //     - se muestra el stage de manera no modal mediante el metodo show()
            
            Stage newStage = new Stage();
            newStage.setTitle("Menú Usuario");
            newStage.setScene(scene);
            newStage.show();
            
            // Cierra la ventana actual después de abrir la nueva
            regNick.getScene().getWindow().hide();
        }
    }

    @FXML
    private void selectAvatar(ActionEvent event) throws FileNotFoundException {
        /* ===== CHAT-GPT ===== */
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar una imagen");
        
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp")
        );
        
        Window stage = ((Node) event.getSource()).getScene().getWindow();
        File arch = fileChooser.showOpenDialog(stage);
        if(arch != null) {
            String ruta = arch.getAbsolutePath();
            Image avatar = new Image(new FileInputStream(ruta));
            regAvatar.setImage(avatar);
        }
        /* ==================== */
    }
    
    
    @FXML
    private void regVolver(ActionEvent event) throws IOException {
        regNick.getScene().getWindow().hide();
        
        // 1- creación del grafo de escena a partir del fichero FXML
        FXMLLoader loader = new  FXMLLoader(getClass().getResource("/vistas/login.fxml"));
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

    @FXML
    private void cambiarVisiblePass(ActionEvent event) {
        boolean isVisible = visiblePassword.isVisible();
        if (isVisible) {
            // Volver al PasswordField
            visiblePassword.setVisible(false);
            visiblePassword.setManaged(false);
            regPass.setText(visiblePassword.getText());
            regPass.setVisible(true);
            regPass.setManaged(true);
        } else {
            // Mostrar el texto
            regPass.setVisible(false);
            regPass.setManaged(false);
            visiblePassword.setText(regPass.getText());
            visiblePassword.setVisible(true);
            visiblePassword.setManaged(true);
        }
    }

    @FXML
    private void cambiarVisiblePass2(ActionEvent event) {
         boolean isVisible = visiblePasswordComp.isVisible();
        if (isVisible) {
            // Volver al PasswordField
            visiblePasswordComp.setVisible(false);
            visiblePasswordComp.setManaged(false);
            regPassComp.setText(visiblePasswordComp.getText());
            regPassComp.setVisible(true);
            regPassComp.setManaged(true);
        } else {
            // Mostrar el texto
            regPassComp.setVisible(false);
            regPassComp.setManaged(false);
            visiblePasswordComp.setText(regPassComp.getText());
            visiblePasswordComp.setVisible(true);
            visiblePasswordComp.setManaged(true);
        }
    }

    
}

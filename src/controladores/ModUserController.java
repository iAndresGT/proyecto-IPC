/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controladores;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import model.NavDAOException;
import model.User;

/**
 * FXML Controller class
 *
 * @author pablo
 */
public class ModUserController implements Initializable {

    @FXML
    private Label nickNameLabel;
    @FXML
    private TextField modPass;
    @FXML
    private Label regPasswordError;
    @FXML
    private PasswordField modPassComp;
    @FXML
    private Label regPasswordCompError;
    @FXML
    private TextField modEmail;
    @FXML
    private Label regEmailError;
    @FXML
    private DatePicker modBirth;
    @FXML
    private Label regBirthError;
    @FXML
    private ImageView modAvatar;
    
    private User currentUser = null;
    
    /* ===== VALIDATING BOOLS =====*/
    //properties to control valid fields values.
    private boolean validPassword = false;
    private boolean validConfirm = false;
    private boolean validEmail = false;
    private boolean validBirth = false;
    
    public void initUser(User user){
        currentUser = user;
        
        nickNameLabel.setText(currentUser.getNickName());
        modPass.setText(currentUser.getPassword());
        modPassComp.setText("");
        modEmail.setText(currentUser.getEmail());
        modBirth.setValue(currentUser.getBirthdate());
        modAvatar.setImage(currentUser.getAvatar());
    }
    
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        // ======= LIMITAR CALENDARIO CUMPLE =======
        modBirth.setDayCellFactory((DatePicker picker) -> {
            return new DateCell() {
                @Override
                public void updateItem(LocalDate date, boolean empty) {
                    super.updateItem(date, empty);
                    LocalDate limit = LocalDate.now().minusYears(16);
                    setDisable(empty || date.compareTo(limit) > 0);
                }
            };
        });
        
        //---- CHAT-GPT ----//
        //"nadie" tiene el focus//
        Platform.runLater(() -> {
            nickNameLabel.requestFocus();  // pane puede ser cualquier contenedor como VBox, HBox, etc.
        });
    }    

    @FXML
    private void selectAvatar(ActionEvent event) throws FileNotFoundException {
        /* ===== EXPLORADOR DE ARCHIVOS ===== */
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
            modAvatar.setImage(avatar);
        }
    }
    
    private void checkPassword() {
        boolean isValid = User.checkPassword(modPass.getText());
        validPassword = isValid;
        regPasswordError.setText("Contraseña incorrecta: introduzca 8-20 caracteres" + "\n" + "(con 1 mayúsucula, 1 minúscula, 1 dígito " + "\n" +" y 1 carácter especial)");
        showError(isValid, modPass, regPasswordError); //muestra o esconde el mensaje de error
    }
    
    private void checkPasswordComp() {
        boolean isValid = modPass.getText().equals(modPassComp.getText()) || modPass.getText().equals(currentUser.getPassword());
        validConfirm = isValid;
        showError(isValid, modPassComp, regPasswordCompError); //muestra o esconde el mensaje de error
    }
    
    private void checkEmail() {
        boolean isValid = User.checkEmail(modEmail.getText());
        validEmail = isValid;
        showError(isValid, modEmail, regEmailError); //muestra o esconde el mensaje de error
    }
    
    private void checkBirth() {
        boolean isValid = modBirth.getValue() != null && modBirth.getValue().isBefore(LocalDate.now().minusYears(16));
        validBirth = isValid;
        showError(isValid, modBirth, regBirthError); //muestra o esconde el mensaje de error
    }
    
    private void showError(boolean isValid, Node field, Node errorMessage){
        errorMessage.setVisible(!isValid);
        field.setStyle(((isValid) ? "" : "-fx-background-color: #FCE5E0"));
    }

    @FXML
    private void modificar(ActionEvent event) throws NavDAOException {
        /* ===== COMPROBACIONES ===== */
        checkPassword(); checkPasswordComp(); 
        checkEmail(); checkBirth();
        /* ========================== */
        
        if(validPassword && validConfirm && validEmail && validBirth) {
            
            /*----- TODO CORRECTO -----*/
            currentUser.setEmail(modEmail.getText());
            currentUser.setPassword(modPass.getText());
            currentUser.setBirthdate(modBirth.getValue());
            currentUser.setAvatar(modAvatar.getImage());

            /* ===== CAMBIO DE VENTANA ===== */
            nickNameLabel.getScene().getWindow().hide();
        }
    }

    @FXML
    private void volver(ActionEvent event) {
        nickNameLabel.getScene().getWindow().hide();
    }
    
}

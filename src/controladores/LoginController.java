/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controladores;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.animation.FadeTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;

import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.NavDAOException;

/* ===== Clases Librerias IPC ===== */
import model.Navigation;
import model.User;
import modelos.SessionContext;
/**
 * FXML Controller class
 *
 * @author marco
 */
public class LoginController implements Initializable {

    ///Para mandar al menú inicio
    private User usuario;
    
    ///FXML
    @FXML
    private TextField iniUser;
    @FXML
    private Label iniErrorLabel;
    @FXML
    private PasswordField iniPass;
    @FXML
    private TextField iniPasswordVer;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        usuario = null;
    }    


    @FXML
    private void iniSesion(ActionEvent event) throws NavDAOException, IOException {
        
        if(iniPasswordVer.isVisible()) {
            // Volver al PasswordField
            iniPasswordVer.setVisible(false);
            iniPasswordVer.setManaged(false);
            iniPass.setText(iniPasswordVer.getText());
            iniPass.setVisible(true);
            iniPass.setManaged(true);
        }
        
        String nickName = iniUser.getText();
        String password = iniPass.getText();
        
        Navigation nav = Navigation.getInstance();
        
        
        if(nav.exitsNickName(nickName)) {
            if(nav.authenticate(nickName, password) != null) {
                //TODO CORRECTO
                System.out.println("Todo BIEN");
                usuario = nav.authenticate(nickName, password);
                SessionContext.setUser(usuario);
                cambiarVentana("/vistas/MenuUser.fxml", "Menú Usuario", event, true); //REALMENTE NO HACE FALTA :: Pero queda mas limpio? :)
            } else {/*CONTRASEÑA INCORRECTA*/
                iniErrorLabel.setText("Contraseña incorrecta, por favor, inténtelo de nuevo");
            }
        } else {/*PERSONA NO REGISTRADA*/
            iniErrorLabel.setText("Error: el usuario no existe");
        }
    } 
    
    private void cambiarVentana(String ruta, String title, ActionEvent event, boolean forward) throws IOException {

        // 1- creación del grafo de escena a partir del fichero FXML
        FXMLLoader loader = new  FXMLLoader(getClass().getResource(ruta));
        Parent root = loader.load(); 
        
        if(forward) { // ---- Si se cierra sesion no vuelve a ejecutar inizialice ----
            MenuUserController micontroller = loader.getController();
            micontroller.iniMenu();
        }
        //======================================================================
        // 2- creación de la escena con el nodo raiz del grafo de escena
        Scene scene = new Scene(root);
        //======================================================================
        // 3- asiganación de la escena al Stage que recibe el metodo 
        //     - configuracion del stage
        //     - se muestra el stage de manera no modal mediante el metodo show()
        //Stage stage = new Stage(); ///SE ABRE UN NUEVO STAGE, NO LO QUEREMOS ESTO (CREO)
        
        Stage stage = (Stage) iniUser.getScene().getWindow();
        stage.setTitle(title);
        stage.setScene(scene);
        stage.show();
        
        //iniUser.getScene().getWindow().hide(); //SOLO SI QUEREMOS QUITAR ESTA PESTAÑA
    }

    @FXML
    private void autRegistrar(ActionEvent event) throws IOException {
        cambiarVentana("/vistas/register.fxml", "Registrar Nuevo Usuario", event, false);
    }

    @FXML
    private void verPasswordLogin(ActionEvent event) {
        boolean isVisible = iniPasswordVer.isVisible();
        if (isVisible) {
            // Volver al PasswordField
            iniPasswordVer.setVisible(false);
            iniPasswordVer.setManaged(false);
            iniPass.setText(iniPasswordVer.getText());
            iniPass.setVisible(true);
            iniPass.setManaged(true);
        } else {
            // Mostrar el texto
            iniPass.setVisible(false);
            iniPass.setManaged(false);
            iniPasswordVer.setText(iniPass.getText());
            iniPasswordVer.setVisible(true);
            iniPasswordVer.setManaged(true);
        }
    }
}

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
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.NavDAOException;

/* ===== Clases Librerias IPC ===== */
import model.Navigation;
import model.User;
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
    private Label regCon;
    @FXML
    private Button iniButton;
    @FXML
    private Label iniErrorLabel;
    @FXML
    private PasswordField iniPass;
    @FXML
    private Button iniVolver;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void autVolver(ActionEvent event) throws IOException {
        cambiarVentana("/vistas/inicio.fxml", "Pantalla Inicio Nautica UPV", event);
    }

    @FXML
    private void iniSesion(ActionEvent event) throws NavDAOException, IOException {
        String nickName = iniUser.getText();
        String password = iniPass.getText();
        
        Navigation nav = Navigation.getInstance();
        
        
        if(nav.exitsNickName(nickName)) {
            if(nav.authenticate(nickName, password) != null) {
                //TODO CORRECTO
                System.out.println("Todo BIEN");
                usuario = nav.authenticate(nickName, password);
                cambiarVentana("/vistas/MenuUser.fxml", "Menú Usuario", event); //REALMENTE NO HACE FALTA :: Pero queda mas limpio? :)
            } else {/*CONTRASEÑA INCORRECTA??*/
                iniErrorLabel.setText("Error al Iniciar Sesión :(");
            }
        } else {/*PERSONA NO REGISTARDA??*/
            iniErrorLabel.setText("Error al Iniciar Sesión :(");
        }
    } 
    
    private void cambiarVentana(String ruta, String title, ActionEvent event) throws IOException {
        Stage actualStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                actualStage.close();

                // 1- creación del grafo de escena a partir del fichero FXML
                FXMLLoader loader = new  FXMLLoader(getClass().getResource(ruta));
                Parent root = loader.load();
                
                
                ///IMPORTANTE: INFORMAR AL CONTROLADOR MENU PRINCIPAL DEL USUARIO QUE ENTRA
                MenuUserController menuUserController = loader.getController();
                menuUserController.setUser(usuario);
                
                //======================================================================
                // 2- creación de la escena con el nodo raiz del grafo de escena
                Scene scene = new Scene(root);
                //======================================================================
                // 3- asiganación de la escena al Stage que recibe el metodo 
                //     - configuracion del stage
                //     - se muestra el stage de manera no modal mediante el metodo show()
                Stage stage = new Stage();
                stage.setTitle(title);
                stage.setScene(scene);
                stage.show();
    }
}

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
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import model.User;
import model.Navigation;

/**
 * FXML Controller class
 *
 * @author Andres
 */
public class MenuUserController implements Initializable {

    
    private User currentUser;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    public void setUser(User user) {
        this.currentUser = user;
        // Puedes usar currentUser ahora para mostrar datos en la vista
        System.out.println("Bienvenido " + currentUser.getNickName());
    }
    
    private void cambiarVentana(String ruta, String title, ActionEvent event) throws IOException {
            Stage actualStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            actualStage.close();

            // 1- creación del grafo de escena a partir del fichero FXML
            FXMLLoader loader = new  FXMLLoader(getClass().getResource(ruta));
            Parent root = loader.load();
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

    @FXML
    private void cerrarSesion(ActionEvent event) throws IOException {
        System.out.println("Quiero SALIR");
        currentUser = null;
        ///Ir a primera ventana
        cambiarVentana("/vistas/inicio.fxml", "Menú Inicio Nautica", event);
        
    }

 
}

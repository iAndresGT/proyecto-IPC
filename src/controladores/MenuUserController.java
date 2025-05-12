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
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.User;
import model.Navigation;

/**
 * FXML Controller class
 *
 * @author Andres
 */
public class MenuUserController implements Initializable {

    
    private User currentUser = null;
    @FXML
    private ImageView imgUser;
    @FXML
    private Label nickNameText;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        if(currentUser != null) {
            refresh();
        }
    }    

    public void setUser(User user) {
        this.currentUser = user;
        // Puedes usar currentUser ahora para mostrar datos en la vista
        System.out.println("Bienvenido " + currentUser.getNickName());
        
        refresh();
    }
    
    public void refresh() {
        /* ===== FOTO Y NICKNAME ===== */
        imgUser.setImage(currentUser.getAvatar());
        nickNameText.setText(currentUser.getNickName());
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

    @FXML
    private void modifyUser(ActionEvent event) throws IOException {
        FXMLLoader miCargador = new FXMLLoader(getClass().getResource("/vistas/ModifyUser.fxml"));
        Parent root = miCargador.load();
        ModUserController miControlador = miCargador.getController();
        
        miControlador.initUser(currentUser);
        
        Scene scene = new Scene(root, 600, 500);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Modificar de Perfil");
        stage.initModality(Modality.APPLICATION_MODAL);
        
        stage.showAndWait();
        refresh();
    }

 
}

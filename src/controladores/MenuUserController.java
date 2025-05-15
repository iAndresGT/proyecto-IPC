/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controladores;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.NavDAOException;
import model.User;
import model.Navigation;
import model.Problem;
import model.Session;

/**
 * FXML Controller class
 *
 * @author Andres
 */
public class MenuUserController implements Initializable {

    
    private User currentUser = null;
    private Session currentSession;
    
    @FXML
    private ImageView imgUser;
    @FXML
    private Label nickNameText;
    @FXML
    private MenuItem realizarProblemaButton;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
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
    
    private void cambiarVentana(String ruta, String title, ActionEvent event, Problem p) throws IOException {

            imgUser.getScene().getWindow().hide();
        
            // 1- creación del grafo de escena a partir del fichero FXML
            FXMLLoader loader = new  FXMLLoader(getClass().getResource(ruta));
            Parent root = loader.load();
            //======================================================================
            // 2- creación de la escena con el nodo raiz del grafo de escena
            Scene scene = new Scene(root);
            if(p != null) {
                ProblemsController problemsController = loader.getController();
                problemsController.display(p);
            }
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
        cambiarVentana("/vistas/inicio.fxml", "Menú Inicio Nautica", event, null);
        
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

    @FXML
    private void displayRandomProblem(ActionEvent event) throws NavDAOException, IOException {
        Navigation navigation = Navigation.getInstance();
        List<Problem> l = navigation.getProblems();
        int x = (int) (Math.floor(Math.random()*l.size()+1)); 
        Problem p = l.get(x);
        cambiarVentana("/vistas/Problems.fxml", "Problemas", event, p);
    }

    @FXML
    private void displayProblemList(ActionEvent event) {
    }

 
}

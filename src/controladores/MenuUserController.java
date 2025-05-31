/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controladores;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.NavDAOException;
import model.User;
import model.Navigation;
import model.Problem;
import model.Session;
import modelos.SessionContext;

/**
 * FXML Controller class
 *
 * @author Andres
 */
public class MenuUserController implements Initializable {

    
    private User currentUser;
    //private Session currentSession;
    private int hits, faults;
    
    @FXML
    private ImageView imgUser;
    @FXML
    private Label nickNameText;
    @FXML
    private MenuItem realizarProblemaButton;
    
    /**
     * Initializes the controller class.
     */
    
    public void iniMenu() {
        if(!SessionContext.isSesionIniciada()) {
            SessionContext.setHitsAndFaults(0, 0);
        }
        this.currentUser = SessionContext.getUser();
        System.out.println("Bienvenido " + currentUser.getNickName());
        refresh();
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        //TODO
        iniMenu();
    }    
    
    public void refresh() {
        /* ===== FOTO Y NICKNAME ===== */
        imgUser.setImage(currentUser.getAvatar());
        nickNameText.setText(currentUser.getNickName());
    }
    
    private void cambiarVentana(String ruta, String title, ActionEvent event, Problem p) throws IOException {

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
            Stage stage = (Stage) imgUser.getScene().getWindow();
            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();
    }
 
    @FXML
    private void cerrarSesion(ActionEvent event) throws IOException {
        System.out.println("Quiero SALIR");
        /* ===== GUARDAR SESION ===== */
        SessionContext.guardarDatosSesion();
        currentUser = null; // Quitar usuario
        ///Ir a primera ventana
        cambiarVentana("/vistas/login.fxml", "Carta Náutica UPV", event, null);
        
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
        stage.setTitle("Modificar Perfil");
        stage.initModality(Modality.APPLICATION_MODAL);
        
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/resources/logo.png")));
        stage.showAndWait();
        refresh();
    }

    @FXML
    private void displayRandomProblem(ActionEvent event) throws NavDAOException, IOException {
        Navigation navigation = Navigation.getInstance();
        List<Problem> l = navigation.getProblems();
        int x = (int) (Math.floor(Math.random()*l.size())); 
        Problem p = l.get(x);
        SessionContext.setMode(0); // Modo Random
        SessionContext.setX(x);
        cambiarVentana("/vistas/Problems.fxml", "Problemas", event, p);
    }

    @FXML
    private void displayProblemList(ActionEvent event) throws IOException {
        
        /* ===== POP UP ===== */
        FXMLLoader miCargador = new FXMLLoader(getClass().getResource("/vistas/ProblemList.fxml"));
        Parent root = miCargador.load();
        
        Scene scene = new Scene(root, 750, 500);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Seleccionar problema");
        stage.initModality(Modality.APPLICATION_MODAL);
        
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/resources/logo.png")));
        stage.showAndWait();
        /* ================== */
        
        Problem p = SessionContext.getProblem();
        SessionContext.setMode(1); // Modo Seleccionar
        if(p != null) {cambiarVentana("/vistas/Problems.fxml", "Problemas", event, p);}
    }

    @FXML
    private void displayOrderProblem(ActionEvent event) throws NavDAOException, IOException {
        Navigation navigation = Navigation.getInstance();
        List<Problem> l = navigation.getProblems();
        Problem p = l.get(0);
        SessionContext.setMode(2); // Modo Ordenado
        cambiarVentana("/vistas/Problems.fxml", "Problemas", event, p);
    }

    @FXML
    private void resultados(ActionEvent event) throws IOException {
        FXMLLoader miCargador = new FXMLLoader(getClass().getResource("/vistas/StatsUser.fxml"));
        Parent root = miCargador.load();
        StatUserController miControlador = miCargador.getController();
        
        miControlador.display(currentUser);
        
        Scene scene = new Scene(root, 950, 700);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Resultados de " + currentUser.getNickName());
        stage.initModality(Modality.APPLICATION_MODAL);
        
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/resources/logo.png")));
        stage.showAndWait();
        refresh();
    }
 
}

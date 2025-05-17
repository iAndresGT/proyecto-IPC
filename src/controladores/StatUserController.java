/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controladores;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.ImageView;
import model.Session;
import model.User;

/**
 * FXML Controller class
 *
 * @author marco
 */
public class StatUserController implements Initializable {

    
    private User currentUser;
    
    @FXML
    private ImageView imgUser;
    @FXML
    private Label nickLabel;
    @FXML
    private TableView<Session> sessionTableV;
    @FXML
    private TableColumn<Session, String> dateColumn;
    @FXML
    private TableColumn<Session, String> numPregColumn;
    @FXML
    private TableColumn<Session, String> hitsColumn;
    @FXML
    private TableColumn<Session, String> faultsColumn;
    
    private ArrayList<Session> userSessions;
    private ObservableList<Session> datos; // Colecci�n vinculada a la vista.
    
    public void display(User u) {
        currentUser = u;
        
        /* ===== FOTO Y NICKNAME ===== */
        imgUser.setImage(currentUser.getAvatar());
        nickLabel.setText(currentUser.getNickName());
        
        /* ===== DISPLAY SESSIONS ===== */
        List<Session> ls = currentUser.getSessions();
        userSessions = new ArrayList<>(ls); //Darle una forma legible a ls
        datos = FXCollections.observableArrayList(userSessions); // Inicializar datos, ya coloca todas las sesiones en datos
 
        ini(); //Mostrar las sesiones
    }
    
    private void ini() {
        //=================================================
        // connect model with tableView setItems()
        sessionTableV.setItems(datos);
        //=================================================
        // initialize tableColumn   setCellValueFactory()
        //nombreColumn.setCellValueFactory(new PropertyValueFactory<Persona, String>("nombre"));
        dateColumn.setCellValueFactory((sessionFila) -> { // !!!!!!!!!!!!!!!!!!!!!!!!!!!!!! CAMBIAR FORMATO DE STRING !!!!!!!!!!!!!!!!!!
            // !!!!!!!!!!!!!!! HECHO !!!!!!!!!!!!!!!! :DDD
            
            Session s = sessionFila.getValue();
            /*
                LocalDateTime t --> Obtener dia/hora/mes y año y mostralo bonito
                String res = dia + "/" + mes + "/" año + " " + hora 
            */
            // Formato: día, mes, año, HH:MM
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm");
            String fechaBonita = s.getTimeStamp().format(formatter);
            return new SimpleStringProperty(fechaBonita);
        });
        numPregColumn.setCellValueFactory((sessionFila) -> {
            Session s = sessionFila.getValue();
            return new SimpleStringProperty((s.getHits() + s.getFaults()) + "");
        });
        hitsColumn.setCellValueFactory((sessionFila) -> {
            Session s = sessionFila.getValue();
            return new SimpleStringProperty(s.getHits() + "");
        });
        faultsColumn.setCellValueFactory((sessionFila) -> {
            Session s = sessionFila.getValue();
            return new SimpleStringProperty(s.getFaults() + "");
        });
    }

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }       
}
    


/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controladores;

import java.net.URL;
import static java.time.zone.ZoneRulesProvider.refresh;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import model.Session;
import model.User;

/**
 * FXML Controller class
 *
 * @author marco
 */
public class EstadisticasUserController implements Initializable {

    private ImageView imgUser;
    @FXML
    private Label nickNameText;
    
    private User currentUser = null;
    private Session currentSession;
    @FXML
    private ImageView imgUserlabe;
    
    public void refresh() {
        /* ===== FOTO Y NICKNAME ===== */
        imgUser.setImage(currentUser.getAvatar());
        nickNameText.setText(currentUser.getNickName());
    }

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
        
        refresh();
    }
    
}

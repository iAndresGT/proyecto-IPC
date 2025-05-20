/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controladores;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import model.NavDAOException;
import model.Navigation;
import model.Problem;
import modelos.SessionContext;

/**
 * FXML Controller class
 *
 * @author pablo
 */
public class ProblemListSelector implements Initializable {

    @FXML
    private ListView<String> listV;
    
    private List<Problem> listaP;
    private ObservableList<String> datos = null;
    @FXML
    private Button selectButton;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try {
            // TODO
            Navigation nav = Navigation.getInstance();
            listaP = nav.getProblems();
            
            List<String> numProblem = new ArrayList<>();
            int i = 0;
            for(Problem p : listaP) {
                i++;
                numProblem.add("PROBLEMA " + i);
            }
            System.out.println("enunciados cargados");
            datos = FXCollections.observableArrayList(numProblem);
            listV.setItems(datos);
            
        } catch (NavDAOException ex) {
            Logger.getLogger(ProblemListSelector.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        selectButton.disableProperty().bind(Bindings.when(listV.getSelectionModel().selectedIndexProperty().isEqualTo(-1)).then(true).otherwise(false));
    }    

    @FXML
    private void selectProblem(ActionEvent event) {
        int index = listV.getSelectionModel().getSelectedIndex();
        
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Diálogo de confirmación");
        alert.setHeaderText("Problema " + (index+1) + " seleccionado");
        alert.setContentText("¿Deseas realizar este problema?");
        Optional<ButtonType> result = alert.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK){
            listV.getScene().getWindow().hide();
            SessionContext.setProblem(listaP.get(index));
            SessionContext.setX(index);
            System.out.println("Realizando problema " + (index+1));
        } else {
            System.out.println("CANCEL");
        }
    }
    
}

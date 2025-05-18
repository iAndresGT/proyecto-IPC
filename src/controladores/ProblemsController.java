/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controladores;

import java.io.IOException;
import java.net.URL;
import static java.time.zone.ZoneRulesProvider.refresh;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Answer;
import model.NavDAOException;
import model.Navigation;
import model.Problem;
import model.Session;
import model.User;
import modelos.SessionContext;
import poiupv.FXMLDocumentController;

/**
 * FXML Controller class
 *
 * @author pablo
 */
public class ProblemsController implements Initializable {

    @FXML
    private Label nickLabel;
    @FXML
    private Label problemLabel;
    @FXML
    private RadioButton answer1;
    @FXML
    private ToggleGroup AnswerGroup;
    @FXML
    private RadioButton answer2;
    @FXML
    private RadioButton answer3;
    @FXML
    private RadioButton answer4;
    
    private List<Answer> answers;
    private ArrayList<Answer> shuffled; // Respuestas ordenadas de forma Aleatoria
    
    @FXML
    private Label noAnswerErr;
    @FXML
    private ImageView imgUser;
    
    private boolean aleatorio;
    private int i = 1;
    private User currentUser;
    private int hits;
    private int faults;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        /* ===== INIT SESION ===== */
        hits = SessionContext.getHits();
        faults = SessionContext.getFaults();
        /* ======================= */
        
        /* ===== DISPLAY USER ===== */
        currentUser = SessionContext.getUser();
        nickLabel.setText(currentUser.getNickName());
        imgUser.setImage(currentUser.getAvatar());
    }    
    
    public void display(Problem p, boolean ale) {

        aleatorio = ale;
        display(p, (hits + faults + 1));
    }
    
    protected void display(Problem p, int numP) {
        problemLabel.setText(numP + ": " + p.getText());
        answers = p.getAnswers();
        
        shuffled = new ArrayList<>(answers);
        Collections.shuffle(shuffled);
        
        answer1.setText(shuffled.get(0).getText());
        answer2.setText(shuffled.get(1).getText());
        answer3.setText(shuffled.get(2).getText());
        answer4.setText(shuffled.get(3).getText());

        
        /* ===== RESETEAR LOS FORMATOS ===== */
        for (Toggle toggle : AnswerGroup.getToggles()) {
            RadioButton rb = (RadioButton) toggle;
            rb.setMouseTransparent(false); // permite clics
            rb.setFocusTraversable(true); // permite que se seleccione con tabulador
            //rb.setStyle("-fx-background-color: white;"); ///Sobra de momento
            rb.setStyle("-fx-text-fill: black;"); // Resetear colores
        }
        
        AnswerGroup.selectToggle(null);
        
    }

    @FXML
    private void showMap(ActionEvent event) throws IOException {
        FXMLLoader miCargador = new FXMLLoader(getClass().getResource("/poiupv/FXMLDocument.fxml"));
        Parent root = miCargador.load();
        FXMLDocumentController miControlador = miCargador.getController();
        
        Scene scene = new Scene(root, 600, 500);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Mapa Mar");
        stage.initModality(Modality.WINDOW_MODAL);
        
        stage.showAndWait();
    }

    @FXML
    private void check(ActionEvent event) {
        RadioButton item = (RadioButton) AnswerGroup.getSelectedToggle();
        if(item != null) {
            noAnswerErr.setVisible(false);
            String tag = item.getId();
            boolean correct = false;
            switch (tag) {
                case "answer1": 
                    correct = shuffled.get(0).getValidity();
                    break;
                case "answer2":
                    correct = shuffled.get(1).getValidity();
                    break;
                case "answer3":
                    correct = shuffled.get(2).getValidity();
                    break;
                case "answer4":
                    correct = shuffled.get(3).getValidity();
                    break;
            }
            
            /* ====== HACER MAS BONITO ======= :)*/
            
            if(correct) {item.setStyle("-fx-text-fill: green;"); hits++;}
            else {
                item.setStyle("-fx-text-fill: red;");
                faults++;
                int i = 0;
                while(!shuffled.get(i).getValidity()) {i++;}
                
                switch (i) {
                    case 0: 
                        answer1.setStyle("-fx-text-fill: green;");
                        break;
                    case 1:
                        answer2.setStyle("-fx-text-fill: green;");
                        break;
                    case 2:
                        answer3.setStyle("-fx-text-fill: green;");
                        break;
                    case 3:
                        answer4.setStyle("-fx-text-fill: green;");
                        break;
                }
            }
            
            /* ===== DISABLE OPTIONS ===== [CHAT-GPT]*/
            for (Toggle toggle : AnswerGroup.getToggles()) {
                ((RadioButton) toggle).setMouseTransparent(true); // no permite clics
                ((RadioButton) toggle).setFocusTraversable(false); // evita que se seleccione con tabulador
            }
            /* =========================== [CHAT-GPT]*/
            
        } else {noAnswerErr.setVisible(true);} // No se ha seleccionado ninguna opción
    }

    @FXML
    private void newRandomProblem(ActionEvent event) throws NavDAOException {
        
        if(aleatorio){
            Navigation navigation = Navigation.getInstance();
            List<Problem> l = navigation.getProblems();
            int x = (int) (Math.floor(Math.random()*l.size())); 
            Problem p = l.get(x);
            display(p, (hits + faults + 1));
        } else {
            Navigation navigation = Navigation.getInstance();
            List<Problem> l = navigation.getProblems();
            Problem p = l.get(i);
            i = ++i % l.size(); // No sobrepasar la cantidad de problemas en la BD
            display(p, (hits + faults + 1));
        }
    }

    @FXML
    private void volverHome(ActionEvent event) throws IOException {
        ///HACER, ES PARA VOLVER AL MENÚ PRINCIPAL
        FXMLLoader loader = new  FXMLLoader(getClass().getResource("/vistas/MenuUser.fxml"));
        Parent root = loader.load();
        //======================================================================
        // 2- creación de la escena con el nodo raiz del grafo de escena
        Scene scene = new Scene(root);
        //======================================================================
        // 3- asiganación de la escena al Stage que recibe el metodo 
        //     - configuracion del stage
        //     - se muestra el stage de manera no modal mediante el metodo show()
        Stage stage = new Stage();
        stage.setTitle("Menu");
        stage.setScene(scene);
        stage.show();
        
        SessionContext.setHitsAndFaults(hits, faults);
        
        nickLabel.getScene().getWindow().hide();
    }
}

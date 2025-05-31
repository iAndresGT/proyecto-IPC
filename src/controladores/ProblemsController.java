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
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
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
    
    //private int mode;
    private int x = 0;
    private User currentUser;
    private int hits;
    private int faults;
    
    @FXML
    private ToggleGroup selectionGroup;
    @FXML
    private RadioMenuItem randomToggle;
    @FXML
    private RadioMenuItem selectToggle;
    @FXML
    private RadioMenuItem orderToggle;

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
        
        /* ===== LISTENER DE MODE ===== */
        selectionGroup.selectedToggleProperty().addListener((obv, oldVal, newVal)->{
            if(newVal != null) {
                RadioMenuItem rmi = (RadioMenuItem) newVal;
                if(rmi.getText().equals(randomToggle.getText())) { // RANDOM MODE
                    SessionContext.setMode(0);
                } else if(rmi.getText().equals(selectToggle.getText())){ // SELECTION MODE
                    SessionContext.setMode(1);
                } else { // ORDER MODE
                    SessionContext.setMode(2);
                }
            }
        });
    }    
    
    public void display(Problem p) {
        display(p, SessionContext.getX() + 1);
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
            rb.setStyle("-fx-text-fill: black;"); // Resetear colores
        }
        
        AnswerGroup.selectToggle(null);
        
        /* ===== SELECCIONAR MODO ===== */
        switch (SessionContext.getMode()) {
            case 0:
                randomToggle.setSelected(true);
                break;
            case 1:
                selectToggle.setSelected(true);
                break;
            case 2:
                orderToggle.setSelected(true);
                break;
        }
        
    }

    @FXML
    private void showMap(ActionEvent event) throws IOException {
        FXMLLoader miCargador = new FXMLLoader(getClass().getResource("/poiupv/FXMLDocument.fxml"));
        Parent root = miCargador.load();
        
        Scene scene = new Scene(root, 1200, 700);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Carta Náutica");
        stage.initModality(Modality.WINDOW_MODAL);
        
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/resources/logo.png")));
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
            
            ///Actualizar hits y faults
            SessionContext.setHitsAndFaults(hits, faults);
            
            /* ===== DISABLE OPTIONS ===== [CHAT-GPT]*/
            for (Toggle toggle : AnswerGroup.getToggles()) {
                ((RadioButton) toggle).setMouseTransparent(true); // no permite clics
                ((RadioButton) toggle).setFocusTraversable(false); // evita que se seleccione con tabulador
            }
            /* =========================== [CHAT-GPT]*/
            
        } else {noAnswerErr.setVisible(true);} // No se ha seleccionado ninguna opción
    }

    @FXML
    private void newRandomProblem(ActionEvent event) throws NavDAOException, IOException {
        
        noAnswerErr.setVisible(false);
        Navigation navigation = Navigation.getInstance();
        List<Problem> l = navigation.getProblems();
        
        switch (SessionContext.getMode()) {
            case 0:
                {
                    x = (int) (Math.floor(Math.random()*l.size()));
                    Problem p = l.get(x);
                    SessionContext.setX(x); //numero de problema esta indexado de 0 a n-1
                    display(p, (x+1)); //1-indexado para bonito
                    break;
                }
            case 2:
                {
                    Problem p = l.get((SessionContext.getX() + 1) % l.size()); //siguiente problema
                    x = ++x % l.size(); // No sobrepasar la cantidad de problemas en la BD
                    SessionContext.setX(x);
                    display(p, (x+1)); //para que sea 1-indexado
                    break;
                }
            case 1:
                {
                    /* ===== POP UP ===== */
                    FXMLLoader miCargador = new FXMLLoader(getClass().getResource("/vistas/ProblemList.fxml"));
                    Parent root = miCargador.load();

                    Scene scene = new Scene(root, 750, 500);
                    Stage stage = new Stage();
                    stage.setScene(scene);
                    stage.setTitle("Seleccionar problema");
                    stage.initModality(Modality.APPLICATION_MODAL);

                    stage.showAndWait();
                    /* ================== */
                    x = SessionContext.getX();
                    display(SessionContext.getProblem(), x+1); //1-indexado
                    
                    break;
                }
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
        Stage stage = (Stage) nickLabel.getScene().getWindow();
        stage.setTitle("Menu");
        stage.setScene(scene);
        stage.show();
        
        
        
    }
}

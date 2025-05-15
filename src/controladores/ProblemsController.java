/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controladores;

import java.awt.Color;
import java.awt.Paint;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.text.Text;
import model.Answer;
import model.Problem;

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
    private Problem problem = null;
    private ArrayList<Answer> shuffled; // Respuestas ordenadas de forma Aleatoria

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        if(problem != null) {
            display(problem);
        }
    }    
    
    public void display(Problem p) {
        problem = p;
        problemLabel.setText(p.getText());
        answers = p.getAnswers();
        
        shuffled = new ArrayList<>(answers);
        Collections.shuffle(shuffled);
        
        answer1.setText(shuffled.get(0).getText());
        answer2.setText(shuffled.get(1).getText());
        answer3.setText(shuffled.get(2).getText());
        answer4.setText(shuffled.get(3).getText());
    }

    @FXML
    private void showMap(ActionEvent event) {
        
    }

    @FXML
    private void check(ActionEvent event) {
        RadioButton item = (RadioButton) AnswerGroup.getSelectedToggle();
        if(item != null) {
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
            if(correct) {item.setStyle("-fx-background-color: green;"); }
            else {
                item.setStyle("-fx-background-color: red;");
                int i = 0;
                while(!shuffled.get(i).getValidity()) {i++;}
                
                switch (i) {
                    case 0: 
                        answer1.setStyle("-fx-background-color: green;");
                        break;
                    case 1:
                        answer2.setStyle("-fx-background-color: green;");
                        break;
                    case 2:
                        answer3.setStyle("-fx-background-color: green;");
                        break;
                    case 3:
                        answer4.setStyle("-fx-background-color: green;");
                        break;
                }
            }
            
        }
    }
}

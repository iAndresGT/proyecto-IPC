/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controladores;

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
        
        List<Answer> shuffled = new ArrayList<>(answers);
        Collections.shuffle(shuffled);
        
        answer1.setText(shuffled.get(0).getText());
        answer2.setText(shuffled.get(1).getText());
        answer3.setText(shuffled.get(2).getText());
        answer4.setText(shuffled.get(3).getText());
    }

    @FXML
    private void showMap(ActionEvent event) {

    }
}

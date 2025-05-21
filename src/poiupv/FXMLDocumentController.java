/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package poiupv;
import javafx.scene.paint.Color;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import poiupv.Poi;

/**
 *
 * @author jsoler
 */
public class FXMLDocumentController implements Initializable {

    //=======================================
    // hashmap para guardar los puntos de interes POI
    private final HashMap<String, Poi> hm = new HashMap<>();
    private ObservableList<Poi> data;
    // ======================================
    // la variable zoomGroup se utiliza para dar soporte al zoom
    // el escalado se realiza sobre este nodo, al escalar el Group no mueve sus nodos
    private Group zoomGroup;

    private ListView<Poi> map_listview;
    @FXML
    private ScrollPane map_scrollpane;
    @FXML
    private Slider zoom_slider;
    @FXML
    private MenuButton map_pin;
    @FXML
    private MenuItem pin_info;
    @FXML
    private StackPane mesa;
    @FXML
    private ToggleGroup dibujos;
    
    //======== Probando Hallo :D =========
 
    @FXML
    void zoomIn(ActionEvent event) {
        //================================================
        // el incremento del zoom dependerá de los parametros del 
        // slider y del resultado esperado
        double sliderVal = zoom_slider.getValue();
        zoom_slider.setValue(sliderVal += 0.1);
    }

    @FXML
    void zoomOut(ActionEvent event) {
        double sliderVal = zoom_slider.getValue();
        zoom_slider.setValue(sliderVal + -0.1);
    }
    
    // esta funcion es invocada al cambiar el value del slider zoom_slider
    private void zoom(double scaleValue) {
        //===================================================
        //guardamos los valores del scroll antes del escalado
        double scrollH = map_scrollpane.getHvalue();
        double scrollV = map_scrollpane.getVvalue();
        //===================================================
        // escalamos el zoomGroup en X e Y con el valor de entrada
        zoomGroup.setScaleX(scaleValue);
        zoomGroup.setScaleY(scaleValue);
        //===================================================
        // recuperamos el valor del scroll antes del escalado
        map_scrollpane.setHvalue(scrollH);
        map_scrollpane.setVvalue(scrollV);
    }

    void listClicked(MouseEvent event) {
        Poi itemSelected = map_listview.getSelectionModel().getSelectedItem();

        // Animación del scroll hasta la mousePosistion del item seleccionado
        double mapWidth = zoomGroup.getBoundsInLocal().getWidth();
        double mapHeight = zoomGroup.getBoundsInLocal().getHeight();
        double scrollH = itemSelected.getPosition().getX() / mapWidth;
        double scrollV = itemSelected.getPosition().getY() / mapHeight;
        final Timeline timeline = new Timeline();
        final KeyValue kv1 = new KeyValue(map_scrollpane.hvalueProperty(), scrollH);
        final KeyValue kv2 = new KeyValue(map_scrollpane.vvalueProperty(), scrollV);
        final KeyFrame kf = new KeyFrame(Duration.millis(500), kv1, kv2);
        timeline.getKeyFrames().add(kf);
        timeline.play();

        // movemos el objto map_pin hasta la mousePosistion del POI
//        double pinW = map_pin.getBoundsInLocal().getWidth();
//        double pinH = map_pin.getBoundsInLocal().getHeight();
        map_pin.setLayoutX(itemSelected.getPosition().getX());
        map_pin.setLayoutY(itemSelected.getPosition().getY());
        pin_info.setText(itemSelected.getDescription());
        map_pin.setVisible(true);
    }

    private void initData() {
        data=map_listview.getItems();
        data.add(new Poi("1F", "Edificion del DSIC", 275, 250));
        data.add( new Poi("Agora", "Agora", 575, 350));
        data.add( new Poi("Pista", "Pista de atletismo y campo de futbol", 950, 350));
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        //initData();
        //==========================================================
        // inicializamos el slider y enlazamos con el zoom
        zoom_slider.setMin(0.2);
        zoom_slider.setMax(1.5);
        zoom_slider.setValue(1.0);
        zoom_slider.valueProperty().addListener((o, oldVal, newVal) -> zoom((Double) newVal));

        //=========================================================================
        //Envuelva el contenido de scrollpane en un grupo para que 
        //ScrollPane vuelva a calcular las barras de desplazamiento tras el escalado
        Group contentGroup = new Group();
        zoomGroup = new Group();
        contentGroup.getChildren().add(zoomGroup);
        zoomGroup.getChildren().add(map_scrollpane.getContent());
        map_scrollpane.setContent(contentGroup);
        
        Button protractor = new Button();
        protractor.getStyleClass().add("transportador");
        mesa.getChildren().add(protractor);
        
        final double[] offsetX = new double[1];
        final double[] offsetY = new double[1];
        
        protractor.setOnMousePressed(event -> {
            offsetX[0] = event.getSceneX() - protractor.getTranslateX();
            offsetY[0] = event.getSceneY() - protractor.getTranslateY();     
       });
        
        protractor.setOnMouseDragged(event -> {
            protractor.setTranslateX(event.getSceneX() - offsetX[0]);
            protractor.setTranslateY(event.getSceneY() - offsetY[0]);
        });
    }

    /*
    @FXML
    private void showPosition(MouseEvent event) {
        mousePosition.setText("sceneX: " + (int) event.getSceneX() + ", sceneY: " + (int) event.getSceneY() + "\n"
                + "         X: " + (int) event.getX() + ",          Y: " + (int) event.getY());
    }*/

    private void closeApp(ActionEvent event) {
        ((Stage) zoom_slider.getScene().getWindow()).close();
    }

    private void about(ActionEvent event) {
        Alert mensaje = new Alert(Alert.AlertType.INFORMATION);
        // Acceder al Stage del Dialog y cambiar el icono
        Stage dialogStage = (Stage) mensaje.getDialogPane().getScene().getWindow();
        dialogStage.getIcons().add(new Image(getClass().getResourceAsStream("/resources/logo.png")));
        mensaje.setTitle("Acerca de");
        mensaje.setHeaderText("IPC - 2025");
        mensaje.showAndWait();
    }

    @FXML
    private void addPoi(MouseEvent event) {

        if (event.isControlDown()) {
            Dialog<Poi> poiDialog = new Dialog<>();
            poiDialog.setTitle("Nuevo POI");
            poiDialog.setHeaderText("Introduce un nuevo POI");
            // Acceder al Stage del Dialog y cambiar el icono
            Stage dialogStage = (Stage) poiDialog.getDialogPane().getScene().getWindow();
            dialogStage.getIcons().add(new Image(getClass().getResourceAsStream("/resources/logo.png")));

            ButtonType okButton = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
            poiDialog.getDialogPane().getButtonTypes().addAll(okButton, ButtonType.CANCEL);

            TextField nameField = new TextField();
            nameField.setPromptText("Nombre del POI");

            TextArea descArea = new TextArea();
            descArea.setPromptText("Descripción...");
            descArea.setWrapText(true);
            descArea.setPrefRowCount(5);

            VBox vbox = new VBox(10, new Label("Nombre:"), nameField, new Label("Descripción:"), descArea);
            poiDialog.getDialogPane().setContent(vbox);

            poiDialog.setResultConverter(dialogButton -> {
                if (dialogButton == okButton) {
                    return new Poi(nameField.getText().trim(), descArea.getText().trim(), 0, 0);
                }
                return null;
            });
            Optional<Poi> result = poiDialog.showAndWait();

            if(result.isPresent()) {
                Point2D localPoint = zoomGroup.sceneToLocal(event.getSceneX(), event.getSceneY());
                Poi poi=result.get();
                poi.setPosition(localPoint);
                map_listview.getItems().add(poi);
            }
        }
    }

    @FXML
    private void showPosition(MouseEvent event) {
    }
    
    private boolean creandoPunto = false;
    
    @FXML
    private void makePunto(ActionEvent event) {
        /* ===== CHAT GPT ===== */
        // Crear el diálogo
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Selecciona el estilo del punto");

        // Crear controles
        ComboBox<String> formaCombo = new ComboBox<>();
        formaCombo.getItems().addAll("Círculo", "Cuadrado");
        formaCombo.setValue("Círculo");

        ColorPicker colorPicker = new ColorPicker(Color.RED);

        VBox contenido = new VBox(10, new Label("Forma:"), formaCombo, new Label("Color:"), colorPicker);
        contenido.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(contenido);

        // Botones
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        /* ===== CHAT GPT ===== */

        // Mostrar y procesar resultado
        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            String forma = formaCombo.getValue();
            Color color = colorPicker.getValue();
            creandoPunto = true;
            añadirPunto(forma, color); // ejemplo de coordenadas
        }
    }
    
    private void añadirPunto(String forma, Color color) {
        
        Scene scene = map_scrollpane.getScene();
        scene.setCursor(Cursor.CROSSHAIR);
        
        map_scrollpane.setOnMousePressed(event -> {
            
            if(creandoPunto) {
                Node punto;
                if (forma.equals("Círculo")) {
                    Circle c = new Circle(4);
                    c.setFill(color);
                    c.setStroke(Color.BLACK);
                    punto = c;
                } else {
                    Rectangle r = new Rectangle(8, 8);
                    r.setFill(color);
                    r.setStroke(Color.BLACK);
                    punto = r;
                }

                mesa.getChildren().add(punto);
                zoomGroup.getChildren().add(punto); 

                Point2D localPoint = zoomGroup.sceneToLocal(event.getSceneX(), event.getSceneY());

                punto.setTranslateX(localPoint.getX());
                punto.setTranslateY(localPoint.getY());
                
                creandoPunto = false;
                scene.setCursor(Cursor.DEFAULT);
            }
            
            event.consume();
       });
    }

    private boolean creandoLinea = false;
    private Line linea = null;

    @FXML
    private void makeLine(ActionEvent event) {
        // Crear el diálogo
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Selecciona el estilo de la línea");

        // Crear controles
        Slider grosor = new Slider();
        grosor.setMax(20.0); grosor.setMin(2.0);
        grosor.setValue(10.0);
        
        Label size = new Label();
        size.setText("10");
        VBox content = new VBox(2, size);
        content.setAlignment(Pos.CENTER);
        
        grosor.valueProperty().addListener((obv, oldVal, newVal) -> {
            size.setText(newVal.intValue() + "");
        });

        ColorPicker colorPicker = new ColorPicker(Color.RED);

        VBox contenido = new VBox(10, new Label("Grosor:"), grosor, content,new Label("Color:"), colorPicker);
        contenido.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(contenido);

        // Botones
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        /* ===== CHAT GPT ===== */

        // Mostrar y procesar resultado
        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            double tam = grosor.getValue();
            Color color = colorPicker.getValue();
            creandoLinea = true;
            añadirLinea(tam, color); // ejemplo de coordenadas
        }
    }
    
    private void añadirLinea(double grosor, Color color) {
        Scene scene = map_scrollpane.getScene();
        scene.setCursor(Cursor.CROSSHAIR);
        
        
        map_scrollpane.setOnMousePressed(event -> {
            
            if(creandoLinea) {
                linea = new Line(event.getSceneX(), event.getSceneY(), event.getSceneX(), event.getSceneY());
                linea.setFill(color);
                linea.setStroke(color);
                linea.setStrokeWidth(grosor);
                
                mesa.getChildren().add(linea);
                zoomGroup.getChildren().add(linea); 

                Point2D localPoint = zoomGroup.sceneToLocal(event.getSceneX(), event.getSceneY());

                linea.setStartX(localPoint.getX());
                linea.setStartY(localPoint.getY());
                
            }
            
            event.consume();
        });
        
        map_scrollpane.setOnMouseDragged(event -> {
            if(creandoLinea) {
                Point2D localPoint = zoomGroup.sceneToLocal(event.getSceneX(), event.getSceneY());

                linea.setEndX(localPoint.getX());
                linea.setEndY(localPoint.getY());
            }
            event.consume();
        });
        
        map_scrollpane.setOnMouseDragReleased(event -> {
            creandoLinea = false;
            scene.setCursor(Cursor.DEFAULT);
            event.consume();
        });
        
    }
    
    
}

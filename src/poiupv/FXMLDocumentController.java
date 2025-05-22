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
import javafx.scene.control.ContextMenu;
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
import javafx.scene.control.ToggleButton;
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
    private ToggleGroup dibujos;
    @FXML
    private ToggleButton puntoButton;
    @FXML
    private ToggleButton lineaButton;
    
    //======== Probando Hallo :D =========
    
    private Group cosasDibujadas = new Group();
    @FXML
    private StackPane mesa;
    @FXML
    private Pane mapPane;
 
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
        zoomGroup.getChildren().add(cosasDibujadas); //solo hay que añadir/modificar dibujos en cosasDibujadas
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
    
    
    @FXML
    private void makePunto(ActionEvent event) {
        if(!puntoButton.isSelected()) return;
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
            añadirPunto(forma, color); // ejemplo de coordenadas
        } else {puntoButton.setSelected(false);}
    }
    
    private void añadirPunto(String forma, Color color) {
        
        Scene scene = map_scrollpane.getScene();
        scene.setCursor(Cursor.CROSSHAIR);
        
        map_scrollpane.setOnMousePressed(event -> {
            
            if(puntoButton.isSelected()) {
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

                cosasDibujadas.getChildren().add(punto);
                Point2D localPoint = zoomGroup.sceneToLocal(event.getSceneX(), event.getSceneY());

                punto.setTranslateX(localPoint.getX());
                punto.setTranslateY(localPoint.getY());
                
                scene.setCursor(Cursor.DEFAULT);
                
                punto.setOnContextMenuRequested(e -> {
                    puntoButton.setSelected(false);
                    ContextMenu menuContext = new ContextMenu();
                    MenuItem borrarItem = new MenuItem("eliminar");
                    menuContext.getItems().add(borrarItem);
                    borrarItem.setOnAction(ev -> {
                        cosasDibujadas.getChildren().remove((Node)e.getSource());
                        ev.consume();
                    });
                    
                    MenuItem modificarItem = new MenuItem("Modificar");
                    menuContext.getItems().add(modificarItem);
                    modificarItem.setOnAction(ev -> {
                        if(punto instanceof Circle) modificarPunto((Circle) punto); // Método aparte para más claridez
                        else modificarPunto((Rectangle) punto);
                    });
                    
                    menuContext.show((Node)e.getSource(), e.getScreenX(), e.getSceneY());
                    e.consume();                  
                });
            }
            
            event.consume();
       });
    }

    private void modificarPunto(Circle puntoActual){
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Selecciona el estilo del punto");

        // Crear controles
        Slider grosor = new Slider(1,10, puntoActual.getStrokeWidth());

        Label size = new Label();
        size.setText(((int) grosor.getValue()) + "");
        VBox content = new VBox(2, size);
        content.setAlignment(Pos.CENTER);

        grosor.valueProperty().addListener((obv, oldVal, newVal) -> {
            size.setText(newVal.intValue() + "");
        });

        ColorPicker colorPicker = new ColorPicker((Color) puntoActual.getFill());

        VBox contenido = new VBox(10, 
                new Label("Grosor:"), grosor, content,
                new Label("Color:"), colorPicker
        );
        
        contenido.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(contenido);

        // Botones
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Mostrar y procesar resultado
        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            puntoActual.setFill(colorPicker.getValue());
            puntoActual.setStroke(colorPicker.getValue());
            puntoActual.setStrokeWidth(grosor.getValue());
        }
    }
    
    private void modificarPunto(Rectangle puntoActual){
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Selecciona el estilo del punto");

        // Crear controles
        Slider grosor = new Slider(1,10, puntoActual.getStrokeWidth());

        Label size = new Label();
        size.setText(((int) grosor.getValue()) + "");
        VBox content = new VBox(2, size);
        content.setAlignment(Pos.CENTER);

        grosor.valueProperty().addListener((obv, oldVal, newVal) -> {
            size.setText(newVal.intValue() + "");
        });

        ColorPicker colorPicker = new ColorPicker((Color) puntoActual.getFill());

        VBox contenido = new VBox(10, 
                new Label("Grosor:"), grosor, content,
                new Label("Color:"), colorPicker
        );
        
        contenido.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(contenido);

        // Botones
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Mostrar y procesar resultado
        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            puntoActual.setFill(colorPicker.getValue());
            puntoActual.setStroke(colorPicker.getValue());
            puntoActual.setStrokeWidth(grosor.getValue());
        }
    }
    
    private Line linea = null;

    @FXML
    private void makeLine(ActionEvent event) {
        if(!lineaButton.isSelected()) return;
        // Crear el diálogo
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Selecciona el estilo de la línea");

        // Crear controles
        Slider grosor = new Slider();
        grosor.setMax(10.0); grosor.setMin(1.0);
        grosor.setValue(5.0);
        
        Label size = new Label();
        size.setText("5");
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

        // Mostrar y procesar resultado
        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            double tam = grosor.getValue();
            Color color = colorPicker.getValue();
            añadirLinea(tam, color);
        } else {lineaButton.setSelected(false);}
    }
    
   ///MÉTODO AUXILIAR, CONTINUACIÓN de makeLine
    private void añadirLinea(double grosor, Color color) {
        Scene scene = map_scrollpane.getScene();
        scene.setCursor(Cursor.CROSSHAIR);
        
        
        map_scrollpane.setOnMousePressed(event -> {
            
            if(lineaButton.isSelected()) {
                Point2D localPoint = zoomGroup.sceneToLocal(event.getSceneX(), event.getSceneY());
                
                linea = new Line(localPoint.getX(),localPoint.getY(),localPoint.getX(),localPoint.getY());
                cosasDibujadas.getChildren().add(linea);
                
                //linea.setPickOnBounds(true); //Si la línea es muy fina !!!!!! Problema si hay juntas!!!!!! (GPT)
                
                linea.setFill(color);
                linea.setStroke(color);
                linea.setStrokeWidth(grosor);
                
                //map_scrollpane.setFocusTraversable(false);
                zoomGroup.setOnMouseDragged(this::colocarLinea);  
                zoomGroup.setOnMouseReleased(ev -> {
                    scene.setCursor(Cursor.DEFAULT);
                    event.consume();
                });
                
                linea.setOnContextMenuRequested(e -> {
                    lineaButton.setSelected(false);
                    ContextMenu menuContext = new ContextMenu();
                    MenuItem borrarItem = new MenuItem("Eliminar");
                    menuContext.getItems().add(borrarItem);
                    borrarItem.setOnAction(ev -> {
                        cosasDibujadas.getChildren().remove((Node)e.getSource());
                        ev.consume();
                    });
                    
                    MenuItem modificarItem = new MenuItem("Modificar");
                    menuContext.getItems().add(modificarItem);
                    modificarItem.setOnAction(ev -> {
                        modificarLinea(linea); // Método aparte para más claridez
                    });
                    menuContext.show((Node)e.getSource(),e.getScreenX(), e.getScreenY());
                    e.consume();                  
                });
            }
        });
    }
    
    
    private void colocarLinea(MouseEvent event) {
        if(lineaButton.isSelected()) {
            Point2D localPoint = zoomGroup.sceneToLocal(event.getSceneX(), event.getSceneY());
            linea.setEndX(localPoint.getX());
            linea.setEndY(localPoint.getY());
        }
        event.consume();
    }
    
    private void modificarLinea(Line lineaActual) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Selecciona el estilo de la línea");

        // Crear controles
        Slider grosor = new Slider(1,10,lineaActual.getStrokeWidth());

        Label size = new Label();
        size.setText(((int) grosor.getValue()) + "");
        VBox content = new VBox(2, size);
        content.setAlignment(Pos.CENTER);

        grosor.valueProperty().addListener((obv, oldVal, newVal) -> {
            size.setText(newVal.intValue() + "");
        });

        ColorPicker colorPicker = new ColorPicker((Color) lineaActual.getFill());

        VBox contenido = new VBox(10, 
                new Label("Grosor:"), grosor, content,
                new Label("Color:"), colorPicker
        );
        
        contenido.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(contenido);

        // Botones
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Mostrar y procesar resultado
        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            lineaActual.setFill(colorPicker.getValue());
            lineaActual.setStroke(colorPicker.getValue());
            lineaActual.setStrokeWidth(grosor.getValue());
        }
    }

    @FXML
    private void limpiarMapa(ActionEvent event) {
        cosasDibujadas.getChildren().clear();
    }
    
    
}

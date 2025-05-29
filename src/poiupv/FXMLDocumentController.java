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
import java.util.concurrent.atomic.AtomicBoolean;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Point3D;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckMenuItem;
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
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.stage.Window;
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
    private ToggleButton arcoButton;
    @FXML
    private CheckMenuItem transportadorButton;
    @FXML
    private CheckMenuItem reglaButton;
    @FXML
    private CheckMenuItem compasButton;
    @FXML
    private ToggleButton textButton;
    @FXML
    private CheckMenuItem marcarButton;
 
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
                
        
        /* ===== MODIFICAR CURSOR CUANDO DIBUJAS ===== */
        dibujos.selectedToggleProperty().addListener((obv, oldVal, newVal) -> {
            if(newVal == null) map_scrollpane.setCursor(Cursor.DEFAULT);
            else map_scrollpane.setCursor(Cursor.CROSSHAIR);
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

    /* ===============================================
                         ✦ COMÚN A TODOS ✦
        * fixDialogSize :: Cambiar tamaño de diálogos (pop-ups)
    * ============================================== */
    
    private void fixDialogSize(Dialog dialog, double size, VBox contenido){
        final Window window = dialog.getDialogPane().getScene().getWindow();
        Stage aviso = (Stage) window;

        aviso.setMinWidth(size);
        contenido.setMinWidth(size);
    }
    
    
    /* ==============================================
    *                     ✦ PUNTO ✦
    *      * makePunto :: PopUp para parámetros
    *      * añadirPunto :: Eventos para colocar los puntos
    *      * modificarPunto :: (Circle) / (Rectangle)
    *              - Mod Param del punto       
    * ============================================== */
    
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
        
        fixDialogSize(dialog,220,contenido);
        
        /* ===== CHAT GPT ===== */

        // Mostrar y procesar resultado
        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            String forma = formaCombo.getValue();
            Color color = colorPicker.getValue();
            añadirPunto(forma, color); // ejemplo de coordenadas
        } else {puntoButton.setSelected(false);}
    }
    
    private Line lineaH = null;
    private Line lineaV = null;
    
    private void añadirPunto(String forma, Color color) {

        map_scrollpane.setOnMousePressed(event -> {
            
            if(puntoButton.isSelected() && event.getButton() != MouseButton.SECONDARY) {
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
                
                punto.setOnContextMenuRequested(e -> {
                    puntoButton.setSelected(false);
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
                        if(punto instanceof Circle) modificarPunto((Circle) punto); // Método aparte para más claridez
                        else modificarPunto((Rectangle) punto);
                    });
                    
                    menuContext.show((Node)e.getSource(), e.getScreenX(), e.getSceneY());
                    e.consume();                  
                });
                
                
                // ==============================================
                //               ✦ MARCAR PUNTO ✦
                // ==============================================
                
                punto.setOnMousePressed(eh ->{
                    map_scrollpane.setCursor(Cursor.DEFAULT);
                    if(eh.getButton() == MouseButton.SECONDARY || !marcarButton.isSelected()) return;
                    marcarButton.setSelected(false);
                    Point2D lp = zoomGroup.sceneToLocal(eh.getSceneX(), eh.getSceneY());
                    
                    /*
                    *   CoordX: 316.20233154296875 CoordY: 429.53570556640625
                    *   CoordX: 8380.01171875 CoordY: 5342.86865234375
                    */
                    lineaH = new Line(316.202, lp.getY(), 8380.1, lp.getY());
                    lineaV = new Line(lp.getX(), 429.536, lp.getX(), 5342.869);
                    
                    lineaH.setFill(color); lineaV.setFill(color);
                    lineaH.setStroke(color); lineaV.setStroke(color);
                    lineaH.setStrokeWidth(2.5); lineaV.setStrokeWidth(2.5);
                    
                    cosasDibujadas.getChildren().add(lineaH);
                    cosasDibujadas.getChildren().add(lineaV);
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

        fixDialogSize(dialog, 220, contenido);
        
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

        fixDialogSize(dialog, 220, contenido);
        
        // Mostrar y procesar resultado
        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            puntoActual.setFill(colorPicker.getValue());
            puntoActual.setStroke(colorPicker.getValue());
            puntoActual.setStrokeWidth(grosor.getValue());
        }
    }
    
    /* ==============================================
    *                     ✦ LINEA ✦
    *      * makeLine :: PopUp para parámetros
    *      * añadirLinea :: Eventos para colocar las lineas
    *      * colocarLinea :: Delimitar final
    *      * mosificarLinea :: Mod Param Linea       
    * ============================================== */
    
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

        fixDialogSize(dialog, 250, contenido);
        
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

        map_scrollpane.setOnMousePressed(event -> {
            
            if(lineaButton.isSelected() && event.getButton() != MouseButton.SECONDARY) {
                Point2D localPoint = zoomGroup.sceneToLocal(event.getSceneX(), event.getSceneY());
                
                linea = new Line(localPoint.getX(),localPoint.getY(),localPoint.getX(),localPoint.getY());
                cosasDibujadas.getChildren().add(linea);
                
                //linea.setPickOnBounds(true); //Si la línea es muy fina !!!!!! Problema si hay juntas!!!!!! (GPT)
                
                linea.setFill(color);
                linea.setStroke(color);
                linea.setStrokeWidth(grosor);
                
                //map_scrollpane.setFocusTraversable(false);
                zoomGroup.setOnMouseDragged(this::colocarLinea);  
                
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

        fixDialogSize(dialog, 250, contenido);
        
        // Mostrar y procesar resultado
        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            lineaActual.setFill(colorPicker.getValue());
            lineaActual.setStroke(colorPicker.getValue());
            lineaActual.setStrokeWidth(grosor.getValue());
        }
    }
    
    /* ==============================================
    *                     ✦ ARCO ✦
    *      * makeArco :: PopUp para parámetros
    *      * añadirArco :: Eventos para colocar las lineas
    *               + (radio) si se conoce del PopUp
    *      * mouseMover :: Conocer pos del ratón para posicionar el circulo
    *           ** Exclusivo para cuando se conoce el radio **
    *      * colocarArco :: Delimitar radio
    *      * modificarLinea :: Mod Param Arco       
    * ============================================== */
    
    @FXML
    private void makeArco(ActionEvent event) {
        if(!arcoButton.isSelected()) return;
        // Crear el diálogo
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Selecciona el estilo del arco");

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

        CheckBox radioCheck = new CheckBox("Seleccionar un radio");
        TextField radioInput = new TextField();
        radioInput.setPromptText("33.14");
        radioInput.disableProperty().bind(Bindings.not(radioCheck.selectedProperty()));
        radioInput.textProperty().addListener((obv, oldVal, newVal) -> {
            try {
                if(!newVal.equals("")) { Double.parseDouble(newVal); }
            } catch (NumberFormatException e) {
                radioInput.setText(oldVal);
            }
        });

        ColorPicker colorPicker = new ColorPicker(Color.RED);

        VBox contenido = new VBox(10, new Label("Grosor:"), grosor, content,
                new Label("Color:"), colorPicker, radioCheck, radioInput);
        contenido.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(contenido);

        // Botones
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        fixDialogSize(dialog, 250, contenido);
        // Mostrar y procesar resultado
        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            double tam = grosor.getValue();
            Color color = colorPicker.getValue();
            if(!radioCheck.isSelected()) {añadirArco(tam, color);}
            else if(radioInput.getText() == null) {añadirArco(tam, color, 0.0);}
            else {añadirArco(tam, color, Double.parseDouble(radioInput.getText()));}
            
        } else {arcoButton.setSelected(false);}
    }
    
    private Circle arco = null;
    private Circle clip = null; //Para hacer un SemiCirculo
    private double inicioXArc = 0;
    private double inicioYArc = 0;
    
    private void añadirArco(double grosor, Color color) {

        map_scrollpane.setOnMousePressed(event -> {
            
            if(arcoButton.isSelected() && event.getButton() != MouseButton.SECONDARY) {
                Point2D localPoint = zoomGroup.sceneToLocal(event.getSceneX(), event.getSceneY());
                
                arco = new Circle(1);
                clip = new Circle(1); // Sustituir por un circulo para regular cantidad del arco?
                cosasDibujadas.getChildren().add(arco);
                
                // --- Centrar el clip ---
                clip.setCenterX(localPoint.getX());
                clip.setCenterY(localPoint.getY());
                
                /* -- Debug -- (Ver el clip)*/ 
                //clip.setStroke(Color.BLACK);
                //clip.setFill(Color.TRANSPARENT);
                //zoomGroup.getChildren().add(clip);
                // -----------------------
                arco.setCenterX(localPoint.getX());
                arco.setCenterY(localPoint.getY());
                inicioXArc = localPoint.getX();
                inicioYArc = localPoint.getY();
                
                arco.setFill(Color.TRANSPARENT);
                arco.setStroke(color);
                arco.setStrokeWidth(grosor);
  
                zoomGroup.setOnMouseDragged(this::colocarArco);  
                
                arco.setOnContextMenuRequested(e -> {
                    arcoButton.setSelected(false);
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
                        modificarArco(arco); // Método aparte para más claridez
                    });
                    menuContext.show((Node)e.getSource(),e.getScreenX(), e.getScreenY());
                    e.consume();                  
                });
            }
        });
    }
    
    private boolean follow = true;
    private void añadirArco(double grosor, Color color, double radio) {

        arco = new Circle(radio);
        arco.setFill(Color.TRANSPARENT);
        arco.setStroke(color);
        arco.setStrokeWidth(grosor);
        cosasDibujadas.getChildren().add(arco);
        
        follow = true;
        
        map_scrollpane.setOnMouseMoved(this::mouseMover);

        // Detener cuando se presiona un botón del ratón
        map_scrollpane.setOnMousePressed(e -> {
            follow = false;
            map_scrollpane.setOnMouseMoved(null); // Elimina el "listener"
            arcoButton.setSelected(false);
            e.consume();
        });
        
        arcoButton.selectedProperty().addListener((obv, oldVal, newVal) -> {
            if(!newVal && follow) {
                map_scrollpane.setOnMouseMoved(null); // Elimina el "listener"
                cosasDibujadas.getChildren().remove(arco);
            }
        });
        
        arco.setOnContextMenuRequested(e -> {
            arcoButton.setSelected(false);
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
                modificarArco(arco); // Método aparte para más claridez
            });
            menuContext.show((Node)e.getSource(),e.getScreenX(), e.getScreenY());
            e.consume();                  
        });
    }
    
    private void mouseMover(MouseEvent event) {
        Point2D lp = zoomGroup.sceneToLocal(event.getSceneX(), event.getSceneY());
        arco.setCenterX(lp.getX());
        arco.setCenterY(lp.getY());
        event.consume();
    }
    
    private void modificarArco(Circle arcoActual) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Selecciona el estilo del arco");

        // Crear controles
        Slider grosor = new Slider(1,10,arcoActual.getStrokeWidth());

        Label size = new Label();
        size.setText(((int) grosor.getValue()) + "");
        VBox content = new VBox(2, size);
        content.setAlignment(Pos.CENTER);

        grosor.valueProperty().addListener((obv, oldVal, newVal) -> {
            size.setText(newVal.intValue() + "");
        });

        ColorPicker colorPicker = new ColorPicker((Color) arcoActual.getStroke());

        VBox contenido = new VBox(10, 
                new Label("Grosor:"), grosor, content,
                new Label("Color:"), colorPicker
        );
        
        contenido.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(contenido);

        // Botones
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        fixDialogSize(dialog, 250, contenido);
        
        // Mostrar y procesar resultado
        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            arcoActual.setStroke(colorPicker.getValue());
            arcoActual.setStrokeWidth(grosor.getValue());
        }
    }
    
    private void colocarArco(MouseEvent event) {
        if(arcoButton.isSelected()) {
            Point2D lp = zoomGroup.sceneToLocal(event.getSceneX(), event.getSceneY());
            double radio = Math.sqrt(Math.pow((inicioXArc - lp.getX()), 2) + Math.pow((inicioYArc - lp.getY()), 2)); // r = sqrt((centro.x - lp.x)^2 + (centro.y - lp.y)^2)
            arco.setRadius(radio);
            clip.setRadius(radio * Math.sqrt(2)); // Si centro esta en el lado del ratón en el circulo clip_radio = sqrt(r*r+r*r)
            clip.setCenterX(lp.getX());
            clip.setCenterY(lp.getY());
            arco.setClip(clip); // Comment to debug
        }
        event.consume();
    }
    
    /* ==============================================
    *                     ✦ TEXTO ✦
    *      * makeText :: PopUp para parámetros
    *      * añadirTexto :: Eventos para coloca el texto
    *      * modificarText :: Mod Param del texto       
    * ============================================== */
    
    @FXML
    private void makeText(ActionEvent event) {
        if(!textButton.isSelected()) return;
        // Crear el diálogo
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Selecciona el estilo para el texto");

        // Crear controles
        Slider tam = new Slider();
        tam.setMax(60.0); tam.setMin(5.0);
        tam.setValue(20.0);
        
        Label size = new Label();
        size.setText("20");
        VBox content = new VBox(2, size);
        content.setAlignment(Pos.CENTER);
        
        tam.valueProperty().addListener((obv, oldVal, newVal) -> {
            size.setText(newVal.intValue() + "");
        });

        ColorPicker colorPicker = new ColorPicker(Color.BLACK);

        VBox contenido = new VBox(10, new Label("Tamaño:"), tam, content,new Label("Color:"), colorPicker);
        contenido.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(contenido);

        // Botones
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        fixDialogSize(dialog, 250, contenido);
        
        // Mostrar y procesar resultado
        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            double ta = tam.getValue();
            Color color = colorPicker.getValue();
            añadirTexto(ta, color);
        } else {textButton.setSelected(false);}
    }
    
    private TextField text = null;
    private Label textDone = null;
    
    private void añadirTexto(double tam, Color color) {

        
        
        map_scrollpane.setOnMousePressed(event -> {
            
            if(textButton.isSelected() && event.getButton() != MouseButton.SECONDARY) {
                Point2D localPoint = zoomGroup.sceneToLocal(event.getSceneX(), event.getSceneY());
                text = new TextField();
                
                cosasDibujadas.getChildren().add(text);
                
                //-- CENTRAR TEXTO EN EL RATÓN --//
                Platform.runLater(() -> {
                    // obligamos a evaluar CSS y layout
                    text.applyCss();
                    text.layout();
                    // centrar:
                    double w = text.getWidth();
                    double h = text.getHeight();
                    text.setLayoutX(localPoint.getX() - w/2);
                    text.setLayoutY(localPoint.getY() - h/2);
                    text.setAlignment(Pos.CENTER);
                    text.requestFocus();
                });
                
                /* === CHAT-GPT === */
                int r = (int) Math.round(color.getRed() * 255);
                int g = (int) Math.round(color.getGreen() * 255);
                int b = (int) Math.round(color.getBlue() * 255);

                String hex = String.format("#%02X%02X%02X", r, g, b);
                /* === CHAT-GPT === */

                text.setStyle("-fx-text-fill: " + hex + "; -fx-font-size: " + tam + "px;");
                
                /*
                    ============== LISTENERS: CUANDO ES TEXTFIELD ================
                */
                               
                 //Auto-resize del ancho
                text.textProperty().addListener((obs, oldText, newText) -> {
                   
                    final Text textMeasure = new Text();
                    textMeasure.setFont(text.getFont()); // usa la misma fuente 
                    
                    // Medimos el texto en píxeles
                    textMeasure.setText(newText.isEmpty() ? " " : newText); // evitar width = 0
                    // Ancho
                    double width = textMeasure.getLayoutBounds().getWidth() + 100; // margen interno
                    text.setPrefWidth(width);
                    // Alto
                    double height = textMeasure.getLayoutBounds().getHeight() + 10; // margen interno
                    text.setPrefHeight(height);
                });
                
                //Ajustar al centro mientras escribes
                text.prefWidthProperty().addListener((obs, oldW, newW) -> {
                    text.setLayoutX(localPoint.getX() - newW.doubleValue() / 2);
                });
                
                // Flag para evitar doble ejecución
                AtomicBoolean yaConvertido = new AtomicBoolean(false);
                
                //Convertir a label cuando se da a ENTER,  o se sale de la pestaña
                text.setOnAction(e -> {
                    if(yaConvertido.get()){return;}
                    yaConvertido.set(true);
                    convertirEnLabel(text);
                    textButton.setSelected(false);
                });
                
                text.focusedProperty().addListener((obs, focusedAntes, focusedAhora) -> {
                    if (!focusedAhora && !yaConvertido.get()) {
                        yaConvertido.set(true);
                        convertirEnLabel(text);
                        textButton.setSelected(false);
                    }
                });
            }
        });
    }
    
    private void modificarTexto(TextField textoActual) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Selecciona el estilo del texto");

        // Crear controles
        Slider tam = new Slider(1,20,textoActual.getFont().getSize());

        Label size = new Label();
        size.setText(((int) tam.getValue()) + "");
        VBox content = new VBox(2, size);
        content.setAlignment(Pos.CENTER);

        tam.valueProperty().addListener((obv, oldVal, newVal) -> {
            size.setText(newVal.intValue() + "");
        });
        String hexC = textoActual.getStyle().substring(15, 22);
        ColorPicker colorPicker = new ColorPicker(Color.web(hexC));

        VBox contenido = new VBox(10, 
                new Label("Tamaño:"), tam, content,
                new Label("Color:"), colorPicker
        );
        
        contenido.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(contenido);

        // Botones
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        fixDialogSize(dialog, 250, contenido);
        
        // Mostrar y procesar resultado
        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            Color color = colorPicker.getValue();
            int r = (int) Math.round(color.getRed() * 255);
            int g = (int) Math.round(color.getGreen() * 255);
            int b = (int) Math.round(color.getBlue() * 255);

            String hex = String.format("#%02X%02X%02X", r, g, b);
            text.setStyle("-fx-text-fill: " + hex + "; -fx-font-size: " + tam.getValue() + "px;");
        }
    }
    
    
    
    private void modificarTexto(Label label) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Selecciona el estilo del texto");

        // Crear controles
        Slider tam = new Slider(5,60,label.getFont().getSize());

        Label size = new Label();
        size.setText(((int) tam.getValue()) + "");
        VBox content = new VBox(2, size);
        content.setAlignment(Pos.CENTER);

        tam.valueProperty().addListener((obv, oldVal, newVal) -> {
            size.setText(newVal.intValue() + "");
        });
        String hexC = label.getStyle().substring(15, 22);
        ColorPicker colorPicker = new ColorPicker(Color.web(hexC));

        VBox contenido = new VBox(10, 
                new Label("Tamaño:"), tam, content,
                new Label("Color:"), colorPicker
        );
        
        contenido.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(contenido);

        // Botones
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        fixDialogSize(dialog, 250, contenido);
        
        // Mostrar y procesar resultado
        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            Color color = colorPicker.getValue();
            int r = (int) Math.round(color.getRed() * 255);
            int g = (int) Math.round(color.getGreen() * 255);
            int b = (int) Math.round(color.getBlue() * 255);

            String hex = String.format("#%02X%02X%02X", r, g, b);
            label.setStyle("-fx-text-fill: " + hex + "; -fx-font-size: " + tam.getValue() + "px;");
        }
    }
    
        
    
    private void convertirEnLabel(TextField text){
        
        String contenido = text.getText();
        Label label = new Label(contenido);
        label.setFont(text.getFont());
        label.setStyle(text.getStyle());
        label.setPrefHeight(text.getHeight()); label.setPrefWidth(text.getWidth());
        //label.setStyle("-fx-border-color: black;"); Debug 
        label.setLayoutX(text.getLayoutX()); //ajustar al centro + 50
        label.setLayoutY(text.getLayoutY()); //ajustar al centro + 5
        label.setAlignment(Pos.CENTER);

        cosasDibujadas.getChildren().remove(text);
        cosasDibujadas.getChildren().add(label);

        //Menú del botón derecho:
        label.setOnContextMenuRequested(e2 -> {
            textButton.setSelected(false);
            ContextMenu menuContext = new ContextMenu();
            MenuItem borrarItem = new MenuItem("Eliminar");
            menuContext.getItems().add(borrarItem);
            
            borrarItem.setOnAction(ev -> {
                cosasDibujadas.getChildren().remove((Node)e2.getSource());
                ev.consume();
            });

            MenuItem modificarItem = new MenuItem("Modificar");
            menuContext.getItems().add(modificarItem);
            modificarItem.setOnAction(ev -> {
                modificarTexto(label); // Método aparte para más claridez
            });
            menuContext.show((Node)e2.getSource(),e2.getScreenX(), e2.getScreenY());
            menuContext.setWidth(94.0); menuContext.setHeight(83.0);
            menuContext.setStyle("-fx-text-fill: black; -fx-font-size: 11px;");
            e2.consume();                  
        });
        
        //Volver a textField si se da doble clic       
        label.setOnMouseClicked(e ->{
            if(e.getClickCount() == 2){
                convertirEnTextField(label);
            }
        });
        
    }
    
    private void convertirEnTextField(Label label){
        text = new TextField(label.getText());
        text.setFont(label.getFont());
        text.setStyle(label.getStyle());
        text.setPrefHeight(label.getHeight()); text.setPrefWidth(label.getWidth());
        text.setLayoutX(label.getLayoutX());
        text.setLayoutY(label.getLayoutY());
        text.setAlignment(Pos.CENTER);

        cosasDibujadas.getChildren().remove(label);
        cosasDibujadas.getChildren().add(text);
        
        //-- CENTRAR TEXTO EN LA POSICION DEL LABEL : ARREGLAR, ES LO UNICO --//
        Platform.runLater(() -> {
            // obligamos a evaluar CSS y layout
            text.applyCss();
            text.layout();
            // centrar:
            double w = text.getWidth();
            double h = text.getHeight();
            text.setLayoutX(label.getLayoutX());
            text.setLayoutY(label.getLayoutY());
            text.setAlignment(Pos.CENTER);
            text.requestFocus();
        });
        
        


        /*
            ============== LISTENERS: CUANDO ES TEXTFIELD ================
        */

         //Auto-resize del ancho
        text.textProperty().addListener((obs, oldText, newText) -> {
            double coordX = text.getLayoutX(), coordY = text.getLayoutY();
            
            final Text textMeasure = new Text();
            textMeasure.setFont(text.getFont()); // usa la misma fuente 

            // Medimos el texto en píxeles
            textMeasure.setText(newText.isEmpty() ? " " : newText); // evitar width = 0
            // Ancho
            double width = textMeasure.getLayoutBounds().getWidth() + 100; // margen interno
            text.setPrefWidth(width);
            // Alto
            double height = textMeasure.getLayoutBounds().getHeight() + 10; // margen interno
            text.setPrefHeight(height);
            
            text.setLayoutX(coordX); text.setLayoutY(coordY); // Evitar que el texto se mueva del sitio
        });

        //Ajustar al centro mientras escribes
        text.prefWidthProperty().addListener((obs, oldW, newW) -> {
            text.setLayoutX(label.getLayoutX()- newW.doubleValue() / 2);
        });

        // Flag para evitar doble ejecución
        AtomicBoolean yaConvertido = new AtomicBoolean(false);

        //Convertir a label cuando se da a ENTER,  o se sale de la pestaña
        text.setOnAction(e -> {
            if(yaConvertido.get()){return;}
            yaConvertido.set(true);
            convertirEnLabel(text);
            textButton.setSelected(false);
        });

        text.focusedProperty().addListener((obs, focusedAntes, focusedAhora) -> {
            if (!focusedAhora && !yaConvertido.get()) {
                yaConvertido.set(true);
                convertirEnLabel(text);
                textButton.setSelected(false);
            }
        });
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    // ==============================================
    //                  ✦ LIMPIAR ✦
    // ==============================================

    @FXML
    private void limpiarMapa(ActionEvent event) {
        cosasDibujadas.getChildren().clear();
    }
    
    // =====================================================
    //                 ✦ TRANSPORTADOR ✦
    // =====================================================

    private Button protractor = null;
    private boolean girar = false;
    private Button copyProtractor = protractor;
    private double alfa = 0, previousAlfa = alfa;
    
    @FXML
    private void addTransportador(ActionEvent event) {
        
        if(transportadorButton.isSelected()) {
            
            protractor = new Button();
            protractor.getStyleClass().add("transportador");
            mesa.getChildren().add(protractor);
            
            copyProtractor = new Button();
            copyProtractor.getStyleClass().add("transportador");
            mesa.getChildren().add(copyProtractor);
            copyProtractor.setDisable(true);

            final double[] offsetX = new double[2];
            final double[] offsetY = new double[2];

            protractor.setOnMousePressed(ev -> {
                if(ev.getButton() != MouseButton.SECONDARY && transportadorButton.isSelected()) {
                    girar = false;
                    offsetX[0] = ev.getSceneX() - protractor.getTranslateX();
                    offsetY[0] = ev.getSceneY() - protractor.getTranslateY();
                } else { 
                    Point2D lp = protractor.sceneToLocal(ev.getSceneX(), ev.getSceneY());

                    offsetX[0] = protractor.getWidth()/2; // :: COORD X DEL CENTRO
                    offsetY[0] = protractor.getHeight()/2; // :: COORD Y DEL CENTRO
                    offsetX[1] = lp.getX(); // :: COORD X DEL CLICK DEL RATÓN
                    offsetY[1] = lp.getY(); // :: COORD Y DEL CLICK DEL RATÓN
                    girar = true; 
                }
           });

            protractor.setOnMouseDragged(ev -> {
                if(girar && transportadorButton.isSelected()) { 
                    /* Math.atan2(coordy, coordx) ->  Calcula el ángulo respecto del eje X(GPT)
                    * v = Mouse(x,y) - Protractor(x,y) ; w = ActualMouse(x,y) - Protractor(x,y)
                    * vx = xm - xp :: vy = ym - yp ; wx = xa - xp :: wy = ya - yp
                    */
                    Point2D lp = copyProtractor.sceneToLocal(ev.getSceneX(), ev.getSceneY());
                    double vx = offsetX[1] - offsetX[0], vy = offsetY[1] - offsetY[0];
                    double wx = lp.getX() - offsetX[0], wy = lp.getY() - offsetY[0];
                    double angle1 = Math.atan2(vy, vx);
                    double angle2 = Math.atan2(wy, wx);
                    alfa = Math.toDegrees(angle1 - angle2) + previousAlfa;
                    protractor.setRotate(alfa);
                } else {
                    protractor.setTranslateX(ev.getSceneX() - offsetX[0]);
                    protractor.setTranslateY(ev.getSceneY() - offsetY[0]);
                    
                    copyProtractor.setTranslateX(ev.getSceneX() - offsetX[0]);
                    copyProtractor.setTranslateY(ev.getSceneY() - offsetY[0]);
                    copyProtractor.setRotate(previousAlfa);
                }
            });
            
            protractor.setOnMouseReleased(eh -> {
                if(girar && transportadorButton.isSelected()) {
                    copyProtractor.setRotate(alfa);
                    previousAlfa = alfa;
                    alfa = 0;
                }
            });
            
        }
        
        transportadorButton.selectedProperty().addListener((obv, oldVal, newVal) -> {
            if(!newVal) {
                mesa.getChildren().remove(protractor); mesa.getChildren().remove(copyProtractor);
                alfa = 0; previousAlfa = alfa;
            }
        });
    }
    
    // ==============================================
    //                  ✦ REGLA ✦
    // ==============================================
    
    private Button regla = null;
    private boolean girarR = false;
    private Button copyRegla = regla;
    private double alfaR = 0, previousAlfaR = alfaR;
    
    @FXML
    private void addRegla(ActionEvent event) {
        if(reglaButton.isSelected()) {
            
            regla = new Button();
            regla.getStyleClass().add("regla");
            mesa.getChildren().add(regla);
            
            copyRegla = new Button();
            copyRegla.getStyleClass().add("regla");
            mesa.getChildren().add(copyRegla);
            copyRegla.setDisable(true);

            final double[] offsetX = new double[2];
            final double[] offsetY = new double[2];

            regla.setOnMousePressed(ev -> {
                if(ev.getButton() != MouseButton.SECONDARY && reglaButton.isSelected()) {
                    girarR = false;
                    offsetX[0] = ev.getSceneX() - regla.getTranslateX();
                    offsetY[0] = ev.getSceneY() - regla.getTranslateY();
                } else { 
                    Point2D lp = regla.sceneToLocal(ev.getSceneX(), ev.getSceneY());

                    offsetX[0] = regla.getWidth()/2;
                    offsetY[0] = regla.getHeight()/2;
                    offsetX[1] = lp.getX();
                    offsetY[1] = lp.getY();
                    girarR = true; 
                }
           });

            regla.setOnMouseDragged(ev -> {
                if(girarR && reglaButton.isSelected()) { 
                    /* Math.atan2(coordy, coordx) ->  Calcula el ángulo respecto del eje X(GPT)
                    * v = Mouse(x,y) - Protractor(x,y) ; w = ActualMouse(x,y) - Protractor(x,y)
                    * vx = xm - xp :: vy = ym - yp ; wx = xa - xp :: wy = ya - yp
                    */
                    Point2D lp = copyRegla.sceneToLocal(ev.getSceneX(), ev.getSceneY());
                    double vx = offsetX[1] - offsetX[0], vy = offsetY[1] - offsetY[0];
                    double wx = lp.getX() - offsetX[0], wy = lp.getY() - offsetY[0];
                    double angle1 = Math.atan2(wy, wx);
                    double angle2 = Math.atan2(vy, vx);
                    alfaR = Math.toDegrees(angle1 - angle2) + previousAlfaR;
                    regla.setRotate(alfaR);
                } else {
                    regla.setTranslateX(ev.getSceneX() - offsetX[0]);
                    regla.setTranslateY(ev.getSceneY() - offsetY[0]);
                    
                    copyRegla.setTranslateX(ev.getSceneX() - offsetX[0]);
                    copyRegla.setTranslateY(ev.getSceneY() - offsetY[0]);
                }
            });
            
            regla.setOnMouseReleased(eh -> {
                if(girarR && reglaButton.isSelected()) {
                    copyRegla.setRotate(alfaR);
                    previousAlfaR = alfaR;
                    alfaR = 0;
                }
            });
            
        }
        
        reglaButton.selectedProperty().addListener((obv, oldVal, newVal) -> {
            if(!newVal) {
                mesa.getChildren().remove(regla); mesa.getChildren().remove(copyRegla);
                alfaR = 0; previousAlfaR = 0;
            }
        });
    }
    
    // ==============================================
    //                  ✦COMPAS✦
    //                    >:(
    // ==============================================
    
    private Button compas = null;
    private boolean girarC = false;
    private Button copyCompas = compas;
    private double alfaC = 0, previousAlfaC = alfaC;
    
    @FXML
    private void addCompas(ActionEvent event) {
        System.out.println("COMPAS >:("); // NO BORRAR 
        if(compasButton.isSelected()) {
            
            compas = new Button();
            compas.setGraphic(new ImageView("/resources/top_compas.png"));
            compas.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
            mesa.getChildren().add(compas);
            
            copyCompas = new Button();
            copyCompas.setGraphic(new ImageView("/resources/top_compas.png"));
            copyCompas.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
            mesa.getChildren().add(copyCompas);
            copyCompas.setDisable(true);
            
            addPataI(compas);
            addPataII(compas);

            final double[] offsetX = new double[2];
            final double[] offsetY = new double[2];

            compas.setOnMousePressed(ev -> {
                if(ev.getButton() != MouseButton.SECONDARY && compas.isFocused()) {
                    girarC = false;
                    offsetX[0] = ev.getSceneX() - compas.getTranslateX();
                    offsetY[0] = ev.getSceneY() - compas.getTranslateY();
                } else { 
                    Point2D lp = compas.sceneToLocal(ev.getSceneX(), ev.getSceneY());

                    offsetX[0] = compas.getWidth()/2;
                    offsetY[0] = compas.getHeight()/2;
                    offsetX[1] = lp.getX();
                    offsetY[1] = lp.getY();
                    girarC = true; 
                }
           });

            compas.setOnMouseDragged(ev -> {
                if(girarC && compas.isFocused()) { 
                    /* Math.atan2(coordy, coordx) ->  Calcula el ángulo respecto del eje X(GPT)
                    * v = Mouse(x,y) - Protractor(x,y) ; w = ActualMouse(x,y) - Protractor(x,y)
                    * vx = xm - xp :: vy = ym - yp ; wx = xa - xp :: wy = ya - yp
                    */
                    Point2D lp = copyCompas.sceneToLocal(ev.getSceneX(), ev.getSceneY());
                    double vx = offsetX[1] - offsetX[0], vy = offsetY[1] - offsetY[0];
                    double wx = lp.getX() - offsetX[0], wy = lp.getY() - offsetY[0];
                    double angle1 = Math.atan2(wy, wx);
                    double angle2 = Math.atan2(vy, vx);
                    alfaC = Math.toDegrees(angle1 - angle2) + previousAlfaC;
                    compas.setRotate(alfaC);
                } else {
                    compas.setTranslateX(ev.getSceneX() - offsetX[0]);
                    compas.setTranslateY(ev.getSceneY() - offsetY[0]);
                    
                    copyCompas.setTranslateX(ev.getSceneX() - offsetX[0]);
                    copyCompas.setTranslateY(ev.getSceneY() - offsetY[0]);
                    copyCompas.setRotate(previousAlfaC);
                }
            });
            
            compas.setOnMouseReleased(eh -> {
                if(girarC && compas.isFocused()) {
                    copyCompas.setRotate(alfaC);
                    previousAlfaC = alfaC;
                    alfaC = 0;
                }
            });
            
        } else { mesa.getChildren().remove(compas); mesa.getChildren().remove(copyCompas);
                    mesa.getChildren().remove(pataI); mesa.getChildren().remove(pataII);}
    }  
    
    private Button pataI = null;
    private double alfaPI = 0, previousAlfaPI = alfaPI, omega = 0;
    
        
    private void addPataI(Button compas) {
        
        SimpleDoubleProperty compensacionX = new SimpleDoubleProperty(0), compensacionY = new SimpleDoubleProperty(0);
        
        pataI = new Button();
        pataI.setGraphic(new ImageView("/resources/punta_compas.png"));
        pataI.setStyle("-fx-background-color: transparent; -fx-padding: 0;"); 

        /* ==== MOVER CON TODO EL COMPAS ===== */
        pataI.translateXProperty().bind(
            compas.translateXProperty().subtract(compensacionX)
        );
        pataI.translateYProperty().bind(
            compas.translateYProperty().add(compas.heightProperty().divide(2)).add(pataI.heightProperty().divide(2)).subtract(compensacionY)
        );
        /* ==================================== */
        
        mesa.getChildren().add(pataI);
        
        /* ===== AJUSTE DE 45º ===== /
        Bounds bounds = compas.localToScene(pataI.getBoundsInLocal());

        // Coordenada del centro superior
        double centerX = (bounds.getMinX() + bounds.getMaxX()) / 2;
        double topY = bounds.getMinY();

        // Convertimos esas coordenadas a coordenadas locales de cosasDibujadas
        Point2D pC = compas.sceneToLocal(centerX, topY);
        
        pataI.getTransforms().add(new Rotate(45.0, pC.getX(), pC.getY()));
        
        previousAlfaPI = 45.0;
        compensacionX.set(-(Math.cos(Math.PI*5/4) * 25));
        compensacionY.set(25+(Math.sin(Math.PI*5/4) * 25));
        
        /* ========================= */

        final double[] offsetX = new double[2];
        final double[] offsetY = new double[2];

        pataI.setOnMousePressed(ev -> {
            // Siempre gira
            Point2D lp = compas.sceneToLocal(ev.getSceneX(), ev.getSceneY());
            
            
            offsetX[0] = compas.getWidth()/2;
            offsetY[0] = compas.getHeight() - offsetX[0];
            offsetX[1] = lp.getX();
            offsetY[1] = lp.getY();

       });

        pataI.setOnMouseDragged(ev -> {
            if(pataI.isFocused()) { 
                /* Math.atan2(coordy, coordx) ->  Calcula el ángulo respecto del eje X(GPT)
                * v = Mouse(x,y) - Protractor(x,y) ; w = ActualMouse(x,y) - Protractor(x,y)
                * vx = xm - xp :: vy = ym - yp ; wx = xa - xp :: wy = ya - yp
                */
                Point2D lp = compas.sceneToLocal(ev.getSceneX(), ev.getSceneY());
                double vx = offsetX[1] - offsetX[0], vy = offsetY[1] - offsetY[0];
                double wx = lp.getX() - offsetX[0], wy = lp.getY() - offsetY[0];
                double angle1 = Math.atan2(wy, wx);
                double angle2 = Math.atan2(vy, vx);
                alfaPI = Math.toDegrees(angle1 - angle2);

                Bounds boundsInScene = compas.localToScene(pataI.getBoundsInLocal());

                // Coordenada del centro superior
                double centerXInScene = (boundsInScene.getMinX() + boundsInScene.getMaxX()) / 2;
                double topYInScene = boundsInScene.getMinY();
                
                // Convertimos esas coordenadas a coordenadas locales de cosasDibujadas
                Point2D puntoEnCosas = compas.sceneToLocal(centerXInScene, topYInScene);
                
                
                //System.out.println("Alfa: " + alfaPI + " Omega: " + omega + " Resta: " + (alfaPI-omega));
                pataI.getTransforms().add(new Rotate((alfaPI - omega), puntoEnCosas.getX(), puntoEnCosas.getY()));
                
                omega = Math.toDegrees(angle1 - angle2);
                
                alfaPI = Math.toRadians(alfaPI) + previousAlfaPI;
                compensacionX.set(-(Math.cos(Math.PI*3/2 - alfaPI) * 25));
                compensacionY.set(25+(Math.sin(Math.PI*3/2 - alfaPI) * 25));

                //System.out.println(previousAlfaPI + " Alfa: " + alfaPI);
            }
        });

        pataI.setOnMouseReleased(eh -> {
            if(pataI.isFocused()) {
                previousAlfaPI = alfaPI;
                alfaPI = 0;
                omega = 0;
                }
        });
    }
    
    private Button pataII = null;
    private double alfaPII = 0, previousAlfaPII = alfaPII, omegaI = 0;
    
        
    private void addPataII(Button compas) {
        
        SimpleDoubleProperty compensacionX = new SimpleDoubleProperty(0), compensacionY = new SimpleDoubleProperty(0);
        
        pataII = new Button();
        pataII.setGraphic(new ImageView("/resources/punta_compas.png"));
        pataII.setStyle("-fx-background-color: transparent; -fx-padding: 0;"); 

        /* ==== MOVER CON TODO EL COMPAS ===== */
        pataII.translateXProperty().bind(
            compas.translateXProperty().subtract(compensacionX)
        );
        pataII.translateYProperty().bind(
            compas.translateYProperty().add(compas.heightProperty().divide(2)).add(pataII.heightProperty().divide(2)).subtract(compensacionY)
        );
        /* ==================================== */
        
        mesa.getChildren().add(pataII);
        
        /* ===== AJUSTE DE 45º ===== /
        Bounds bounds = compas.localToScene(pataI.getBoundsInLocal());

        // Coordenada del centro superior
        double centerX = (bounds.getMinX() + bounds.getMaxX()) / 2;
        double topY = bounds.getMinY();

        // Convertimos esas coordenadas a coordenadas locales de cosasDibujadas
        Point2D pC = compas.sceneToLocal(centerX, topY);
        
        pataI.getTransforms().add(new Rotate(45.0, pC.getX(), pC.getY()));
        
        previousAlfaPI = 45.0;
        compensacionX.set(-(Math.cos(Math.PI*5/4) * 25));
        compensacionY.set(25+(Math.sin(Math.PI*5/4) * 25));
        
        /* ========================= */

        final double[] offsetX = new double[2];
        final double[] offsetY = new double[2];

        pataII.setOnMousePressed(ev -> {
            // Siempre gira
            Point2D lp = compas.sceneToLocal(ev.getSceneX(), ev.getSceneY());
            
            offsetX[0] = compas.getWidth()/2;
            offsetY[0] = compas.getHeight() - offsetX[0];
            offsetX[1] = lp.getX();
            offsetY[1] = lp.getY();

       });

        pataII.setOnMouseDragged(ev -> {
            if(pataII.isFocused()) { 
                /* Math.atan2(coordy, coordx) ->  Calcula el ángulo respecto del eje X(GPT)
                * v = Mouse(x,y) - Protractor(x,y) ; w = ActualMouse(x,y) - Protractor(x,y)
                * vx = xm - xp :: vy = ym - yp ; wx = xa - xp :: wy = ya - yp
                */
                Point2D lp = compas.sceneToLocal(ev.getSceneX(), ev.getSceneY());
                double vx = offsetX[1] - offsetX[0], vy = offsetY[1] - offsetY[0];
                double wx = lp.getX() - offsetX[0], wy = lp.getY() - offsetY[0];
                double angle1 = Math.atan2(wy, wx);
                double angle2 = Math.atan2(vy, vx);
                alfaPII = Math.toDegrees(angle1 - angle2);

                Bounds boundsInScene = compas.localToScene(pataII.getBoundsInLocal());

                // Coordenada del centro superior
                double centerXInScene = (boundsInScene.getMinX() + boundsInScene.getMaxX()) / 2;
                double topYInScene = boundsInScene.getMinY();
                
                // Convertimos esas coordenadas a coordenadas locales de cosasDibujadas
                Point2D puntoEnCosas = compas.sceneToLocal(centerXInScene, topYInScene);
                
                
                //System.out.println("Alfa: " + alfaPI + " Omega: " + omega + " Resta: " + (alfaPI-omega));
                pataII.getTransforms().add(new Rotate((alfaPII - omegaI), puntoEnCosas.getX(), puntoEnCosas.getY()));
                
                omegaI = Math.toDegrees(angle1 - angle2);
                
                alfaPII = Math.toRadians(alfaPII) + previousAlfaPII;
                compensacionX.set(-(Math.cos(Math.PI*3/2 - alfaPII) * 25));
                compensacionY.set(25+(Math.sin(Math.PI*3/2 - alfaPII) * 25));

                //System.out.println(previousAlfaPI + " Alfa: " + alfaPI);
            }
        });

        pataII.setOnMouseReleased(eh -> {
            if(pataII.isFocused()) {
                previousAlfaPII = alfaPII;
                alfaPII = 0;
                omegaI = 0;
                }
        });
    }
    // ==============================================
    //               ✦ MARCAR PUNTO ✦
    // ==============================================
    
    
    @FXML
    private void marcarPunto(ActionEvent event) {map_scrollpane.setCursor(Cursor.CROSSHAIR);}
    
}

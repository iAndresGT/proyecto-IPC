/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package poiupv;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/* ====== IMPORTAR EL CONTROLADOR INICIO ====== */
import controladores.LoginController;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import modelos.SessionContext;
/* ============================================ */
/**
 *
 * @author jose
 */
public class PoiUPVApp extends Application {
    
    @Override
    public void start(Stage stage) throws Exception {
        /*
        Parent root = FXMLLoader.load(getClass().getResource("FXMLDocument.fxml"));
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/resources/logo.png")));
        Scene scene = new Scene(root);
        stage.setTitle("Puntos de interes UPV");
        stage.setScene(scene);
        stage.show();*/
        
        //======================================================================
        // 1- creación del grafo de escena a partir del fichero FXML
        //FXMLLoader loader = new  FXMLLoader(getClass().getResource("/poiupv/FXMLDocument.fxml"));
        FXMLLoader loader = new  FXMLLoader(getClass().getResource("/vistas/login.fxml"));
        Parent root = loader.load();
        //======================================================================
        // 2- creación de la escena con el nodo raiz del grafo de escena
        Scene scene = new Scene(root);
        //======================================================================
        // 3- asiganación de la escena al Stage que recibe el metodo 
        //     - configuracion del stage
        //     - se muestra el stage de manera no modal mediante el metodo show()
        stage.setTitle("Carta Náutica UPV");
        stage.setScene(scene);
        stage.setMinHeight(660);
        stage.setMinWidth(600);
        
        //------------ IMPORTANTE (Andrés) ----------- /////
        // PARA QUE ESTO FUNCIONE EN TODAS LAS PESTAÑAS, ES NECESARIO QUE SE MANTENGA LA MISMA VENTANA
        // TODO EL RATO. SI NO SE MANTIENE LA VENTANA, ESTO DEJA DE APLICARSE, Y HABRÍA QUE PONER ESTE
        // CÓDIGO EN EL CONTROLADOR QUE ESTÁ EN OTRA VENTANA (otro Stage) PARA QUE SALGA EL DIÁLOGO
        // No sé si es lo que queremos pero yo lo dejo aquí por si queréis ver cómo va
        // Ahora mismo solo funciona en la primera pestaña, y si inicias sesión y le das a cerrar
        // Si cambias a otro lado y vuelves ya no
        
        ///Avisar si quiere cerrar sesión
        stage.setOnCloseRequest(event -> {
            Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
            alerta.setTitle("Confirmar salida");
            alerta.setHeaderText("¿Salir de la aplicación?");
            alerta.setContentText("¿Seguro que deseas cerrar?");

            Optional<ButtonType> result = alerta.showAndWait();
            if (result.isEmpty() || result.get() != ButtonType.OK) {
                event.consume();
            } else {
                if (SessionContext.isSesionIniciada()) {
                    SessionContext.guardarDatosSesion();
                }
            }
        });
        
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/resources/logo.png")));
        stage.show();
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
    
}

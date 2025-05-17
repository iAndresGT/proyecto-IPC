/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelos;

import controladores.MenuUserController;

/**
 *
 * @author Andrés
 */
public class SessionContext {
    private static boolean sesionIniciada = false;

    public static boolean isSesionIniciada() {
        return sesionIniciada;
    }

    public static void setSesionIniciada(boolean iniciada) {
        sesionIniciada = iniciada;
    }
   
    public static void guardarDatosSesion(){
        ///Aquí es guardar la Session cuando confirmas que quieres salir de la aplicación
    }

}

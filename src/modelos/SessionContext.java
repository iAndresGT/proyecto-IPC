/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelos;

import controladores.MenuUserController;
import model.Problem;
import model.User;

/**
 *
 * @author Andrés
 */
public class SessionContext {
    private static User currentUser = null;
    private static int hits = 0;
    private static int faults = 0;
    private static Problem currentProblem = null;
    private static int x = 0;
    private static int mode = 0;
    
    /* ===== GET Y SET MODE ===== */
    //   -------------------
    //    + RANDOM MODE = 0
    //    + SELECT MODE = 1
    //    + ORDER  MODE = 2
    //   -------------------
    public static int getMode() { return mode;}

    public static void setMode(int m) { mode = m; }
    /* ========================== */

    /* ===== GET Y SET USUARIO ===== */
    // Misama funcion que sesion Iniciada if (currentUser = null) => (sesionIniciada = false)
    public static boolean isSesionIniciada() { return currentUser != null; }

    public static void setUser(User user) { currentUser = user; }
    
    public static User getUser() { return currentUser;}
    /* ============================= */
   
    /* ===== GET Y SET HITS & FAULTS ===== */
    public static int getHits() { return hits; }
    public static int getFaults() { return faults; }
    
    public static void setHitsAndFaults(int h, int f) { hits = h; faults = f;}
    /* =================================== */
    
    /* ===== GET Y SET PROBLEM ===== */
    public static void setProblem(Problem p) {currentProblem = p;}
    public static Problem getProblem() {return currentProblem;}
    
    public static void setX(int z) {x = z;}
    public static int getX() {return x+1;}
    /* ============================= */
    
    
    
    public static void guardarDatosSesion(){
        ///Aquí es guardar la Session cuando confirmas que quieres salir de la aplicación
        if(hits != 0 || faults != 0) {currentUser.addSession(hits, faults);} // AÑADIR LA SESION
    }

}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectofinalpoo;

/**
 *
 * @author dario
 */
public class Respuesta {
    private final boolean exitoso;
    private final String message;

    public Respuesta(boolean exitoso, String message) {
        this.exitoso = exitoso;
        this.message = message;
    }

    public boolean isExitoso() {
        return exitoso;
    }

    public String getMessage() {
        return message;
    }

}

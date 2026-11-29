/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectofinalpoo.jugadores;

import proyectofinalpoo.IGestion;
import proyectofinalpoo.Respuesta;

/**
 *
 * @author N04520
 */
public class GestionJugador implements IGestion<Jugador> {
    private final AlmacenamientoJugador alm;

    public GestionJugador(AlmacenamientoJugador almacenamiento) {
        this.alm = almacenamiento;
    }

    @Override
    public Respuesta registrar(Jugador jugador) {
        if (!datosObligatorios(jugador)) {
            return new Respuesta(false, "Complete los datos obligatorios del jugador");
        }

        if (alm.findOne(jugador.getDni()) != null) {
            return new Respuesta(false, "Ya existe un jugador con el DNI ingresado");
        }

        alm.create(jugador);
        return new Respuesta(true, "Jugador registrado correctamente");
    }

    @Override
    public Respuesta modificar(int dni, Jugador jugador) {
        if (alm.findOne(dni) == null) {
            return new Respuesta(false, "No existe un jugador con el DNI ingresado");
        }

        if (!datosObligatorios(jugador)) {
            return new Respuesta(false, "Complete los datos obligatorios del jugador");
        }

        if (jugador.getDni() != dni && alm.findOne(jugador.getDni()) != null) {
            return new Respuesta(false, "Ya existe un jugador con el DNI ingresado");
        }

        alm.update(dni, jugador);
        return new Respuesta(true, "Jugador modificado correctamente");
    }

    @Override
    public Respuesta eliminar(int dni) {
        if (alm.findOne(dni) == null) {
            return new Respuesta(false, "No existe un jugador con el DNI ingresado");
        }

        alm.delete(dni);
        return new Respuesta(true, "Jugador eliminado correctamente");
    }

    private boolean datosObligatorios(Jugador jugador) {
        if (jugador == null || jugador.getDni() <= 0 || jugador.getTelefono() <= 0) {
            return false;
        }

        if (jugador.getNombres() == null || jugador.getNombres().trim().isEmpty()) {
            return false;
        }

        if (jugador.getApellidos() == null || jugador.getApellidos().trim().isEmpty()) {
            return false;
        }

        if (jugador.getCorreo() == null || jugador.getCorreo().trim().isEmpty()) {
            return false;
        }

        return true;
    }

    @Override
    public Jugador[] buscar() {
        return alm.find();
    }

    @Override
    public Jugador buscar(int dni) {
        return alm.findOne(dni);
    }
}

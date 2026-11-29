/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectofinalpoo.empleados;

import proyectofinalpoo.IGestion;
import proyectofinalpoo.Respuesta;

/**
 *
 * @author N04520
 */
public class GestionEmpleado implements IGestion<Empleado> {

    private final AlmacenamientoEmpleado alm;

    public GestionEmpleado(AlmacenamientoEmpleado alm) {
        this.alm = alm;
    }

    @Override
    public Empleado[] buscar() {
        return alm.find();
    }
    
    @Override
    public Empleado buscar(int dni) {
        return alm.findOne(dni);
    }

    @Override
    public Respuesta registrar(Empleado empleado) {
        if (!datosObligatorios(empleado)) {
            return new Respuesta(false, "Complete los datos obligatorios del empleado");
        }

        Empleado dniEmpleado = alm.findOne(empleado.getDni());
        Empleado usuarioEmpleado = alm.findOneByUsuario(empleado.getUsuario());

        if (dniEmpleado != null) {
            return new Respuesta(false, "Ya existe un usuario con el DNI ingresado");
        }

        if (usuarioEmpleado != null) {
            return new Respuesta(false, "Ya existe un usuario con el nombre de usuario ingresado");
        }

        alm.create(empleado);
        return new Respuesta(true, "Empleado registrado correctamente");
    }

    @Override
    public Respuesta modificar(int dni, Empleado empleado) {
        Empleado empleadoOriginal = alm.findOne(dni);
        if (empleado == null || empleadoOriginal == null) {
            return new Respuesta(false, "No existe un empleado o los datos son incorrectos");
        }

        empleado.conservarContraseña(empleadoOriginal);

        if (!datosObligatorios(empleado)) {
            return new Respuesta(false, "Complete los datos obligatorios del empleado");
        }

        Empleado empleadoConDni = alm.findOne(empleado.getDni());

        if (empleadoConDni != null && empleadoConDni.getDni() != dni) {
            return new Respuesta(false, "Ya existe un empleado con el DNI ingresado");
        }

        Empleado usuarioEmpleado = alm.findOneByUsuario(empleado.getUsuario());

        if (usuarioEmpleado != null && usuarioEmpleado.getDni() != dni) {
            return new Respuesta(false, "Ya existe un usuario con el nombre de usuario ingresado");
        }

        alm.update(dni, empleado);
        return new Respuesta(true, "Empleado modificado correctamente");
    }

    @Override
    public Respuesta eliminar(int dni) {
        Empleado dniEmpleado = alm.findOne(dni);

        if (dniEmpleado == null) {
            return new Respuesta(false, "No existe un usuario con el DNI ingresado");
        }

        alm.delete(dni);
        return new Respuesta(true, "Empleado eliminado correctamente");
    }

    private boolean datosObligatorios(Empleado empleado) {
        if (empleado == null || empleado.getDni() <= 0) {
            return false;
        }

        if (empleado.getNombres() == null || empleado.getNombres().trim().isEmpty()) {
            return false;
        }

        if (empleado.getApellidos() == null || empleado.getApellidos().trim().isEmpty()) {
            return false;
        }

        if (empleado.getUsuario() == null || empleado.getUsuario().trim().isEmpty()) {
            return false;
        }

        if (!empleado.tieneContrasena()) {
            return false;
        }

        return empleado.getRol() != null;
    }
}

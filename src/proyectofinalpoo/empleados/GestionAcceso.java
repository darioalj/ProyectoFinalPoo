package proyectofinalpoo.empleados;

public class GestionAcceso {
    private final AlmacenamientoEmpleado almacenamiento;

    public GestionAcceso(AlmacenamientoEmpleado almacenamiento) {
        this.almacenamiento = almacenamiento;
    }

    public Empleado autenticar(String usuario, String contrasena) {
        Empleado empleado = almacenamiento.findOneByUsuario(usuario);
        if (empleado != null && empleado.validarContrasena(contrasena)) {
            return empleado;
        }
        return null;
    }

}

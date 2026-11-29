package proyectofinalpoo;

import proyectofinalpoo.canchas.AlmacenamientoCancha;
import proyectofinalpoo.canchas.Cancha;
import proyectofinalpoo.canchas.CanchaFutbol11;
import proyectofinalpoo.canchas.CanchaFutbol5;
import proyectofinalpoo.canchas.CanchaFutbol7;
import proyectofinalpoo.canchas.EstadoCancha;
import proyectofinalpoo.canchas.GestionCancha;
import proyectofinalpoo.empleados.AlmacenamientoEmpleado;
import proyectofinalpoo.empleados.Empleado;
import proyectofinalpoo.empleados.GestionAcceso;
import proyectofinalpoo.empleados.GestionEmpleado;
import proyectofinalpoo.empleados.RolEmpleado;
import proyectofinalpoo.facturacion.AlmacenamientoComprobante;
import proyectofinalpoo.gui.administrador.VentanaAdministrador;
import proyectofinalpoo.gui.encargado.VentanaEncargado;
import proyectofinalpoo.gui.recepcionista.VentanaRecepcionista;
import proyectofinalpoo.gui.VentanaAutenticar;
import proyectofinalpoo.jugadores.AlmacenamientoJugador;
import proyectofinalpoo.jugadores.GestionJugador;
import proyectofinalpoo.jugadores.JugadorRegular;
import proyectofinalpoo.reportes.GestionReportes;
import proyectofinalpoo.reservas.AlmacenamientoReserva;
import proyectofinalpoo.reservas.GestionReserva;
import proyectofinalpoo.servicios.AlmacenamientoPaquete;
import proyectofinalpoo.servicios.AlmacenamientoServicio;
import proyectofinalpoo.servicios.GestionPaquete;
import proyectofinalpoo.servicios.GestionServicio;
import proyectofinalpoo.servicios.PaquetePromocional;
import proyectofinalpoo.servicios.ServicioAdicional;

public class ProyectoFinalPoo {

    public static void main(String[] args) {
        AlmacenamientoEmpleado almacenamientoEmpleado = new AlmacenamientoEmpleado();
        AlmacenamientoCancha almacenamientoCancha = new AlmacenamientoCancha();
        AlmacenamientoJugador almacenamientoJugador = new AlmacenamientoJugador();
        AlmacenamientoServicio almacenamientoServicio = new AlmacenamientoServicio();
        AlmacenamientoPaquete almacenamientoPaquete = new AlmacenamientoPaquete();
        AlmacenamientoReserva almacenamientoReserva = new AlmacenamientoReserva();
        AlmacenamientoComprobante almacenamientoComprobante = new AlmacenamientoComprobante();

        GestionEmpleado gestionEmpleado = new GestionEmpleado(almacenamientoEmpleado);
        GestionCancha gestionCancha = new GestionCancha(almacenamientoCancha);
        GestionJugador gestionJugador = new GestionJugador(almacenamientoJugador);
        GestionPaquete gestionPaquete = new GestionPaquete(almacenamientoPaquete);
        GestionServicio gestionServicio = new GestionServicio(almacenamientoServicio, gestionPaquete);
        GestionReserva gestionReserva = new GestionReserva(
                almacenamientoReserva, almacenamientoCancha, almacenamientoJugador,
                almacenamientoServicio, almacenamientoComprobante);
        GestionReportes gestionReportes = new GestionReportes(
                almacenamientoReserva, almacenamientoJugador, almacenamientoComprobante);
        GestionAcceso gestionAcceso = new GestionAcceso(almacenamientoEmpleado);

        Empleado empleado = new Empleado(12345678, "Administrador", "Administrador", "admin", "admin", RolEmpleado.ADMINISTRADOR);
        Empleado recepcionista = new Empleado(12345679, "Recepcionista", "Recepcionista", "rep", "rep", RolEmpleado.RECEPCIONISTA);
        Empleado encargado = new Empleado(12345681, "Encargado", "Encargado", "en", "en", RolEmpleado.ENCARGADO);
        gestionEmpleado.registrar(empleado);
        gestionEmpleado.registrar(recepcionista);
        gestionEmpleado.registrar(encargado);
        
        ServicioAdicional agua = new ServicioAdicional("Agua", 2.50f, 40);
        ServicioAdicional bebidaIsotonica = new ServicioAdicional("Bebida isotónica", 5.00f, 25);
        ServicioAdicional chaleco = new ServicioAdicional("Alquiler de chaleco", 3.00f, 30);
        ServicioAdicional pelota = new ServicioAdicional("Alquiler de pelota", 8.00f, 12);
        gestionServicio.registrar(agua);
        gestionServicio.registrar(bebidaIsotonica);
        gestionServicio.registrar(chaleco);
        gestionServicio.registrar(pelota);

        PaquetePromocional hidratacion = new PaquetePromocional("Pack hidratación", 6.50f);
        hidratacion.agregarServicio(agua);
        hidratacion.agregarServicio(bebidaIsotonica);
        gestionPaquete.registrar(hidratacion);

        PaquetePromocional equipamiento = new PaquetePromocional("Pack equipamiento", 10.00f);
        equipamiento.agregarServicio(chaleco);
        equipamiento.agregarServicio(pelota);
        gestionPaquete.registrar(equipamiento);

        Cancha cancha5 = new CanchaFutbol5("F5-01", 10, 50.00f);
        Cancha cancha7 = new CanchaFutbol7("F7-01", 14, 80.00f);
        Cancha cancha11 = new CanchaFutbol11("F11-01", 22, 120.00f);
        cancha5.setEstado(EstadoCancha.DISPONIBLE);
        cancha7.setEstado(EstadoCancha.DISPONIBLE);
        cancha11.setEstado(EstadoCancha.DISPONIBLE);
        gestionCancha.registrar(cancha5);
        gestionCancha.registrar(cancha7);
        gestionCancha.registrar(cancha11);

        gestionJugador.registrar(new JugadorRegular(70123456, "Alex", "Ramírez", 987654321, "alex.ramirez@example.com"));
        gestionJugador.registrar(new JugadorRegular(70234567, "Camila", "Torres", 987654322, "camila.torres@example.com"));
        gestionJugador.registrar(new JugadorRegular(70345678, "Diego", "Flores", 987654323, "diego.flores@example.com"));
        gestionJugador.registrar(new JugadorRegular(70456789, "Lucía", "Vargas", 987654324, "lucia.vargas@example.com"));
        
        VentanaAdministrador ventanaAdministrador = new VentanaAdministrador(
                gestionEmpleado, gestionCancha, gestionServicio, gestionPaquete, gestionReportes);
        VentanaRecepcionista ventanaRecepcionista = new VentanaRecepcionista(gestionJugador, gestionReserva, gestionServicio, gestionPaquete, gestionCancha);
        VentanaEncargado ventanaEncargado = new VentanaEncargado(gestionJugador, gestionReserva, gestionServicio, gestionPaquete, gestionCancha);
        
        VentanaAutenticar ventanaAutenticar = new VentanaAutenticar(
                gestionAcceso, ventanaAdministrador, ventanaRecepcionista, ventanaEncargado);
        ventanaAutenticar.setVisible(true);
    }
}

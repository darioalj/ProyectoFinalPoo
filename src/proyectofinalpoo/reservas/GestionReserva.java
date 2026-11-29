package proyectofinalpoo.reservas;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import proyectofinalpoo.IGestion;
import proyectofinalpoo.Respuesta;
import proyectofinalpoo.empleados.Empleado;
import proyectofinalpoo.facturacion.AlmacenamientoComprobante;
import proyectofinalpoo.facturacion.Comprobante;
import proyectofinalpoo.facturacion.GestionFacturacion;
import proyectofinalpoo.facturacion.ComprobanteBoleta;
import proyectofinalpoo.canchas.AlmacenamientoCancha;
import proyectofinalpoo.canchas.Cancha;
import proyectofinalpoo.canchas.EstadoCancha;
import proyectofinalpoo.jugadores.AlmacenamientoJugador;
import proyectofinalpoo.jugadores.Jugador;
import proyectofinalpoo.servicios.AlmacenamientoServicio;
import proyectofinalpoo.servicios.PaquetePromocional;
import proyectofinalpoo.servicios.ServicioAdicional;

public class GestionReserva implements IGestion<Reserva> {

    private final AlmacenamientoReserva reservas;
    private final AlmacenamientoCancha canchas;
    private final AlmacenamientoJugador jugadores;
    private final AlmacenamientoServicio servicios;
    private final GestionFacturacion facturacion;

    public GestionReserva(AlmacenamientoReserva reservas, AlmacenamientoCancha canchas,
            AlmacenamientoJugador jugadores, AlmacenamientoServicio servicios,
            AlmacenamientoComprobante comprobantes) {
        this.reservas = reservas;
        this.canchas = canchas;
        this.jugadores = jugadores;
        this.servicios = servicios;
        this.facturacion = new GestionFacturacion(comprobantes);
    }

    @Override
    public Respuesta registrar(Reserva reserva) {
        return registrar(reserva, null);
    }

    public Comprobante buscarComprobantePorReserva(int numeroReserva) {
        return facturacion.buscarComprobantePorReserva(numeroReserva);
    }

    public Respuesta registrar(Reserva reserva, Empleado recepcionista) {
        if (!datosObligatorios(reserva)) {
            return new Respuesta(false, "Complete los datos obligatorios de la reserva");
        }

        // Verificar que la cancha no esté en mantenimiento
        Cancha cancha = canchas.findOne(reserva.getCancha().getCod());

        if (cancha == null || cancha.getEstado() == EstadoCancha.EN_MANTENIMIENTO) {
            return new Respuesta(false, "La cancha seleccionada no está disponible para reservas");
        }

        if (reserva.getDuracionHoras() < 1 || reserva.getDuracionHoras() > 3) {
            return new Respuesta(false, "La duración de la reserva debe ser de 1 a 3 horas");
        }

        if (!horarioValido(reserva)) {
            return new Respuesta(false, "La reserva debe estar dentro del horario de atención de 08:00 a 23:00");
        }

        // Verificar que la reserva no se cruce con otra
        Reserva cruce = buscarCruce(reserva);
        if (cruce != null) {
            return new Respuesta(false, "La cancha " + cancha.getNombre()
                    + " ya está reservada de " + cruce.getHoraInicio()
                    + " a " + cruce.getHoraFin());
        }

        // Verificar que la cantidad de participantes no supere la capacidad de la cancha
        if (reserva.getParticipantesNro() > cancha.getCapacidadMaxima()) {
            return new Respuesta(false, "La cantidad de participantes supera la capacidad de la cancha");
        }

        // Verificar que exista suficiente stock de los servicios solicitados, incluyendo paquetes
        ServicioAdicional[] serviciosDisponibles = servicios.find();

        for (ServicioAdicional serviciosDisponible : serviciosDisponibles) {
            int cantidadSolicitada = cantidadSolicitada(reserva, serviciosDisponible);
            if (cantidadSolicitada > 0 && !serviciosDisponible.tieneStock(cantidadSolicitada)) {
                return new Respuesta(false, "Stock insuficiente para el servicio " + serviciosDisponible.getNombre() + ": solicitado " + cantidadSolicitada + ", disponible " + serviciosDisponible.getStockDisponible());
            }
        }
        
        
        // Descuenta los servicios del stock
        for (ServicioAdicional serviciosDisponible : serviciosDisponibles) {
            int cantidadSolicitada = cantidadSolicitada(reserva, serviciosDisponible);
            serviciosDisponible.descontarStock(cantidadSolicitada);
        }

        reserva.setRecepcionista(recepcionista);
        reservas.create(reserva);

        return new Respuesta(true, "Reserva N.° " + reserva.getNumero() + " registrada correctamente");
    }

    public boolean datosObligatorios(Reserva reserva) {
        return reserva != null
                && reserva.getTitular() != null
                && reserva.getCancha() != null
                && reserva.getFecha() != null
                && reserva.getHoraInicio() != null;
    }

    private boolean horarioValido(Reserva reserva) {
        LocalTime inicio = reserva.getHoraInicio();
        int finEnSegundos = inicio.toSecondOfDay() + reserva.getDuracionHoras() * 60 * 60;

        return !inicio.isBefore(LocalTime.of(8, 0))
                && finEnSegundos <= LocalTime.of(23, 0).toSecondOfDay();
    }

    private Reserva buscarCruce(Reserva nueva) {
        Reserva[] existentes = reservas.find();

        for (Reserva actual : existentes) {
            if (actual.getCancha().getCod() == nueva.getCancha().getCod()
                    && actual.getFecha().equals(nueva.getFecha())
                    && actual.getEstado() != EstadoReserva.CANCELADA
                    && nueva.getHoraInicio().isBefore(actual.getHoraFin())
                    && actual.getHoraInicio().isBefore(nueva.getHoraFin())) {
                return actual;
            }
        }

        return null;
    }
    
    // Calcula la cantidad solicitada por servicio incluyendo paquetes
    private int cantidadSolicitada(Reserva reserva, ServicioAdicional servicio) {
        int cantidad = 0;

        ServicioPedido[] pedidos = reserva.getServicios();

        for (ServicioPedido pedido : pedidos) {
            if (pedido.getServicio().equals(servicio)) {
                cantidad += pedido.getCantidad();
            }
        }

        PaquetePromocional[] paquetes = reserva.getPaquetes();

        for (PaquetePromocional paquete : paquetes) {
            ServicioAdicional[] incluidos = paquete.getServicios();
            for (ServicioAdicional incluido : incluidos) {
                if (incluido.equals(servicio)) {
                    cantidad++;
                }
            }
        }

        return cantidad;
    }

    private float calcularAlquiler(Reserva reserva) {
        float alquiler = 0;

        for (int i = 0; i < reserva.getDuracionHoras(); i++) {
            alquiler += reserva.getCancha().getTarifa(reserva.getHoraInicio().plusHours(i));
        }

        return alquiler;
    }

    public Respuesta confirmar(int numero) {
        Reserva reserva = reservas.findOne(numero);

        if (reserva == null || reserva.getEstado() != EstadoReserva.PENDIENTE) {
            return new Respuesta(false, "La reserva no existe o no está pendiente");
        }

        float alquiler = calcularAlquiler(reserva);
        
        reserva.registrarAdelanto(alquiler * 0.5f);
        reserva.cambiarEstado(EstadoReserva.CONFIRMADA, "Reserva confirmada con adelanto");

        return new Respuesta(true, "Reserva confirmada correctamente");
    }

    public Respuesta iniciar(int numero) {
        return iniciar(numero, null);
    }

    public Respuesta iniciar(int numero, Empleado encargado) {
        Reserva reserva = reservas.findOne(numero);

        if (reserva == null || reserva.getEstado() != EstadoReserva.CONFIRMADA) {
            return new Respuesta(false, "La reserva no existe o no está confirmada");
        }

        reserva.setEncargado(encargado);
        reserva.cambiarEstado(EstadoReserva.EN_JUEGO, "Partido iniciado");
        reserva.getCancha().reservar();

        return new Respuesta(true, "Partido iniciado correctamente");
    }

    public Respuesta finalizar(int numero) {
        Reserva reserva = reservas.findOne(numero);
        if (reserva == null) {
            return new Respuesta(false, "La reserva no existe o no está en juego");
        }
        return finalizar(numero, new ComprobanteBoleta(reserva));
    }

    public Respuesta finalizar(int numero, Comprobante comprobante) {
        Reserva reserva = reservas.findOne(numero);

        if (reserva == null || reserva.getEstado() != EstadoReserva.EN_JUEGO) {
            return new Respuesta(false, "La reserva no existe o no está en juego");
        }

        if (comprobante == null || comprobante.getReserva() != reserva) {
            return new Respuesta(false, "El comprobante debe corresponder a la reserva");
        }

        Respuesta validacionComprobante = facturacion.validarDatos(comprobante);
        if (!validacionComprobante.isExitoso()) {
            return validacionComprobante;
        }

        LocalDateTime finProgramado = LocalDateTime.of(reserva.getFecha(), reserva.getHoraInicio())
                .plusHours(reserva.getDuracionHoras());
        if (LocalDateTime.now().isBefore(finProgramado)) {
            String horaFin = finProgramado.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            return new Respuesta(false, "No se puede finalizar la reserva antes de su hora de término: " + horaFin);
        }

        reserva.cambiarEstado(EstadoReserva.FINALIZADA, "Partido finalizado");
        reserva.getCancha().disponible();

        int dniTitular = reserva.getTitular().getDni();
        jugadores.registrarReservaFinalizada(dniTitular);

        Jugador titularActualizado = jugadores.findOne(dniTitular);

        if (titularActualizado != null) {
            reserva.actualizarTitular(titularActualizado);
        }

        Respuesta res = facturacion.emitir(reserva, comprobante);
        
        if (!res.isExitoso()) {
            return res;
        }

        return new Respuesta(true, "Reserva finalizada correctamente");
    }

    public Respuesta cancelar(int numero) {
        Reserva reserva = reservas.findOne(numero);

        if (reserva == null) {
            return new Respuesta(false, "La reserva no existe");
        }

        if (reserva.getEstado() == EstadoReserva.FINALIZADA
                || reserva.getEstado() == EstadoReserva.CANCELADA) {
            return new Respuesta(false, "La reserva ya fue finalizada o cancelada");
        }

        if (reserva.getEstado() == EstadoReserva.EN_JUEGO) {
            return new Respuesta(false, "No se puede cancelar una reserva en juego");
        }

        LocalDateTime inicioReserva = LocalDateTime.of(reserva.getFecha(), reserva.getHoraInicio());

        boolean devuelveAdelanto = !LocalDateTime.now().plusHours(24).isAfter(inicioReserva);

        if (devuelveAdelanto) {
            reserva.devolverAdelanto();
            reserva.cambiarEstado(EstadoReserva.CANCELADA, "Cancelada: adelanto devuelto");
        } else {
            reserva.cambiarEstado(EstadoReserva.CANCELADA, "Cancelada: adelanto retenido");
        }

        ServicioAdicional[] serviciosDisponibles = servicios.find();

        for (ServicioAdicional serviciosDisponible : serviciosDisponibles) {
            int cantidadSolicitada = cantidadSolicitada(reserva, serviciosDisponible);
            serviciosDisponible.devolverStock(cantidadSolicitada);
        }

        if (devuelveAdelanto) {
            return new Respuesta(true, "Reserva cancelada correctamente. Adelanto devuelto");
        } else {
            return new Respuesta(true, "Reserva cancelada correctamente. Adelanto retenido");
        }
    }

    @Override
    public Respuesta modificar(int id, Reserva data) {
        return new Respuesta(false, "Una reserva confirmada se modifica mediante cancelación y una nueva reserva");
    }

    @Override
    public Respuesta eliminar(int id) {
        return new Respuesta(false, "Las reservas conservan su historial; use cancelar");
    }

    @Override
    public Reserva[] buscar() {
        return reservas.find();
    }

    @Override
    public Reserva buscar(int id) {
        return reservas.findOne(id);
    }
}

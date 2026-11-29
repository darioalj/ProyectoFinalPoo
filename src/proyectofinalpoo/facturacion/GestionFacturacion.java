package proyectofinalpoo.facturacion;

import proyectofinalpoo.Respuesta;
import proyectofinalpoo.reservas.EstadoReserva;
import proyectofinalpoo.reservas.Reserva;

public class GestionFacturacion {

    private final AlmacenamientoComprobante alm;
    private int nro = 1;

    public GestionFacturacion(AlmacenamientoComprobante almacenamiento) {
        this.alm = almacenamiento;
    }

    public Respuesta emitir(Reserva reserva, Comprobante comprobante) {
        if (reserva == null) {
            return new Respuesta(false, "La reserva es obligatoria");
        }

        if (comprobante == null || comprobante.getReserva() != reserva) {
            return new Respuesta(false, "El comprobante debe corresponder a la reserva");
        }

        if (reserva.getEstado() != EstadoReserva.FINALIZADA) {
            return new Respuesta(false, "Solo se puede facturar una reserva finalizada");
        }

        Respuesta validacion = validarDatos(comprobante);
        if (!validacion.isExitoso()) {
            return validacion;
        }

        comprobante.calcular();
        comprobante.setNumero(nro);
        nro++;

        alm.create(comprobante);

        return new Respuesta(true, "Comprobante emitido correctamente");
    }

    public Comprobante buscarComprobantePorReserva(int numeroReserva) {
        for (Comprobante comprobante : alm.find()) {
            if (comprobante.getReserva().getNumero() == numeroReserva) {
                return comprobante;
            }
        }
        return null;
    }

    public Respuesta validarDatos(Comprobante comprobante) {
        if (comprobante == null) {
            return new Respuesta(false, "Seleccione un tipo de comprobante");
        }

        if (!(comprobante instanceof ComprobanteFactura)
                && !(comprobante instanceof ComprobanteBoleta)) {
            return new Respuesta(false, "Seleccione un tipo de comprobante válido");
        }

        if (comprobante instanceof ComprobanteFactura) {
            ComprobanteFactura factura = (ComprobanteFactura) comprobante;
            String ruc = factura.getRuc();
            String razonSocial = factura.getRazonSocial();
            if (ruc == null || ruc.trim().isEmpty()
                    || razonSocial == null || razonSocial.trim().isEmpty()) {
                return new Respuesta(false, "La factura requiere RUC y razón social");
            }

            String rucIngresado = ruc.trim();
            try {
                long numeroRuc = Long.parseLong(rucIngresado);
                if (rucIngresado.length() != 11 || numeroRuc <= 0) {
                    return new Respuesta(false, "El RUC debe tener 11 dígitos numéricos");
                }
            } catch (NumberFormatException ex) {
                return new Respuesta(false, "El RUC debe tener 11 dígitos numéricos");
            }
        }

        return new Respuesta(true, "Datos del comprobante válidos");
    }
}

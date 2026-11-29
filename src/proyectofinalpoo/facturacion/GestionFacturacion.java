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

    public Respuesta emitir(Reserva reserva, TipoComprobante tipo, String ruc, String razonSocial) {
        if (reserva.getEstado() != EstadoReserva.FINALIZADA) {
            return new Respuesta(false, "Solo se puede facturar una reserva finalizada");
        }

        if (tipo == TipoComprobante.FACTURA && (ruc.isEmpty() || razonSocial.isEmpty())) {
            return new Respuesta(false, "La factura requiere RUC y razón social");
        }

        Comprobante comprobante = new Comprobante(reserva, tipo, ruc, razonSocial);
        comprobante.setNumero(nro);
        nro++;

        alm.create(comprobante);

        return new Respuesta(true, "Comprobante emitido correctamente");
    }
}

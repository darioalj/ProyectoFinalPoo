package proyectofinalpoo.facturacion;

import proyectofinalpoo.reservas.Reserva;

public class ComprobanteFactura extends Comprobante {

    private String ruc;
    private String razonSocial;

    public ComprobanteFactura(Reserva reserva, String ruc, String razonSocial) {
        super(reserva);
        this.ruc = ruc;
        this.razonSocial = razonSocial;
    }

    public String getRuc() {
        return ruc;
    }

    public String getRazonSocial() {
        return razonSocial;
    }
}

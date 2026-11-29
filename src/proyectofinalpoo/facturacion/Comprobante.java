package proyectofinalpoo.facturacion;

import proyectofinalpoo.reservas.Reserva;
import proyectofinalpoo.reservas.ServicioPedido;
import proyectofinalpoo.servicios.PaquetePromocional;

public class Comprobante {

    private static final float TASA_IGV = 0.18f;

    private int numero;
    private Reserva reserva;
    private TipoComprobante tipo;
    private String ruc;
    private String razonSocial;
    private float alquiler;
    private float descuento;
    private float servicios;
    private float paquetes;
    private float cargosIncidencias;
    private float subtotal;
    private float igv;
    private float total;
    private float adelanto;
    private float saldo;

    private String[] conceptos;
    private float[] montosConceptos;
    private int conceptosNro;

    public Comprobante(Reserva reserva, TipoComprobante tipo, String ruc, String razonSocial) {
        this.reserva = reserva;
        this.tipo = tipo;
        this.ruc = ruc;
        this.razonSocial = razonSocial;

        ServicioPedido[] pedidos = reserva.getServicios();
        PaquetePromocional[] listaPaquetes = reserva.getPaquetes();
        // Líneas fijas: alquiler, descuento, incidencias, subtotal, IGV,
        // total, adelanto y saldo pendiente.
        conceptos = new String[pedidos.length + listaPaquetes.length + 8];
        montosConceptos = new float[conceptos.length];

        calcular();
    }

    private void calcular() {
        // Alquiler de canchas
        for (int i = 0; i < reserva.getDuracionHoras(); i++) {
            alquiler += reserva.getCancha().getTarifa(reserva.getHoraInicio().plusHours(i));
        }
        agregarConcepto("Alquiler de cancha (" + reserva.getDuracionHoras() + " horas)", alquiler);

        // Descuento
        descuento = alquiler * reserva.getTitular().getDescuento();
        agregarConcepto("Descuento", -descuento);

        // Servicios
        ServicioPedido[] pedidos = reserva.getServicios();
        for (ServicioPedido pedido : pedidos) {
            float monto = pedido.getServicio().getPrecioUnitario() * pedido.getCantidad();
            servicios += monto;
            agregarConcepto("Servicio: " + pedido.getServicio().getNombre() + " x " + pedido.getCantidad(), monto);
        }

        // Paquetes
        PaquetePromocional[] listaPaquetes = reserva.getPaquetes();
        for (PaquetePromocional listaPaquete : listaPaquetes) {
            paquetes += listaPaquete.getPrecioPromocional();
            agregarConcepto("Paquete: " + listaPaquete.getNombre(), listaPaquete.getPrecioPromocional());
        }

        // Incidencias
        cargosIncidencias = reserva.getCargosIncidencias();
        agregarConcepto("Cargos por incidencias", cargosIncidencias);

        subtotal = alquiler - descuento + servicios + paquetes + cargosIncidencias;
        agregarConcepto("Subtotal", subtotal);

        igv = subtotal * TASA_IGV;
        agregarConcepto("IGV (18%)", igv);

        total = subtotal + igv;
        agregarConcepto("Total", total);

        adelanto = reserva.getAdelanto();
        agregarConcepto("Adelanto", -adelanto);

        saldo = total - adelanto;
        agregarConcepto("Saldo pendiente", saldo);
    }

    private void agregarConcepto(String concepto, float monto) {
        conceptos[conceptosNro] = concepto;
        montosConceptos[conceptosNro] = monto;
        conceptosNro++;
    }

    public String[] getConceptos() {
        String[] copia = new String[conceptosNro];
        for (int i = 0; i < conceptosNro; i++) {
            copia[i] = conceptos[i];
        }
        return copia;
    }

    public float[] getMontosConceptos() {
        float[] copia = new float[conceptosNro];
        for (int i = 0; i < conceptosNro; i++) {
            copia[i] = montosConceptos[i];
        }
        return copia;
    }

    public int getNumero() {
        return numero;
    }
    
    public void setNumero(int numero) {
        this.numero = numero;
    }

    public Reserva getReserva() {
        return reserva;
    }

    public TipoComprobante getTipo() {
        return tipo;
    }

    public String getRuc() {
        return ruc;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public float getAlquiler() {
        return alquiler;
    }

    public float getDescuento() {
        return descuento;
    }

    public float getServicios() {
        return servicios;
    }

    public float getPaquetes() {
        return paquetes;
    }

    public float getCargosIncidencias() {
        return cargosIncidencias;
    }

    public float getSubtotal() {
        return subtotal;
    }

    public float getIgv() {
        return igv;
    }

    public float getTotal() {
        return total;
    }

    public float getAdelanto() {
        return adelanto;
    }

    public float getSaldo() {
        return saldo;
    }
}

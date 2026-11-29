package proyectofinalpoo.servicios;

import proyectofinalpoo.IGestion;
import proyectofinalpoo.Respuesta;

public class GestionServicio implements IGestion<ServicioAdicional> {

    private final AlmacenamientoServicio alm;
    private final GestionPaquete gestion;
    private int cod = 1;

    public GestionServicio(AlmacenamientoServicio alm, GestionPaquete gestion) {
        this.alm = alm;
        this.gestion = gestion;
    }

    @Override
    public Respuesta registrar(ServicioAdicional servicio) {
        if (!datosObligatorios(servicio)) {
            return new Respuesta(false, "Ingrese un nombre, un precio mayor que cero y un stock no negativo");
        }

        servicio.setCodigo(cod);
        cod++;

        alm.create(servicio);
        return new Respuesta(true, "Servicio registrado correctamente");
    }

    @Override
    public Respuesta modificar(int codigo, ServicioAdicional servicio) {
        if (!datosObligatorios(servicio)) {
            return new Respuesta(false, "Ingrese un nombre, un precio mayor que cero y un stock no negativo");
        }

        if (alm.findOne(codigo) == null) {
            return new Respuesta(false, "El servicio no existe");
        }

        servicio.setCodigo(codigo);

        alm.update(codigo, servicio);
        return new Respuesta(true, "Servicio modificado correctamente");
    }

    @Override
    public Respuesta eliminar(int codigo) {
        if (alm.findOne(codigo) == null) {
            return new Respuesta(false, "El servicio no existe");
        }
        
        if (gestion.contieneServicio(codigo)) {
            return new Respuesta(false, "No puedes eliminar un servicio que pertenezca a un paquete");
        }

        alm.delete(codigo);
        return new Respuesta(true, "Servicio eliminado correctamente");
    }

    public boolean datosObligatorios(ServicioAdicional servicio) {
        return servicio != null
                && servicio.getNombre() != null
                && !servicio.getNombre().trim().isEmpty()
                && servicio.getPrecioUnitario() > 0
                && servicio.getStockDisponible() >= 0;
    }

    @Override
    public ServicioAdicional[] buscar() {
        return alm.find();
    }

    @Override
    public ServicioAdicional buscar(int id) {
        return alm.findOne(id);
    }
}

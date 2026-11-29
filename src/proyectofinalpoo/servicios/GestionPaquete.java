package proyectofinalpoo.servicios;

import proyectofinalpoo.IGestion;
import proyectofinalpoo.Respuesta;

public class GestionPaquete implements IGestion<PaquetePromocional> {

    private final AlmacenamientoPaquete alm;
    private int cod = 1;

    public GestionPaquete(AlmacenamientoPaquete alm) {
        this.alm = alm;
    }

    @Override
    public Respuesta registrar(PaquetePromocional paquete) {
        if (!datosObligatorios(paquete)) {
            return new Respuesta(false, "Complete los datos obligatorios del paquete");
        }
        
        paquete.setCodigo(cod);
        cod++;

        alm.create(paquete);
        return new Respuesta(true, "Paquete registrado correctamente");
    }

    @Override
    public Respuesta modificar(int codigo, PaquetePromocional paquete) {
        if (alm.findOne(codigo) == null) {
            return new Respuesta(false, "No existe un paquete con el código ingresado");
        }

        if (!datosObligatorios(paquete)) {
            return new Respuesta(false, "Complete los datos obligatorios del paquete");
        }

        paquete.setCodigo(codigo);

        alm.update(codigo, paquete);
        return new Respuesta(true, "Paquete modificado correctamente");
    }

    @Override
    public Respuesta eliminar(int codigo) {
        if (alm.findOne(codigo) == null) {
            return new Respuesta(false, "No existe un paquete con el código ingresado");
        }

        alm.delete(codigo);

        return new Respuesta(true, "Paquete eliminado correctamente");
    }
    
    public boolean contieneServicio(int codigo) {
        PaquetePromocional[] paquetes = alm.find();
    
        for (PaquetePromocional paquete : paquetes) {
            ServicioAdicional[] servicios = paquete.getServicios();
            for (ServicioAdicional s : servicios) {
                if (codigo == s.getCodigo()) {
                    return true;
                }
            }
        }
        
        return false;
    }

    public boolean datosObligatorios(PaquetePromocional paquete) {
        return paquete != null
                && paquete.getNombre() != null
                && !paquete.getNombre().trim().isEmpty()
                && paquete.getPrecioPromocional() > 0
                && paquete.getServicios().length > 0;
    }

    @Override
    public PaquetePromocional[] buscar() {
        return alm.find();
    }

    @Override
    public PaquetePromocional buscar(int id) {
        return alm.findOne(id);
    }
}

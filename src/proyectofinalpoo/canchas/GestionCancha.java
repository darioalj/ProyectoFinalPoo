/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectofinalpoo.canchas;

import proyectofinalpoo.IGestion;
import proyectofinalpoo.IAlmacenamiento;
import proyectofinalpoo.Respuesta;

/**
 *
 * @author N04520
 */
public class GestionCancha implements IGestion<Cancha> {

    private final IAlmacenamiento<Cancha> alm;
    private int cod = 1;

    public GestionCancha(IAlmacenamiento<Cancha> alm) {
        this.alm = alm;
    }
    
    @Override
    public Cancha[] buscar() {
        return alm.find();
    }
    
    @Override
    public Cancha buscar(int id) {
        return alm.findOne(id);
    }

    @Override
    public Respuesta registrar(Cancha data) {
        if (data == null) {
            return new Respuesta(false, "La cancha es obligatoria");
        }
        
        data.setCod(cod);
        cod++;

        alm.create(data);
        return new Respuesta(true, "La cancha ha sido creada");
    }

    @Override
    public Respuesta modificar(int id, Cancha data) {
        Cancha canchaActual = alm.findOne(id);

        if (data == null || canchaActual == null) {
            return new Respuesta(false, "La cancha no existe");
        }
        
        data.setCod(id);

        alm.update(id, data);
        return new Respuesta(true, "La cancha ha sido modificada");
    }

    @Override
    public Respuesta eliminar(int id) {
        if (alm.findOne(id) == null) {
            return new Respuesta(false, "La cancha no existe");
        }

        alm.delete(id);
        return new Respuesta(true, "La cancha ha sido eliminada");
    }
}

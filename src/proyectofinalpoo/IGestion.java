/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectofinalpoo;

/**
 *
 * @author N04520
 * @param <T>
 */
public interface IGestion<T> {
    public T[] buscar();
    public T buscar(int id);
    public Respuesta registrar(T data);
    public Respuesta modificar(int id, T data);
    public Respuesta eliminar(int id);
}

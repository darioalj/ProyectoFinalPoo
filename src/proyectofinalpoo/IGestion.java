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
    T[] buscar();
    T buscar(int id);
    Respuesta registrar(T data);
    Respuesta modificar(int id, T data);
    Respuesta eliminar(int id);
}

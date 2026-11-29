package proyectofinalpoo;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author N04520
 * @param <T>
 */
public interface IAlmacenamiento<T> {
    public void create(T data);
    public T findOne(int id);
    public T[] find();
    public void update(int id, T data);
    public void delete(int id);
}
    
